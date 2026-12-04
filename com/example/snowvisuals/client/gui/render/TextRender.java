package com.example.snowvisuals.client.gui.render;

import com.example.snowvisuals.SnowVisuals;
import com.example.snowvisuals.compat.Gui;
import com.example.snowvisuals.compat.Gui$Tex;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_332;

public final class TextRender {
   public static final float TRACKING = -0.0246F;
   static final class_2960 ATLAS = class_2960.method_60655("snowvisuals", "fonts/msdf/text.png");
   static final class_2960 LAYOUT = class_2960.method_60655("snowvisuals", "fonts/msdf/text.json");
   static final Map<Integer, TextRender$Glyph> GLYPHS = new HashMap<>();
   static final Map<Integer, Float> KERNING = new HashMap<>();
   static final int WIDTH_CACHE_LIMIT = 2048;
   static final Map<String, Float> WIDTH_CACHE = new TextRender$1(256, 0.75F, true);
   static boolean loaded;
   static int brightTextDepth;

   TextRender() {
   }

   public static void beginBrightText() {
      brightTextDepth++;
   }

   public static void endBrightText() {
      brightTextDepth = Math.max(0, brightTextDepth - 1);
   }

   public static void reload() {
      GLYPHS.clear();
      KERNING.clear();
      WIDTH_CACHE.clear();
      loaded = false;
   }

   public static void draw(class_332 context, String text, float x, float baselineY, float size, int color) {
      ensureLoaded();
      if (text != null && !text.isEmpty() && !(size <= 0.0F)) {
         if (brightTextDepth > 0) {
            color = color & 0xFF000000 | 16777215;
         }

         Gui$Tex batch = Gui.tex(context, ATLAS, Gui.GUI_MSDF, Math.max(4, text.length() * 4));
         List<TextRender$EmojiPlacement> emojiPlacements = null;
         float pen = x;
         int previous = -1;
         boolean any = false;
         int index = 0;

         while (index < text.length()) {
            int code = text.codePointAt(index);
            index += Character.charCount(code);
            if (!EmojiRender.isVariationSelector(code)) {
               if (EmojiRender.contains(code)) {
                  float emojiSize = size * 0.92F;
                  if (emojiPlacements == null) {
                     emojiPlacements = new ArrayList<>(2);
                  }

                  emojiPlacements.add(new TextRender$EmojiPlacement(code, pen, baselineY - size * 0.8F, emojiSize));
                  pen += EmojiRender.advance(size);
                  previous = -1;
               } else {
                  TextRender$Glyph glyph = GLYPHS.get(code);
                  if (glyph == null) {
                     previous = -1;
                  } else {
                     if (previous != -1) {
                        pen += kerning(previous, code) * size;
                     }

                     if (glyph.width > 0.0F) {
                        float x0 = pen + glyph.planeLeft * size;
                        float y0 = baselineY + glyph.planeTop * size;
                        float x1 = pen + glyph.planeRight * size;
                        float y1 = baselineY + glyph.planeBottom * size;
                        batch.vertex(x0, y1, glyph.u0, glyph.v1, color)
                           .vertex(x1, y1, glyph.u1, glyph.v1, color)
                           .vertex(x1, y0, glyph.u1, glyph.v0, color)
                           .vertex(x0, y0, glyph.u0, glyph.v0, color);
                        any = true;
                     }

                     pen += (glyph.advance + -0.0246F) * size;
                     previous = code;
                  }
               }
            }
         }

         if (any) {
            batch.submit(context);
         }

         if (emojiPlacements != null) {
            for (TextRender$EmojiPlacement emoji : emojiPlacements) {
               EmojiRender.draw(context, emoji.codepoint, emoji.x, emoji.y, emoji.size, color);
            }
         }
      }
   }

   public static void drawRainbow(class_332 context, String text, float x, float baselineY, float size, long timeMs, float speed, float hueOffset) {
      ensureLoaded();
      if (text != null && !text.isEmpty() && !(size <= 0.0F)) {
         Gui$Tex batch = Gui.tex(context, ATLAS, Gui.GUI_MSDF, Math.max(4, text.length() * 4));
         List<TextRender$EmojiPlacement> emojiPlacements = null;
         float pen = x;
         int previous = -1;
         boolean any = false;
         int index = 0;
         int character = 0;

         while (index < text.length()) {
            int code = text.codePointAt(index);
            index += Character.charCount(code);
            if (!EmojiRender.isVariationSelector(code)) {
               if (EmojiRender.contains(code)) {
                  float emojiSize = size * 0.92F;
                  if (emojiPlacements == null) {
                     emojiPlacements = new ArrayList<>(2);
                  }

                  emojiPlacements.add(new TextRender$EmojiPlacement(code, pen, baselineY - size * 0.8F, emojiSize));
                  pen += EmojiRender.advance(size);
                  previous = -1;
                  character++;
               } else {
                  TextRender$Glyph glyph = GLYPHS.get(code);
                  if (glyph == null) {
                     previous = -1;
                  } else {
                     if (previous != -1) {
                        pen += kerning(previous, code) * size;
                     }

                     if (glyph.width > 0.0F) {
                        float hue = ((float)timeMs * 0.001F * speed + character * 0.085F + hueOffset) % 1.0F;
                        int color = 0xFF000000 | Color.HSBtoRGB(hue < 0.0F ? hue + 1.0F : hue, 0.72F, 1.0F) & 16777215;
                        float x0 = pen + glyph.planeLeft * size;
                        float y0 = baselineY + glyph.planeTop * size;
                        float x1 = pen + glyph.planeRight * size;
                        float y1 = baselineY + glyph.planeBottom * size;
                        batch.vertex(x0, y1, glyph.u0, glyph.v1, color)
                           .vertex(x1, y1, glyph.u1, glyph.v1, color)
                           .vertex(x1, y0, glyph.u1, glyph.v0, color)
                           .vertex(x0, y0, glyph.u0, glyph.v0, color);
                        any = true;
                     }

                     pen += (glyph.advance + -0.0246F) * size;
                     previous = code;
                     character++;
                  }
               }
            }
         }

         if (any) {
            batch.submit(context);
         }

         if (emojiPlacements != null) {
            for (TextRender$EmojiPlacement emoji : emojiPlacements) {
               EmojiRender.draw(context, emoji.codepoint, emoji.x, emoji.y, emoji.size, -1);
            }
         }
      }
   }

