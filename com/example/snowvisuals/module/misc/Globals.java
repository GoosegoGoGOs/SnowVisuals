package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.util.ClientProfile;
import com.example.snowvisuals.util.network.GlobalsConnection;
import com.example.snowvisuals.util.registry.GlobalsRegistry;
import net.minecraft.class_310;

public final class Globals {
   public static final String[] SERVER_URLS = new String[]{"ws://152.89.199.138:7655", "wss://snowvisuals.space/ws/globals"};
   private static int urlIndex = 0;
   private static final long RECONNECT_MS = 10000L;
   private static final long PING_MS = 25000L;
   private static final GlobalsConnection connection = new GlobalsConnection();
   private static long lastReconnectAttemptMs;
   private static long lastPingMs;
   private static boolean initialized = false;
   private static String lastSentName = "";

   private Globals() {
   }

   public static boolean shouldShowIcon() {
      return true;
   }

   public static String getDisplayName(class_310 mc) {
      String profileName = ClientProfile.getUsername();
      if (profileName != null && !profileName.isBlank() && !profileName.equalsIgnoreCase("User")) {
         return profileName.trim();
      }

      if (mc != null && mc.field_1724 != null) {
         String playerName;
         if (mc.field_1724.method_7334() != null && mc.field_1724.method_7334().name() != null && !(playerName = mc.field_1724.method_7334().name()).isBlank()) {
            return playerName.trim();
         }

         if (mc.field_1724.method_5477() != null && !(playerName = mc.field_1724.method_5477().getString()).isBlank()) {
            return playerName.trim();
         }
      }

      String sessionName;
      return mc != null && mc.method_1548() != null && (sessionName = mc.method_1548().method_1676()) != null && !sessionName.isBlank()
         ? sessionName.trim()
         : "User";
   }

   public static void init() {
      if (!initialized) {
         initialized = true;
         class_310 mc = class_310.method_1551();
         String displayName;
         lastSentName = displayName = getDisplayName(mc);
         GlobalsRegistry.clear();
         GlobalsRegistry.add(displayName);
         connection.connect(SERVER_URLS[urlIndex], displayName);
      }
   }

   public static void rotateUrl() {
      urlIndex = (urlIndex + 1) % SERVER_URLS.length;
   }

   public static void onAccountChanged(String newName) {
      if (newName != null && !newName.isBlank()) {
         String name;
         lastSentName = name = newName.trim();
         GlobalsRegistry.add(name);
         if (connection.isConnected()) {
            connection.sendHello(name);
         } else if (!connection.isConnecting()) {
            connection.connect(SERVER_URLS[urlIndex], name);
         }
      }
   }

   public static void tick() {
      class_310 mc = class_310.method_1551();
      String displayName = getDisplayName(mc);
      GlobalsRegistry.add(displayName);
      long now = System.currentTimeMillis();
      if (connection.isConnected()) {
         if (!displayName.equalsIgnoreCase(lastSentName)) {
            lastSentName = displayName;
            connection.sendHello(displayName);
         }

         if (now - lastPingMs >= 25000L) {
            lastPingMs = now;
            connection.sendPing();
         }
      } else if (!connection.isConnecting() && now - lastReconnectAttemptMs >= 10000L) {
         lastReconnectAttemptMs = now;
         lastSentName = displayName;
         GlobalsRegistry.add(displayName);
         connection.connect(SERVER_URLS[urlIndex], displayName);
      }
   }
}
