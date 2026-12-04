package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.client.gui.font.icon.TtfIconFonts;
import com.example.snowvisuals.client.gui.font.icon.TtfWorldIcon;
import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.setting.StringSetting;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_239.class_240;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Matrix4f;

public class FastLabel extends Module {
   static final class_2960 LABEL_TEXTURE = class_2960.method_60655("snowvisuals", "textures/metka.png");
   static final double MAX_DISTANCE = 70.0;
   static final float BASE_SCALE = 0.004F;
   final StringSetting lifeTime = new StringSetting("Время жизни: (сек)", "30");
   final NumberSetting opacity = new NumberSetting("Прозрачность", 255.0, 0.0, 255.0, 1.0);
   final ColorSetting color = new ColorSetting("Цвет", new Color(255, 255, 255));
   final BindSetting activateKey = new BindSetting("Кнопка активации", -1);
   FastLabel$LabelData label;
   boolean wasPressed = false;

   public FastLabel() {
      super("FastLabel", "Ставит метку", Category.MISC);
      this.addSettings(this.lifeTime, this.opacity, this.color, this.activateKey);
   }

   @Override
   public void onDisable() {
      this.label = null;
      this.wasPressed = false;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         int key = this.activateKey.getValue();
         if (key != -1) {
            boolean pressed = BindSetting.isPressed(this.mc.method_22683().method_4490(), key);
            if (pressed && !this.wasPressed && !BindSetting.shouldBlockKeyInput()) {
               this.placeLabel();
            }

            this.wasPressed = pressed;
         }
      }
   }

   void placeLabel() {
      class_243 start = this.mc.field_1724.method_5836(1.0F);
      class_3959 raycastContext = new class_3959(
         start, start.method_1019(this.mc.field_1724.method_5828(1.0F).method_1021(70.0)), class_3960.field_17559, class_242.field_1348, this.mc.field_1724
      );
      class_3965 hit = this.mc.field_1687.method_17742(raycastContext);
      if (hit != null && hit.method_17783() != class_240.field_1333) {
         this.label = new FastLabel$LabelData(hit.method_17784(), System.currentTimeMillis());
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.label != null && this.mc.field_1724 != null && this.mc.field_1687 != null) {
         float life = this.getLifeTimeSeconds();
         float age = (float)(System.currentTimeMillis() - this.label.createdAt) / 1000.0F;
         if (age >= life) {
            this.label = null;
         } else {
            float fade = this.getFade(age, life);
            float opacityFactor = this.opacity.getFloatValue() / 255.0F;
            int baseColor = this.color.getValue();
            int baseAlpha = baseColor >> 24 & 0xFF;
            int r = baseColor >> 16 & 0xFF;
            int g = baseColor >> 8 & 0xFF;
            int b = baseColor & 0xFF;
            int finalAlpha = (int)(baseAlpha * opacityFactor * fade);
            if (finalAlpha > 0) {
               class_243 cameraPos = context.camera().method_71156();
               class_243 pos = this.label.pos;
               double x = pos.field_1352 - cameraPos.field_1352;
               double y = pos.field_1351 - cameraPos.field_1351;
               double z = pos.field_1350 - cameraPos.field_1350;
               class_4587 matrices = context.matrixStack();
               matrices.method_22903();

               try {
                  matrices.method_22904(x, y, z);
                  matrices.method_22907(context.camera().method_23767());
                  float distance = (float)this.mc.field_1724.method_73189().method_1022(pos);
                  float scale = 0.004F * Math.max(distance, 3.0F);
                  matrices.method_22905(-scale, -scale, scale);
                  float halfSize = 16.0F;
                  if (TtfIconFonts.hasIcons()) {
                     TtfWorldIcon.drawIconChar(matrices, 'q', r, g, b, finalAlpha, halfSize * 2.0F);
                  } else {
                     class_289 tessellator = class_289.method_1348();
                     class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);
                     Matrix4f matrix = matrices.method_23760().method_23761();
                     buffer.method_22918(matrix, -halfSize, halfSize, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, finalAlpha);
                     buffer.method_22918(matrix, -halfSize, -halfSize, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, finalAlpha);
                     buffer.method_22918(matrix, halfSize, -halfSize, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, finalAlpha);
                     buffer.method_22918(matrix, halfSize, halfSize, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, finalAlpha);
                     AuraRender.drawTexAuto(buffer, LABEL_TEXTURE, false, false);
                  }

                  class_4597 consumers = context.consumers();
                  String distanceText = Math.round(distance) + "m";
                  float textWidth = FontManager.getWidth(distanceText);
                  float textX = -textWidth / 2.0F;
                  float textY = halfSize - 2.0F;
                  int textColor = finalAlpha << 24 | r << 16 | g << 8 | b;
                  matrices.method_22903();

                  try {
                     matrices.method_22905(-1.0F, 1.0F, 1.0F);
                     if (FontManager.customFontRenderer != null) {
                        FontManager.customFontRenderer.drawString(matrices, distanceText, textX, textY, textColor, false);
                     } else if (consumers != null) {
                        class_327 textRenderer = this.mc.field_1772;
                        class_2561 text = class_2561.method_30163(distanceText);
                        float vanillaWidth = textRenderer.method_27525(text);
                        float vanillaX = -vanillaWidth / 2.0F;
                        Matrix4f textMatrix = matrices.method_23760().method_23761();
                        textRenderer.method_27522(text, vanillaX, textY, textColor, false, textMatrix, consumers, class_6415.field_33994, 0, 15728880);
                     }
                  } finally {
                     matrices.method_22909();
                  }
               } finally {
                  matrices.method_22909();
               }
            }
         }
      }
   }

   float getLifeTimeSeconds() {
      String value = this.lifeTime.getValue();
      if (value == null) {
         return 30.0F;
      }

      String normalized = value.replace(',', '.').trim();

      try {
         float parsed = Float.parseFloat(normalized);
         return !Float.isNaN(parsed) && !Float.isInfinite(parsed) ? Math.max(1.0F, Math.min(1000.0F, parsed)) : 30.0F;
      } catch (NumberFormatException e) {
         return 30.0F;
      }
   }

   float getFade(float age, float life) {
      float fadeDur = Math.min(0.25F, life * 0.25F);
      if (fadeDur <= 0.0F) {
         return 1.0F;
      }

      float t = age < fadeDur ? age / fadeDur : (life - age < fadeDur ? (life - age) / fadeDur : 1.0F);
      t = Math.max(0.0F, Math.min(1.0F, t));
      return t * t * (3.0F - 2.0F * t);
   }
}
