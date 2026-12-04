package com.example.snowvisuals.module.player;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;

public class ShiftTap extends Module {
   private boolean isSneaking = false;
   private static int hitPlayerTicks = 0;

   public ShiftTap() {
      super("ShiftTap", "Автоматический Shift при ударе", Category.PLAYER);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null) {
         if (hitPlayerTicks > 0) {
            if (!this.isSneaking) {
               this.isSneaking = true;
               this.mc.field_1690.field_1832.method_23481(true);
            }

            hitPlayerTicks--;
         } else {
            if (this.isSneaking) {
               this.isSneaking = false;
               this.mc.field_1690.field_1832.method_23481(false);
            }

            if (hitPlayerTicks > 0) {
               hitPlayerTicks--;
            }
         }
      }
   }

   public static void onHitPlayer() {
      hitPlayerTicks = 2;
   }

   @Override
   public void onDisable() {
      if (this.mc.field_1724 != null) {
         this.mc.field_1690.field_1832.method_23481(false);
      }

      this.isSneaking = false;
      hitPlayerTicks = 0;
   }
}
