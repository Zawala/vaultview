package com.zw.clientportal.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Enables Spring Kafka {@code @KafkaListener} processing.
 * Broker connection and consumer properties are supplied via
 * {@code spring.kafka.*} in each environment's application-*.yml.
 */
@Configuration
@EnableKafka
public class KafkaConfiguration {}
