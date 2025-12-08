package org.r1zhok.app.kursova_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.r1zhok.app.kursova_backend.repository.ProductRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LowStockScheduler {

    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    private static final int MIN_QUANTITY = 10;

    @Scheduled(cron = "0 * * * * *")
    public void checkOnLowStock() {
        productRepository.findAll()
                .forEach(product -> {
                    if (product.getQuantity() <= MIN_QUANTITY) {
                        log.info("Created low stock notification for product: {}", product.getName());
                        notificationService.createLowStockNotification(product);
                    }
                });
    }
}
