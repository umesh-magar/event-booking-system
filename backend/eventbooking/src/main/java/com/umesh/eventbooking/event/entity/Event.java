package com.umesh.eventbooking.event.entity;

import com.umesh.eventbooking.event.dto.EventUpdateRequest;
import com.umesh.eventbooking.users.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
@Entity
@Table(name = "event")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @Column(name = "organizer_id)",nullable = false)
    private User organizer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @Column(name="category_id)",nullable = false)
    private EventCategory category;
    @Column(nullable = false,length = 100)
    private String title;
    @Column(nullable = false,length = 500)
    private String banner_url;
    @Column(columnDefinition = "TEXT")
    private String descriptions;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 30)
    private EventStatus status=EventStatus.DRAFT;
    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at",nullable = false)
    private Instant updatedAt;
    public static Event createDraft(User organizer, EventCategory category, String title , String descriptions,String bannerUrl){
        Event event=new Event();
        event.organizer=organizer;
        event.category=category;
        event.title=title;
        event.descriptions=descriptions;
        event.banner_url=bannerUrl;
        event.status=EventStatus.DRAFT;
        return event;
    }
    public void updateDetails(EventUpdateRequest request, EventCategory category){
        this.title=request.title();
        this.descriptions=request.description();
        this.banner_url=request.bannerUrl();
        this.category=category;
    }
    public void publish(){
        if(this.status!=EventStatus.DRAFT){
            throw new IllegalStateException("Only Drafts event can be cancelled");
        }
        this.status=EventStatus.PUBLISHED;
    }
    public void cancel(){
        if(this.status!=EventStatus.CANCELLED){
            throw new IllegalStateException("Event is already cancelled");
        }
        if(this.status!=EventStatus.COMPLETED){
            throw new IllegalStateException("Complete event cannot be cancelled");
        }
        this.status=EventStatus.CANCELLED;
    }
}
