package com.zw.clientportal.web.rest;

import com.zw.clientportal.domain.Direction;
import com.zw.clientportal.domain.LedgerEntry;
import com.zw.clientportal.domain.LedgerEntryType;
import com.zw.clientportal.domain.WalletBalance;
import com.zw.clientportal.domain.WalletStatus;
import com.zw.clientportal.repository.LedgerEntryRepository;
import com.zw.clientportal.repository.WalletBalanceRepository;
import com.zw.clientportal.repository.WalletRepository;
import com.zw.clientportal.service.BalanceEncryptionService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Provides aggregated statistics for the wallet dashboard UI.
 *
 * <p>All monetary values are decrypted in-process and returned as plain
 * {@link BigDecimal} — never expose the raw encrypted ciphertexts to the UI.
 *
 * <p>Endpoint: {@code GET /api/dashboard/stats}
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardResource {

    private final WalletRepository walletRepository;
    private final WalletBalanceRepository walletBalanceRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final BalanceEncryptionService encryptionService;

    public DashboardResource(
        WalletRepository walletRepository,
        WalletBalanceRepository walletBalanceRepository,
        LedgerEntryRepository ledgerEntryRepository,
        BalanceEncryptionService encryptionService
    ) {
        this.walletRepository = walletRepository;
        this.walletBalanceRepository = walletBalanceRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.encryptionService = encryptionService;
    }

    /** Returns all aggregated dashboard statistics in a single response. */
    @GetMapping("/stats")
    public Mono<DashboardStats> getStats() {
        Instant todayStart = LocalDate.now(ZoneOffset.UTC).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant sevenDaysAgo = LocalDate.now(ZoneOffset.UTC).minusDays(6).atStartOfDay(ZoneOffset.UTC).toInstant();

        return Mono.zip(
            walletRepository.count(),
            walletRepository.findAllByStatus(WalletStatus.ACTIVE).count(),
            ledgerEntryRepository.findAllByCreatedAtGreaterThanEqual(sevenDaysAgo).collectList(),
            walletBalanceRepository.findAll().collectList(),
            ledgerEntryRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 6)).collectList(),
            buildTxByType()
        ).map(t -> buildStats(t.getT1(), t.getT2(), t.getT3(), t.getT4(), t.getT5(), t.getT6(), todayStart));
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private Mono<Map<String, Long>> buildTxByType() {
        return Flux.fromArray(LedgerEntryType.values())
            .flatMap(type -> ledgerEntryRepository.countByEntryType(type).map(count -> Map.entry(type.name(), count)))
            .collectMap(Map.Entry::getKey, Map.Entry::getValue);
    }

    private DashboardStats buildStats(
        long totalWallets,
        long activeWallets,
        List<LedgerEntry> sevenDayEntries,
        List<WalletBalance> allBalances,
        List<LedgerEntry> recentEntries,
        Map<String, Long> txByType,
        Instant todayStart
    ) {
        // ---- Today's stats (filter from 7-day list) ----
        long todayTxCount = sevenDayEntries.stream().filter(e -> !e.getCreatedAt().isBefore(todayStart)).count();
        Map<String, BigDecimal> todayVolume = new HashMap<>();
        sevenDayEntries
            .stream()
            .filter(e -> !e.getCreatedAt().isBefore(todayStart) && e.getDirection() == Direction.CREDIT)
            .forEach(e -> todayVolume.merge(e.getCurrency().name(), decryptSafe(e.getEncryptedAmount()), BigDecimal::add));

        // ---- Total absolute balance per currency across all wallets ----
        Map<String, BigDecimal> balanceByCurrency = new HashMap<>();
        for (WalletBalance b : allBalances) {
            balanceByCurrency.merge(b.getCurrency().name(), decryptSafe(b.getEncryptedCachedBalance()).abs(), BigDecimal::add);
        }

        // ---- 7-day daily credit-volume chart data ----
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("MMM d").withZone(ZoneOffset.UTC);
        List<String> chartLabels = new ArrayList<>(7);
        for (int i = 6; i >= 0; i--) {
            chartLabels.add(dayFmt.format(today.minusDays(i).atStartOfDay(ZoneOffset.UTC).toInstant()));
        }

        // Total transaction volume per currency per day (both CREDIT and DEBIT)
        Map<String, double[]> chartData = new LinkedHashMap<>();
        for (LedgerEntry e : sevenDayEntries) {
            chartData.computeIfAbsent(e.getCurrency().name(), k -> new double[7]);
        }
        for (LedgerEntry e : sevenDayEntries) {
            LocalDate entryDate = e.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate();
            int daysAgo = (int) (today.toEpochDay() - entryDate.toEpochDay());
            if (daysAgo >= 0 && daysAgo <= 6) {
                int idx = 6 - daysAgo;
                chartData.get(e.getCurrency().name())[idx] += decryptSafe(e.getEncryptedAmount()).abs().doubleValue();
            }
        }

        // ---- Recent timeline entries ----
        List<TimelineEntry> timeline = recentEntries
            .stream()
            .map(e ->
                new TimelineEntry(
                    e.getId(),
                    e.getWalletPhoneNumber(),
                    e.getEntryType().name(),
                    e.getCurrency().name(),
                    e.getDirection().name(),
                    decryptSafe(e.getEncryptedAmount()),
                    e.getReferenceId() != null ? e.getReferenceId() : e.getIdempotencyKey(),
                    e.getCreatedAt()
                )
            )
            .toList();

        return new DashboardStats(
            totalWallets,
            activeWallets,
            todayTxCount,
            todayVolume,
            txByType,
            balanceByCurrency,
            chartLabels,
            chartData,
            timeline
        );
    }

    /** Decrypt or return zero on error so a single bad row never breaks the whole dashboard. */
    private BigDecimal decryptSafe(String encrypted) {
        try {
            return encryptionService.decrypt(encrypted);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    // -------------------------------------------------------------------------
    // Response types
    // -------------------------------------------------------------------------

    public record TimelineEntry(
        Long id,
        String walletPhoneNumber,
        String entryType,
        String currency,
        String direction,
        BigDecimal amount,
        String referenceId,
        Instant createdAt
    ) {}

    public record DashboardStats(
        long totalWallets,
        long activeWallets,
        long todayTxCount,
        Map<String, BigDecimal> todayVolume,
        Map<String, Long> txByType,
        Map<String, BigDecimal> balanceByCurrency,
        List<String> chartLabels,
        Map<String, double[]> chartData,
        List<TimelineEntry> recentEntries
    ) {}
}
