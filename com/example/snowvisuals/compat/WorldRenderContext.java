package com.example.snowvisuals.compat;

import net.minecraft.class_11659;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_9779;

public final class WorldRenderContext {
   private final net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext delegate;
   private final class_310 mc = class_310.method_1551();

   public WorldRenderContext(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext delegate) {
      this.delegate = delegate;
   }

   public class_4587 matrixStack() {
      return this.delegate.matrices();
   }

   public class_4184 camera() {
      return this.mc.field_1773.method_19418();
   }

   public class_9779 tickCounter() {
      return this.mc.method_61966();
   }

   public class_4597 consumers() {
      return this.delegate.consumers();
   }

   public class_11659 commandQueue() {
      return this.delegate.commandQueue();
   }

   public net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext delegate() {
      return this.delegate;
   }
}
