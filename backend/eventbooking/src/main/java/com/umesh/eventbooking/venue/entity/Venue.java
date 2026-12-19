package com.umesh.eventbooking.venue.entity;

import com.umesh.eventbooking.venue.dto.VenueUpdateRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Instant;
@Entity
@Table(name = "venues")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Venue {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(nullable = false,length = 50)
    private String name;
    @Column(nullable = false, length = 500)
    private String address;
    @Column(nullable = false, length = 150)
    private String city;
    @Column(nullable = false)
    private  Integer capacity;
    @CreationTimestamp
    @Column(name="created_at",nullable = false,updatable = false)
    private Instant createdAt;
    public static Venue create(String name, String address, String city, Integer capacity){
        Venue venue=new Venue();
        venue.name=name;
        venue.address=address;
        venue.city=city;
        venue.capacity= capacity;
        return venue;
    }
    public void updateDetails(VenueUpdateRequest request){
        this.name=request.name().trim();
        this.address=request.address().trim();
        this.city=request.city().trim();
        this.capacity=request.capacity();
    }
}
