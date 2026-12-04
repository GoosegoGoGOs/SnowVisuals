package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ModeSetting;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3532;

public class Cape extends Module {
   public static final class_2960 CAPE_TEXTURE = class_2960.method_60655("snowvisuals", "textures/cape_aura.png");
   private static class_2960 capeTextureWhite;
   private static class_2960 capeTextureGray;
   public final ModeSetting capeColor = new ModeSetting("Цвет", "Черный", "Черный", "Белый", "Серый");
   public final BooleanSetting onlyMe = new BooleanSetting("Только я", true);
   private boolean texturesGenerated = false;

   public Cape() {
      super("Cape", "Плащ с логотипом SnowVisuals", Category.VISUALS);
      this.addSettings(this.capeColor, this.onlyMe);
   }

   public class_2960 getCapeTexture() {
      this.generateColoredTextures();

      return switch (this.capeColor.getValue()) {
         case "Белый" -> capeTextureWhite != null ? capeTextureWhite : CAPE_TEXTURE;
         case "Серый" -> capeTextureGray != null ? capeTextureGray : CAPE_TEXTURE;
         default -> CAPE_TEXTURE;
      };
   }

   private void generateColoredTextures() {
      if (!this.texturesGenerated) {
         this.texturesGenerated = true;

         try {
            class_310 mc = class_310.method_1551();
            Optional resource = mc.method_1478().method_14486(CAPE_TEXTURE);
            if (resource.isEmpty()) {
               return;
            }

            class_1011 original;
            try (InputStream is = ((class_3298)resource.get()).method_14482()) {
               original = class_1011.method_4309(is);
            }

            capeTextureWhite = this.generateColorVariant(original, "cape_aura_white", 255, 255, 255);
            capeTextureGray = this.generateColorVariant(original, "cape_aura_gray", 78, 78, 82);
            original.close();
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   private class_2960 generateColorVariant(class_1011 original, String name, int bgR, int bgG, int bgB) {
      int scale = 4;
      int newW = original.method_4307() * scale;
      int newH = original.method_4323() * scale;
      class_1011 upscaled = new class_1011(newW, newH, true);

      for (int ny = 0; ny < newH; ny++) {
         for (int nx = 0; nx < newW; nx++) {
            float srcX = (nx + 0.5F) * original.method_4307() / newW - 0.5F;
            float srcY = (ny + 0.5F) * original.method_4323() / newH - 0.5F;
            int x0 = class_3532.method_15340((int)Math.floor(srcX), 0, original.method_4307() - 1);
            int y0 = class_3532.method_15340((int)Math.floor(srcY), 0, original.method_4323() - 1);
            int x1 = class_3532.method_15340(x0 + 1, 0, original.method_4307() - 1);
            int y1 = class_3532.method_15340(y0 + 1, 0, original.method_4323() - 1);
            float fx = srcX - (float)Math.floor(srcX);
            float fy = srcY - (float)Math.floor(srcY);
            int c00 = original.method_61940(x0, y0);
            int c10 = original.method_61940(x1, y0);
            int c01 = original.method_61940(x0, y1);
            int c11 = original.method_61940(x1, y1);
            int pixel = bilinearBlend(c00, c10, c01, c11, fx, fy);
            int a = pixel >> 24 & 0xFF;
            int r = pixel >> 16 & 0xFF;
            int g = pixel >> 8 & 0xFF;
            int b = pixel & 0xFF;
            float brightness = (r + g + b) / 765.0F;
            float blend = 1.0F - class_3532.method_15363(brightness / 0.3F, 0.0F, 1.0F);
            if (a > 10 && blend > 0.01F) {
               int nr = (int)(r + (bgR - r) * blend);
               int ng = (int)(g + (bgG - g) * blend);
               int nb = (int)(b + (bgB - b) * blend);
               upscaled.method_61941(nx, ny, a << 24 | nr << 16 | ng << 8 | nb);
            } else {
               upscaled.method_61941(nx, ny, pixel);
            }
         }
      }

      class_1043 texture = new class_1043(() -> "auravisual", upscaled);
      class_2960 id = class_2960.method_60655("snowvisuals", name);
      class_310.method_1551().method_1531().method_4616(id, texture);
      return id;
   }

   private static int bilinearBlend(int c00, int c10, int c01, int c11, float fx, float fy) {
      float gx = 1.0F - fx;
      float gy = 1.0F - fy;
      float w00 = gx * gy;
      float w10 = fx * gy;
      float w01 = gx * fy;
      float w11 = fx * fy;
      int a = (int)((c00 >> 24 & 0xFF) * w00 + (c10 >> 24 & 0xFF) * w10 + (c01 >> 24 & 0xFF) * w01 + (c11 >> 24 & 0xFF) * w11);
      int r = (int)((c00 >> 16 & 0xFF) * w00 + (c10 >> 16 & 0xFF) * w10 + (c01 >> 16 & 0xFF) * w01 + (c11 >> 16 & 0xFF) * w11);
      int g = (int)((c00 >> 8 & 0xFF) * w00 + (c10 >> 8 & 0xFF) * w10 + (c01 >> 8 & 0xFF) * w01 + (c11 >> 8 & 0xFF) * w11);
      int b = (int)((c00 & 0xFF) * w00 + (c10 & 0xFF) * w10 + (c01 & 0xFF) * w01 + (c11 & 0xFF) * w11);
      return class_3532.method_15340(a, 0, 255) << 24
         | class_3532.method_15340(r, 0, 255) << 16
         | class_3532.method_15340(g, 0, 255) << 8
         | class_3532.method_15340(b, 0, 255);
   }
}
