package com.example.snowvisuals.util.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.class_5590;
import com.mojang.blaze3d.textures.FilterMode;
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
import net.minecraft.class_4184;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ImpactLensRenderer {
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_60125})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/impact_lens"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/impact_lens"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/impact_lens"))
      .withSampler("Sampler0")
      .withVertexFormat(class_290.field_1585, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(false)
      .build();

   private ImpactLensRenderer() {
   }

   public static void render(
      Matrix4f modelView, class_4184 camera, class_243 center, float radius, float progress, float strength, float fade, float spin, int color
   ) {
      if (camera != null) {
         Quaternionf rotation = new Quaternionf(camera.method_23767());
         Vector3f right = rotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
         Vector3f up = rotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));
         renderOriented(modelView, camera, center, radius, progress, strength, fade, spin, color, right, up);
      }
   }

   public static void renderHorizontal(
      Matrix4f modelView, class_4184 camera, class_243 center, float radius, float progress, float strength, float fade, float spin, int color
   ) {
      renderOriented(modelView, camera, center, radius, progress, strength, fade, spin, color, new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.0F, 1.0F));
   }

   private static void renderOriented(
      Matrix4f modelView,
      class_4184 camera,
      class_243 center,
      float radius,
      float progress,
      float strength,
      float fade,
      float spin,
      int color,
      Vector3f right,
      Vector3f up
   ) {
      if (modelView != null && camera != null && center != null && !(radius <= 0.01F) && !(fade <= 0.003F)) {
         GpuDevice device = RenderSystem.tryGetDevice();
         if (device != null) {
            class_310 mc = class_310.method_1551();
            class_276 main = mc.method_1522();
            if (main != null && main.method_71639() != null) {
               GpuTextureView sceneView = StableWorldFrameCapture.colorView();
               if (sceneView != null && StableWorldFrameCapture.width() == main.field_1482 && StableWorldFrameCapture.height() == main.field_1481) {
                  CommandEncoder encoder = device.createCommandEncoder();
                  class_243 relative = center.method_1020(camera.method_71156());
                  class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1585);
                  vertex(builder, modelView, relative, right, up, -radius, -radius, 0.0F, 0.0F);
                  vertex(builder, modelView, relative, right, up, radius, -radius, 1.0F, 0.0F);
                  vertex(builder, modelView, relative, right, up, radius, radius, 1.0F, 1.0F);
                  vertex(builder, modelView, relative, right, up, -radius, -radius, 0.0F, 0.0F);
                  vertex(builder, modelView, relative, right, up, radius, radius, 1.0F, 1.0F);
                  vertex(builder, modelView, relative, right, up, -radius, radius, 0.0F, 1.0F);
                  class_9801 built = builder.method_60794();
                  if (built != null) {
                     Matrix4f textureMatrix = new Matrix4f(
                        progress,
                        strength,
                        fade,
                        spin,
                        (color >> 16 & 0xFF) / 255.0F,
                        (color >> 8 & 0xFF) / 255.0F,
                        (color & 0xFF) / 255.0F,
                        (color >>> 24 & 0xFF) / 255.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        1.0F
                     );
                     GpuBufferSlice uniforms = RenderSystem.getDynamicUniforms()
                        .method_71106(RenderSystem.getModelViewMatrix(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), textureMatrix);
                     class_12137 sampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
                     GpuTextureView colorView = main.method_71639();
                     GpuTextureView depthView = main.field_1478 ? main.method_71640() : null;
                     class_9801 var24 = built;

                     try {
                        GpuBuffer vertexBuffer = PIPELINE.getVertexFormat().uploadImmediateVertexBuffer(built.method_60818());
                        class_5590 sequential = RenderSystem.getSequentialBuffer(built.method_60822().comp_752());
                        GpuBuffer indexBuffer = sequential.method_68274(built.method_60822().comp_751());
                        class_5595 indexType = sequential.method_31924();
                        RenderPass pass = encoder.createRenderPass(() -> "AuraImpactLens", colorView, OptionalInt.empty(), depthView, OptionalDouble.empty());

                        try {
                           pass.setPipeline(PIPELINE);
                           RenderSystem.bindDefaultUniforms(pass);
                           pass.setUniform("DynamicTransforms", uniforms);
                           pass.bindTexture("Sampler0", sceneView, sampler);
                           pass.setVertexBuffer(0, vertexBuffer);
                           pass.setIndexBuffer(indexBuffer, indexType);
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

   private static void vertex(class_287 builder, Matrix4f modelView, class_243 center, Vector3f right, Vector3f up, float x, float y, float u, float v) {
      Vector3f position = new Vector3f(
         (float)center.field_1352 + right.x * x + up.x * y,
         (float)center.field_1351 + right.y * x + up.y * y,
         (float)center.field_1350 + right.z * x + up.z * y
      );
      modelView.transformPosition(position);
      builder.method_22912(position.x, position.y, position.z).method_22913(u, v);
   }
}
