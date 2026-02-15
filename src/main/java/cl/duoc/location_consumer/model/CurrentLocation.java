package cl.duoc.location_consumer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CURRENT_LOCATIONS", schema = "BUS_ADMIN")
@Data
public class CurrentLocation {
    @Id
    @Column(name = "bus_id")
    private Long busId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "bus_id")
    private Bus bus;

    private Double latitude;
    private Double longitude;
    private Double speed;
    private Double heading;
}