package com.example.snowvisuals.util.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.class_12137;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import org.lwjgl.system.MemoryUtil;

public final class FramebufferBlitter {
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/core/framebuffer_blit"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/framebuffer_blit"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/framebuffer_blit"))
      .withVertexFormat(class_290.field_60033, class_5596.field_27379)
      .withSampler("Sampler0")
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   private static GpuBuffer dummyVertexBuffer;

   private FramebufferBlitter() {
   }

   public static void blit(GpuTextureView source, GpuTextureView target) {
      if (source != null && target != null && RenderSystem.tryGetDevice() != null) {
         blit(RenderSystem.getDevice().createCommandEncoder(), source, target);
      }
   }

   public static void blit(CommandEncoder encoder, GpuTextureView source, GpuTextureView target) {
      if (encoder != null && source != null && target != null && RenderSystem.tryGetDevice() != null) {
         init();
         class_12137 sampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
         RenderPass pass = encoder.createRenderPass(() -> "snowvisuals:framebuffer_blit", target, OptionalInt.empty(), null, OptionalDouble.empty());

         try {
            pass.setPipeline(PIPELINE);
            pass.setVertexBuffer(0, dummyVertexBuffer);
            pass.bindTexture("Sampler0", source, sampler);
            pass.draw(0, 6);
         } catch (Throwable var8) {
            if (pass != null) {
               try {
                  pass.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (pass != null) {
            pass.close();
         }
      }
   }

   private static void init() {
      if (dummyVertexBuffer == null) {
         ByteBuffer dummy = MemoryUtil.memAlloc(4);
         dummy.putInt(0).flip();
         dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "snowvisuals:framebuffer_blit_dummy", 40, dummy);
         MemoryUtil.memFree(dummy);
      }
   }
}
