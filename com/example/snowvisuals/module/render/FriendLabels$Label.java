package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public class FriendLabels$Label {
   public String sender;
   public class_243 position;
   public int color;
   public String targetUuid;
   public String targetName;
   public long createdAt;

   public FriendLabels$Label(String sender, class_243 position, int color, String targetUuid, String targetName, long createdAt) {
      this.sender = sender;
      this.position = position;
      this.color = color;
      this.targetUuid = targetUuid;
      this.targetName = targetName;
      this.createdAt = createdAt;
   }
}
