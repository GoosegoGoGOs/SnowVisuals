package com.example.snowvisuals.module.render;

import net.minecraft.class_243;
import org.joml.Quaternionf;

public class WorldLyrics$WorldTextPlacement {
   public class_243 anchor;
   public Quaternionf rotation;
   public float tiltX;
   public float tiltY;
   public float roll;
   public float physicalScale;

   public class_243 anchor() {
      return this.anchor;
   }

   public Quaternionf rotation() {
      return this.rotation;
   }

   public float tiltX() {
      return this.tiltX;
   }

   public float tiltY() {
      return this.tiltY;
   }

   public float roll() {
      return this.roll;
   }

   public float physicalScale() {
      return this.physicalScale;
   }

   public WorldLyrics$WorldTextPlacement(class_243 anchor, Quaternionf rotation, float tiltX, float tiltY, float roll, float physicalScale) {
      this.anchor = anchor;
      this.rotation = rotation;
      this.tiltX = tiltX;
      this.tiltY = tiltY;
      this.roll = roll;
      this.physicalScale = physicalScale;
   }
}
