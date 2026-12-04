package com.example.snowvisuals.compat;

import net.minecraft.class_310;
import net.minecraft.class_3675;

public final class Inputs {
   private Inputs() {
   }

   private static boolean down(int key) {
      return class_3675.method_15987(class_310.method_1551().method_22683(), key);
   }

   public static boolean hasShiftDown() {
      return down(340) || down(344);
   }

   public static boolean hasControlDown() {
      return down(341) || down(345) || down(343) || down(347);
   }

   public static boolean hasAltDown() {
      return down(342) || down(346);
   }
}
