package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.StringSetting;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_310;
import net.minecraft.class_8646;

public class Protect extends Module {
   public static final StringSetting customName = new StringSetting("Новое имя", "ProtectedUser");
   public static final StringSetting anarchyName = new StringSetting("Анархия", "1488");
   private class_2561 originalHeader = null;
   private static volatile String cachedUsername = null;
   private static volatile String cachedCustomName = null;
   private static final ThreadLocal<Boolean> isReplacing = ThreadLocal.withInitial(() -> false);

   public Protect() {
      super("Protect", "Скрывает никнейм игрока", Category.MISC);
      this.addSettings(customName, anarchyName);
   }

   public static String getReplacedName(String original) {
      if (original == null) {
         return null;
      }

      if (isReplacing.get()) {
         return original;
      }

      if (ModuleManager.INSTANCE == null) {
         return original;
      }

      try {
         isReplacing.set(true);
         Protect module;
         if (cachedUsername != null && cachedCustomName != null && (module = ModuleManager.INSTANCE.getModule(Protect.class)) != null && module.isEnabled()) {
            if (!cachedUsername.isEmpty() && original.contains(cachedUsername)) {
               return original.replace(cachedUsername, cachedCustomName);
            }

            return original;
         }

         module = ModuleManager.INSTANCE.getModule(Protect.class);
         if (module == null || !module.isEnabled()) {
            return original;
         }

         class_310 client = class_310.method_1551();
         if (client == null || client.method_1548() == null) {
            return original;
         }

         String username = client.method_1548().method_1676();
         if (username != null && !username.isEmpty() && original.contains(username)) {
            return original.replace(username, customName.getValue());
         }
      } catch (Exception e) {
         return original;
      } finally {
         isReplacing.set(false);
      }

      return original;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.method_1548() != null) {
         cachedUsername = this.mc.method_1548().method_1676();
         cachedCustomName = customName.getValue();
      }

      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         class_269 scoreboard = this.mc.field_1687.method_8428();
         if (scoreboard != null) {
            class_266 objective = scoreboard.method_1189(class_8646.field_45157);
            if (objective != null) {
               class_2561 header = objective.method_1114();
               String headerString = header.getString();
               if (headerString.contains("Анархия") && !headerString.contains("⚡")) {
                  if (this.originalHeader == null) {
                     this.originalHeader = header;
                  }

                  String modifiedHeader = headerString.replaceAll("Анархия[- ]?\\w*", "⚡ Анархия-" + anarchyName.getValue());
                  objective.method_1121(class_2561.method_30163(modifiedHeader));
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      class_266 objective;
      class_269 scoreboard;
      if (this.mc.field_1687 != null
         && this.mc.field_1724 != null
         && this.originalHeader != null
         && (scoreboard = this.mc.field_1687.method_8428()) != null
         && (objective = scoreboard.method_1189(class_8646.field_45157)) != null) {
         objective.method_1121(this.originalHeader);
      }

      this.originalHeader = null;
   }
}
