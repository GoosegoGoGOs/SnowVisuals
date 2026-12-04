package com.example.snowvisuals.util.registry;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_2561;

public final class GlobalsNametagTracker {
   private static final Map<class_2561, Boolean> LABELS = Collections.synchronizedMap(new WeakHashMap<>());

   private GlobalsNametagTracker() {
   }

   public static void mark(class_2561 text) {
      if (text != null) {
         LABELS.put(text, Boolean.TRUE);
      }
   }

   public static boolean consume(class_2561 text) {
      return text != null && LABELS.remove(text) != null;
   }
}
