package com.example.snowvisuals.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.class_276;
import net.minecraft.class_310;

public final class StableWorldFrameCapture {
   private static GpuTexture colorTexture;
   private static GpuTextureView colorView;
   private static int width = -1;
   private static int height = -1;
   private static TextureFormat colorFormat;
   private static boolean populated;

   private StableWorldFrameCapture() {
   }

   public static void captureCleanWorld() {
      class_276 framebuffer = class_310.method_1551().method_1522();
      if (usable(framebuffer) && RenderSystem.tryGetDevice() != null) {
         try {
            ensureTexture(framebuffer);
            FramebufferBlitter.blit(framebuffer.method_71639(), colorView);
            populated = true;
         } catch (Throwable var2) {
            populated = false;
         }
      } else {
         populated = false;
      }
   }

   public static GpuTextureView colorView() {
      return populated ? colorView : null;
   }

   public static int width() {
      return width;
   }

   public static int height() {
      return height;
   }

   private static void ensureTexture(class_276 framebuffer) {
      TextureFormat nextFormat = framebuffer.method_30277().getFormat();
      if (colorTexture == null || width != framebuffer.field_1482 || height != framebuffer.field_1481 || colorFormat != nextFormat) {
         closeTexture();
         width = framebuffer.field_1482;
         height = framebuffer.field_1481;
         colorFormat = nextFormat;
         colorTexture = RenderSystem.getDevice().createTexture(() -> "snowvisuals:stable_world_color", 12, colorFormat, width, height, 1, 1);
         colorView = RenderSystem.getDevice().createTextureView(colorTexture);
      }
   }

   private static boolean usable(class_276 framebuffer) {
      return framebuffer != null
         && framebuffer.method_30277() != null
         && framebuffer.method_71639() != null
         && framebuffer.field_1482 > 0
         && framebuffer.field_1481 > 0;
   }

   private static void closeTexture() {
      if (colorView != null) {
         colorView.close();
         colorView = null;
      }

      if (colorTexture != null) {
         colorTexture.close();
         colorTexture = null;
      }

      populated = false;
      width = -1;
      height = -1;
      colorFormat = null;
   }
}
