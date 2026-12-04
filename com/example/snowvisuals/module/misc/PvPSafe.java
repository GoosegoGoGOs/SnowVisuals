package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.mixin.accessor.BossBarHudAccessor;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_345;

public class PvPSafe extends Module {
   private static final Pattern PVP_TIME_PATTERN = Pattern.compile("(\\d{1,4})");
   private boolean bypassing = false;
   private static final String[] BLOCKED_COMMANDS = new String[]{
      "hub", "lobby", "spawn", "anarchy", "grief", "server", "call", "leave", "quit", "exit", "home", "warp", "rtp", "l", "q"
   };

   public PvPSafe() {
      super("PvPSafe", "Защита от выхода и команд в PVP", Category.MISC);
      this.setEnabledSilently(true);
   }

   public boolean isPvpActive() {
      return this.findPvpBossBar() != null;
   }

   public String getPvpStatusText() {
      class_345 bossBar = this.findPvpBossBar();
      if (bossBar == null) {
         return "";
      } else {
         String normalized = bossBar.method_5414().getString().replaceAll("\\s+", " ").trim();
         Matcher matcher = PVP_TIME_PATTERN.matcher(normalized);
         if (matcher.find()) {
            return "PvP " + matcher.group(1) + "s";
         } else {
            return normalized.isEmpty() ? "PvP active" : normalized;
         }
      }
   }

   private class_345 findPvpBossBar() {
      if (this.mc.field_1705 != null && this.mc.field_1705.method_1740() != null) {
         Map<UUID, class_345> bossBars = ((BossBarHudAccessor)this.mc.field_1705.method_1740()).getBossBars();

         for (class_345 bossBar : bossBars.values()) {
            String bossBarText = bossBar.method_5414().getString().toLowerCase(Locale.ROOT);
            if (bossBarText.contains("pvp")) {
               return bossBar;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public boolean shouldBlockCommand(String command) {
      if (this.isEnabled() && this.isPvpActive()) {
         String lower = command.toLowerCase().trim();
         if (lower.startsWith("/")) {
            lower = lower.substring(1).trim();
         }

         if (lower.isEmpty()) {
            return false;
         }

         String root = lower.split("\\s+")[0];

         for (String blocked : BLOCKED_COMMANDS) {
            if (root.equals(blocked) || root.endsWith(":" + blocked)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean isBypassing() {
      return this.bypassing;
   }

   public void setBypass(boolean bypassing) {
      this.bypassing = bypassing;
   }
}
