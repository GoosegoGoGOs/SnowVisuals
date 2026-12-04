package com.example.snowvisuals.util;

import net.minecraft.class_642;
import net.minecraft.class_642.class_8678;

public final class ServerPinHelper {
   public static final String PINNED_SERVER_NAME = "Domino Grief";
   public static final String PINNED_SERVER_IP = "mc.dominogrief.ru";

   private ServerPinHelper() {
   }

   public static boolean isPinned(class_642 serverInfo) {
      if (serverInfo == null) {
         return false;
      }

      String addr;
      return serverInfo.field_3761 == null
            || !(addr = serverInfo.field_3761.trim().toLowerCase()).equals("mc.dominogrief.ru") && !addr.startsWith("mc.dominogrief.ru:")
         ? serverInfo.field_3752 != null && serverInfo.field_3752.equalsIgnoreCase("Domino Grief")
         : true;
   }

   public static class_642 createPinnedServer() {
      return new class_642("Domino Grief", "mc.dominogrief.ru", class_8678.field_45611);
   }
}
