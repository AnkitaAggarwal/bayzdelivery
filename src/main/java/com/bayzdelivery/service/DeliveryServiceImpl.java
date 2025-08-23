package com.bayzdelivery.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.bayzdelivery.repositories.DeliveryRepository;
import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.PersonType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeliveryServiceImpl implements DeliveryService {

  @Autowired
  DeliveryRepository deliveryRepository;

  public Delivery save(Delivery delivery) {
    // Validate that delivery man is not a customer
    if (delivery.getDeliveryMan() != null && 
        delivery.getDeliveryMan().getPersonType() == PersonType.CUSTOMER) {
      throw new IllegalArgumentException("Customer cannot be a delivery man");
    }
    
    // Validate that customer is not a delivery man
    if (delivery.getCustomer() != null && 
        delivery.getCustomer().getPersonType() == PersonType.DELIVERY_MAN) {
      throw new IllegalArgumentException("Delivery man cannot be a customer");
    }
    
    // Check if delivery man has any active deliveries (no end time)
    if (delivery.getDeliveryMan() != null) {
      List<Delivery> activeDeliveries = deliveryRepository.findByDeliveryManAndEndTimeIsNull(delivery.getDeliveryMan());
      if (!activeDeliveries.isEmpty()) {
        throw new IllegalArgumentException("Delivery man already has an active delivery");
      }
    }
    
    // Calculate commission: Commission = OrderPrice * 0.05 + Distance * 0.5
    if (delivery.getPrice() != null && delivery.getDistance() != null) {
      double commission = (delivery.getPrice() * 0.05) + (delivery.getDistance() * 0.5);
      delivery.setCommission(commission);
    }
    
    return deliveryRepository.save(delivery);
  }

  public Delivery findById(Long deliveryId) {
    Optional<Delivery> optionalDelivery = deliveryRepository.findById(deliveryId);
    if (optionalDelivery.isPresent()) {
      return optionalDelivery.get();
    }else return null;
  }
  
  @Override
  public Map<String, Object> getTopDeliveryMenByCommission(Instant startTime, Instant endTime) {
    List<Delivery> completedDeliveries = deliveryRepository.findCompletedDeliveriesInTimeRange(startTime, endTime);
    
    // Group by delivery man and sum commissions
    Map<String, Double> deliveryManCommissions = completedDeliveries.stream()
        .filter(d -> d.getDeliveryMan() != null && d.getCommission() != null)
        .collect(Collectors.groupingBy(
            d -> d.getDeliveryMan().getName(),
            Collectors.summingDouble(Delivery::getCommission)
        ));
    
    // Get top 3 delivery men by total commission
    List<Map<String, Object>> topDeliveryMen = deliveryManCommissions.entrySet().stream()
        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
        .limit(3)
        .map(entry -> {
          Map<String, Object> deliveryManData = new HashMap<>();
          deliveryManData.put("name", entry.getKey());
          deliveryManData.put("totalCommission", entry.getValue());
          return deliveryManData;
        })
        .collect(Collectors.toList());
    
    // Calculate average commission
    double averageCommission = deliveryManCommissions.values().stream()
        .mapToDouble(Double::doubleValue)
        .average()
        .orElse(0.0);
    
    Map<String, Object> result = new HashMap<>();
    result.put("topDeliveryMen", topDeliveryMen);
    result.put("averageCommission", averageCommission);
    
    return result;
  }
}
