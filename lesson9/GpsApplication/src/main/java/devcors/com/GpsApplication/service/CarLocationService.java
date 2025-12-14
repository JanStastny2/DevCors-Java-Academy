package devcors.com.GpsApplication.service;

import devcors.com.GpsApplication.data.CarLocation;

import java.util.List;

public interface CarLocationService {

    List<CarLocation> findAllCarLocations(Long carId);
}
