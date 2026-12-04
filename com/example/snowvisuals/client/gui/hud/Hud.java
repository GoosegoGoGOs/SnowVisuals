package com.example.snowvisuals.client.gui.hud;

import com.example.snowvisuals.client.gui.render.IconRender;
import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.client.gui.render.ShadowRender;
import com.example.snowvisuals.client.gui.render.TextRender;
import com.example.snowvisuals.client.gui.screen.ClickGui;
import com.example.snowvisuals.compat.Gui;
import com.example.snowvisuals.compat.Gui$Color;
import com.example.snowvisuals.util.ClientProfile;
import com.example.snowvisuals.util.render.FrameEspGlow;
import com.example.snowvisuals.util.render.MirageGlassPipeline;
import java.awt.Color;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1291;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_6880;
import net.minecraft.class_7923;

public final class Hud {
   public static final Hud INSTANCE = new Hud();
   static final float DESIGN_WIDTH = 1920.0F;
   static final float DESIGN_HEIGHT = 1080.0F;
   private static final float BACKDROP_BLUR_SIGMA = 16.0F;
   private static final float BLUR_DISK_PER_SIGMA = 2.462F;
   private static final float SHADOW_SIGMA = 16.0F;
   private static final int SHADOW_COLOR = -352321536;
   public static final int PANEL_COLOR = -872415232;
   public static final int TEXT_COLOR = -2434342;
   public static final int TEXT_ROW = -2829100;
   public static final int TEXT_UNIT = -1076176166;
   public static final int TEXT_BADGE = -2133140774;
   public static final int WHITE = -1;
   public static final int SUBTLE = 452984831;
   public static final float TITLE_SIZE = 16.274F;
   public static final float NAME_SIZE = 14.241F;
   public static final float ROW_SIZE = 13.224F;
   public static final float BADGE_SIZE = 12.206F;
   public static final float PANEL_RADIUS = 10.0F;
   public static final float SEPARATOR_RADIUS = 1.0F;
   public static final float BADGE_RADIUS = 3.0F;
   public static final float SEPARATOR_WIDTH = 2.0F;
   public static final float LIST_WIDTH = 193.0F;
   public static final float LIST_HEIGHT = 82.0F;
   public static final float LIST_TITLE_X = 9.5F;
   public static final float LIST_TITLE_BASELINE = 27.08F;
   public static final float LIST_ROW_BASELINE = 65.583F;
   public static final float LIST_ROW_STEP = 27.0F;
   public static final float LIST_BADGE_Y = 51.0F;
   public static final float LIST_BADGE_HEIGHT = 19.0F;
   public static final float LIST_BADGE_BASELINE = 65.076F;
   public static final float LIST_ITEM_X = 10.0F;
   public static final float LIST_ITEM_Y = 54.0F;
   public static final float LIST_ITEM_SIZE = 13.0F;
   private static final float TIMER_CENTER_X = 9.5F;
   private static final float TIMER_CENTER_Y = 9.5F;
   private static final float TIMER_INNER_RADIUS = 3.78F;
   private static final float TIMER_OUTER_RADIUS = 6.5F;
   private static final float TIMER_START = 270.0F;
   private static final float TIMER_FULL_SWEEP = 360.0F;
   private static final float VANILLA_ITEM_SIZE = 16.0F;
   private static final float EFFECT_SPRITE_SIZE = 18.0F;
   private static final HudElement[] ELEMENTS = new HudElement[]{
      Watermark.INSTANCE,
      Notifications.INSTANCE,
      Target.INSTANCE,
      Hotkeys.INSTANCE,
      Potions.INSTANCE,
      Cooldowns.INSTANCE,
      MediaPlayer.INSTANCE,
      Inventory.INSTANCE,
      ArmorHud.INSTANCE,
      CustomHotbar.INSTANCE
   };
   private static final Map<String, Float> ELEMENT_ANIMS = new HashMap<>();
   private static final Map<String, Float> DRAG_ANIMS = new HashMap<>();
   private static final Map<String, Float> HOVER_ANIMS = new HashMap<>();
   float scale = 1.0F;
   float originX;
   float originY;
   private float currentDragAnimation;
   private float currentElementOpacity = 1.0F;
   private String currentElementId;
   private boolean editing;

