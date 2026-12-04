package com.example.snowvisuals.module.render;

import java.util.UUID;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;

public final class KillEffect$TrackedTarget {
   public final UUID uuid;
   public final class_1309 entity;
   public final boolean player;
   public final long lastHitAt;
   public class_243 lastPosition;

   public KillEffect$TrackedTarget(class_1309 entity, long lastHitAt) {
      this.uuid = entity.method_5667();
      this.entity = entity;
      this.player = entity instanceof class_1657;
      this.lastHitAt = lastHitAt;
      this.lastPosition = entity.method_73189();
   }
}
