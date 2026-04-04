<template>
  <div class="py-4 container-fluid">
    <!-- Page header -->
    <div class="sui-page-header">
      <h4>Wallet Dashboard</h4>
      <p>Overview of wallets, balances, and ledger activity</p>
    </div>

    <!-- Row 1 — Stat cards -->
    <div class="row mb-4">
      <div class="col-xl-3 col-sm-6 mb-3 mb-xl-0">
        <stat-card
          label="Total Wallets"
          value="1,247"
          change="+12"
          change-suffix="since last month"
          icon="wallet"
          icon-bg="bg-gradient-success"
          trend="up"
        />
      </div>
      <div class="col-xl-3 col-sm-6 mb-3 mb-xl-0">
        <stat-card
          label="Active Wallets"
          value="1,180"
          change="+5%"
          change-suffix="than last week"
          icon="check-circle"
          icon-bg="bg-gradient-info"
          trend="up"
        />
      </div>
      <div class="col-xl-3 col-sm-6 mb-3 mb-xl-0">
        <stat-card
          label="Today's Transactions"
          value="342"
          change="-2%"
          change-suffix="than yesterday"
          icon="exchange-alt"
          icon-bg="bg-gradient-warning"
          trend="down"
        />
      </div>
      <div class="col-xl-3 col-sm-6">
        <stat-card
          label="Today's Volume"
          value="$47,830"
          change="+8%"
          change-suffix="than last week"
          icon="dollar-sign"
          icon-bg="bg-gradient-primary"
          trend="up"
        />
      </div>
    </div>

    <!-- Row 2 — Feature cards -->
    <div class="row mb-4">
      <div class="col-lg-7 mb-4 mb-lg-0">
        <div class="sui-card h-100">
          <div class="sui-card-body">
            <div class="row">
              <div class="col-lg-6">
                <div class="d-flex flex-column h-100">
                  <p class="mb-1 pt-2" style="font-weight: 700; color: #344767">Immutable Ledger</p>
                  <h5 style="font-weight: 800; color: #344767">Every cent, accounted for</h5>
                  <p style="font-size: 0.8125rem; color: #8392ab">
                    All balances are derived from append-only ledger entries. No balance can be modified without an auditable trail.
                  </p>
                  <a
                    href="javascript:;"
                    style="font-size: 0.8125rem; font-weight: 700; color: #2dce89; text-decoration: none; margin-top: auto"
                  >
                    View Ledger →
                  </a>
                </div>
              </div>
              <div class="col-lg-5 ms-auto text-center mt-4 mt-lg-0">
                <div
                  class="bg-gradient-success border-radius-lg h-100 d-flex align-items-center justify-content-center"
                  style="border-radius: 1rem; min-height: 120px"
                >
                  <font-awesome-icon icon="book" style="font-size: 3rem; color: rgba(255, 255, 255, 0.85)" />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="col-lg-5">
        <div
          class="sui-feature-card card-dark-overlay h-100"
          style="
            background: url('https://images.unsplash.com/photo-1518186285589-2f7649de83e0?w=600&q=80') center/cover no-repeat;
            min-height: 180px;
          "
        >
          <div class="card-overlay"></div>
          <div class="card-content">
            <h5>Reconciliation Ready</h5>
            <p>Nightly jobs compare cached balances against ledger sums. Any discrepancy surfaces immediately.</p>
            <a href="javascript:;">View reconciliation report →</a>
          </div>
        </div>
      </div>
    </div>

    <!-- Row 3 — Charts -->
    <div class="mt-2 row mb-4">
      <div class="mb-4 col-lg-5 mb-lg-0">
        <div class="sui-card">
          <bar-chart
            title="Transaction Volume"
            description="<strong>+18%</strong> more than last month"
            bar-color="#2dce89"
            :chart="{
              labels: ['Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
              datasets: { label: 'Transactions', data: [280, 190, 340, 420, 510, 390, 470, 380, 500] },
            }"
            :items="[
              { icon: { color: 'success', component: 'wallet' }, label: 'Deposits', progress: { content: '214', percentage: 65 } },
              { icon: { color: 'info', component: 'exchange-alt' }, label: 'Payments', progress: { content: '98', percentage: 45 } },
              { icon: { color: 'warning', component: 'arrow-down' }, label: 'Withdrawals', progress: { content: '22', percentage: 20 } },
              { icon: { color: 'primary', component: 'undo' }, label: 'Reversals', progress: { content: '8', percentage: 10 } },
            ]"
          />
        </div>
      </div>
      <div class="col-lg-7">
        <div class="sui-card">
          <line-chart
            title="Multi-Currency Balances"
            description="<i class='fas fa-arrow-up text-success'></i> <span style='font-weight:700'>USD &amp; ZWL</span> trends this year"
            :chart="{
              labels: ['Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
              datasets: [
                { label: 'USD', data: [12000, 15000, 13500, 18000, 22000, 19000, 25000, 21000, 27000] },
                { label: 'ZWL', data: [85000, 91000, 78000, 95000, 110000, 88000, 103000, 97000, 118000] },
              ],
            }"
          />
        </div>
      </div>
    </div>

    <!-- Row 4 — Table + Timeline -->
    <div class="row my-2">
      <div class="col-lg-8 col-md-6 mb-4 mb-md-0">
        <div class="sui-card">
          <recent-transactions />
        </div>
      </div>
      <div class="col-lg-4 col-md-6">
        <div class="sui-card h-100">
          <ledger-timeline title="Ledger Activity" description="<strong>6</strong> entries today" :items="timelineItems" />
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./dashboard.component.ts"></script>
