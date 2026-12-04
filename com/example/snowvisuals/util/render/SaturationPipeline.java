package com.example.snowvisuals.util.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.class_10789;
import net.minecraft.class_10799;
import net.minecraft.class_12137;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

public final class SaturationPipeline {
   private static final int BUFFER_SIZE = 128;
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_60125})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/saturation"))
      .withVertexShader(class_2960.method_60655("snowvisuals", "core/saturation"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/saturation"))
      .withVertexFormat(class_290.field_60033, class_5596.field_27379)
      .withUniform("SaturationData", class_10789.field_60031)
      .withSampler("Sampler0")
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
   private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
   private static GpuBuffer uniformBuffer;
   private static GpuBuffer dummyVertexBuffer;
   private static ByteBuffer dataBuffer;
   private static GpuTexture sourceTexture;
   private static GpuTextureView sourceTextureView;
   private static int lastWidth;
   private static int lastHeight;
   private static TextureFormat lastFormat;
   private static boolean initialized;

   private SaturationPipeline() {
   }

   private static void init() {
      if (!initialized) {
         dataBuffer = MemoryUtil.memAlloc(128);
         ByteBuffer dummyData = MemoryUtil.memAlloc(4);
         dummyData.putInt(0);
         dummyData.flip();
         dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "snowvisuals:saturation_dummy_vertex", 32, dummyData);
         MemoryUtil.memFree(dummyData);
         initialized = true;
      }
   }

   public static void apply(float saturation, float vibrance, float contrast, float brightness) {
      if (RenderSystem.tryGetDevice() != null) {
         saturation = Math.max(0.0F, Math.min(3.0F, saturation));
         vibrance = Math.max(0.0F, Math.min(1.0F, vibrance));
         contrast = Math.max(0.5F, Math.min(2.0F, contrast));
         brightness = Math.max(0.5F, Math.min(1.5F, brightness));
         if (!(Math.abs(saturation - 1.0F) < 0.001F)
            || !(Math.abs(vibrance) < 0.001F)
            || !(Math.abs(contrast - 1.0F) < 0.001F)
            || !(Math.abs(brightness - 1.0F) < 0.001F)) {
            class_310 client = class_310.method_1551();
            if (client.method_1522() != null && client.method_1522().method_30277() != null) {
               init();
               int fbWidth = client.method_1522().field_1482;
               int fbHeight = client.method_1522().field_1481;
               ensureTexture(fbWidth, fbHeight, client.method_1522().method_30277().getFormat());
               if (sourceTexture != null) {
                  CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                  FramebufferBlitter.blit(encoder, client.method_1522().method_71639(), sourceTextureView);
                  int screenW = client.method_22683().method_4486();
                  int screenH = client.method_22683().method_4502();
                  prepareData(screenW, screenH, saturation, vibrance, contrast, brightness);
                  encoder.writeToBuffer(uniformBuffer.slice(), dataBuffer);
                  class_12137 sampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
                  GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
                     .method_71106(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
                  RenderPass pass = encoder.createRenderPass(
                     () -> "snowvisuals:saturation", client.method_1522().method_71639(), OptionalInt.empty(), null, OptionalDouble.empty()
                  );

                  try {
                     pass.setPipeline(PIPELINE);
                     pass.setVertexBuffer(0, dummyVertexBuffer);
                     pass.bindTexture("Sampler0", sourceTextureView, sampler);
                     RenderSystem.bindDefaultUniforms(pass);
                     pass.setUniform("DynamicTransforms", dynamicTransforms);
                     pass.setUniform("SaturationData", uniformBuffer);
                     pass.draw(0, 6);
                  } catch (Throwable var16) {
                     if (pass != null) {
                        try {
                           pass.close();
                        } catch (Throwable var15) {
                           var16.addSuppressed(var15);
                        }
                     }

                     throw var16;
                  }

                  if (pass != null) {
                     pass.close();
                  }
               }
            }
         }
      }
   }

   private static void prepareData(int screenW, int screenH, float saturation, float vibrance, float contrast, float brightness) {
      Matrix4f ortho = new Matrix4f().setOrtho(0.0F, screenW, screenH, 0.0F, -1000.0F, 1000.0F);
      dataBuffer.clear();
      dataBuffer.putFloat(ortho.m00()).putFloat(ortho.m01()).putFloat(ortho.m02()).putFloat(ortho.m03());
      dataBuffer.putFloat(ortho.m10()).putFloat(ortho.m11()).putFloat(ortho.m12()).putFloat(ortho.m13());
      dataBuffer.putFloat(ortho.m20()).putFloat(ortho.m21()).putFloat(ortho.m22()).putFloat(ortho.m23());
      dataBuffer.putFloat(ortho.m30()).putFloat(ortho.m31()).putFloat(ortho.m32()).putFloat(ortho.m33());
      dataBuffer.putFloat(screenW).putFloat(screenH).putFloat(0.0F).putFloat(0.0F);
      dataBuffer.putFloat(saturation).putFloat(vibrance).putFloat(contrast).putFloat(brightness);
      dataBuffer.flip();
      ensureBuffer();
   }

   private static void ensureTexture(int fbWidth, int fbHeight, TextureFormat format) {
      if (sourceTexture == null || fbWidth != lastWidth || fbHeight != lastHeight || format != lastFormat) {
         if (sourceTextureView != null) {
            sourceTextureView.close();
            sourceTextureView = null;
         }

         if (sourceTexture != null) {
            sourceTexture.close();
            sourceTexture = null;
         }

         sourceTexture = RenderSystem.getDevice().createTexture(() -> "snowvisuals:saturation_source", 12, format, fbWidth, fbHeight, 1, 1);
         sourceTextureView = RenderSystem.getDevice().createTextureView(sourceTexture);
         lastWidth = fbWidth;
         lastHeight = fbHeight;
         lastFormat = format;
      }
   }

   private static void ensureBuffer() {
      int size = dataBuffer.remaining();
      if (uniformBuffer == null || uniformBuffer.size() < size) {
         if (uniformBuffer != null) {
            uniformBuffer.close();
         }

         uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "snowvisuals:saturation_uniform", 136, size);
      }
   }

   public static void shutdown() {
      if (uniformBuffer != null) {
         uniformBuffer.close();
         uniformBuffer = null;
      }

      if (dummyVertexBuffer != null) {
         dummyVertexBuffer.close();
         dummyVertexBuffer = null;
      }

      if (dataBuffer != null) {
         MemoryUtil.memFree(dataBuffer);
         dataBuffer = null;
      }

      if (sourceTextureView != null) {
         sourceTextureView.close();
         sourceTextureView = null;
      }

      if (sourceTexture != null) {
         sourceTexture.close();
         sourceTexture = null;
      }

      initialized = false;
      lastWidth = 0;
      lastHeight = 0;
      lastFormat = null;
   }
}
