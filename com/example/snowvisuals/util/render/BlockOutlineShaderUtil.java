package com.example.snowvisuals.util.render;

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
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class BlockOutlineShaderUtil {
   private static final int SHADER_WAVES = 0;
   private static final int SHADER_PLASMA = 1;
   private static final int SHADER_WATER = 2;
   private static final int SHADER_DARK = 3;
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_60125})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/block_shader"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/block_shader"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/block_shader"))
      .withVertexFormat(class_290.field_1585, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   private static final RenderPipeline PIPELINE_3D = RenderPipeline.builder(new Snippet[]{class_10799.field_60125})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/block_shader_3d"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/block_shader"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/block_shader"))
      .withVertexFormat(class_290.field_1585, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   private static final long startedAt = System.currentTimeMillis();
   private static final int SHADER_STAR = 4;
   private static final int SHADER_SUN = 21;
   private static final int SHADER_COMET = 22;
   private static final String[] SKY_MODES = new String[]{
      "WebShader",
      "Aurora",
      "Pulse",
      "Neon",
      "Smoke",
      "Ripple",
      "Crystal",
      "Plasma2",
      "Nebula",
      "Galaxy",
      "Ocean",
      "Sunset",
      "Cloud",
      "Shimmer",
      "Prism",
      "Radiance"
   };

   private BlockOutlineShaderUtil() {
   }

   public static void render(float[] vertices, int drawMode, Matrix4f modelView, float opacity, float lineWidth, String shaderName, float speed) {
      render(vertices, drawMode, modelView, opacity, lineWidth, shaderName, speed, Float.NaN, 16777215);
   }

   public static void render(float[] vertices, int drawMode, Matrix4f modelView, float opacity, float lineWidth, String shaderName, float speed, float seed) {
      render(vertices, drawMode, modelView, opacity, lineWidth, shaderName, speed, seed, 16777215);
   }

   public static void render(
      float[] vertices, int drawMode, Matrix4f modelView, float opacity, float lineWidth, String shaderName, float speed, float seed, int tintRgb
   ) {
      render(vertices, drawMode, modelView, opacity, lineWidth, shaderName, speed, seed, tintRgb, false);
   }

   public static void render(
      float[] vertices,
      int drawMode,
      Matrix4f modelView,
      float opacity,
      float lineWidth,
      String shaderName,
      float speed,
      float seed,
      int tintRgb,
      boolean threeD
   ) {
      renderInternal(vertices, drawMode, modelView, opacity, lineWidth, shaderName, speed, seed, tintRgb, threeD, false);
   }

   public static void renderRing(float[] vertices, int drawMode, Matrix4f modelView, float opacity, String shaderName, float speed, float seed, int tintRgb) {
      renderInternal(vertices, drawMode, modelView, opacity, 1.0F, shaderName, speed, seed, tintRgb, false, true);
   }

   private static void renderInternal(
      float[] vertices,
      int drawMode,
      Matrix4f modelView,
      float opacity,
      float lineWidth,
      String shaderName,
      float speed,
      float seed,
      int tintRgb,
      boolean threeD,
      boolean ringMask
   ) {
      if (vertices != null && vertices.length >= 18 && modelView != null && RenderSystem.tryGetDevice() != null) {
         class_310 mc = class_310.method_1551();
         class_276 framebuffer = mc.method_1522();
         if (framebuffer != null) {
            GpuTextureView colorView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.method_71639();
            if (colorView != null) {
               GpuTextureView depthView = framebuffer.field_1478
                  ? (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : framebuffer.method_71640())
                  : null;
               int type = resolveShader(shaderName);
               int vertexCount = vertices.length / 6;
               class_287 bb = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1585);
               Vector3f tmp = new Vector3f();

               for (int i = 0; i < vertexCount; i++) {
                  int o = i * 6;
                  tmp.set(vertices[o], vertices[o + 1], vertices[o + 2]);
                  modelView.transformPosition(tmp);
                  float lx = vertices[o + 3];
                  float ly = vertices[o + 4];
                  float lz = vertices[o + 5];
                  bb.method_22912(tmp.x, tmp.y, tmp.z).method_22913(lx + ly * 0.37F, lz + ly * 0.29F);
               }

               class_9801 built = bb.method_60794();
               if (built != null) {
                  float seedVal = Float.isNaN(seed) ? computeSeed(vertices) : normalizeSeed(seed);
                  float time = (float)(System.currentTimeMillis() - startedAt) / 1000.0F * Math.max(0.01F, speed);
                  float resW = Math.max(1.0F, mc.method_22683().method_4489());
                  float resH = Math.max(1.0F, mc.method_22683().method_4506());
                  float op = Math.max(0.0F, Math.min(1.0F, opacity));
                  float tr = (tintRgb >> 16 & 0xFF) / 255.0F;
                  float tg = (tintRgb >> 8 & 0xFF) / 255.0F;
                  float tb = (tintRgb & 0xFF) / 255.0F;
                  Matrix4f tintMat = new Matrix4f().m00(tr).m01(tg).m02(tb);
                  GpuBufferSlice uniforms = RenderSystem.getDynamicUniforms()
                     .method_71106(
                        RenderSystem.getModelViewMatrix(), new Vector4f(time, op, seedVal, type), new Vector3f(resW, resH, ringMask ? 1.0F : 0.0F), tintMat
                     );
                  class_9801 var30 = built;

                  try {
                     RenderPipeline pipeline = threeD ? PIPELINE_3D : PIPELINE;
                     GpuBuffer vertexBuffer = pipeline.getVertexFormat().uploadImmediateVertexBuffer(built.method_60818());
                     class_5590 shapeIndexBuffer = RenderSystem.getSequentialBuffer(built.method_60822().comp_752());
                     GpuBuffer indexBuffer = shapeIndexBuffer.method_68274(built.method_60822().comp_751());
                     class_5595 indexType = shapeIndexBuffer.method_31924();
                     RenderPass pass = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "AuraBlockShader", colorView, OptionalInt.empty(), depthView, OptionalDouble.empty());

                     try {
                        pass.setPipeline(pipeline);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms", uniforms);
                        pass.setVertexBuffer(0, vertexBuffer);
                        pass.setIndexBuffer(indexBuffer, indexType);
                        pass.drawIndexed(0, 0, built.method_60822().comp_751(), 1);
                     } catch (Throwable var41) {
                        if (pass != null) {
                           try {
                              pass.close();
                           } catch (Throwable var40) {
                              var41.addSuppressed(var40);
                           }
                        }

                        throw var41;
                     }

                     if (pass != null) {
                        pass.close();
                     }
                  } catch (Throwable var42) {
                     if (built != null) {
                        try {
                           var30.close();
                        } catch (Throwable var39) {
                           var42.addSuppressed(var39);
                        }
                     }

                     throw var42;
                  }

                  if (built != null) {
                     built.close();
                  }
               }
            }
         }
      }
   }

   private static int resolveShader(String shaderName) {
      if ("Плазма".equalsIgnoreCase(shaderName)) {
         return 1;
      }

      if ("Вода".equalsIgnoreCase(shaderName)) {
         return 2;
      }

      if ("Тень".equalsIgnoreCase(shaderName)) {
         return 3;
      }

      if ("Звёзды".equalsIgnoreCase(shaderName)) {
         return 4;
      }

      if ("Солнце".equalsIgnoreCase(shaderName)) {
         return 21;
      }

      if ("Комета".equalsIgnoreCase(shaderName)) {
         return 22;
      }

      for (int i = 0; i < SKY_MODES.length; i++) {
         if (SKY_MODES[i].equalsIgnoreCase(shaderName)) {
            return 5 + i;
         }
      }

      return 0;
   }

   private static float computeSeed(float[] vertices) {
      if (vertices != null && vertices.length >= 6) {
         float x = vertices[0];
         float y = vertices[1];
         float z = vertices[2];
         float h = (float)Math.sin(x * 12.9898F + y * 78.233F + z * 37.719F + vertices.length * 0.001F) * 43758.547F;
         return normalizeSeed(h);
      } else {
         return 0.0F;
      }
   }

   private static float normalizeSeed(float value) {
      return !Float.isFinite(value) ? 0.0F : value - (float)Math.floor(value);
   }
}
