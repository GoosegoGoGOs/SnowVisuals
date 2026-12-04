package com.example.snowvisuals.util.item;

import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_9285;
import net.minecraft.class_9290;
import net.minecraft.class_9334;

public final class TotemUtil {
   private TotemUtil() {
   }

   public static boolean isEnchantedTotem(class_1799 stack) {
      if (stack == null || stack.method_7960() || stack.method_7909() != class_1802.field_8288) {
         return false;
      }

      if (stack.method_7942()) {
         return true;
      }

      Boolean forcedGlint = (Boolean)stack.method_58694(class_9334.field_49641);
      if (Boolean.TRUE.equals(forcedGlint)) {
         return true;
      }

      class_9290 lore = (class_9290)stack.method_58694(class_9334.field_49632);
      if (lore != null && !lore.comp_2400().isEmpty()) {
         return true;
      }

      class_9285 attributes = (class_9285)stack.method_58694(class_9334.field_49636);
      return attributes != null && !attributes.comp_2393().isEmpty();
   }
}
