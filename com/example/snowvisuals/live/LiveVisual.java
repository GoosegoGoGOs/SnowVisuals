package com.example.snowvisuals.live;

import com.example.snowvisuals.compat.WorldRenderContext;
import net.minecraft.class_332;

public interface LiveVisual {
   default void onInit() {
   }

   default void onTick() {
   }

   default void onRender2D(class_332 context, float tickDelta) {
   }

   default void onRender3D(WorldRenderContext context) {
   }

   default void onCleanup() {
   }
}
