package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public class Wave$WaveInstance {
   public final class_243 pos;
   public final long creationTime;
   public final String kind;

   public Wave$WaveInstance(class_243 pos, String kind) {
      this.pos = pos;
      this.kind = kind;
      this.creationTime = System.currentTimeMillis() - 120L;
   }
}
