package com.hotello.modules.country.service;

import com.hotello.modules.country.dto.CountryDTO;
import com.hotello.modules.country.dto.RestCountryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service to fetch country data from Rest Countries API
 */
@Service
public class CountryService {

    private static final Logger logger = LoggerFactory.getLogger(CountryService.class);
    private static final String REST_COUNTRIES_API = "https://restcountries.com/v3.1/all?fields=name,cca2,idd,flag";

    private final RestTemplate restTemplate;

    public CountryService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Get all countries with dial codes
     * Results are cached for performance
     */
    @Cacheable(value = "countries", unless = "#result == null || #result.isEmpty()")
    public List<CountryDTO> getAllCountries() {
        try {
            ResponseEntity<List<RestCountryResponse>> response = restTemplate.exchange(
                    REST_COUNTRIES_API,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<RestCountryResponse>>() {
                    });

            List<RestCountryResponse> restCountries = response.getBody();
            if (restCountries == null) {
                return getFallbackCountries();
            }

            List<CountryDTO> countries = restCountries.stream()
                    .filter(c -> c.getIdd() != null && c.getIdd().getDialCode() != null)
                    .map(this::mapToCountryDTO)
                    .sorted(Comparator.comparing(CountryDTO::getName))
                    .collect(Collectors.toList());

            // Move Vietnam to the top
            countries = moveVietnamToTop(countries);

            logger.info("Fetched {} countries from Rest Countries API", countries.size());
            return countries;

        } catch (Exception e) {
            logger.error("Error fetching countries from Rest Countries API: {}", e.getMessage());
            return getFallbackCountries();
        }
    }

    private CountryDTO mapToCountryDTO(RestCountryResponse restCountry) {
        CountryDTO dto = new CountryDTO();
        dto.setName(restCountry.getName().getCommon());
        dto.setCode(restCountry.getCca2());
        dto.setDialCode(restCountry.getIdd().getDialCode());
        dto.setFlag(restCountry.getFlag());
        return dto;
    }

    private List<CountryDTO> moveVietnamToTop(List<CountryDTO> countries) {
        List<CountryDTO> result = new ArrayList<>();
        CountryDTO vietnam = null;

        for (CountryDTO country : countries) {
            if ("VN".equals(country.getCode())) {
                vietnam = country;
            } else {
                result.add(country);
            }
        }

        if (vietnam != null) {
            result.add(0, vietnam);
        }

        return result;
    }

    /**
     * Fallback list if API fails
     */
    private List<CountryDTO> getFallbackCountries() {
        List<CountryDTO> countries = new ArrayList<>();
        countries.add(new CountryDTO("Việt Nam", "VN", "+84", "🇻🇳"));
        countries.add(new CountryDTO("United States", "US", "+1", "🇺🇸"));
        countries.add(new CountryDTO("United Kingdom", "GB", "+44", "🇬🇧"));
        countries.add(new CountryDTO("Japan", "JP", "+81", "🇯🇵"));
        countries.add(new CountryDTO("South Korea", "KR", "+82", "🇰🇷"));
        countries.add(new CountryDTO("China", "CN", "+86", "🇨🇳"));
        countries.add(new CountryDTO("Thailand", "TH", "+66", "🇹🇭"));
        countries.add(new CountryDTO("Singapore", "SG", "+65", "🇸🇬"));
        countries.add(new CountryDTO("Malaysia", "MY", "+60", "🇲🇾"));
        countries.add(new CountryDTO("Indonesia", "ID", "+62", "🇮🇩"));
        countries.add(new CountryDTO("Philippines", "PH", "+63", "🇵🇭"));
        countries.add(new CountryDTO("Australia", "AU", "+61", "🇦🇺"));
        countries.add(new CountryDTO("France", "FR", "+33", "🇫🇷"));
        countries.add(new CountryDTO("Germany", "DE", "+49", "🇩🇪"));
        countries.add(new CountryDTO("India", "IN", "+91", "🇮🇳"));
        return countries;
    }
}
