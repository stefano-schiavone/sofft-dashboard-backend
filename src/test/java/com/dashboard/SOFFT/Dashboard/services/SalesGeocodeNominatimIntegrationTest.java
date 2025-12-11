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
      
      // --- FIX: Mock the new AddressEventService dependency ---
      AddressEventService addressEventService = mock(AddressEventService.class);

      // Prepare a UUID and stub repository/mapper behaviour
      UUID uuid = UUID.randomUUID();
      String uuidStr = uuid.toString();

      // repository.findById(...) should return an AddressEntity (mapper will convert
      // it)
      AddressEntity mockedEntity = mock(AddressEntity.class);
      when(repository.findById(eq(uuidStr))).thenReturn(Optional.of(mockedEntity));

      // Build a model Address that will be passed to the Nominatim client
      Address modelAddress = new Address();
      modelAddress.setUuid(uuidStr);
      modelAddress.setCountryCode("NL"); // Netherlands
      modelAddress.setCity("Eindhoven");
      modelAddress.setStreet(null);
      modelAddress.setZipCode(null);
      modelAddress.setGeocodeStatus("IN_PROGRESS");

      // IMPORTANT: match the parameter type for toModel -> use AddressEntity.class
      when(mapper.toModel(any(AddressEntity.class))).thenReturn(modelAddress);

      // Create worker with real client but mocked repo/mapper
      // --- FIX: Pass the new mock to the constructor ---
      GeocodeWorker worker = new GeocodeWorker(repository, realNominatimClient, mapper, addressEventService);

      // Reflectively invoke private processId(UUID) to avoid async/scheduling
      // complexity
      Method processIdMethod = GeocodeWorker.class.getDeclaredMethod("processId", UUID.class);
      processIdMethod.setAccessible(true);

      // Invoke; this will call the real Nominatim API via realNominatimClient
      processIdMethod.invoke(worker, uuid);

      // Verify that repository.markSuccess was called with lat/lon values
      ArgumentCaptor<Double> latCaptor = ArgumentCaptor.forClass(Double.class);
      ArgumentCaptor<Double> lonCaptor = ArgumentCaptor.forClass(Double.class);
      ArgumentCaptor<String> providerCaptor = ArgumentCaptor.forClass(String.class);

      try {
         verify(repository, times(1)).markSuccess(eq(uuidStr), latCaptor.capture(), lonCaptor.capture(),
               providerCaptor.capture());

         double lat = latCaptor.getValue();
         double lon = lonCaptor.getValue();
         String provider = providerCaptor.getValue();

         System.out.printf("REAL geocode: lat=%.6f lon=%.6f provider=%s%n", lat, lon, provider);

         // Broad geographic bounds for the Netherlands
         assertTrue(lat > 50 && lat < 55, "Latitude should be within Netherlands range");
         assertTrue(lon > 3 && lon < 7, "Longitude should be within Netherlands range");
      } catch (org.mockito.exceptions.base.MockitoAssertionError e) {
         // If markSuccess wasn't called, fail the test with helpful info.
         fail("Expected repository.markSuccess(...) to be called — geocoding may have failed. "
               + "Check network / Nominatim availability. Mockito message: " + e.getMessage());
      }
   }
}
