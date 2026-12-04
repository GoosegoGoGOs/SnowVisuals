package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public final class FriendScreen$WorldPanel {
   public class_243 center;
   public class_243 normal;
   public class_243 targetCenter;
   public class_243 targetNormal;
   public float width;

   public FriendScreen$WorldPanel(class_243 center, class_243 normal, float width) {
      this.center = center;
      this.normal = normal;
      this.targetCenter = center;
      this.targetNormal = normal;
      this.width = width;
   }

   public float height() {
      return this.width * 9.0F / 16.0F;
   }

   public class_243 right() {
      return new class_243(-this.normal.field_1350, 0.0, this.normal.field_1352);
   }

   public void smooth(double amount) {
      this.center = this.center.method_35590(this.targetCenter, amount);
      class_243 blendedNormal = this.normal.method_35590(this.targetNormal, amount);
      if (blendedNormal.method_1027() > 1.0E-8) {
         this.normal = blendedNormal.method_1029();
      }
   }
}
