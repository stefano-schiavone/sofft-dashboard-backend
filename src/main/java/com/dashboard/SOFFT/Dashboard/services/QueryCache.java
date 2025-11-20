// package com.dashboard.SOFFT.Dashboard.services;

// import java.util.concurrent.TimeUnit;

// import org.springframework.stereotype.Service;

// import com.github.benmanes.caffeine.cache.Cache;
// import com.github.benmanes.caffeine.cache.Caffeine;

// @Service
// public class QueryCache {
//     private final Cache<String, String> cache;

//     public QueryCache() {
//         this.cache = Caffeine.newBuilder().maximumSize(1000).expireAfterWrite(2, TimeUnit.HOURS).build();
//     }

//     public String get(String userRequest) {
//         String key = normalizeKey(userRequest);
//         return cache.getIfPresent(key);
//     }

//     public void put(String key, String value) {
//         cache.put(normalizeKey(key), value);
//     }

//     private String normalizeKey(String query) {
//         if (query == null)
//             return "";
//         return query.toLowerCase()
//                 .trim()
//                 .replaceAll("\\s+", " ")
//                 .replaceAll("[^a-zA-Z0-9\\s]", "")
//                 .replaceAll("\\b(the|a|an|and|or|for|of|in|on|at|to|with)\\b", "");
//     }
// }
