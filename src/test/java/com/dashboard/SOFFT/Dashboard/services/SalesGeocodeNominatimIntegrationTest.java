package com.dashboard.SOFFT.Dashboard.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.AddressMapper;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.RestTemplate;

/**
 * Integration-style test that exercises the GeocodeWorker using the real
 * NominatimClient (RestTemplate) so it performs a live lookup.
 *
 * Disabled by default so it doesn't run in CI. Remove/enable @Disabled to run
 * manually.
 *
 * Notes:
 * - Uses a real RestTemplate-backed NominatimClient so it will call the public
 * Nominatim API. pause() is overridden to avoid sleeping between attempts.
 * - The AddressRepository and AddressMapper are mocked; the mapper returns a
 * model Address with country/city set so Nominatim can return coordinates.
 * - The test reflectively invokes the worker's private processId(UUID) method
 * so we don't need to rely on the scheduler/@Async wiring.
 */
@Disabled("Runs against the real Nominatim API — Best to disable for CI")
@DisplayName("REAL Nominatim: GeocodeWorker should geocode an address and mark success")
class SalesGeocodeNominatimIntegrationTest {

   // Real NominatimClient but override pause() to avoid sleeping between attempts
   private final NominatimClient realNominatimClient = new NominatimClient(new RestTemplate()) {
      public void pause() {
         // no-op for faster interactive testing
      }
   };

   @Test
   void testGeocodeWorkerUsesNominatimClient() throws Exception {
      // Mock repository and mapper
      AddressRepository repository = mock(AddressRepository.class);
      AddressMapper mapper = mock(AddressMapper.class);
      AddressEventService addressEventService = mock(AddressEventService.class);

      // Use UUID, not String
      UUID uuid = UUID.randomUUID();

      AddressEntity mockedEntity = mock(AddressEntity.class);
      when(repository.findById(eq(uuid))).thenReturn(Optional.of(mockedEntity));

      Address modelAddress = new Address();
      modelAddress.setUuid(uuid.toString());
      modelAddress.setCountryCode("NL");
      modelAddress.setCity("Eindhoven");
      modelAddress.setStreet(null);
      modelAddress.setZipCode(null);
      modelAddress.setGeocodeStatus("IN_PROGRESS");

      when(mapper.toModel(any(AddressEntity.class))).thenReturn(modelAddress);

      GeocodeWorker worker = new GeocodeWorker(repository, realNominatimClient, mapper, addressEventService);

      Method processIdMethod = GeocodeWorker.class.getDeclaredMethod("processId", UUID.class);
      processIdMethod.setAccessible(true);

      processIdMethod.invoke(worker, uuid);

      ArgumentCaptor<Double> latCaptor = ArgumentCaptor.forClass(Double.class);
      ArgumentCaptor<Double> lonCaptor = ArgumentCaptor.forClass(Double.class);

      try {
         verify(repository, times(1)).markSuccess(eq(uuid), latCaptor.capture(), lonCaptor.capture());

         double lat = latCaptor.getValue();
         double lon = lonCaptor.getValue();

         System.out.printf("REAL geocode: lat=%.6f lon=%.6f%n", lat, lon);

         assertTrue(lat > 50 && lat < 55, "Latitude should be within Netherlands range");
         assertTrue(lon > 3 && lon < 7, "Longitude should be within Netherlands range");
      } catch (org.mockito.exceptions.base.MockitoAssertionError e) {
         fail("Expected repository.markSuccess(...) to be called — geocoding may have failed. "
               + "Check network / Nominatim availability. Mockito message: " + e.getMessage());
      }
   }
}
