package com.example.snowvisuals.util.render;

import com.example.snowvisuals.compat.ProjectionHolder;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.class_5590;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.class_5595;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.class_10799;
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

public final class AmbienceRenderer {
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_60125})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/ambience"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/ambience"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/ambience"))
      .withVertexFormat(class_290.field_1592, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   private static final long startedAt = System.currentTimeMillis();

   private AmbienceRenderer() {
   }

   public static void render(int type, float opacity, float speed, float scale, float seed) {
      if (RenderSystem.tryGetDevice() != null) {
         class_310 mc = class_310.method_1551();
         class_276 framebuffer = mc.method_1522();
         if (framebuffer != null) {
            GpuTextureView colorView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.method_71639();
            if (colorView != null) {
               GpuTextureView depthView = framebuffer.field_1478
                  ? (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : framebuffer.method_71640())
                  : null;
               if (depthView != null) {
                  class_287 bb = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1592);
                  bb.method_22912(-1.0F, -1.0F, 0.0F);
                  bb.method_22912(1.0F, -1.0F, 0.0F);
                  bb.method_22912(1.0F, 1.0F, 0.0F);
                  bb.method_22912(-1.0F, -1.0F, 0.0F);
                  bb.method_22912(1.0F, 1.0F, 0.0F);
                  bb.method_22912(-1.0F, 1.0F, 0.0F);
                  class_9801 built = bb.method_60794();
                  if (built != null) {
                     float time = (float)(System.currentTimeMillis() - startedAt) / 1000.0F * Math.max(0.01F, speed);
                     float resW = Math.max(1.0F, mc.method_22683().method_4489());
                     float resH = Math.max(1.0F, mc.method_22683().method_4506());
                     float op = Math.max(0.0F, Math.min(1.0F, opacity));
                     Matrix4f basis = new Matrix4f();
                     Matrix4f proj = ProjectionHolder.lastProjectionMatrix;
                     class_4184 cam = mc.field_1773.method_19418();
                     if (proj != null && cam != null) {
                        Quaternionf rot = new Quaternionf(cam.method_23767());
                        Vector3f fwd = rot.transform(new Vector3f(0.0F, 0.0F, -1.0F));
                        Vector3f up = rot.transform(new Vector3f(0.0F, 1.0F, 0.0F));
                        Vector3f rgt = rot.transform(new Vector3f(1.0F, 0.0F, 0.0F));
                        float thx = 1.0F / proj.m00();
                        float thy = 1.0F / proj.m11();
                        basis = new Matrix4f(rgt.x, rgt.y, rgt.z, thx, up.x, up.y, up.z, thy, fwd.x, fwd.y, fwd.z, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);
                     }

                     GpuBufferSlice uniforms = RenderSystem.getDynamicUniforms()
                        .method_71106(new Matrix4f(), new Vector4f(time, op, seed, type), new Vector3f(resW, resH, Math.max(0.5F, scale)), basis);
                     class_9801 var32 = built;

                     try {
                        GpuBuffer vertexBuffer = PIPELINE.getVertexFormat().uploadImmediateVertexBuffer(built.method_60818());
                        class_5590 shapeIndexBuffer = RenderSystem.getSequentialBuffer(built.method_60822().comp_752());
                        GpuBuffer indexBuffer = shapeIndexBuffer.method_68274(built.method_60822().comp_751());
                        class_5595 indexType = shapeIndexBuffer.method_31924();
                        RenderPass pass = RenderSystem.getDevice()
                           .createCommandEncoder()
                           .createRenderPass(() -> "AuraAmbience", colorView, OptionalInt.empty(), depthView, OptionalDouble.empty());

                        try {
                           pass.setPipeline(PIPELINE);
                           RenderSystem.bindDefaultUniforms(pass);
                           pass.setUniform("DynamicTransforms", uniforms);
                           pass.setVertexBuffer(0, vertexBuffer);
                           pass.setIndexBuffer(indexBuffer, indexType);
                           pass.drawIndexed(0, 0, built.method_60822().comp_751(), 1);
                        } catch (Throwable var29) {
                           if (pass != null) {
                              try {
                                 pass.close();
                              } catch (Throwable var28) {
                                 var29.addSuppressed(var28);
                              }
                           }

                           throw var29;
                        }

                        if (pass != null) {
                           pass.close();
                        }
                     } catch (Throwable var30) {
                        if (built != null) {
                           try {
                              var32.close();
                           } catch (Throwable var27) {
                              var30.addSuppressed(var27);
                           }
                        }

                        throw var30;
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
}
