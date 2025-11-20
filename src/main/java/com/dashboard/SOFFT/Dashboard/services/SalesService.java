package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.SalesOfferMapLocationDto;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.SalesPersonMapper;
import com.dashboard.SOFFT.Dashboard.repository.projection.SalesOfferMapLocationProjection;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service manages sales offers, offer lines, and the core sales process.
 *
 * <p>Note: the map endpoint uses a slim projection (SalesOfferMapLocationProjection) and maps to
 * the lightweight SalesOfferMapLocationDto so we return minimal payloads suitable for mapping.
 */
@Service
@AllArgsConstructor
@Slf4j
public class SalesService implements ISalesService {

  private final SalesPersonRepository salesPersonRepository;
  private final SalesOfferRepository salesOfferRepository;
  private final AddressRepository addressRepository;
  private final SalesPersonMapper salesPersonMapper;
  private final NominatimClient nominatimClient;

  @Override
  public SalesPerson findTopSalesPerson() {
    var salesPersonEntity = salesPersonRepository.findTopSalesPerson();
    return salesPersonMapper.toModel(salesPersonEntity);
  }

  /**
   * Slimmed map-specific location fetch. Uses a projection that returns only the fields needed for
   * map rendering and for geocoding fallback (country code, street, zip, city).
   *
   * <p>If coordinates are missing we call Nominatim (same behaviour as before) and persist them
   * back to the address row when possible.
   */
  @Override
  public List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso) {
    List<SalesOfferMapLocationProjection> projections =
        salesOfferRepository.findAllSalesOfferMapLocations(countryIso);
    List<SalesOfferMapLocationDto> result = new ArrayList<>();

    for (SalesOfferMapLocationProjection p : projections) {
      SalesOfferMapLocationDto dto = new SalesOfferMapLocationDto();

      dto.setSalesOfferUuid(p.getSalesOfferUuid());
      dto.setCustomerCompanyName(p.getCustomerCompanyName());
      dto.setAddressUuid(p.getAddressUuid());
      dto.setAddressCountryCode(p.getAddressCountryCode());
      dto.setAddressCity(p.getAddressCity());
      dto.setAddressStreet(p.getAddressStreet());
      dto.setAddressZipCode(p.getAddressZipCode());
      dto.setAddressLatitude(p.getAddressLatitude());
      dto.setAddressLongitude(p.getAddressLongitude());

      // if missing coordinates, call Nominatim
      if (dto.getAddressLatitude() == null || dto.getAddressLongitude() == null) {
        log.debug("LAT before calling Nominatim: {}", dto.getAddressLatitude());

        // Map ISO to readable country name for Nominatim query
        String countryName =
            switch (dto.getAddressCountryCode()) {
              case "ITA" -> "Italy";
              case "DEU", "DE" -> "Germany";
              case "FRA", "FR" -> "France";
              case "ESP", "ES" -> "Spain";
              case "NLD", "NL" -> "Netherlands";
              case "GB", "GBR", "UK" -> "United Kingdom";
              case "USA", "US" -> "United States";
              default -> dto.getAddressCountryCode(); // fallback
            };

        StringBuilder sb = new StringBuilder();
        if (dto.getAddressStreet() != null) sb.append(dto.getAddressStreet()).append(", ");
        if (dto.getAddressZipCode() != null) sb.append(dto.getAddressZipCode()).append(" ");
        if (dto.getAddressCity() != null) sb.append(dto.getAddressCity()).append(", ");
        if (countryName != null) sb.append(countryName);

        String addressQuery = sb.toString().trim();

        if (!addressQuery.isEmpty()) {
          Optional<double[]> coords = nominatimClient.geocode(addressQuery);
          if (coords.isPresent()) {
            double[] c = coords.get();
            dto.setAddressLatitude(c[0]);
            dto.setAddressLongitude(c[1]);

            log.debug("LAT after calling Nominatim: {}", dto.getAddressLatitude());

            // persist coordinates back to address entity (if addressUuid present)
            if (dto.getAddressUuid() != null) {
              Optional<AddressEntity> aeOpt = addressRepository.findById(dto.getAddressUuid());
              if (aeOpt.isPresent()) {
                AddressEntity ae = aeOpt.get();
                ae.setLatitude(BigDecimal.valueOf(c[0]));
                ae.setLongitude(BigDecimal.valueOf(c[1]));
                addressRepository.save(ae);
              }
            }
            // be polite to Nominatim and avoid tight loops
            try {
              Thread.sleep(1100); // ~1 request per second
            } catch (InterruptedException ignored) {
              Thread.currentThread().interrupt();
            }
          }
        }
      }

      result.add(dto);
    }

    return result;
  }

  public List<String> GetSalesOfferLocations() {
    List<String> locations = salesOfferRepository.GetSalesOfferLocations();

    return locations;
  }
}
