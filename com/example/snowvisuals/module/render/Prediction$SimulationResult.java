package com.example.snowvisuals.module.render;

import java.util.List;
import net.minecraft.class_239;
import net.minecraft.class_243;

public class Prediction$SimulationResult {
   public final List<class_243> path;
   public final class_243 hitPos;
   public final class_239 hitResult;
   public final boolean hitEntity;
   public final float time;

   public Prediction$SimulationResult(List<class_243> path, class_243 hitPos, class_239 hitResult, boolean hitEntity, float time) {
      this.path = path;
      this.hitPos = hitPos;
      this.hitResult = hitResult;
      this.hitEntity = hitEntity;
      this.time = time;
   }
}
