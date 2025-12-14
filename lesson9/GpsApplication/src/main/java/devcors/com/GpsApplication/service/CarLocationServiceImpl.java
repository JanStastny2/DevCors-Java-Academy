package devcors.com.GpsApplication.service;

import devcors.com.GpsApplication.data.CarLocation;
import devcors.com.GpsApplication.data.repository.CarLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class CarLocationServiceImpl implements CarLocationService {

    private final CarLocationRepository carLocationRepository;

    @Override
    public List<CarLocation> findAllCarLocations(Long carId) {
        return carLocationRepository.findAllByCarId(carId);
    }
}
