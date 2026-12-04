package com.example.snowvisuals.module.player;

import com.example.snowvisuals.mixin.accessor.MinecraftClientAccessor;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import net.minecraft.class_1268;

public class TapeMouse extends Module {
   private final ModeSetting button = new ModeSetting("Кнопка", "Левая", "Левая", "Правая");
   private final NumberSetting delay = new NumberSetting("Задержка (сек)", 1.5, 0.5, 6.0, 0.1);
   private long lastClickTime = 0L;

   public TapeMouse() {
      super("TapeMouse", "Автоматический клик", Category.PLAYER);
      this.addSettings(this.button, this.delay);
   }

   @Override
   public void onEnable() {
      this.lastClickTime = System.currentTimeMillis();
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         double delayMs = this.delay.getValue() * 1000.0;
         if (System.currentTimeMillis() - this.lastClickTime >= delayMs) {
            this.performClick();
            this.lastClickTime = System.currentTimeMillis();
         }
      }
   }

   private void performClick() {
      if (this.button.is("Левая")) {
         ((MinecraftClientAccessor)this.mc).invokeDoAttack();
         this.mc.field_1724.method_6104(class_1268.field_5808);
      } else {
         ((MinecraftClientAccessor)this.mc).invokeDoItemUse();
      }
   }
}
