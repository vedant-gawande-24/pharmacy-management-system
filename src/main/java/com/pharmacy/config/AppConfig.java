package com.pharmacy.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Value("${app.pharmacy.tax-percentage:10}")
    private double taxPercentage;

    @Value("${app.pharmacy.currency:$}")
    private String currency;

    @Value("${app.pharmacy.expiry-alert-days:30}")
    private int expiryAlertDays;

    @Value("${app.pharmacy.reorder-level:10}")
    private int defaultReorderLevel;

    @Value("${app.pharmacy.alert-recipient:admin@pharmacare.com}")
    private String alertRecipient;

    public double getTaxPercentage() { return taxPercentage; }
    public String getCurrency() { return currency; }
    public int getExpiryAlertDays() { return expiryAlertDays; }
    public int getDefaultReorderLevel() { return defaultReorderLevel; }
    public String getAlertRecipient() { return alertRecipient; }
}
