package com.example.snowvisuals.util.server;

import net.minecraft.class_310;
import net.minecraft.class_642;

public final class AutoReconnectTracker {
   private static class_642 lastServer;
   private static boolean manualDisconnect;
   private static boolean reconnectPending;
   private static boolean reconnectAttempted;
   private static long disconnectedAt;

   private AutoReconnectTracker() {
   }

   public static void captureCurrentServer(class_310 client) {
      class_642 current = client.method_1558();
      manualDisconnect = false;
      reconnectPending = false;
      reconnectAttempted = false;
      disconnectedAt = 0L;
      if (current == null) {
         lastServer = null;
      } else {
         class_642 snapshot = new class_642(current.field_3752, current.field_3761, current.method_55616());
         snapshot.method_2996(current);
         lastServer = snapshot;
      }
   }

   public static void markManualDisconnect() {
      manualDisconnect = true;
      reconnectPending = false;
      reconnectAttempted = false;
      disconnectedAt = 0L;
   }

   public static void handleDisconnect() {
      if (!manualDisconnect && lastServer != null) {
         reconnectPending = true;
         reconnectAttempted = false;
         disconnectedAt = System.currentTimeMillis();
      } else {
         reconnectPending = false;
         reconnectAttempted = false;
      }
   }

   public static boolean canAttemptReconnect(long delayMs) {
      return reconnectPending && !reconnectAttempted && lastServer != null && System.currentTimeMillis() - disconnectedAt >= delayMs;
   }

   public static void markReconnectAttempted() {
      reconnectAttempted = true;
      manualDisconnect = false;
   }

   public static class_642 getLastServer() {
      if (lastServer == null) {
         return null;
      }

      class_642 snapshot = new class_642(lastServer.field_3752, lastServer.field_3761, lastServer.method_55616());
      snapshot.method_2996(lastServer);
      return snapshot;
   }
}
