package com.bayzdelivery.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import com.bayzdelivery.model.Delivery;

public interface DeliveryService {

  public Delivery save(Delivery delivery);

  public Delivery findById(Long deliveryId);
  
  public Map<String, Object> getTopDeliveryMenByCommission(Instant startTime, Instant endTime);
}
