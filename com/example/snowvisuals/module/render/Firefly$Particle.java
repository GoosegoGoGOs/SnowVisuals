package com.example.snowvisuals.module.render;

import net.minecraft.class_243;
import net.minecraft.class_3532;

public class Firefly$Particle {
   double x;
   double y;
   double z;
   double prevX;
   double prevY;
   double prevZ;
   double currentSize = 0.0;
   double angleY;
   double angleV;
   double radiusNoise;
   double speedOffset;

   public Firefly$Particle(Firefly firefly) {
      if (Firefly.access$000(firefly).field_1724 != null) {
         this.x = Firefly.access$100(firefly).field_1724.method_23317();
         this.y = Firefly.access$200(firefly).field_1724.method_23318() + 1.5;
         this.z = Firefly.access$300(firefly).field_1724.method_23321();
      }

      this.prevX = this.x;
      this.prevY = this.y;
      this.prevZ = this.z;
      this.angleY = firefly.random.nextDouble() * Math.PI * 2.0;
      this.angleV = firefly.random.nextDouble() * Math.PI * 2.0;
      this.radiusNoise = 0.8 + firefly.random.nextDouble() * 0.4;
      this.speedOffset = 0.8 + firefly.random.nextDouble() * 0.4;
   }

   void update(class_243 center, double smoothFactor, double orbSpeed, double baseRadius, double targetSize) {
      this.prevX = this.x;
      this.prevY = this.y;
      this.prevZ = this.z;
      this.currentSize = class_3532.method_16436(0.15, this.currentSize, targetSize);
      this.angleY = this.angleY + 0.05 * orbSpeed * this.speedOffset;
      this.angleV = this.angleV + 0.03 * orbSpeed * this.speedOffset;
      double r = baseRadius * this.radiusNoise;
      if (targetSize < 0.01) {
         r = 0.0;
      }

      double offsetX = Math.cos(this.angleY) * r;
      double offsetZ = Math.sin(this.angleY) * r;
      double offsetY = Math.sin(this.angleV) * (r * 0.8);
      double targetX = center.field_1352 + offsetX;
      double targetY = center.field_1351 + offsetY;
      double targetZ = center.field_1350 + offsetZ;
      this.x = this.x + (targetX - this.x) * smoothFactor;
      this.y = this.y + (targetY - this.y) * smoothFactor;
      this.z = this.z + (targetZ - this.z) * smoothFactor;
   }
}
