// package com.dashboard.SOFFT.Dashboard.repository;

// import com.dashboard.SOFFT.Dashboard.services.AddressEventService;
// import jakarta.annotation.PostConstruct;
// import jakarta.annotation.PreDestroy;
// import org.postgresql.PGConnection;
// import org.postgresql.PGNotification;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.stereotype.Component;

// import javax.sql.DataSource;
// import java.sql.Connection;
// import java.sql.Statement;
// import java.util.concurrent.atomic.AtomicBoolean;

// /**
// * Listens for PostgreSQL NOTIFY events on the 'sales_offer_created' channel
// * and forwards the JSON payload to
// * AddressEventService.broadcastEvent("sales-offer", payload, id).
// *
// * This uses a dedicated DB connection that stays open for LISTEN.
// * It includes a simple reconnect loop to survive DB restarts.
// */
// @Component
// public class PostgresNotificationListener {

// private static final Logger log =
// LoggerFactory.getLogger(PostgresNotificationListener.class);

// private final DataSource dataSource;
// private final AddressEventService eventService;

// private Connection conn;
// private PGConnection pgConnection;
// private Thread listenerThread;
// private final AtomicBoolean running = new AtomicBoolean(false);

// public PostgresNotificationListener(DataSource dataSource,
// AddressEventService eventService) {
// this.dataSource = dataSource;
// this.eventService = eventService;
// }

// @PostConstruct
// public void start() {
// running.set(true);
// listenerThread = new Thread(this::runListener, "pg-notify-listener");
// listenerThread.setDaemon(true);
// listenerThread.start();
// log.info("PostgresNotificationListener started");
// }

// private void runListener() {
// int reconnectAttempts = 0;
// while (running.get()) {
// try {
// if (conn == null || conn.isClosed()) {
// // establish dedicated connection
// conn = dataSource.getConnection();
// // IMPORTANT: keep autocommit = true for getNotifications polling pattern
// conn.setAutoCommit(true);
// pgConnection = conn.unwrap(PGConnection.class);

// try (Statement stmt = conn.createStatement()) {
// stmt.execute("LISTEN sales_offer_created");
// }

// log.info("Listening on channel 'sales_offer_created'");
// }

// // Non-blocking polling for notifications; poll interval 500ms
// PGNotification[] notifications = pgConnection.getNotifications();
// if (notifications != null) {
// for (PGNotification n : notifications) {
// try {
// String payload = n.getParameter();
// log.debug("Received pg_notify: {}", payload);
// // forward to SSE broadcaster; id can be null or use salesOfferUuid from
// payload
// eventService.broadcastEvent("sales-offer", payload, null);
// } catch (Exception e) {
// log.warn("Failed to process notification: {}", e.getMessage(), e);
// }
// }
// }

// // small sleep to avoid busy spin
// Thread.sleep(500);
// reconnectAttempts = 0; // reset after successful loop
// } catch (Exception ex) {
// log.error("PostgresNotificationListener error: {}", ex.getMessage(), ex);
// // close resources and try to reconnect after a backoff
// closeConnectionSilently();
// reconnectAttempts++;
// long backoff = Math.min(5000L, 500L * reconnectAttempts);
// try {
// Thread.sleep(backoff);
// } catch (InterruptedException ie) {
// Thread.currentThread().interrupt();
// }
// }
// } // while
// closeConnectionSilently();
// log.info("PostgresNotificationListener stopped");
// }

// private void closeConnectionSilently() {
// try {
// if (conn != null && !conn.isClosed())
// conn.close();
// } catch (Exception ignored) {
// }
// conn = null;
// pgConnection = null;
// }

// @PreDestroy
// public void stop() {
// running.set(false);
// if (listenerThread != null) {
// listenerThread.interrupt();
// try {
// listenerThread.join(1500);
// } catch (InterruptedException ignored) {
// }
// }
// closeConnectionSilently();
// }
// }
