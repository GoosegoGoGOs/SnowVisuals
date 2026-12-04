package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.language.LanguageManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1297;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2765;
import net.minecraft.class_2767;
import net.minecraft.class_2960;
import net.minecraft.class_3414;

public class TrapTimer extends Module {
   static final String TRAP_SOUND = "block.piston.extend";
   static final String INEVITABLE_TRAP_SOUND = "block.anvil.place";
   static final String DRAGON_SOUND = "entity.ender_dragon.growl";
   static final long TRAP_DURATION = 15000L;
   static final long INEVITABLE_TRAP_DURATION = 20000L;
   static final int MAX_VISIBLE_TIMERS = 5;
   public static final NumberSetting x = new NumberSetting("TrapTimer X", 360.0, 0.0, 2000.0, 1.0);
   public static final NumberSetting y = new NumberSetting("TrapTimer Y", 80.0, 0.0, 1000.0, 1.0);
   public static final NumberSetting scale = new NumberSetting("TrapTimer Scale", 0.88, 0.5, 2.0, 0.05);
   final List<TrapTimer$StructureEntry> entries = new ArrayList<>();
   int previousNetheriteHoeCount = -1;

   public TrapTimer() {
      super("TrapTimer", "Показывает таймеры трапок", Category.VISUALS);
   }

   @Override
   public void onTick() {
      if (!this.canWork()) {
         this.entries.clear();
         this.previousNetheriteHoeCount = -1;
      } else {
         this.updateEntries();
         int currentCount = this.countNetheriteHoe();
         if (this.previousNetheriteHoeCount == -1) {
            this.previousNetheriteHoeCount = currentCount;
         } else {
            if (this.previousNetheriteHoeCount > 0 && currentCount < this.previousNetheriteHoeCount) {
               this.addEntry(this.mc.field_1724.method_73189(), TrapTimer$StructureType.TRAP, 15000L, true, false);
            }

            this.previousNetheriteHoeCount = currentCount;
         }
      }
   }

   public void onPlaySound(class_2767 packet) {
      if (this.canWork() && packet != null) {
         class_2960 id = ((class_3414)packet.method_11894().comp_349()).comp_3319();
         String sound = id.method_12832();
         float pitch = packet.method_11892();
         float volume = packet.method_11891();
         class_243 position = new class_243(packet.method_11890(), packet.method_11889(), packet.method_11893());
         this.detectSound(sound, pitch, volume, position);
      }
   }

   public void onPlaySoundFromEntity(class_2765 packet) {
      if (this.canWork() && packet != null) {
         class_1297 entity = this.mc.field_1687.method_8469(packet.method_11883());
         if (entity != null) {
            class_2960 id = ((class_3414)packet.method_11882().comp_349()).comp_3319();
            this.detectSound(id.method_12832(), packet.method_11880(), packet.method_11885(), entity.method_73189());
         }
      }
   }

   @Override
   public void onDisable() {
      this.entries.clear();
      this.previousNetheriteHoeCount = -1;
   }

   void detectSound(String sound, float pitch, float volume, class_243 position) {
      if (this.matchesSound(sound, "block.piston.extend")) {
         this.addEntry(position, TrapTimer$StructureType.TRAP, 15000L, true, false);
      } else if (this.matchesSound(sound, "block.anvil.place")) {
         this.addEntry(position, TrapTimer$StructureType.INEVITABLE_TRAP, 20000L, true, false);
      } else if (this.matchesSound(sound, "entity.ender_dragon.growl")) {
         this.addEntry(position, TrapTimer$StructureType.INEVITABLE_TRAP, 20000L, true, false);
      }
   }

