package com.example.snowvisuals.module.render;

import net.minecraft.class_243;
import net.minecraft.class_3532;

public class JumpCircle$TestWave {
   public final class_243 position;
   public final long creationTime;
   public final float lifetimeMs;
   public final float strength;
   public final float maxRadius;
   public final int color;
   public final boolean vaporGlow;

   public JumpCircle$TestWave(class_243 position, long creationTime, float lifetimeMs, float strength, float maxRadius, int color, boolean vaporGlow) {
      this.position = position;
      this.creationTime = creationTime;
      this.lifetimeMs = Math.max(1.0F, lifetimeMs);
      this.strength = strength;
      this.maxRadius = maxRadius;
      this.color = color;
      this.vaporGlow = vaporGlow;
   }

   public float rawProgress(long now) {
      return class_3532.method_15363((float)(now - this.creationTime) / this.lifetimeMs, 0.0F, 1.0F);
   }

   public boolean finished(long now) {
      return (float)(now - this.creationTime) >= this.lifetimeMs;
   }
}
