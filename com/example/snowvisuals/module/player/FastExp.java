package com.example.snowvisuals.module.player;

import com.example.snowvisuals.mixin.accessor.MinecraftClientAccessor;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.NumberSetting;
import net.minecraft.class_1802;

public class FastExp extends Module {
   private final NumberSetting delay = new NumberSetting("Задержка", 1.0, 0.0, 4.0, 1.0);

   public FastExp() {
      super("Fast Exp", "Быстрое использование пузырьков опыта", Category.PLAYER);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null
         && (this.mc.field_1724.method_6047().method_7909() == class_1802.field_8287 || this.mc.field_1724.method_6079().method_7909() == class_1802.field_8287)
         && this.mc.field_1690.field_1904.method_1434()
         && this.mc instanceof MinecraftClientAccessor) {
         int d = this.delay.getValue().intValue();
         if (((MinecraftClientAccessor)this.mc).getItemUseCooldown() > d) {
            ((MinecraftClientAccessor)this.mc).setItemUseCooldown(d);
         }
      }
   }
}
