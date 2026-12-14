package com.pharmacy.service;

import com.pharmacy.config.AppConfig;
import com.pharmacy.model.ExpiryAlert;
import com.pharmacy.model.Product;
import com.pharmacy.repository.ExpiryAlertRepository;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.util.StockUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExpiryAlertService {

    private final ProductRepository productRepository;
    private final ExpiryAlertRepository expiryAlertRepository;
    private final NotificationService notificationService;
    private final AppConfig appConfig;

    public ExpiryAlertService(ProductRepository productRepository,
                              ExpiryAlertRepository expiryAlertRepository,
                              NotificationService notificationService,
                              AppConfig appConfig) {
        this.productRepository = productRepository;
        this.expiryAlertRepository = expiryAlertRepository;
        this.notificationService = notificationService;
        this.appConfig = appConfig;
    }

    public List<ExpiryAlert> getActiveAlerts() {
        return expiryAlertRepository.findByActiveTrueOrderByAlertDateDesc();
    }

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public List<ExpiryAlert> scanAndGenerateAlerts() {
        LocalDate threshold = LocalDate.now().plusDays(appConfig.getExpiryAlertDays());
        List<Product> expiring = productRepository.findExpiringOnOrBefore(threshold);
        List<ExpiryAlert> created = new ArrayList<>();

        for (Product product : expiring) {
            String severity = StockUtils.resolveExpirySeverity(product.getExpiryDate());
            if ("SAFE".equals(severity) || "NONE".equals(severity)) continue;

            boolean exists = expiryAlertRepository
                    .findByProductIdAndAlertTypeAndActiveTrue(product.getId(), severity)
                    .isPresent();
            if (!exists) {
                ExpiryAlert alert = new ExpiryAlert();
                alert.setProduct(product);
                alert.setAlertDate(LocalDate.now());
                alert.setAlertType(severity);
                alert.setActive(true);
                alert.setSentAt(LocalDateTime.now());
                created.add(expiryAlertRepository.save(alert));
            }
        }

        if (!created.isEmpty()) {
            StringBuilder body = new StringBuilder("PHARMACARE Expiry Alert Summary:\n\n");
            for (ExpiryAlert a : created) {
                body.append("- ").append(a.getProduct().getName())
                    .append(" (Batch: ").append(a.getProduct().getBatchNumber())
                    .append(", Expires: ").append(a.getProduct().getExpiryDate())
                    .append(", Severity: ").append(a.getAlertType()).append(")\n");
            }
            notificationService.sendEmail(
                    appConfig.getAlertRecipient(),
                    "[PHARMACARE] " + created.size() + " New Medicine Expiry Alerts",
                    body.toString()
            );
        }
        return created;
    }

    @Transactional
    public void dismissAlert(Long alertId) {
        ExpiryAlert alert = expiryAlertRepository.findById(alertId).orElseThrow();
        alert.setActive(false);
        expiryAlertRepository.save(alert);
    }
}
