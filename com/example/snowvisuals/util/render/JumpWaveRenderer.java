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
import net.minecraft.class_243;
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

public final class JumpWaveRenderer {
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_60125})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/jump_wave"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/jump_wave"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/jump_wave"))
      .withSampler("Sampler0")
      .withVertexFormat(class_290.field_1585, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   private static class_6367 sceneCopy;

   private JumpWaveRenderer() {
   }

   public static void render(
      Matrix4f modelView, class_243 cam, class_243 center, float maxRadius, float ringProgress, float strength, float fade, int crestColor
   ) {
      renderInternal(modelView, cam, center, maxRadius, ringProgress, strength, fade, crestColor, null, 0, 0.0F, 0);
   }

   public static void renderAmbience(
      Matrix4f modelView, class_243 cam, class_243 center, float maxRadius, float ringProgress, float fade, float speed, String effect, int tintColor
   ) {
      if (modelView != null && cam != null && center != null && !(maxRadius <= 0.001F) && !(fade <= 0.003F)) {
         float ringRadius = maxRadius * Math.max(0.025F, ringProgress);
         float innerRadius = ringRadius * 0.9F;
         float outerRadius = ringRadius * 1.34F;
         int segments = 64;
         float[] vertices = new float[2304];
         double cx = center.field_1352 - cam.field_1352;
         double cy = center.field_1351 - cam.field_1351 + 0.035;
         double cz = center.field_1350 - cam.field_1350;
         int offset = 0;

         for (int i = 0; i < 64; i++) {
            float a0 = (float)((Math.PI * 2) * i / 64.0);
            float a1 = (float)((Math.PI * 2) * (i + 1) / 64.0);
            offset = shaderVertex(
               vertices,
               offset,
               cx + Math.cos(a0) * innerRadius,
               cy,
               cz + Math.sin(a0) * innerRadius,
               0.5F + (float)Math.cos(a0) * (innerRadius / outerRadius) * 0.5F,
               0.5F + (float)Math.sin(a0) * (innerRadius / outerRadius) * 0.5F
            );
            offset = shaderVertex(
               vertices,
               offset,
               cx + Math.cos(a0) * outerRadius,
               cy,
               cz + Math.sin(a0) * outerRadius,
               0.5F + (float)Math.cos(a0) * 0.5F,
               0.5F + (float)Math.sin(a0) * 0.5F
            );
            offset = shaderVertex(
               vertices,
               offset,
               cx + Math.cos(a1) * outerRadius,
               cy,
               cz + Math.sin(a1) * outerRadius,
               0.5F + (float)Math.cos(a1) * 0.5F,
               0.5F + (float)Math.sin(a1) * 0.5F
            );
            offset = shaderVertex(
               vertices,
               offset,
               cx + Math.cos(a0) * innerRadius,
               cy,
               cz + Math.sin(a0) * innerRadius,
               0.5F + (float)Math.cos(a0) * (innerRadius / outerRadius) * 0.5F,
               0.5F + (float)Math.sin(a0) * (innerRadius / outerRadius) * 0.5F
            );
            offset = shaderVertex(
               vertices,
               offset,
               cx + Math.cos(a1) * outerRadius,
               cy,
               cz + Math.sin(a1) * outerRadius,
               0.5F + (float)Math.cos(a1) * 0.5F,
               0.5F + (float)Math.sin(a1) * 0.5F
            );
            offset = shaderVertex(
               vertices,
               offset,
               cx + Math.cos(a1) * innerRadius,
               cy,
               cz + Math.sin(a1) * innerRadius,
               0.5F + (float)Math.cos(a1) * (innerRadius / outerRadius) * 0.5F,
               0.5F + (float)Math.sin(a1) * (innerRadius / outerRadius) * 0.5F
            );
         }

         float seed = (float)Math.abs(Math.sin(center.field_1352 * 0.173 + center.field_1351 * 0.317 + center.field_1350 * 0.619));
         BlockOutlineShaderUtil.renderRing(vertices, 4, modelView, Math.min(1.0F, fade * 0.82F), effect, speed, seed, tintColor & 16777215);
      }
   }

   private static int shaderVertex(float[] out, int offset, double x, double y, double z, float u, float v) {
      out[offset++] = (float)x;
      out[offset++] = (float)y;
      out[offset++] = (float)z;
      out[offset++] = u;
      out[offset++] = 0.0F;
      out[offset++] = v;
      return offset;
   }

   public static void renderTerrain(
      Matrix4f modelView,
      class_243 cam,
      class_243 center,
      float maxRadius,
      float ringProgress,
      float strength,
      float fade,
      int crestColor,
      float[] terrainVertices
   ) {
      if (terrainVertices != null && terrainVertices.length >= 30) {
         renderInternal(modelView, cam, center, maxRadius, ringProgress, strength, fade, crestColor, terrainVertices, 0, 0.0F, 0);
      }
   }

   private static void renderInternal(
      Matrix4f modelView,
      class_243 cam,
      class_243 center,
      float maxRadius,
      float ringProgress,
      float strength,
      float fade,
      int crestColor,
      float[] terrainVertices,
      int mode,
      float time,
      int effect
   ) {
      if (modelView != null && !(maxRadius <= 0.001F) && !(fade <= 0.003F)) {
         GpuDevice device = RenderSystem.tryGetDevice();
         if (device != null) {
            class_310 mc = class_310.method_1551();
            class_276 main = mc.method_1522();
            if (main != null && main.method_30277() != null && main.method_71639() != null) {
               if (sceneCopy == null || sceneCopy.field_1482 != main.field_1482 || sceneCopy.field_1481 != main.field_1481) {
                  if (sceneCopy != null) {
                     sceneCopy.method_1238();
                  }

                  sceneCopy = new class_6367("snowvisuals-jumpwave-scene", main.field_1482, main.field_1481, false);
               }

               GpuTexture sceneTex = sceneCopy.method_30277();
               GpuTextureView sceneView = sceneCopy.method_71639();
               if (sceneTex != null && sceneView != null) {
                  FramebufferBlitter.blit(main.method_71639(), sceneView);
                  class_287 bb = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1585);
                  if (terrainVertices == null) {
                     double cx = center.field_1352 - cam.field_1352;
                     double cy = center.field_1351 - cam.field_1351 + 0.03;
                     double cz = center.field_1350 - cam.field_1350;
                     vtx(bb, modelView, cx + maxRadius, cy, cz + maxRadius, 1.0F, 1.0F);
                     vtx(bb, modelView, cx + maxRadius, cy, cz - maxRadius, 1.0F, 0.0F);
                     vtx(bb, modelView, cx - maxRadius, cy, cz - maxRadius, 0.0F, 0.0F);
                     vtx(bb, modelView, cx + maxRadius, cy, cz + maxRadius, 1.0F, 1.0F);
                     vtx(bb, modelView, cx - maxRadius, cy, cz - maxRadius, 0.0F, 0.0F);
                     vtx(bb, modelView, cx - maxRadius, cy, cz + maxRadius, 0.0F, 1.0F);
                  } else {
                     for (int i = 0; i + 4 < terrainVertices.length; i += 5) {
                        vtx(
                           bb,
                           modelView,
                           terrainVertices[i] - cam.field_1352,
                           terrainVertices[i + 1] - cam.field_1351,
                           terrainVertices[i + 2] - cam.field_1350,
                           terrainVertices[i + 3],
                           terrainVertices[i + 4]
                        );
                     }
                  }

                  class_9801 built = bb.method_60794();
                  if (built != null) {
                     Matrix4f texMat = new Matrix4f(
                        ringProgress,
                        strength,
                        fade,
                        mode,
                        (crestColor >> 16 & 0xFF) / 255.0F,
                        (crestColor >> 8 & 0xFF) / 255.0F,
                        (crestColor & 0xFF) / 255.0F,
                        (crestColor >>> 24 & 0xFF) / 255.0F,
                        time,
                        effect,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        1.0F
                     );
                     GpuBufferSlice uniforms = RenderSystem.getDynamicUniforms()
                        .method_71106(RenderSystem.getModelViewMatrix(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), texMat);
                     class_12137 sampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
                     GpuTextureView colorView = main.method_71639();
                     GpuTextureView depthView = main.field_1478 ? main.method_71640() : null;
                     class_9801 var24 = built;

                     try {
                        GpuBuffer vbo = PIPELINE.getVertexFormat().uploadImmediateVertexBuffer(built.method_60818());
                        class_5590 sib = RenderSystem.getSequentialBuffer(built.method_60822().comp_752());
                        GpuBuffer ibo = sib.method_68274(built.method_60822().comp_751());
                        class_5595 it = sib.method_31924();
                        RenderPass pass = device.createCommandEncoder()
                           .createRenderPass(() -> "AuraJumpWave", colorView, OptionalInt.empty(), depthView, OptionalDouble.empty());

                        try {
                           pass.setPipeline(PIPELINE);
                           RenderSystem.bindDefaultUniforms(pass);
                           pass.setUniform("DynamicTransforms", uniforms);
                           pass.bindTexture("Sampler0", sceneView, sampler);
                           pass.setVertexBuffer(0, vbo);
                           pass.setIndexBuffer(ibo, it);
                           pass.drawIndexed(0, 0, built.method_60822().comp_751(), 1);
                        } catch (Throwable var34) {
                           if (pass != null) {
                              try {
                                 pass.close();
                              } catch (Throwable var33) {
                                 var34.addSuppressed(var33);
                              }
                           }

                           throw var34;
                        }

                        if (pass != null) {
                           pass.close();
                        }
                     } catch (Throwable var35) {
                        if (built != null) {
                           try {
                              var24.close();
                           } catch (Throwable var32) {
                              var35.addSuppressed(var32);
                           }
                        }

                        throw var35;
                     }

                     if (built != null) {
                        built.close();
                     }
                  }
               }
            }
         }
      }
   }

   private static void vtx(class_287 bb, Matrix4f mv, double x, double y, double z, float u, float v) {
      Vector3f p = new Vector3f((float)x, (float)y, (float)z);
      mv.transformPosition(p);
      bb.method_22912(p.x, p.y, p.z).method_22913(u, v);
   }
}
