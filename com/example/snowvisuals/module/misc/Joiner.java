package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import java.util.Locale;
import net.minecraft.class_1268;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2868;
import net.minecraft.class_465;
import net.minecraft.class_642;

public class Joiner extends Module {
   private static final long COMPASS_USE_DELAY_MS = 180L;
   private static final int[] REALLY_WORLD_GRIEF_SLOTS = new int[]{
      0, 1, 2, 3, 5, 6, 7, 8, 9, 10, 11, 12, 14, 15, 16, 17, 18, 19, 20, 21, 23, 24, 25, 26, 27, 28, 29, 30, 32, 33, 34, 35
   };
   public static final ModeSetting serverMode = new ModeSetting("Режим", "SpookyTime", "SpookyTime", "ReallyWorld");
   public static final ModeSetting spookyMode = new ModeSetting("SpookyTime", "Дуели", () -> serverMode.is("SpookyTime"), "Дуели");
   public static final ModeSetting reallyWorldMode = new ModeSetting("ReallyWorld", "Grief 1.16.5", () -> serverMode.is("ReallyWorld"), "Grief 1.16.5");
   public static final NumberSetting reallyWorldGrief = new NumberSetting(
      "Гриф", 1.0, 1.0, 76.0, 1.0, () -> serverMode.is("ReallyWorld") && reallyWorldMode.is("Grief 1.16.5")
   );
   private long lastUseMs = 0L;
   private long lastClickMs = 0L;
   private long lastReallyWorldJoinMs = 0L;
   private long pendingCompassUseMs = 0L;
   private int pendingCompassHotbarSlot = -1;
   private boolean clickedCurrentContainer = false;

