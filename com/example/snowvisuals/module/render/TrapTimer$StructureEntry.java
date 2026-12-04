package com.example.snowvisuals.module.render;

import net.minecraft.class_243;

public class TrapTimer$StructureEntry {
   public final class_243 position;
   public final long createdAt;
   public TrapTimer$StructureType type;
   public long duration;
   public boolean typeDetermined;
   public boolean needsNetheriteCheck;

   public TrapTimer$StructureEntry(
      class_243 position, long createdAt, TrapTimer$StructureType type, long duration, boolean typeDetermined, boolean needsNetheriteCheck
   ) {
      this.position = position;
      this.createdAt = createdAt;
      this.type = type;
      this.duration = duration;
      this.typeDetermined = typeDetermined;
      this.needsNetheriteCheck = needsNetheriteCheck;
   }
}
