package com.example.snowvisuals.client.gui.font.icon;

import com.example.snowvisuals.util.render.RenderUtil;
import net.minecraft.class_4587;

public final class TtfWorldIcon {
   private TtfWorldIcon() {
   }

   public static void drawIconChar(class_4587 matrices, char ch, int r, int g, int b, int a, float targetWidth) {
      if (TtfIconFonts.hasIcons()) {
         HelsingStyleTtfFont font = TtfIconFonts.icons(72);
         if (font != null) {
            float fullW = font.getStringWidth(String.valueOf(ch)) * 2.0F;
            if (!(fullW <= 0.0F)) {
               float scale = targetWidth / fullW;
               int argb = a << 24 | r << 16 | g << 8 | b;
               matrices.method_22903();

               try {
                  matrices.method_22905(scale, scale, 1.0F);
                  RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  font.drawVerticallyCenteredString(matrices, String.valueOf(ch), 0.0, 0.0, argb);
               } finally {
                  matrices.method_22909();
               }
            }
         }
      }
   }
}
