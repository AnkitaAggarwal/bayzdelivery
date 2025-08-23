package com.bayzdelivery.controller;

import java.time.Instant;
import java.util.Map;

import com.bayzdelivery.model.Delivery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.bayzdelivery.service.DeliveryService;

@RestController
public class DeliveryController {

  @Autowired
  DeliveryService deliveryService;

  @PostMapping(path ="/api/delivery")
  public ResponseEntity<Delivery> createNewDelivery(@RequestBody Delivery delivery) {
    return ResponseEntity.ok(deliveryService.save(delivery));
  }

  @GetMapping(path = "/api/delivery/{delivery-id}")
  public ResponseEntity<Delivery> getDeliveryById(@PathVariable(name="delivery-id",required=true)Long deliveryId){
    Delivery delivery = deliveryService.findById(deliveryId);
    if (delivery !=null)
      return ResponseEntity.ok(delivery);
    return ResponseEntity.notFound().build();
  }
  
  @GetMapping(path = "/api/delivery/top-delivery-men")
  public ResponseEntity<Map<String, Object>> getTopDeliveryMenByCommission(
      @RequestParam("startTime") String startTimeStr,
      @RequestParam("endTime") String endTimeStr) {
    try {
      Instant startTime = Instant.parse(startTimeStr);
      Instant endTime = Instant.parse(endTimeStr);
      
      Map<String, Object> result = deliveryService.getTopDeliveryMenByCommission(startTime, endTime);
      return ResponseEntity.ok(result);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }
}
