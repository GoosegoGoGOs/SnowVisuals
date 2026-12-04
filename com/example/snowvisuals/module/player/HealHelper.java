package com.example.snowvisuals.module.player;

import com.example.snowvisuals.client.gui.hud.Notifications;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import java.awt.Color;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_9334;

public class HealHelper extends Module {
   public static final NumberSetting hungerThreshold = new NumberSetting("Сытость ниже", 17.0, 0.0, 20.0, 1.0);
   public static final NumberSetting healthThreshold = new NumberSetting("HP ниже", 12.0, 1.0, 20.0, 1.0);
   public static final BooleanSetting onlyWithFood = new BooleanSetting("Только если есть еда", true);
   public static final BooleanSetting hudWarning = new BooleanSetting("Текст на экране", true);
   public static final BooleanSetting notify = new BooleanSetting("Уведомления", true);
   private static final long NOTIFY_INTERVAL_MS = 4000L;
   private static final int REGEN_FOOD_LEVEL = 18;
   private boolean shouldEat = false;
   private long lastNotifyMs = 0L;

   public HealHelper() {
      super("HealHelper", "Напоминает поесть для хила", Category.PLAYER);
      this.addSettings(hungerThreshold, healthThreshold, onlyWithFood, hudWarning, notify);
   }

   @Override
   public void onDisable() {
      this.shouldEat = false;
   }

   @Override
   public void onTick() {
      this.shouldEat = false;
      if (this.mc.field_1724 != null && !this.mc.field_1724.method_68878() && !this.mc.field_1724.method_7325()) {
         float health = this.mc.field_1724.method_6032();
         int food = this.mc.field_1724.method_7344().method_7586();
         boolean hungry = food <= hungerThreshold.getIntValue();
         boolean lowHpNoRegen = health <= healthThreshold.getIntValue() && food < 18;
         boolean need = hungry || lowHpNoRegen;
         if (need && (!onlyWithFood.getValue() || this.hasFood())) {
            this.shouldEat = true;
            long now;
            if (notify.getValue() && (now = System.currentTimeMillis()) - this.lastNotifyMs >= 4000L) {
               this.lastNotifyMs = now;

               try {
                  Notifications.postMessage(
                     lowHpNoRegen ? "HealHelper: поешь — HP " + (int)health + "/20, реген заблокирован" : "HealHelper: поешь — сытость " + food + "/20"
                  );
               } catch (Throwable var9) {
               }
            }
         }
      }
   }

   @Override
   public void onHudRender(class_332 context) {
      if (this.shouldEat && hudWarning.getValue() && this.mc.field_1724 != null) {
         String text = "⚠ Поешь чтобы отхилиться  ("
            + (int)this.mc.field_1724.method_6032()
            + "/20 HP, "
            + this.mc.field_1724.method_7344().method_7586()
            + "/20)";
         int sw = this.mc.method_22683().method_4486();
         int sh = this.mc.method_22683().method_4502();
         int width = this.mc.field_1772.method_1727(text);
         int x = (sw - width) / 2;
         int y = sh - 62;
         float pulse = (float)(0.6 + 0.4 * Math.sin(System.currentTimeMillis() / 250.0));
         int r = 255;
         int g = (int)(60.0F + 80.0F * pulse);
         int color = new Color(r, Math.min(255, g), 60).getRGB();
         context.method_51433(this.mc.field_1772, text, x, y, color, true);
      }
   }

   private boolean hasFood() {
      if (this.mc.field_1724 == null) {
         return false;
      }

      class_1661 inv = this.mc.field_1724.method_31548();

      for (int i = 0; i < inv.method_5439(); i++) {
         class_1799 stack = inv.method_5438(i);
         if (!stack.method_7960() && stack.method_57826(class_9334.field_50075)) {
            return true;
         }
      }

      return false;
   }
}
