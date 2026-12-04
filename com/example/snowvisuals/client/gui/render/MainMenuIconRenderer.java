package com.example.snowvisuals.client.gui.render;

import com.example.snowvisuals.util.render.RenderUtil;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_1011.class_1012;

public final class MainMenuIconRenderer {
   private static final Map<String, class_2960> CACHE = new HashMap<>();

   private MainMenuIconRenderer() {
   }

   public static void draw(class_332 context, class_2960 source, float x, float y, float size) {
      float rx = Math.round(x);
      float ry = Math.round(y);
      int textureSize = Math.max(16, Math.round(size));
      class_2960 texture = CACHE.computeIfAbsent(source.toString() + ":" + textureSize, key -> createTexture(source, textureSize));
      RenderUtil.drawTexture(context, texture, rx, ry, textureSize, textureSize, 0.0F, 0.0F, textureSize, textureSize, textureSize, textureSize, false);
   }

   private static class_2960 createTexture(class_2960 source, int size) {
      class_2960 id = class_2960.method_60655(
         "snowvisuals", "generated/main_menu_icon/" + source.method_12832().replace('/', '_').replace('.', '_') + "_" + size
      );

      try (InputStream stream = class_310.method_1551().method_1478().open(source)) {
         BufferedImage input = ImageIO.read(stream);
         BufferedImage output = new BufferedImage(size, size, 2);
         Graphics2D graphics = output.createGraphics();

         try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
            graphics.drawImage(input, 0, 0, size, size, null);
         } finally {
            graphics.dispose();
         }

         class_1011 image = new class_1011(class_1012.field_4997, size, size, false);

         for (int texture = 0; texture < size; texture++) {
            for (int px = 0; px < size; px++) {
               image.method_61941(px, texture, output.getRGB(px, texture));
            }
         }

         class_1043 texture = new class_1043(() -> "auravisual", image);
         class_310.method_1551().method_1531().method_4616(id, texture);
         texture.method_4524();
         return id;
      } catch (Exception var17) {
         return source;
      }
   }
}
