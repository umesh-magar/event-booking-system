package com.umesh.eventbooking.event.entity;

import com.umesh.eventbooking.common.exception.InvalidEventSessionException;
import com.umesh.eventbooking.venue.entity.Venue;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
@Entity
@Table(name = "event_sessions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventSession {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @Column(name = "event_id", nullable = false)
    private Event event;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @Column(name = "venue_id", nullable = false)
    private Venue venue;
    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;
    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private SessionStatus status=SessionStatus.SCHEDULED;
    @CreationTimestamp
    @Column(name = "created_at",nullable = false, updatable = false)
    private Instant createdAt;

    public static EventSession create(
            Event event,
            Venue venue,
            Instant startsAt,
            Instant endsAt
    ){
        validateTimes(startsAt, endsAt);
        EventSession session=new EventSession();
        session.event=event;
        session.venue=venue;
        session.startsAt=startsAt;
        session.endsAt=endsAt;

        return session;

    };
    public void updateDetails(Instant startsAt, Instant endsAt, Venue venue){
        if(this.status!=SessionStatus.SCHEDULED){
            throw new InvalidEventSessionException("Only scheduled sessions can be updated");
        };
        validateTimes(startsAt,endsAt);
        this.startsAt=startsAt;
        this.endsAt=endsAt;
        this.venue=venue;
    }
    public void cancel(){
        if(this.status!=SessionStatus.SCHEDULED){
            throw new InvalidEventSessionException("Only scheduled sessions can be cancelled");
        }
        this.status=SessionStatus.CANCELLED;
    }
    public void complete(){
        if(this.status!=SessionStatus.SCHEDULED){
            throw new InvalidEventSessionException("Only scheduled sessions can be completed");
        }
        this.status=SessionStatus.COMPLETED;
    }
    private static  void validateTimes(Instant startsAt, Instant endsAt){
        if(startsAt==null || endsAt==null || !endsAt.isAfter(startsAt)){
            throw new InvalidEventSessionException("Session end time must be after start time");
        }
    }
}
