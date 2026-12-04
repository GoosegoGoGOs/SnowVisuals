package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.command.CommandManager;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_7923;

public class PickUpLogger extends Module {
   private static final long DUPLICATE_WINDOW_MS = 900L;
   private final BooleanSetting donorOnly = new BooleanSetting("Только донатерские", false);
   private final Map<String, Long> recentPickups = new LinkedHashMap<>();

   public PickUpLogger() {
      super("PickUpLogger", "Показывает информацию о поднятых предметах", Category.MISC);
      this.addSettings(this.donorOnly);
   }

   @Override
   public void onDisable() {
      this.recentPickups.clear();
   }

   public void handlePickup(class_1799 stack, int entityId, int amount) {
      if (this.isEnabled() && stack != null && !stack.method_7960()) {
         String displayName = sanitizeName(stack.method_7964().getString());
         if (!displayName.isEmpty() && (!this.donorOnly.getValue() || isDonorItemName(displayName))) {
            long now = System.currentTimeMillis();
            this.cleanupRecentPickups(now);
            String itemId = class_7923.field_41178.method_10221(stack.method_7909()).toString();
            String signature = entityId + "|" + itemId + "|" + amount + "|" + displayName;
            Long lastSeenAt = this.recentPickups.get(signature);
            if (lastSeenAt == null || now - lastSeenAt >= 900L) {
               this.recentPickups.put(signature, now);
               CommandManager.addChatMessage("Поднят предмет: " + displayName + " [x" + stack.method_7947() + "]");
            }
         }
      }
   }

   private void cleanupRecentPickups(long now) {
      Iterator<Entry<String, Long>> iterator = this.recentPickups.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry<String, Long> entry = iterator.next();
         if (now - entry.getValue() > 900L) {
            iterator.remove();
         }
      }
   }

   private static String sanitizeName(String name) {
      String stripped = class_124.method_539(name);
      if (stripped == null) {
         stripped = name;
      }

      return stripped.replaceAll("\\s+", " ").trim();
   }

   private static boolean isDonorItemName(String displayName) {
      if (displayName != null && !displayName.isEmpty()) {
         String normalized = displayName.toLowerCase(Locale.ROOT);
         return displayName.contains("★")
            || normalized.contains("круш")
            || normalized.contains("талис")
            || normalized.contains("сфера")
            || normalized.contains("шар")
            || normalized.contains("осколок");
      } else {
         return false;
      }
   }
}
