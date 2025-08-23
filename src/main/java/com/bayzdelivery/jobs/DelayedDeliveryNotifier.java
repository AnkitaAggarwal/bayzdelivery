package com.bayzdelivery.jobs;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.repositories.DeliveryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DelayedDeliveryNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(DelayedDeliveryNotifier.class);
    
    @Autowired
    private DeliveryRepository deliveryRepository;

    /**
     *  Use this method for the TASK 3
     */
    @Scheduled(fixedDelay = 30000)
    public void checkDelayedDeliveries() {
        LOG.info("Checking for delayed deliveries...");
        
        // Calculate 45 minutes ago from now
        Instant fortyFiveMinutesAgo = Instant.now().minus(45, ChronoUnit.MINUTES);
        
        // Find deliveries that started more than 45 minutes ago and are still not completed
        List<Delivery> delayedDeliveries = deliveryRepository.findDelayedDeliveries(fortyFiveMinutesAgo);
        
        if (!delayedDeliveries.isEmpty()) {
            LOG.info("Found {} delayed deliveries", delayedDeliveries.size());
            
            for (Delivery delivery : delayedDeliveries) {
                notifyCustomerSupport(delivery);
            }
        } else {
            LOG.debug("No delayed deliveries found");
        }
    }


    /**
     * This method should be called to notify customer support team
     * It just writes notification on console but it may be email or push notification in real.
     * So that this method should run in an async way.
     */
    @Async
    public void notifyCustomerSupport(Delivery delivery) {
        LOG.info("ALERT: Customer support team is notified! Delivery ID: {} for order {} has been delayed for more than 45 minutes. " +
                "Delivery started at: {}, Delivery man: {}, Customer: {}", 
                delivery.getId(),
                delivery.getOrderId(), 
                delivery.getStartTime(),
                delivery.getDeliveryMan() != null ? delivery.getDeliveryMan().getName() : "Unknown",
                delivery.getCustomer() != null ? delivery.getCustomer().getName() : "Unknown");
    }
    
    /**
     * Legacy method for backward compatibility
     */
    @Async
    public void notifyCustomerSupport() {
        LOG.info("Customer support team is notified!");
    }
}
