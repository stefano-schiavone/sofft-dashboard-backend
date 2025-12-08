package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Simple broadcaster for address events. Keeps a thread-safe list of
 * SseEmitters
 * and sends events to all currently connected clients.
 */
@Service
public class AddressEventService {

   private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
   private final ObjectMapper objectMapper = new ObjectMapper();

   // default timeout: 30 minutes
   private static final long DEFAULT_TIMEOUT_MS = 30 * 60 * 1000L;

   public SseEmitter createEmitter() {
      SseEmitter emitter = new SseEmitter(DEFAULT_TIMEOUT_MS);
      emitters.add(emitter);

      emitter.onCompletion(() -> emitters.remove(emitter));
      emitter.onTimeout(() -> emitters.remove(emitter));
      emitter.onError((ex) -> emitters.remove(emitter));

      // Optionally send a connected "hello" event
      try {
         emitter.send(SseEmitter.event().name("connected").data("ok"));
      } catch (IOException ignored) {
      }

      return emitter;
   }

   /**
    * Broadcast an address update event (serialized as JSON).
    */
   public void sendAddressUpdate(Address addr) {
      if (addr == null)
         return;

      String payload;
      try {
         // We only send minimal fields to keep message small
         var m = new java.util.HashMap<String, Object>();
         m.put("uuid", addr.getUuid());
         m.put("countryCode", addr.getCountryCode());
         m.put("latitude", addr.getLatitude());
         m.put("longitude", addr.getLongitude());
         m.put("geocodeStatus", addr.getGeocodeStatus());
         payload = objectMapper.writeValueAsString(m);
      } catch (Exception e) {
         payload = "{\"uuid\":\"" + addr.getUuid() + "\"}";
      }

      for (SseEmitter emitter : emitters) {
         try {
            emitter.send(SseEmitter.event().name("address").data(payload).id(addr.getUuid()));
         } catch (IOException e) {
            emitters.remove(emitter);
         }
      }
   }
}
