package com.umesh.eventbooking.event.entity;

import com.umesh.eventbooking.event.dto.CategoryUpdateRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
@Entity
@Table(name = "categories_id")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(nullable = false,unique = true,length = 100)
    private String name;
    @Column(length = 500)
    private String descriptions;
    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;
    public static EventCategory create(String name, String descriptions){
        EventCategory category=new EventCategory();
        category.name=name;
        category.descriptions=descriptions;
        return category;
    }
    public void updateDetails(CategoryUpdateRequest request){
        this.name=request.name();
        this.descriptions=request.descriptions();
    }
}
