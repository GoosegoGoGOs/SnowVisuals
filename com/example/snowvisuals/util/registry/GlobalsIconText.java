package com.example.snowvisuals.util.registry;

import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_5250;
import net.minecraft.class_11719.class_11721;

public final class GlobalsIconText {
   private static final String GLYPH = "\ue000";
   private static final class_11721 FONT = new class_11721(class_2960.method_60655("snowvisuals", "globals_icon"));

   private GlobalsIconText() {
   }

   public static class_2561 prefix(class_2561 original) {
      if (original != null && !original.getString().startsWith("\ue000")) {
         class_5250 icon = class_2561.method_43470("\ue000").method_27694(style -> style.method_27704(FONT));
         return class_2561.method_43473().method_10852(icon).method_10852(class_2561.method_43470(" ")).method_10852(original.method_27661());
      } else {
         return original;
      }
   }
}