   public static void drawRainbowCentered(class_332 context, String text, float centerX, float baselineY, float size, long timeMs, float speed, float hueOffset) {
      drawRainbow(context, text, centerX - width(text, size) / 2.0F, baselineY, size, timeMs, speed, hueOffset);
   }

   public static int rainbowColor(long timeMs, int offset, float saturation, float brightness) {
      float hue = ((float)timeMs * 0.001F * 0.14F + offset * 0.085F) % 1.0F;
      if (hue < 0.0F) {
         hue++;
      }

      return 0xFF000000 | Color.HSBtoRGB(hue, saturation, brightness) & 16777215;
   }

   public static float width(String text, float size) {
      ensureLoaded();
      if (text != null && !text.isEmpty()) {
         Float cached = WIDTH_CACHE.get(text);
         if (cached != null) {
            return cached * size;
         }

         float pen = 0.0F;
         int previous = -1;
         int index = 0;

         while (index < text.length()) {
            int code = text.codePointAt(index);
            index += Character.charCount(code);
            if (!EmojiRender.isVariationSelector(code)) {
               if (EmojiRender.contains(code)) {
                  pen += EmojiRender.advance(1.0F);
                  previous = -1;
               } else {
                  TextRender$Glyph glyph = GLYPHS.get(code);
                  if (glyph == null) {
                     previous = -1;
                  } else {
                     if (previous != -1) {
                        pen += kerning(previous, code);
                     }

                     pen += glyph.advance + -0.0246F;
                     previous = code;
                  }
               }
            }
         }

         float unitWidth = Math.max(0.0F, pen - -0.0246F);
         WIDTH_CACHE.put(text, unitWidth);
         return unitWidth * size;
      } else {
         return 0.0F;
      }
   }

   static float kerning(int first, int second) {
      Float value = KERNING.get(first << 16 | second);
      return value == null ? 0.0F : value;
   }

   static void ensureLoaded() {
      if (!loaded) {
         loaded = true;

         try {
            Optional<class_3298> resource = class_310.method_1551().method_1478().method_14486(LAYOUT);
            if (resource.isEmpty()) {
               SnowVisuals.LOGGER.error("Missing MSDF font layout {}", LAYOUT);
               return;
            }

            try (BufferedReader reader = resource.get().method_43039()) {
               JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
               JsonObject atlas = root.getAsJsonObject("atlas");
               float atlasWidth = atlas.get("width").getAsFloat();
               float atlasHeight = atlas.get("height").getAsFloat();

               for (JsonElement element : root.getAsJsonArray("glyphs")) {
                  JsonObject glyph = element.getAsJsonObject();
                  int code = glyph.get("unicode").getAsInt();
                  float advance = glyph.get("advance").getAsFloat();
                  if (!glyph.has("planeBounds")) {
                     GLYPHS.put(code, new TextRender$Glyph(advance, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                  } else {
                     JsonObject plane = glyph.getAsJsonObject("planeBounds");
                     JsonObject bounds = glyph.getAsJsonObject("atlasBounds");
                     GLYPHS.put(
                        code,
                        new TextRender$Glyph(
                           advance,
                           plane.get("left").getAsFloat(),
                           plane.get("top").getAsFloat(),
                           plane.get("right").getAsFloat(),
                           plane.get("bottom").getAsFloat(),
                           bounds.get("left").getAsFloat() / atlasWidth,
                           bounds.get("top").getAsFloat() / atlasHeight,
                           bounds.get("right").getAsFloat() / atlasWidth,
                           bounds.get("bottom").getAsFloat() / atlasHeight,
                           bounds.get("right").getAsFloat() - bounds.get("left").getAsFloat()
                        )
                     );
                  }
               }

               JsonArray kerning = root.getAsJsonArray("kerning");

               for (int index = 0; index + 2 < kerning.size(); index += 3) {
                  KERNING.put(kerning.get(index).getAsInt() << 16 | kerning.get(index + 1).getAsInt(), kerning.get(index + 2).getAsFloat());
               }
            }
         } catch (Exception var15) {
            SnowVisuals.LOGGER.error("Failed to read the MSDF font layout", var15);
         }
      }
   }
}
