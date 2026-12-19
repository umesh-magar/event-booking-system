package com.umesh.eventbooking.venue.entity;

import com.umesh.eventbooking.venue.dto.SeatUpdateRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Entity
@Table(name="seats",
        uniqueConstraints = {
        @UniqueConstraint(
                name = "u1_section_seat",
                columnNames = {"section_id", "seat_row", "seat_number"}
        )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="section_id", nullable = false)
    private VenueSection venueSection;
    @Column(name="seat_row", length = 10, nullable = false)
    private String seatRow;
    @Column(name="seat_number", nullable = false)
    private Integer seatNumber;
    public  static Seat create(VenueSection venueSection, String seatRow, Integer seatNumber){
        Seat seat=new Seat();
        seat.venueSection=venueSection;
        seat.seatNumber=seatNumber;
        seat.seatRow=seatRow;
        return seat;
    }
    public void updateDetails(SeatUpdateRequest request){
        this.seatRow=request.seatRow().trim().toUpperCase(Locale.ROOT);
        this.seatNumber=request.seatNumber();
    }

}
