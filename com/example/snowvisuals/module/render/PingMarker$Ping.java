package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public class PingMarker$Ping {
   public class_243 labelPos;
   public class_243 groundPos;
   public String label;
   public String sender;
   public long createdAt;

   public class_243 labelPos() {
      return this.labelPos;
   }

   public class_243 groundPos() {
      return this.groundPos;
   }

   public String label() {
      return this.label;
   }

   public String sender() {
      return this.sender;
   }

   public long createdAt() {
      return this.createdAt;
   }

   public PingMarker$Ping(class_243 labelPos, class_243 groundPos, String label, String sender, long createdAt) {
      this.labelPos = labelPos;
      this.groundPos = groundPos;
      this.label = label;
      this.sender = sender;
      this.createdAt = createdAt;
   }
}