   public void render(class_332 context) {
      FrameEspGlow.update();
      this.updateLayout(context);
      context.method_51448().pushMatrix();
      context.method_51448().translate(this.originX, this.originY);
      context.method_51448().scale(this.scale, this.scale);
      if (com.example.snowvisuals.module.render.Hud.blur.getValue() || com.example.snowvisuals.module.render.Hud.isLiquidGlassStyle()) {
         MirageGlassPipeline.captureFrame();
      }

      for (HudElement element : ELEMENTS) {
         if (element != Notifications.INSTANCE) {
            this.renderElement(context, element, this.editing);
         }
      }

      this.currentDragAnimation = 0.0F;
      renderEditorGuides(context);
      renderEditorHint(context, this.editing);
      context.method_51448().popMatrix();
   }

   public void renderNotifications(class_332 context) {
      this.updateLayout(context);
      if (com.example.snowvisuals.module.render.Hud.blur.getValue() || com.example.snowvisuals.module.render.Hud.isLiquidGlassStyle()) {
         MirageGlassPipeline.captureFrame();
      }

      context.method_51448().pushMatrix();
      context.method_51448().translate(this.originX, this.originY);
      context.method_51448().scale(this.scale, this.scale);
      this.renderElement(context, Notifications.INSTANCE, this.editing);
      this.currentDragAnimation = 0.0F;
      context.method_51448().popMatrix();
   }

   private void updateLayout(class_332 context) {
      this.scale = Math.min(context.method_51421() / 1920.0F, context.method_51443() / 1080.0F);
      this.originX = Math.round((context.method_51421() - 1920.0F * this.scale) / 2.0F);
      this.originY = Math.round((context.method_51443() - 1080.0F * this.scale) / 2.0F);
      HudEditor.install(this);
      this.editing = class_310.method_1551().field_1755 instanceof class_408;
   }

   private void renderElement(class_332 context, HudElement element, boolean editing) {
      boolean enabled = elementEnabled(element);
      if (editing && !enabled) {
         ELEMENT_ANIMS.put(element.id(), 0.0F);
         DRAG_ANIMS.put(element.id(), 0.0F);
      } else if (!this.hiddenBehindClickGui(element)) {
         boolean visible = enabled && (editing || element.hasContent());
         float target = visible ? 1.0F : 0.0F;
         float current = ELEMENT_ANIMS.getOrDefault(element.id(), 0.0F);
         current = class_3532.method_16439(visible ? 0.055F : 0.11F, current, target);
         ELEMENT_ANIMS.put(element.id(), current);
         if (!(current < 0.035F)) {
            float ease = current * current * (3.0F - 2.0F * current);
            boolean fadeOnly = element == Notifications.INSTANCE && target <= 0.0F;
            float slideY = fadeOnly ? 0.0F : (1.0F - ease) * 14.0F;
            float editorScale = HudEditor.scale(element.id());
            float dragTarget = HudEditor.isDragging(element.id()) ? 1.0F : 0.0F;
            float dragAnimation = class_3532.method_16439(0.16F, DRAG_ANIMS.getOrDefault(element.id(), 0.0F), dragTarget);
            DRAG_ANIMS.put(element.id(), dragAnimation);
            this.currentDragAnimation = dragAnimation;
            float[] offset = HudEditor.offset(element.id());
            float automaticY = automaticYOffset(element);
            float elemX = element.x();
            float elemY = element.y();
            float elemW = Math.max(1.0F, element.width());
            float elemH = Math.max(1.0F, element.height());
            float centerX = elemX + elemW / 2.0F;
            float centerY = elemY + elemH / 2.0F;
            context.method_51448().pushMatrix();
            context.method_51448().translate(offset[0], offset[1] + automaticY + slideY);
            if (element == CustomHotbar.INSTANCE) {
               float fixedScale = 182.0F / Math.max(1.0F, elemW * this.scale);
               context.method_51448().translate(centerX, elemY + elemH);
               context.method_51448().scale(fixedScale, fixedScale);
               context.method_51448().translate(-centerX, -(elemY + elemH));
            }

            if (Math.abs(editorScale - 1.0F) > 1.0E-4F) {
               context.method_51448().translate(centerX, centerY);
               context.method_51448().scale(editorScale, editorScale);
               context.method_51448().translate(-centerX, -centerY);
            }

            this.currentElementOpacity = ease;
            this.currentElementId = element.id();
            boolean brightText = com.example.snowvisuals.module.render.Hud.isLiquidGlassStyle();
            if (brightText) {
               TextRender.beginBrightText();
            }

            try {
               element.render(context, this);
            } finally {
               if (brightText) {
                  TextRender.endBrightText();
               }

               this.currentElementOpacity = 1.0F;
               this.currentElementId = null;
            }

            context.method_51448().popMatrix();
         }
      }
   }

