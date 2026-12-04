package com.example.snowvisuals.util.graphics;

import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public class WhiteTexture {
   private static final class_2960 TEXTURE = class_2960.method_60655("snowvisuals", "white_blank");
   private static boolean initialized = false;

   public static class_2960 get() {
      if (!initialized) {
         class_1011 image = new class_1011(1, 1, false);
         image.method_61941(0, 0, -1);
         class_310.method_1551().method_1531().method_4616(TEXTURE, new class_1043(() -> "auravisual", image));
         initialized = true;
      }

      return TEXTURE;
   }
}
