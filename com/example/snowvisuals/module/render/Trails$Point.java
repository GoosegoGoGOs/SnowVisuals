package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public class Trails$Point {
   public final class_243 pos;
   public final long time;
   public final float height;

   public Trails$Point(class_243 pos, float height) {
      this(pos, height, System.currentTimeMillis());
   }

   public Trails$Point(class_243 pos, float height, long time) {
      this.pos = pos;
      this.time = time;
      this.height = height;
   }
}
