package com.dashboard.SOFFT.Dashboard.services;

import java.util.List;
import java.util.UUID;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.mapper.AddressMapper;

import jakarta.transaction.Transactional;

@Service
public class GeocodeWorker {

   private final AddressRepository repository;
   private final NominatimClient geocoder;
   private final AddressMapper mapper;
   private final AddressEventService addressEventService;

   public GeocodeWorker(AddressRepository repository, NominatimClient geocoder, AddressMapper mapper,
         AddressEventService addressEventService) {
      this.repository = repository;
      this.geocoder = geocoder;
      this.mapper = mapper;
      this.addressEventService = addressEventService;
   }

   @Scheduled(fixedDelay = 1000)
   public void dispatchWork() {
      // acquirePendingUuids now returns List<UUID> (native psql type)
      List<UUID> uuidList = repository.acquirePendingUuids();
      if (uuidList.size() < 1)
         return;
      System.out.println("GeocodeWorker.dispatchWork: found " + uuidList.size() + " pending address rows");

      for (UUID uuid : uuidList) {
         if (uuid == null) {
            System.out.println("GeocodeWorker.dispatchWork: skipping null uuid");
            continue;
         }

         try {
            processIdAsync(uuid);
         } catch (IllegalArgumentException e) {
            // The DB row contains a non-UUID value (should not happen with UUID column)
            System.out.println("GeocodeWorker.dispatchWork: skipping invalid uuid value from DB: '" + uuid + "'");
         }
      }
   }

   @Async("geocodeExecutor") // run in parallel
   @Transactional
   public void processIdAsync(UUID uuid) {
      System.out.println("GeocodeWorker.processIdAsync: submitting async job for " + uuid);

      mapper.toModel(repository.findById(uuid).orElseThrow());
      try {
         processId(uuid);
      } catch (Exception e) {
         System.out.println("GeocodeWorker.processIdAsync: exception for " + uuid + " -> " + e.getMessage());
         // TODO: logging & failure handling
      }
   }

   private void processId(UUID uuid) {
      System.out.println("GeocodeWorker.processId: processing " + uuid);
      Address a = mapper.toModel(repository.findById(uuid).orElseThrow());

      if (!"IN_PROGRESS".equals(a.getGeocodeStatus()) && !"PENDING".equals(a.getGeocodeStatus())
            && !"FAILED".equals(a.getGeocodeStatus())) {
         System.out.println(
               "GeocodeWorker.processId: skipping " + uuid + " because geocode_status=" + a.getGeocodeStatus());
         return;
      }

      try {
         repository.markInProgress(uuid);
         a.setGeocodeStatus("IN_PROGRESS");
         try {
            addressEventService.sendAddressUpdate(a);
         } catch (Exception ex) {
            System.out.println("Failed to notify listeners (IN_PROGRESS) for " + uuid + ": " + ex.getMessage());
         }
      } catch (Exception ex) {
         System.out.println("Failed to mark IN_PROGRESS for " + uuid + ": " + ex.getMessage());
      }

      GeocodeResult r = geocoder.geocodeWithRateLimit(a);

      if (r.isSuccess()) {
         repository.markSuccess(uuid, r.getLat(), r.getLon());
         // Update the in-memory model and notify using eventService
         a.setLatitude(r.getLat());
         a.setLongitude(r.getLon());
         a.setGeocodeStatus("SUCCESS");
         try {
            addressEventService.sendAddressUpdate(a);
         } catch (Exception ex) {
            System.out.println("Failed to notify listeners for " + uuid + ": " + ex.getMessage());
         }
         System.out.println(
               "GeocodeWorker.processId: success for " + uuid + " -> lat=" + r.getLat() + " lon=" + r.getLon());
      } else if (r.isRetryable()) {
         repository.incrementAttemptAndResetToPending(uuid);
         System.out.println("GeocodeWorker.processId: retryable failure for " + uuid + " -> " + r.getError());
      } else {
         repository.markFailed(uuid);
         System.out.println("GeocodeWorker.processId: permanent failure for " + uuid + " -> " + r.getError());
      }
   }
}
