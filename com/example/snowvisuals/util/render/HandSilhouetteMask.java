package com.example.snowvisuals.util.render;

import net.minecraft.class_4597;

public final class HandSilhouetteMask {
   HandSilhouetteMask() {
   }

   public static class_4597 wrap(class_4597 original) {
      return layer -> new HandSilhouetteMask$WhiteConsumer(original.method_73477(layer));
   }
}
