package com.example.snowvisuals.util.render;

import com.example.snowvisuals.mixin.accessor.PostEffectPassAccessor;
import com.example.snowvisuals.mixin.accessor.PostEffectProcessorAccessor;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.FrameESP;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import net.minecraft.class_279;
import net.minecraft.class_283;
import org.lwjgl.system.MemoryUtil;

public final class FrameEspGlow {
   private static volatile class_279 processor;
   private static ByteBuffer scratch;
   private static float lastSize = Float.NaN;

   private FrameEspGlow() {
   }

   public static void setProcessor(class_279 value) {
      processor = value;
      lastSize = Float.NaN;
   }

   public static void update() {
      try {
         class_279 proc = processor;
         if (proc == null) {
            return;
         }

         FrameESP module = ModuleManager.INSTANCE == null ? null : ModuleManager.INSTANCE.getModule(FrameESP.class);
         if (module == null || !module.isEnabled()) {
            return;
         }

         float size = FrameESP.glowSize.getFloatValue();
         if (size == lastSize) {
            return;
         }

         List<class_283> passes = ((PostEffectProcessorAccessor)proc).snowvisuals$getPasses();
         if (passes == null) {
            return;
         }

         boolean written = false;

         for (class_283 pass : passes) {
            Map buffers = ((PostEffectPassAccessor)pass).snowvisuals$getUniformBuffers();
            GpuBuffer buffer;
            if (buffers != null && (buffer = (GpuBuffer)buffers.get("GlowParams")) != null) {
               if (scratch == null) {
                  scratch = MemoryUtil.memAlloc(16);
               }

               scratch.clear();
               scratch.putFloat(size).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
               scratch.flip();
               RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), scratch);
               written = true;
            }
         }

         if (written) {
            lastSize = size;
         }
      } catch (Throwable var9) {
      }
   }
}
