package com.example.snowvisuals.module.player;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import net.minecraft.class_1294;

public class AutoSprint extends Module {
   private static int resetTicks = 0;

   public AutoSprint() {
      super("AutoSprint", "Автоматический спринт", Category.PLAYER);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null) {
         if (resetTicks > 0) {
            this.mc.field_1724.method_5728(false);
            resetTicks--;
         } else if (!(this.mc.field_1724.field_6250 <= 0.0F)
            && (this.mc.field_1724.method_7344().method_7586() > 6 || this.mc.field_1724.method_31549().field_7478)
            && !this.mc.field_1724.method_6115()
            && !this.mc.field_1724.method_5715()
            && !this.mc.field_1724.field_5976
            && !this.mc.field_1724.method_6059(class_1294.field_5919)
            && (!this.mc.field_1724.method_5799() || !this.mc.field_1724.method_5869())) {
            this.mc.field_1724.method_5728(true);
         }
      }
   }

   public static void onAttack() {
      resetTicks = 1;
   }
}
