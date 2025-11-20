package com.dashboard.SOFFT.Dashboard.configuration;

import com.dashboard.SOFFT.dataFaker.DatabaseInsertionService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GenerateData {

  @Autowired DatabaseInsertionService databaseInsertionService;

  @PostConstruct // This makes the method run after dependency injection
  public void insertValuesInDatabase() {
    // System.out.println("🚀 Starting automatic data generation...");

    // try {
    //   // Clean all tables and insert new fake data
    //   databaseInsertionService.cleanAndInsertFakeData();

    //   // Print statistics
    //   databaseInsertionService.printDatabaseStatistics();

    //   System.out.println("✅ Data generation completed successfully!");

    // } catch (Exception e) {
    //   System.err.println("❌ Error during data generation: " + e.getMessage());
    //   e.printStackTrace();
    // }

    // NOTE: For loading and reloading and reloading addresses quickly
    //
    // try {
    //   // Only delete and generate addresses (count and whether to reassign)
    //   int addressCount = 1000; // change as needed
    //   boolean reassignToDependents =
    //       false; // set true if you want to automatically attach addresses back to
    //   // locations/sellers/deliveries

    //   databaseInsertionService.cleanAndRegenerateAddresses(addressCount, reassignToDependents);

    //   // Print statistics
    //   databaseInsertionService.printDatabaseStatistics();

    //   System.out.println("✅ Address regeneration completed successfully!");

    // } catch (Exception e) {
    //   System.err.println("❌ Error during data generation: " + e.getMessage());
    //   e.printStackTrace();
    // }
  }
}
