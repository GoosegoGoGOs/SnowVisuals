package com.example.snowvisuals.client.gui.font;

import com.example.snowvisuals.client.gui.font.icon.TtfIconFonts;
import com.example.snowvisuals.util.language.LanguageManager;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

public class FontManager {
   public static CustomFontRenderer customFontRenderer;
   private static boolean useCustomFont = true;

   public static void init() {
      customFontRenderer = new CustomFontRenderer();
      TtfIconFonts.init();
   }

   public static void setCustomFont(boolean use) {
      useCustomFont = use;
   }

   public static boolean isUsingCustomFont() {
      return useCustomFont && customFontRenderer != null && customFontRenderer.isAvailable();
   }

   public static class_327 getFontRenderer() {
      return class_310.method_1551().field_1772;
   }

   private static String cleanText(String text) {
      return text == null ? "" : LanguageManager.repairIrcMojibake(text);
   }

   public static void drawCustomText(class_332 context, String text, float x, float y, int color) {
      drawCustomText(context, text, x, y, color, false);
   }

   public static void drawCustomText(class_332 context, String text, float x, float y, int color, boolean shadow) {
      text = cleanText(text);
      if (isUsingCustomFont()) {
         customFontRenderer.drawString(context, text, x, y, color, shadow);
      } else {
         context.method_51433(getFontRenderer(), text, (int)x, (int)y, color, shadow);
      }
   }

   public static void drawCustomTextScaled(class_332 context, String text, float x, float y, int color, boolean shadow, float scale) {
      text = cleanText(text);
      if (isUsingCustomFont()) {
         customFontRenderer.drawString(context, text, x, y, color, shadow, scale);
      } else {
         context.method_51448().pushMatrix();

         try {
            context.method_51448().translate(x, y);
            context.method_51448().scale(scale / 0.25F, scale / 0.25F);
            context.method_51433(getFontRenderer(), text, 0, 0, color, shadow);
         } finally {
            context.method_51448().popMatrix();
         }
      }
   }

   public static void drawCustomTextVerticalGradient(class_332 context, String text, float x, float y, int topColor, int bottomColor, boolean shadow) {
      drawCustomTextVerticalGradientScaled(context, text, x, y, topColor, bottomColor, shadow, 0.25F);
   }

   public static void drawCustomTextVerticalGradientScaled(
      class_332 context, String text, float x, float y, int topColor, int bottomColor, boolean shadow, float scale
   ) {
      text = cleanText(text);
      if (isUsingCustomFont()) {
         customFontRenderer.drawStringGradient(context, text, x, y, topColor, bottomColor, shadow, scale);
      } else {
         drawCustomTextScaled(context, text, x, y, topColor, shadow, scale);
      }
   }

   public static int getWidth(String text) {
      text = cleanText(text);
      return isUsingCustomFont() ? customFontRenderer.getWidth(text) : getFontRenderer().method_1727(text);
   }

   public static int getHeight() {
      return isUsingCustomFont() ? customFontRenderer.getHeight() : 9;
   }

   public static float getScaledTextWidth(String text, float scale) {
      return getWidth(text) * (scale / 0.25F);
   }

   public static float getScaledTextHeight(float scale) {
      return getHeight() * (scale / 0.25F);
   }

   public static void drawCenteredText(class_332 context, String text, float x, float y, int color) {
      float width = getWidth(text);
      drawCustomText(context, text, x - width / 2.0F, y, color);
   }
}
