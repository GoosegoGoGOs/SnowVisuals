package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import net.minecraft.class_7172;

public class Gamma extends Module {
   public static final float FULL_BRIGHTNESS_FACTOR = 1000.0F;
   private Double previousGamma = null;
   private static final double MAX_SAVED_GAMMA_VALUE = 1.0;

   public Gamma() {
      super("Gamma", "Максимальная яркость", Category.VISUALS);
   }

   @Override
   public void onEnable() {
      if (this.mc.field_1690 != null) {
         try {
            if (this.previousGamma == null) {
               this.previousGamma = this.clampGamma((Double)this.mc.field_1690.method_42473().method_41753());
            }

            this.ensureSavedGammaValid();
            this.forceGamma(1.0);
            this.markLightmapDirty();
         } catch (Throwable var2) {
         }
      }
   }

   @Override
   public void onTick() {
      if (this.mc.field_1690 != null) {
         try {
            this.ensureSavedGammaValid();
            this.forceGamma(1.0);
            this.markLightmapDirty();
         } catch (Throwable var2) {
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.mc.field_1690 != null) {
         try {
            if (this.previousGamma != null) {
               this.forceGamma(this.previousGamma);
            }

            this.markLightmapDirty();
         } catch (Throwable var5) {
         } finally {
            this.previousGamma = null;
         }
      }
   }

   private void ensureSavedGammaValid() {
      class_7172 gamma = this.mc.field_1690.method_42473();
      double value = (Double)gamma.method_41753();
      if (Double.isNaN(value) || value < 0.0 || value > 1.0) {
         this.forceGamma(value);
      }
   }

   private void forceGamma(double value) {
      this.mc.field_1690.method_42473().method_41748(this.clampGamma(value));
   }

   private double clampGamma(double value) {
      return Double.isNaN(value) ? 1.0 : Math.max(0.0, Math.min(1.0, value));
   }

   private void markLightmapDirty() {
      if (this.mc.field_1773 != null) {
         this.mc.field_1773.method_22974().method_3314();
      }
   }
}
