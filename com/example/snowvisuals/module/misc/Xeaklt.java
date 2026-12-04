package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.sound.CustomSoundUtil;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1657;

public class Xeaklt extends Module {
   private long lastRealCritAt;
   private long lastCustomCritAt;
   private long lastLocalAttackAt;
   public final NumberSetting volume = new NumberSetting("Громкость", 1.0, 0.1, 3.0, 0.1);
   public final BooleanSetting enableSound = new BooleanSetting("Включение/выключение модулей", true);
   public final ModeSetting enableMode;
   public final BooleanSetting critSound = new BooleanSetting("Крит", true);
   public final ModeSetting critMode;

   public Xeaklt() {
      super("Client Sounds", "Кастомные звуки", Category.MISC);
      this.enableMode = new ModeSetting("Выберите режим: ", "1", () -> this.enableSound.getValue(), "1", "2", "3");
      this.critMode = new ModeSetting("Режим крита", "bell", () -> this.critSound.getValue(), "bell", "uwu", "skeet", "nya");
      this.addSettings(this.volume, this.enableSound, this.enableMode, this.critSound, this.critMode);
   }

   public void playEnableSound() {
      if (this.isEnabled() && this.enableSound.getValue()) {
         CustomSoundUtil.playSound(this.getEnableSoundName(), this.volume.getValue().floatValue());
      }
   }

   public void playDisableSound() {
      if (this.isEnabled() && this.enableSound.getValue()) {
         CustomSoundUtil.playSound(this.getDisableSoundName(), this.volume.getValue().floatValue());
      }
   }

   public void onCrit() {
      if (this.isEnabled() && this.critSound.getValue()) {
         this.lastCustomCritAt = System.currentTimeMillis();
         CustomSoundUtil.playSound(this.critMode.getValue(), this.volume.getValue().floatValue());
      }
   }

   public void onAttackEntity(class_1657 player, class_1297 target) {
      if (this.isEnabled() && this.critSound.getValue() && player != null && target != null) {
         long now;
         this.lastLocalAttackAt = now = System.currentTimeMillis();
         if (this.isCriticalAttack(player) && now - this.lastCustomCritAt >= 90L) {
            this.lastRealCritAt = now;
            this.onCrit();
         }
      }
   }

   public void markRealCrit() {
      this.lastRealCritAt = System.currentTimeMillis();
   }

   public boolean shouldReplaceCritSound() {
      return System.currentTimeMillis() - this.lastRealCritAt <= 250L;
   }

   public boolean wasCustomCritJustPlayed() {
      return System.currentTimeMillis() - this.lastCustomCritAt <= 250L;
   }

   public boolean wasLocalAttackJustPerformed() {
      return System.currentTimeMillis() - this.lastLocalAttackAt <= 1000L;
   }

   private boolean isCriticalAttack(class_1657 player) {
      boolean falling = player.field_6017 > 0.0 || player.method_18798().field_1351 < -0.01;
      return falling
         && !player.method_24828()
         && !player.method_6101()
         && !player.method_5799()
         && !player.method_6059(class_1294.field_5919)
         && !player.method_5765()
         && !player.method_5624();
   }

   private String getEnableSoundName() {
      String mode = this.enableMode.getValue();
      if ("2".equals(mode)) {
         return "enable1";
      } else {
         return "3".equals(mode) ? "enable2" : "enable";
      }
   }

   private String getDisableSoundName() {
      String mode = this.enableMode.getValue();
      if ("2".equals(mode)) {
         return "disable1";
      } else {
         return "3".equals(mode) ? "disable2" : "disable";
      }
   }
}
