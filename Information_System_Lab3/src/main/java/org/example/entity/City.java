package org.example.entity;
import jakarta.persistence.*;
import lombok.*;
import org.example.utility.ZonedDateTimeConverter;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cache;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Entity
@Table(name = "cities")
public class City {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "name", nullable = false)
    private String name;
    @ManyToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "coordinates_id", nullable = false)
    private Coordinates coordinates;
    @Convert(converter = ZonedDateTimeConverter.class)
    @Column(name="creation_date", nullable = false)
    private java.time.ZonedDateTime creationDate;
    @Column(name = "area", nullable = false)
    private Double area;
    @Column(name = "population")
    private int population;
    @Column(name = "establishment_date")
    private java.time.LocalDate establishmentDate;
    @Column(name = "capital")
    private boolean capital;
    @Column(name = "meters_above_sea_level")
    private Integer metersAboveSeaLevel;
    @Column(name = "timezone")
    private Integer timezone;
    @Column(name = "agglomeration")
    private Float agglomeration;
    @Column(name = "attractiveness_rank")
    private Integer attractivenessRank;
    @Enumerated(EnumType.STRING)
    @Column(name = "climate")
    private Climate climate;
    @ManyToOne
    @JoinColumn(name = "governor_id")
    private Human governor;
}


