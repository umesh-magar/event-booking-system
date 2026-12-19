package com.umesh.eventbooking.venue.entity;

import com.umesh.eventbooking.venue.dto.SectionUpdateRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name="venue_sections",
        uniqueConstraints = {
                @UniqueConstraint(
                        name="uq_venue_section_name",
                        columnNames = {"venue_id", "name"}
                )
        }
                )
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VenueSection {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="venue_id",nullable = false)
    private Venue venue;
    @Column(nullable = false, length = 100)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "section_type", nullable = false, length = 50)
    private SectionType sectionType;
    public static VenueSection create(Venue venue,String name, SectionType sectionType){
        VenueSection section=new VenueSection();
        section.venue=venue;
        section.name=name;
        section.sectionType=sectionType;
        return section;
    }
    public void updateDetails(SectionUpdateRequest request){
        this.name=request.name().trim();
        this.sectionType=request.sectionType();
    }
}