   private boolean hiddenBehindClickGui(HudElement element) {
      float left;
      float top;
      float right;
      float bottom;
      if (element == CustomHotbar.INSTANCE) {
         float screenWidth = 182.0F;
         float screenHeight = element.height() * screenWidth / Math.max(1.0F, element.width());
         float centerX = this.originX + (element.x() + element.width() / 2.0F) * this.scale;
         bottom = this.originY + (element.y() + element.height()) * this.scale;
         left = centerX - screenWidth / 2.0F;
         right = centerX + screenWidth / 2.0F;
         top = bottom - screenHeight;
      } else {
         float[] bounds = HudEditor.boundsFor(element);
         left = this.originX + bounds[0] * this.scale;
         top = this.originY + bounds[1] * this.scale;
         right = left + bounds[2] * this.scale;
         bottom = top + bounds[3] * this.scale;
      }

      return ClickGui.overlapsMainPanel(left, top, right, bottom);
   }

   public static HudElement[] elements() {
      return ELEMENTS;
   }

   static float automaticYOffset(HudElement element) {
      return element == Watermark.INSTANCE ? Watermark.automaticYOffset() : 0.0F;
   }

   static boolean elementEnabled(HudElement element) {
      if (element == Watermark.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.watermark.getValue();
      } else if (element == Notifications.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.notifications.getValue();
      } else if (element == Target.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.target.getValue();
      } else if (element == Hotkeys.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.hotkeys.getValue();
      } else if (element == Potions.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.potions.getValue();
      } else if (element == Cooldowns.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.cooldowns.getValue();
      } else if (element == Inventory.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.inventory.getValue();
      } else if (element == MediaPlayer.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.mediaPlayer.getValue();
      } else if (element == ArmorHud.INSTANCE) {
         return com.example.snowvisuals.module.render.Hud.armorHud.getValue();
      } else {
         return element == CustomHotbar.INSTANCE ? com.example.snowvisuals.module.render.Hud.customHotbar.getValue() : true;
      }
   }

   public static String playerName() {
      return ClientProfile.getUsername();
   }

   public void panel(class_332 context, float x, float y, float width, float height, float radius) {
      this.panel(context, x, y, width, height, radius, 1.0F);
   }

