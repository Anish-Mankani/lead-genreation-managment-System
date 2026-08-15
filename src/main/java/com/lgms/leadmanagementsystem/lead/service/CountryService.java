package com.lgms.leadmanagementsystem.lead.service;

import com.lgms.leadmanagementsystem.lead.dao.CountryDao;
import com.lgms.leadmanagementsystem.lead.model.Country;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CountryService {
    private final CountryDao countryDao;

    @CacheEvict(value = "countries", allEntries = true)
    public Country create(Country country) {
        if (countryDao.existsByName(country.getName())) {
            throw new IllegalArgumentException("Country already exists: " + country.getName());
        }
        if (countryDao.existsByCode(country.getCode())) {
            throw new IllegalArgumentException("Country already exists with code: " + country.getCode());
        }
        return countryDao.save(country);
    }

    @Cacheable("countries")
    public List<Country> getAll() {
        return countryDao.findAll();
    }

    public Country findById(Long id) {
        return countryDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Country not found with id: " + id));
    }

    @CacheEvict(value = "countries", allEntries = true)
    public void delete(Long id) {
        findById(id);
        countryDao.deleteById(id);
    }
}