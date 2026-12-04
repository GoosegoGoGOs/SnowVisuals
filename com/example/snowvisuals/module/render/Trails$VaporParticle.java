package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public class Trails$VaporParticle {
   public class_243 origin;
   public class_243 motion;
   public long createdAt;
   public float rotation;
   public float sizeSeed;

   public class_243 origin() {
      return this.origin;
   }

   public class_243 motion() {
      return this.motion;
   }

   public long createdAt() {
      return this.createdAt;
   }

   public float rotation() {
      return this.rotation;
   }

   public float sizeSeed() {
      return this.sizeSeed;
   }

   public Trails$VaporParticle(class_243 origin, class_243 motion, long createdAt, float rotation, float sizeSeed) {
      this.origin = origin;
      this.motion = motion;
      this.createdAt = createdAt;
      this.rotation = rotation;
      this.sizeSeed = sizeSeed;
   }
}
