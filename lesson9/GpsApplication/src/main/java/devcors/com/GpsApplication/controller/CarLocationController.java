package devcors.com.GpsApplication.controller;

import devcors.com.GpsApplication.data.CarLocation;
import devcors.com.GpsApplication.service.CarLocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CarLocationController {

    private final CarLocationService carLocationService;

    @GetMapping("/gps/{carId}")
    public ResponseEntity<List<CarLocation>> getCarLocation(@PathVariable Long carId) {
        return ResponseEntity.ok(carLocationService.findAllCarLocations(carId));
    }

}
