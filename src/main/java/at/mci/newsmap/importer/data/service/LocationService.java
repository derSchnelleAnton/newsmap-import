package at.mci.newsmap.importer.data.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.location.City;
import at.mci.newsmap.importer.data.entity.location.Country;
import at.mci.newsmap.importer.data.entity.location.Location;
import at.mci.newsmap.importer.data.entity.location.Region;
import at.mci.newsmap.importer.data.repository.CityRepository;
import at.mci.newsmap.importer.data.repository.CountryRepository;
import at.mci.newsmap.importer.data.repository.RegionRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;

@Service
@Validated
public class LocationService {
    private static final double SIMILARITY_THRESHOLD = 0.85D;

    private final CountryRepository countryRepository;
    private final RegionRepository stateRepository;
    private final CityRepository cityRepository;
    private final JaroWinklerSimilarity jaroWinklerSimilarity;

    @Autowired
    public LocationService(
        CountryRepository countryRepository,
        RegionRepository stateRepository,
        CityRepository cityRepository,
        JaroWinklerSimilarity jaroWinklerSimilarity
    ) {
        this.countryRepository = countryRepository;
        this.stateRepository = stateRepository;
        this.cityRepository = cityRepository;
        this.jaroWinklerSimilarity = jaroWinklerSimilarity;
    }

    @Transactional
    public Location saveOrGetExisting(@Valid Location location) {
        if (location instanceof Country) {
            return saveOrGetExisting((Country) location);
        } else if (location instanceof Region) {
            return saveOrGetExisting((Region) location);
        } else if (location instanceof City) {
            return saveOrGetExisting((City) location);
        } else {
            throw new IllegalArgumentException("Unsupported location type: " + location.getClass().getSimpleName());
        }
    }

    @Transactional
    private Country saveOrGetExisting(@Valid Country country) {
        Double highestSimilarity = 0.0D;
        Country countryWithHighestSimilarity = null;
        for (Country c : countryRepository.findAll()) {
            Double currentSimilarity = jaroWinklerSimilarity.apply(country.getName(), c.getName());
            if (
                Double.compare(currentSimilarity, highestSimilarity) > 0
                && Double.compare(currentSimilarity, SIMILARITY_THRESHOLD) > 0
            ) {
                highestSimilarity = currentSimilarity;
                countryWithHighestSimilarity = c;
            }
        }
        if (countryWithHighestSimilarity != null) {
            return countryWithHighestSimilarity;
        }
        return countryRepository.save(country);
    }

    @Transactional
    private Region saveOrGetExisting(@Valid Region state) {
        Double highestSimilarity = 0.0D;
        Region stateWithHighestSimilarity = null;
        for (Region s : stateRepository.findAll()) {
            Double currentSimilarity = jaroWinklerSimilarity.apply(state.getName(), s.getName());
            if (
                Double.compare(currentSimilarity, highestSimilarity) > 0
                && Double.compare(currentSimilarity, SIMILARITY_THRESHOLD) > 0
            ) {
                highestSimilarity = currentSimilarity;
                stateWithHighestSimilarity = s;
            }
        }
        if (stateWithHighestSimilarity != null) {
            return stateWithHighestSimilarity;
        }
        return stateRepository.save(state);
    }

    @Transactional
    private City saveOrGetExisting(@Valid City city) {
        Double highestSimilarity = 0.0D;
        City cityWithHighestSimilarity = null;
        for (City c : cityRepository.findAll()) {
            Double currentSimilarity = jaroWinklerSimilarity.apply(city.getName(), c.getName());
            if (
                Double.compare(currentSimilarity, highestSimilarity) > 0
                && Double.compare(currentSimilarity, SIMILARITY_THRESHOLD) > 0
            ) {
                highestSimilarity = currentSimilarity;
                cityWithHighestSimilarity = c;
            }
        }
        if (cityWithHighestSimilarity != null) {
            return cityWithHighestSimilarity;
        }
        return cityRepository.save(city);
    }
}