   public void panel(class_332 context, float x, float y, float width, float height, float radius, float opacity) {
      opacity *= this.currentElementOpacity;
      HudElementStyleManager$Style style = this.currentStyle();
      String material = style.material(com.example.snowvisuals.module.render.Hud.hudStyle.getValue());
      boolean liquidGlass = material.equalsIgnoreCase("Liquid Glass") || material.equalsIgnoreCase("Жидкое стекло");
      radius = style.radius(radius);
      boolean shadowEnabled = style.shadow(com.example.snowvisuals.module.render.Hud.shadow.getValue());
      if (shadowEnabled) {
         float shadowSigma = class_3532.method_16439(this.currentDragAnimation, 16.0F, 20.0F) * style.shadowStrength(1.0F);
         int defaultShadow = liquidGlass ? 1979711488 : -352321536;
         int shadowColor = withAlpha(style.shadowColor(defaultShadow & 16777215), defaultShadow >>> 24 & 0xFF);
         ShadowRender.draw(context, x, y, width, height, radius, shadowSigma, fade(shadowColor, opacity));
      }

      boolean defaultGlow = liquidGlass && com.example.snowvisuals.module.render.Hud.hudGlassGlow.getValue();
      if (style.glow(defaultGlow)) {
         int defaultGlowRgb = com.example.snowvisuals.module.render.Hud.hudGlassColor.getValue() & 16777215;
         int glowRgb = style.glowColor(style.accentColor(defaultGlowRgb));
         float glowStrength = style.glowStrength(com.example.snowvisuals.module.render.Hud.hudGlowStrength.getFloatValue());
         int glowAlpha = Math.round(14.0F + glowStrength * 22.0F);
         float glowSigma = 12.0F + glowStrength * 9.0F;
         ShadowRender.draw(context, x, y, width, height, radius, glowSigma, fade(withAlpha(glowRgb, glowAlpha), opacity));
      }

      if (liquidGlass) {
         Color selected = com.example.snowvisuals.module.render.Hud.hudGlassColor.getColor();
         int glassRgb = style.panelColor(selected.getRGB() & 16777215);
         int glassAlpha = style.panelOpacity(selected.getAlpha());
         int materialAlpha = class_3532.method_15340(Math.round(12.0F + glassAlpha * 0.12F), 12, 42);
         Color tint = new Color(materialAlpha << 24 | glassRgb, true);
         if (style.blur(true)) {
            MirageGlassPipeline.drawLiquidAt(context, x, y, width, height, radius, 10.5F * style.blurStrength(1.0F), 2.0F, 0.6F, opacity, tint);
         }

         int tintOverlay = class_3532.method_15340(Math.round(7.0F + glassAlpha * 0.07F), 7, 25);
         int secondRgb = style.panelColor2() == null ? glassRgb : style.panelColor2();
         RoundedRenderer.drawFourCornerGradientRoundedRect(
            context,
            x,
            y,
            width,
            height,
            radius,
            fade(withAlpha(glassRgb, tintOverlay), opacity),
            fade(553648127, opacity),
            fade(withAlpha(secondRgb, Math.min(88, tintOverlay + 28)), opacity),
            fade(withAlpha(secondRgb, Math.min(76, tintOverlay + 20)), opacity)
         );
         RoundedRenderer.drawRoundedOutline(
            context,
            x + 1.0F,
            y + 1.0F,
            Math.max(0.0F, width - 2.0F),
            Math.max(0.0F, height - 2.0F),
            Math.max(1.0F, radius - 1.0F),
            0.65F,
            fade(989855743, opacity)
         );
      } else if (style.blur(com.example.snowvisuals.module.render.Hud.blur.getValue())) {
         MirageGlassPipeline.drawBlurAt(context, x, y, width, height, radius, 39.392F * this.scale * style.blurStrength(1.0F), opacity);
         this.drawStyledPanel(context, style, x, y, width, height, radius, opacity);
      } else {
         this.drawStyledPanel(context, style, x, y, width, height, radius, opacity);
      }

      if (style.outline()) {
         RoundedRenderer.drawRoundedOutline(
            context, x, y, width, height, radius, style.outlineWidth(), fade(withAlpha(style.outlineColor(accent()), 190), opacity)
         );
      }

      if (style.stripe()) {
         this.drawStripe(context, style, x, y, width, height, radius, opacity);
      }

      if (!style.label().isEmpty()) {
         float labelSize = 9.5F;
         float labelWidth = TextRender.width(style.label(), labelSize);
         float labelInset = 7.0F;
         if (style.hasIcon() && !hasBuiltInPrimaryIcon(this.currentElementId)) {
            labelInset += IconRender.getDesignSize(style.icon("star")) * style.iconScale() + 4.0F;
         }

         TextRender.draw(
            context,
            style.label(),
            x + width - labelWidth - labelInset,
            y + 12.0F,
            labelSize,
            fade(withAlpha(style.labelColor(styledColor(-1076176166)), 220), opacity)
         );
      }

      if (style.hasIcon() && !hasBuiltInPrimaryIcon(this.currentElementId)) {
         String icon = style.icon("star");
         float iconSize = IconRender.getDesignSize(icon) * style.iconScale();
         IconRender.draw(context, icon, x + width - iconSize - 7.0F, y + 6.0F, iconSize, fade(accent(), opacity));
      }
   }

