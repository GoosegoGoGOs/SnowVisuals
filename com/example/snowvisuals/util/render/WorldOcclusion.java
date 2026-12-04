package com.example.snowvisuals.util.render;

import net.minecraft.class_1309;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class WorldOcclusion {
   private static final double[] HEIGHT_SAMPLES = new double[]{0.18, 0.52, 0.9};

   private WorldOcclusion() {
   }

   public static boolean isEntityVisible(class_1309 entity, class_243 cameraPos, float tickDelta) {
      class_310 mc = class_310.method_1551();
      if (entity == null || mc.field_1687 == null || mc.field_1724 == null) {
         return false;
      }

      if (entity == mc.field_1724) {
         return true;
      }

      class_243 base = entity.method_30950(tickDelta);
      double height = Math.max(0.2, entity.method_17682());

      for (double sample : HEIGHT_SAMPLES) {
         class_243 target = base.method_1031(0.0, height * sample, 0.0);
         class_239 hit = mc.field_1687.method_17742(new class_3959(cameraPos, target, class_3960.field_17558, class_242.field_1348, mc.field_1724));
         if (hit == null || hit.method_17783() == class_240.field_1333) {
            return true;
         }
      }

      return false;
   }
}
