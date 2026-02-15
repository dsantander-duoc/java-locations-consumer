
package cl.duoc.location_consumer.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LocationUpdateDTO implements Serializable {
    private Long busId;
    private double currentLat;
    private double currentLon;
    private double speed;
    private double heading;
}