   private static boolean hasBuiltInPrimaryIcon(String id) {
      return id != null && (id.equals("watermark") || id.equals("notifications") || id.equals("hotkeys") || id.equals("potions") || id.equals("cooldowns"));
   }

   private void drawStyledPanel(class_332 context, HudElementStyleManager$Style style, float x, float y, float width, float height, float radius, float opacity) {
      int rgb = style.panelColor(0);
      int alpha = style.panelOpacity(204);
      Integer second = style.panelColor2();
      if (second == null) {
         RoundedRenderer.drawRoundedRect(context, x, y, width, height, radius, fade(withAlpha(rgb, alpha), opacity));
      } else {
         RoundedRenderer.drawFourCornerGradientRoundedRect(
            context,
            x,
            y,
            width,
            height,
            radius,
            fade(withAlpha(rgb, alpha), opacity),
            fade(withAlpha(second, alpha), opacity),
            fade(withAlpha(second, alpha), opacity),
            fade(withAlpha(rgb, alpha), opacity)
         );
      }
   }

   private void drawStripe(class_332 context, HudElementStyleManager$Style style, float x, float y, float width, float height, float radius, float opacity) {
      float stripe = style.stripeWidth();
      int color = fade(withAlpha(style.stripeColor(accent()), 220), opacity);
      String var11 = style.stripeSide();
      switch (var11) {
         case "right":
            RoundedRenderer.drawRoundedRect(context, x + width - stripe, y, stripe, height, Math.min(radius, stripe / 2.0F), color);
            break;
         case "top":
            RoundedRenderer.drawRoundedRect(context, x, y, width, stripe, Math.min(radius, stripe / 2.0F), color);
            break;
         case "bottom":
            RoundedRenderer.drawRoundedRect(context, x, y + height - stripe, width, stripe, Math.min(radius, stripe / 2.0F), color);
            break;
         default:
            RoundedRenderer.drawRoundedRect(context, x, y, stripe, height, Math.min(radius, stripe / 2.0F), color);
      }
   }

   public boolean isEditing() {
      return this.editing;
   }

   public void listPanel(class_332 context, float x, float y, float height, String title, String mark, float markX, float markY) {
      this.listPanel(context, x, y, 193.0F, height, title, mark, markX, markY);
   }

   public void listPanel(class_332 context, float x, float y, float width, float height, String title, String mark, float markX, float markY) {
      this.panel(context, x, y, width, height, 10.0F);
      String icon = primaryIcon(mark);
      float iconSize = IconRender.getDesignSize(icon) * this.currentStyle().iconScale();
      IconRender.draw(context, icon, x + markX, y + markY, iconSize, animatedColor(accent()));
      TextRender.draw(context, title, x + 9.5F, y + 27.08F, 16.274F, animatedColor(-2434342));
   }

   public static void item(class_332 context, class_1799 stack, float x, float y, float size) {
      if (!stack.method_7960()) {
         float factor = size / 16.0F;
         context.method_51448().pushMatrix();
         context.method_51448().translate(x, y);
         context.method_51448().scale(factor, factor);
         HudItemFilter.beginCapture();

         try {
            context.method_51427(stack, 0, 0);
         } finally {
            HudItemFilter.endCapture();
         }

         context.method_51448().popMatrix();
      }
   }

   public static void effect(class_332 context, class_6880<class_1291> effect, float x, float y) {
      effect(context, effect, x, y, 18.0F);
   }