   public Joiner() {
      super("Joiner", "Автоматически заходит на режимы", Category.MISC);
      this.addSettings(serverMode, spookyMode, reallyWorldMode, reallyWorldGrief);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1761 != null) {
         long now = System.currentTimeMillis();
         if (!this.tryUsePendingCompass(now)) {
            if (serverMode.is("ReallyWorld")) {
               this.tickReallyWorld();
            } else if (serverMode.is("SpookyTime") && spookyMode.is("Дуели") && this.isSpookyTime()) {
               if (this.mc.field_1755 instanceof class_465 screen) {
                  this.clearPendingCompassUse();
                  if (!this.clickedCurrentContainer && now - this.lastClickMs >= 650L) {
                     int slot = 14;
                     if (14 < screen.method_17577().field_7761.size()) {
                        this.mc.field_1761.method_2906(screen.method_17577().field_7763, slot, 0, class_1713.field_7790, this.mc.field_1724);
                        this.clickedCurrentContainer = true;
                        this.lastClickMs = now;
                     }
                  }
               } else {
                  this.clickedCurrentContainer = false;
                  if (now - this.lastUseMs >= 900L) {
                     int compassSlot = this.findChooserCompass();
                     if (compassSlot >= 0) {
                        this.prepareCompassUse(compassSlot, now);
                        this.lastUseMs = now;
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isSpookyTime() {
      class_642 entry = this.mc.method_1558();
      return entry != null && entry.field_3761 != null ? entry.field_3761.toLowerCase(Locale.ROOT).contains("spookytime.net") : false;
   }

   private void tickReallyWorld() {
      if (reallyWorldMode.is("Grief 1.16.5") && this.isReallyWorld()) {
         long now = System.currentTimeMillis();
         if (this.mc.field_1755 instanceof class_465 screen) {
            this.clearPendingCompassUse();
            String title = screen.method_25440().getString();
            if (title.contains("Выбор мира грифа")) {
               this.clickReallyWorldGrief(screen, now);
            } else if (!this.clickedCurrentContainer && now - this.lastClickMs >= 650L) {
               this.clickContainerSlot(screen, 21);
               this.clickedCurrentContainer = true;
               this.lastClickMs = now;
            }
         } else {
            this.clickedCurrentContainer = false;
            if (now - this.lastUseMs >= 900L) {
               int compassSlot = this.findChooserCompass();
               if (compassSlot >= 0) {
                  this.prepareCompassUse(compassSlot, now);
                  this.lastUseMs = now;
               }
            }
         }
      }
   }

   private void clickReallyWorldGrief(class_465<?> screen, long now) {
      int grief = reallyWorldGrief.getIntValue();
      int targetPage = (grief - 1) / REALLY_WORLD_GRIEF_SLOTS.length + 1;
      int currentPage = this.parseCurrentGriefPage(screen.method_25440().getString());
      if (currentPage < targetPage) {
         if (now - this.lastClickMs >= 650L) {
            this.clickContainerSlot(screen, 44);
            this.lastClickMs = now;
         }
      } else if (currentPage > targetPage) {
         if (now - this.lastClickMs >= 650L) {
            this.clickContainerSlot(screen, 36);
            this.lastClickMs = now;
         }
      } else if (now - this.lastReallyWorldJoinMs >= 5000L) {
         int index = (grief - 1) % REALLY_WORLD_GRIEF_SLOTS.length;
         this.clickContainerSlot(screen, REALLY_WORLD_GRIEF_SLOTS[index]);
         this.lastReallyWorldJoinMs = now;
         this.lastClickMs = now;
      }
   }

   private int parseCurrentGriefPage(String title) {
      try {
         int slash = title.indexOf(47);
         if (slash > 0) {
            int start = slash - 1;

            while (start > 0 && Character.isDigit(title.charAt(start - 1))) {
               start--;
            }

            return Integer.parseInt(title.substring(start, slash).trim());
         }
      } catch (Exception var4) {
      }

      return 1;
   }

   private void clickContainerSlot(class_465<?> screen, int slot) {
      if (slot >= 0 && slot < screen.method_17577().field_7761.size()) {
         this.mc.field_1761.method_2906(screen.method_17577().field_7763, slot, 0, class_1713.field_7790, this.mc.field_1724);
      }
   }

   private boolean isReallyWorld() {
      class_642 entry = this.mc.method_1558();
      return entry != null && entry.field_3761 != null ? entry.field_3761.toLowerCase(Locale.ROOT).contains("reallyworld") : false;
   }

   private int findChooserCompass() {
      class_1661 inventory = this.mc.field_1724.method_31548();

      for (int i = 0; i < inventory.method_67533().size(); i++) {
         class_1799 stack = (class_1799)inventory.method_67533().get(i);
         String name;
         if (!stack.method_7960()
            && (name = stack.method_7964().getString()).contains("Выбор")
            && (
               stack.method_7909() == class_1802.field_8251 || stack.method_7909() == class_1802.field_38747 || name.toLowerCase(Locale.ROOT).contains("выбор")
            )) {
            return i;
         }
      }

      return -1;
   }

   private boolean tryUsePendingCompass(long now) {
      if (this.pendingCompassUseMs <= 0L) {
         return false;
      }

      if (this.mc.field_1755 != null) {
         this.clearPendingCompassUse();
         return false;
      }

      if (now < this.pendingCompassUseMs) {
         return true;
      }

      int slot = this.pendingCompassHotbarSlot;
      this.clearPendingCompassUse();
      if (slot >= 0 && slot <= 8) {
         this.selectHotbarSlot(slot);
         class_1799 stack = (class_1799)this.mc.field_1724.method_31548().method_67533().get(slot);
         if (!this.isChooserCompass(stack)) {
            int found = this.findChooserCompass();
            if (found < 0) {
               return false;
            }

            this.prepareCompassUse(found, now);
            return true;
         } else {
            this.mc.field_1761.method_2919(this.mc.field_1724, class_1268.field_5808);
            this.lastUseMs = now;
            return true;
         }
      } else {
         return false;
      }
   }

   private void prepareCompassUse(int compassSlot, long now) {
      int selected = this.mc.field_1724.method_31548().method_67532();
      if (compassSlot >= 0 && compassSlot <= 8) {
         this.selectHotbarSlot(compassSlot);
         this.pendingCompassHotbarSlot = compassSlot;
      } else {
         this.mc
            .field_1761
            .method_2906(
               this.mc.field_1724.field_7512.field_7763, this.inventoryIndexToHandlerSlot(compassSlot), selected, class_1713.field_7791, this.mc.field_1724
            );
         this.selectHotbarSlot(selected);
         this.pendingCompassHotbarSlot = selected;
      }

      this.pendingCompassUseMs = now + 180L;
   }

   private boolean isChooserCompass(class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         String name = stack.method_7964().getString();
         return name.contains("Выбор")
            && (
               stack.method_7909() == class_1802.field_8251 || stack.method_7909() == class_1802.field_38747 || name.toLowerCase(Locale.ROOT).contains("выбор")
            );
      } else {
         return false;
      }
   }

   private void clearPendingCompassUse() {
      this.pendingCompassUseMs = 0L;
      this.pendingCompassHotbarSlot = -1;
   }

   private void selectHotbarSlot(int slot) {
      if (slot >= 0 && slot <= 8 && this.mc.field_1724.method_31548().method_67532() != slot) {
         this.mc.field_1724.method_31548().method_61496(slot);
         this.mc.field_1724.field_3944.method_52787(new class_2868(slot));
      }
   }

   private int inventoryIndexToHandlerSlot(int inventoryIndex) {
      return inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
   }
}
