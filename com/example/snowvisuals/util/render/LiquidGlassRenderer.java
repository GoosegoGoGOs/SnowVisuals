package com.example.snowvisuals.util.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.class_5590;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.class_5595;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.class_10799;
import net.minecraft.class_12137;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class LiquidGlassRenderer {
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_60125})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/liquid_glass"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/liquid_glass"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/liquid_glass"))
      .withSampler("Sampler0")
      .withVertexFormat(class_290.field_1585, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   private static class_6367 sceneCopy;

   private LiquidGlassRenderer() {
   }

   public static void render(float opacity, float time, float refraction) {
      GpuDevice device = RenderSystem.tryGetDevice();
      if (device != null) {
         class_310 mc = class_310.method_1551();
         class_276 main = mc.method_1522();
         if (main != null && main.method_30277() != null && main.method_71639() != null) {
            if (sceneCopy == null || sceneCopy.field_1482 != main.field_1482 || sceneCopy.field_1481 != main.field_1481) {
               if (sceneCopy != null) {
                  sceneCopy.method_1238();
               }

               sceneCopy = new class_6367("snowvisuals-liquidglass-scene", main.field_1482, main.field_1481, false);
            }

            GpuTexture sceneTex = sceneCopy.method_30277();
            GpuTextureView sceneView = sceneCopy.method_71639();
            if (sceneTex != null && sceneView != null) {
               device.createCommandEncoder().copyTextureToTexture(main.method_30277(), sceneTex, 0, 0, 0, 0, 0, main.field_1482, main.field_1481);
               class_287 bb = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1585);
               vtx(bb, -1.0F, -1.0F, 0.0F, 0.0F);
               vtx(bb, 1.0F, -1.0F, 1.0F, 0.0F);
               vtx(bb, 1.0F, 1.0F, 1.0F, 1.0F);
               vtx(bb, -1.0F, -1.0F, 0.0F, 0.0F);
               vtx(bb, 1.0F, 1.0F, 1.0F, 1.0F);
               vtx(bb, -1.0F, 1.0F, 0.0F, 1.0F);
               class_9801 built = bb.method_60794();
               if (built != null) {
                  Vector4f color = new Vector4f(time, opacity, refraction, 0.0F);
                  Vector3f offset = new Vector3f(main.field_1482, main.field_1481, 0.0F);
                  GpuBufferSlice uniforms = RenderSystem.getDynamicUniforms().method_71106(RenderSystem.getModelViewMatrix(), color, offset, new Matrix4f());
                  class_12137 sampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
                  GpuTextureView colorView = main.method_71639();
                  class_9801 var15 = built;

                  try {
                     GpuBuffer vbo = PIPELINE.getVertexFormat().uploadImmediateVertexBuffer(built.method_60818());
                     class_5590 sib = RenderSystem.getSequentialBuffer(built.method_60822().comp_752());
                     GpuBuffer ibo = sib.method_68274(built.method_60822().comp_751());
                     class_5595 it = sib.method_31924();
                     RenderPass pass = device.createCommandEncoder()
                        .createRenderPass(() -> "AuraLiquidGlass", colorView, OptionalInt.empty(), null, OptionalDouble.empty());

                     try {
                        pass.setPipeline(PIPELINE);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms", uniforms);
                        pass.bindTexture("Sampler0", sceneView, sampler);
                        pass.setVertexBuffer(0, vbo);
                        pass.setIndexBuffer(ibo, it);
                        pass.drawIndexed(0, 0, built.method_60822().comp_751(), 1);
                     } catch (Throwable var25) {
                        if (pass != null) {
                           try {
                              pass.close();
                           } catch (Throwable var24) {
                              var25.addSuppressed(var24);
                           }
                        }

                        throw var25;
                     }

                     if (pass != null) {
                        pass.close();
                     }
                  } catch (Throwable var26) {
                     if (built != null) {
                        try {
                           var15.close();
                        } catch (Throwable var23) {
                           var26.addSuppressed(var23);
                        }
                     }

                     throw var26;
                  }

                  if (built != null) {
                     built.close();
                  }
               }
            }
         }
      }
   }

   private static void vtx(class_287 bb, float x, float y, float u, float v) {
      bb.method_22912(x, y, 0.0F).method_22913(u, v);
   }
}