   public static void effect(class_332 context, class_6880<class_1291> effect, float x, float y, float size) {
      class_2960 id = class_7923.field_41174.method_10221((class_1291)effect.comp_349());
      if (id != null) {
         class_2960 texture = class_2960.method_60655(id.method_12836(), "textures/mob_effect/" + id.method_12832() + ".png");
         Gui.tex(context, texture)
            .vertex(x, y + size, 0.0F, 1.0F, animatedColor(-1))
            .vertex(x + size, y + size, 1.0F, 1.0F, animatedColor(-1))
            .vertex(x + size, y, 1.0F, 0.0F, animatedColor(-1))
            .vertex(x, y, 0.0F, 0.0F, animatedColor(-1))
            .submit(context);
      }
   }

   public static void timer(class_332 context, float x, float y, float progress) {
      float sweep = 360.0F * class_3532.method_15363(progress, 0.0F, 1.0F);
      RoundedRenderer.drawArc(context, x + 9.5F, y + 9.5F, 3.78F, 6.5F, 270.0F, sweep, animatedColor(accent()));
   }

   public static void separator(class_332 context, float x, float y, float height, int color) {
      int animated = animatedColor(color);
      Gui$Color batch = Gui.color(context);
      batch.quad(x, y, x + 2.0F, y, x + 2.0F, y + height, x, y + height, animated);
      batch.submit(context);
   }

   public static void badge(class_332 context, String text, float x, float y, float width, float baseline) {
      RoundedRenderer.drawRoundedRect(context, x, y, width, 19.0F, 3.0F, animatedColor(452984831));
      TextRender.draw(context, text, x + (width - TextRender.width(text, 12.206F)) / 2.0F, y + baseline, 12.206F, animatedColor(-2133140774));
   }

   public static float listHeight(int count) {
      return 82.0F + Math.max(0, count - 1) * 27.0F;
   }