   public List<TrapTimer$TimerView> getVisibleTimers(boolean editorMode) {
      if (this.isEnabled() && this.mc.field_1724 != null && this.mc.field_1687 != null) {
         this.updateEntries();
         long now = System.currentTimeMillis();
         List<TrapTimer$TimerView> visible = this.entries
            .stream()
            .filter(entry -> entry.typeDetermined)
            .sorted(Comparator.comparingLong(entry -> entry.createdAt))
            .limit(5L)
            .map(entry -> {
               long remaining = Math.max(0L, entry.duration - (now - entry.createdAt));
               return remaining > 0L ? new TrapTimer$TimerView(this.buildTimerText(entry.type, remaining), remaining, entry.duration, entry.type.color) : null;
            })
            .filter(view -> view != null)
            .toList();
         return visible.isEmpty() && editorMode
            ? List.of(
               new TrapTimer$TimerView(this.buildTimerText(TrapTimer$StructureType.TRAP, 12000L), 12000L, 15000L, TrapTimer$StructureType.TRAP.color),
               new TrapTimer$TimerView(
                  this.buildTimerText(TrapTimer$StructureType.INEVITABLE_TRAP, 18000L), 18000L, 20000L, TrapTimer$StructureType.INEVITABLE_TRAP.color
               )
            )
            : visible;
      } else {
         return List.of();
      }
   }

   TrapTimer$StructureEntry addEntry(class_243 position, TrapTimer$StructureType type, long duration, boolean typeDetermined, boolean needsNetheriteCheck) {
      long now = System.currentTimeMillis();

      for (TrapTimer$StructureEntry entry : this.entries) {
         if (entry.type == type && entry.position.method_1025(position) < 4.0 && now - entry.createdAt < 1200L) {
            return entry;
         }
      }

      TrapTimer$StructureEntry entry = new TrapTimer$StructureEntry(position, now, type, duration, typeDetermined, needsNetheriteCheck);
      this.entries.add(entry);
      return entry;
   }

   void updateEntries() {
      long now = System.currentTimeMillis();

      for (TrapTimer$StructureEntry entry2 : this.entries) {
         if (entry2.needsNetheriteCheck && now - entry2.createdAt >= 500L) {
            entry2.type = TrapTimer$StructureType.INEVITABLE_TRAP;
            entry2.duration = 20000L;
            entry2.needsNetheriteCheck = false;
            entry2.typeDetermined = true;
         }

         if (!entry2.typeDetermined && !entry2.needsNetheriteCheck && now - entry2.createdAt >= 50L && now - entry2.createdAt > 300L) {
            entry2.typeDetermined = true;
         }
      }

      this.entries.removeIf(entry -> entry.typeDetermined && now - entry.createdAt > entry.duration || !entry.typeDetermined && now - entry.createdAt > 1000L);
   }

   int countNetheriteHoe() {
      if (this.mc.field_1724 == null) {
         return 0;
      }

      int count = 0;

      for (int i = 0; i < this.mc.field_1724.method_31548().method_5439(); i++) {
         if (this.mc.field_1724.method_31548().method_5438(i).method_7909() == class_1802.field_22026) {
            count += this.mc.field_1724.method_31548().method_5438(i).method_7947();
         }
      }

      return count;
   }

   boolean canWork() {
      return this.isEnabled() && this.mc.field_1724 != null && this.mc.field_1687 != null && this.isAllowedServer();
   }

   boolean isAllowedServer() {
      if (this.mc.method_1558() != null && this.mc.method_1558().field_3761 != null) {
         String address = this.mc.method_1558().field_3761.toLowerCase(Locale.ROOT);
         return address.contains("funtime")
            || address.contains("spookytime")
            || address.contains("space-times")
            || address.contains("space-time")
            || address.contains("spacetime");
      } else {
         return false;
      }
   }

   boolean matchesSound(String sound, String expectedSound) {
      return expectedSound.equals(sound);
   }

   boolean close(float value, float expected, float tolerance) {
      return Math.abs(value - expected) <= tolerance;
   }

   String buildTimerText(TrapTimer$StructureType type, long remaining) {
      long seconds = Math.max(1L, (long)Math.ceil(remaining / 1000.0));
      String label = LanguageManager.translateForCategory(Category.VISUALS, type.label);
      String secondsLabel = LanguageManager.translateForCategory(Category.VISUALS, "секунд");
      return label + ": " + seconds + " " + secondsLabel;
   }
}
