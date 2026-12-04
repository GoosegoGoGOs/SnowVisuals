package com.example.snowvisuals.util;

import fun.shape.profile.Profile;
import fun.shape.profile.Role;
import net.minecraft.class_310;

public final class ClientProfile {
   private ClientProfile() {
   }

   public static String getUsername() {
      String custom = MessengerPreferences.getCustomUsername();
      if (custom != null && !custom.isBlank()) {
         return custom.trim();
      }

      String username = Profile.username;
      if (username != null && !username.isBlank() && !username.equalsIgnoreCase("User")) {
         return username.trim();
      }

      class_310 client = class_310.method_1551();
      if (client != null && client.field_1724 != null && client.field_1724.method_7334() != null) {
         String name = client.field_1724.method_7334().name();
         if (name != null && !name.isBlank()) {
            return name.trim();
         }
      }

      if (client != null && client.method_1548() != null) {
         String fallback = client.method_1548().method_1676();
         if (fallback != null && !fallback.isBlank()) {
            return fallback.trim();
         }
      }

      if (client != null && client.field_1724 != null && client.field_1724.method_5477() != null) {
         String name = client.field_1724.method_5477().getString();
         if (name != null && !name.isBlank()) {
            return name.trim();
         }
      }

      return "User";
   }

   public static String getRole() {
      Role role = Profile.role;
      return role != null ? role.name() : "USER";
   }

   public static int getUid() {
      return Profile.uid;
   }

   public static String getSubscriptionEndDate() {
      return Profile.subscriptionEndDate != null ? Profile.subscriptionEndDate : "";
   }

   public static String getHwid() {
      return Profile.hwid != null ? Profile.hwid : "";
   }

   public static String getAvatarUrl() {
      String custom = MessengerPreferences.getCustomAvatarUrl();
      if (custom != null && !custom.isBlank()) {
         return custom.trim();
      } else if (Profile.avatarUrl != null && !Profile.avatarUrl.isBlank()) {
         return Profile.avatarUrl.trim();
      } else {
         return Profile.uid > 0 ? "https://snowvisuals.space/api/account/avatar/" + Profile.uid : "";
      }
   }
}