   public static String formatSeconds(float seconds) {
      int sec = Math.max(0, Math.round(seconds));
      return String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60);
   }

   public static int fade(int color, float opacity) {
      int a = Math.round((color >>> 24 & 0xFF) * opacity);
      return a << 24 | color & 16777215;
   }

   private static int withAlpha(int rgb, int alpha) {
      return class_3532.method_15340(alpha, 0, 255) << 24 | rgb & 16777215;
   }

   public static int animatedColor(int color) {
      return fade(styledColor(color), INSTANCE.currentElementOpacity);
   }

   public static int accent() {
      int fallback = com.example.snowvisuals.module.render.Hud.accentColor.getValue();
      return 0xFF000000 | INSTANCE.currentStyle().accentColor(fallback & 16777215);
   }

   public static int styledColor(int color) {
      Integer styled = INSTANCE.currentStyle().textColor();
      int alpha = color >>> 24 & 0xFF;
      int resolved = styled == null ? color : withAlpha(styled, alpha);
      return liquidGlassReadableText(resolved);
   }

   private static int liquidGlassReadableText(int color) {
      HudElementStyleManager$Style style = INSTANCE.currentStyle();
      String material = style.material(com.example.snowvisuals.module.render.Hud.hudStyle.getValue());
      if (!material.equalsIgnoreCase("Liquid Glass") && !material.equalsIgnoreCase("Жидкое стекло")) {
         return color;
      }

      int glass = style.panelColor(com.example.snowvisuals.module.render.Hud.hudGlassColor.getValue());
      int red = color >>> 16 & 0xFF;
      int green = color >>> 8 & 0xFF;
      int blue = color & 0xFF;
      int channelMin = Math.min(red, Math.min(green, blue));
      int channelMax = Math.max(red, Math.max(green, blue));
      if (channelMax - channelMin > 36) {
         return color;
      }

      int glassRed = glass >>> 16 & 0xFF;
      int glassGreen = glass >>> 8 & 0xFF;
      int glassBlue = glass & 0xFF;
      int redDelta = red - glassRed;
      int greenDelta = green - glassGreen;
      int blueDelta = blue - glassBlue;
      if (redDelta * redDelta + greenDelta * greenDelta + blueDelta * blueDelta >= 16384) {
         return color;
      }

      float grayMix = 0.42F;
      int grayRed = Math.round(class_3532.method_16439(grayMix, red, 174.0F));
      int grayGreen = Math.round(class_3532.method_16439(grayMix, green, 180.0F));
      int grayBlue = Math.round(class_3532.method_16439(grayMix, blue, 186.0F));
      return color >>> 24 << 24 | grayRed << 16 | grayGreen << 8 | grayBlue;
   }

   public static String primaryIcon(String fallback) {
      return INSTANCE.currentStyle().icon(fallback);
   }

   public static float primaryIconScale() {
      return INSTANCE.currentStyle().iconScale();
   }

   private HudElementStyleManager$Style currentStyle() {
      return HudElementStyleManager.style(this.currentElementId);
   }

   public static float animatedOpacity() {
      return INSTANCE.currentElementOpacity;
   }

   public static void timerBadge(class_332 context, float x, float y, float width, float textX, float baselineY, String text, float progress) {
      RoundedRenderer.drawRoundedRect(context, x, y, width, 19.0F, 3.0F, animatedColor(452984831));
      TextRender.draw(context, text, textX, baselineY, 12.206F, animatedColor(-2133140774));
      timer(context, x + width - 18.0F, y, progress);
   }

   public static void resetAnimations() {
      ELEMENT_ANIMS.clear();
      DRAG_ANIMS.clear();
      HOVER_ANIMS.clear();
   }

   private static void renderEditorGuides(class_332 context) {
      if (HudEditor.isDragging()) {
         int centerColor = 949656218;
         int snapColor = 1622192304;
         RoundedRenderer.drawRoundedRect(context, 959.5F, 0.0F, 1.0F, 1080.0F, 0.5F, centerColor);
         RoundedRenderer.drawRoundedRect(context, 0.0F, 539.5F, 1920.0F, 1.0F, 0.5F, centerColor);
         Float guideX = HudEditor.guideX();
         if (guideX != null && Math.abs(guideX - 960.0F) > 0.1F) {
            RoundedRenderer.drawRoundedRect(context, guideX - 0.5F, 0.0F, 1.0F, 1080.0F, 0.5F, snapColor);
         }

         Float guideY = HudEditor.guideY();
         if (guideY != null && Math.abs(guideY - 540.0F) > 0.1F) {
            RoundedRenderer.drawRoundedRect(context, 0.0F, guideY - 0.5F, 1920.0F, 1.0F, 0.5F, snapColor);
         }
      }
   }

   private static void renderEditorHint(class_332 context, boolean editing) {
      HudElement hovered = editing && !HudEditor.isDragging() ? HudEditor.hovered() : null;

      for (HudElement element : ELEMENTS) {
         if (!elementEnabled(element)) {
            HOVER_ANIMS.put(element.id(), 0.0F);
         } else {
            float target = element == hovered ? 1.0F : 0.0F;
            float opacity = class_3532.method_16439(0.12F, HOVER_ANIMS.getOrDefault(element.id(), 0.0F), target);
            HOVER_ANIMS.put(element.id(), opacity);
            if (!(opacity < 0.01F)) {
               float eased = opacity * opacity * (3.0F - 2.0F * opacity);
               float[] bounds = HudEditor.boundsFor(element);
               String first = "Ctrl для свободного перемещения";
               String second = "Колёсико для смены размера";
               float size = 11.5F;
               float centerX = bounds[0] + bounds[2] / 2.0F;
               float firstX = centerX - TextRender.width(first, size) / 2.0F;
               float secondX = centerX - TextRender.width(second, size) / 2.0F;
               float firstY = bounds[1] + bounds[3] + 15.0F - (1.0F - eased) * 4.0F;
               int color = fade(-1717789540, eased);
               TextRender.draw(context, first, firstX, firstY, size, color);
               TextRender.draw(context, second, secondX, firstY + 13.0F, size, color);
            }
         }
      }
   }
}
