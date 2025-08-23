package com.bayzdelivery.repositories;

import java.time.Instant;
import java.util.List;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.Person;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;

@RestResource(exported = false)
public interface DeliveryRepository extends CrudRepository<Delivery, Long> {

    List<Delivery> findByDeliveryManAndEndTimeIsNull(Person deliveryMan);
    
    @Query("SELECT d FROM Delivery d WHERE d.startTime >= :startTime AND d.endTime <= :endTime AND d.endTime IS NOT NULL")
    List<Delivery> findCompletedDeliveriesInTimeRange(@Param("startTime") Instant startTime, @Param("endTime") Instant endTime);
    
    @Query("SELECT d FROM Delivery d WHERE d.startTime < :fortyFiveMinutesAgo AND d.endTime IS NULL")
    List<Delivery> findDelayedDeliveries(@Param("fortyFiveMinutesAgo") Instant fortyFiveMinutesAgo);

}
