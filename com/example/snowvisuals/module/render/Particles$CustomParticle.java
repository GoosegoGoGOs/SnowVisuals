package com.example.snowvisuals.module.render;

import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3532;

public class Particles$CustomParticle {
   public Particles outer;
   class_243 prevPos;
   class_243 pos;
   class_243 velocity;
   float maxLife;
   float life;
   float prevLife;
   float scale;
   float prevRotation;
   float rotation;
   float rotSpeed;
   int color;
   class_2960 texture;
   String flightLogic;

   float getVisualLife(float tickDelta) {
      return class_3532.method_16439(tickDelta, this.prevLife, this.life);
   }

   public Particles$CustomParticle(Particles outer, class_243 pos, class_243 velocity, float life, int color, class_2960 texture, String flightLogic) {
      this.outer = outer;
      this.pos = pos;
      this.prevPos = pos;
      this.velocity = velocity;
      this.maxLife = life;
      this.life = life;
      this.prevLife = life;
      this.scale = (float)(0.5 + Math.random() * 0.5);
      this.color = color;
      this.texture = texture;
      this.flightLogic = flightLogic;
      this.prevRotation = this.rotation = (float)(Math.random() * 360.0);
      this.rotSpeed = (float)((Math.random() - 0.5) * 10.0);
   }

   public void update() {
      this.prevPos = this.pos;
      this.prevRotation = this.rotation;
      this.prevLife = this.life--;
      float ageTicks = this.maxLife - this.life;
      float freeFlightTicks = 4.0F;
      if ("Свободный полёт".equals(this.flightLogic)) {
         this.pos = this.pos.method_1019(this.velocity);
         this.velocity = this.velocity.method_1021(0.95);
      } else if ("Взлёт".equals(this.flightLogic)) {
         this.pos = this.pos.method_1019(this.velocity);
         this.velocity = this.velocity.method_1021(0.95);
         if (ageTicks > freeFlightTicks) {
            float phase = (ageTicks - freeFlightTicks) / 30.0F;
            float accel = 0.015F + 0.02F * class_3532.method_15363(phase, 0.0F, 1.0F);
            this.velocity = this.velocity.method_1031(0.0, accel, 0.0);
         }
      } else if ("Падение".equals(this.flightLogic)) {
         this.pos = this.pos.method_1019(this.velocity);
         this.velocity = this.velocity.method_1021(0.95);
         if (ageTicks > freeFlightTicks) {
            this.velocity = this.velocity.method_1023(0.0, 0.05, 0.0);
         }

         class_2338 below;
         if (this.outer.mc.field_1687 != null
            && this.velocity.field_1351 < 0.0
            && this.outer.isSolidBlock(below = class_2338.method_49637(this.pos.field_1352, this.pos.field_1351 - 0.05, this.pos.field_1350))) {
            double blockTop = below.method_10264() + 1.0;
            this.pos = new class_243(this.pos.field_1352, blockTop + 0.05, this.pos.field_1350);
            this.velocity = new class_243(this.velocity.field_1352, -this.velocity.field_1351 * 0.6, this.velocity.field_1350);
         }
      } else {
         this.pos = this.pos.method_1019(this.velocity);
         this.velocity = this.velocity.method_1021(0.95);
      }

      this.rotation = this.rotation + this.rotSpeed;
   }

   public boolean isDead() {
      return this.life < 0.0F;
   }
}
