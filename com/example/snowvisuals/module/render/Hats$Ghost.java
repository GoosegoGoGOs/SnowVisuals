package com.example.snowvisuals.module.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_243;

public class Hats$Ghost {
   public final List<class_243> history = new ArrayList<>();
   public static final int MAX_HISTORY = 20;

   public void update(class_243 pos) {
      this.history.add(pos);
      if (this.history.size() > 20) {
         this.history.remove(0);
      }
   }
}
