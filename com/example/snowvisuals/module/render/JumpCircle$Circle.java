package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public class JumpCircle$Circle {
   public final class_243 pos;
   public final long creationTime;
   public final float size;
   public final int primaryColor;
   public final int secondaryColor;
   public final boolean gradient;
   public final boolean glow;

   public JumpCircle$Circle(class_243 pos, long creationTime, JumpCircle$StyleSnapshot style) {
      this.pos = pos;
      this.creationTime = creationTime;
      this.size = style.circleSize;
      this.primaryColor = style.primaryColor;
      this.secondaryColor = style.secondaryColor;
      this.gradient = style.gradient;
      this.glow = style.glow;
   }
}
