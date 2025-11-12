// package com.dashboard.SOFFT.Dashboard.configuration;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.annotation.Configuration;
// import com.dashboard.SOFFT.dataFaker.DatabaseInsertionService;
// import jakarta.annotation.PostConstruct;

// @Configuration
// public class GenerateData {

//     @Autowired
//     DatabaseInsertionService databaseInsertionService;

//     @PostConstruct // This makes the method run after dependency injection
//     public void insertValuesInDatabase() {
//         System.out.println("🚀 Starting automatic data generation...");

//         try {
//             // Clean all tables and insert new fake data
//             databaseInsertionService.cleanAndInsertFakeData();

//             // Print statistics
//             databaseInsertionService.printDatabaseStatistics();

//             System.out.println("✅ Data generation completed successfully!");

//         } catch (Exception e) {
//             System.err.println("❌ Error during data generation: " + e.getMessage());
//             e.printStackTrace();
//         }
//     }
// }