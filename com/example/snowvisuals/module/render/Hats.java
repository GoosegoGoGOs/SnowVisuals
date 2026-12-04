package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.render.WorldOcclusion;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.class_12249;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_7833;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;

public class Hats extends Module {
   static final String MODE_CHINA = "China";
   static final String MODE_NIMB = "Nimb";
   static final String MODE_SPIRITS = "Духи";
   final ModeSetting mode = new ModeSetting("Режим", "China", "China", "Nimb", "Духи");
   final BooleanSetting showOnOthers = new BooleanSetting("Отображать на других", true, () -> this.mode.getValue().equals("China"));
   final BooleanSetting glow = new BooleanSetting("Свечение", true);
   final BooleanSetting customColor = new BooleanSetting("Свой цвет", false, () -> this.mode.getValue().equals("China"));
   final ColorSetting color = new ColorSetting("Цвет", new Color(255, 50, 50), () -> this.mode.getValue().equals("China") && this.customColor.getValue());
   final NumberSetting chinaAlpha = new NumberSetting("Прозрачность", 0.3, 0.1, 1.0, 0.05, () -> this.mode.getValue().equals("China"));
   final BooleanSetting chinaGradient = new BooleanSetting("Градиент", false, () -> this.mode.getValue().equals("China"));
   final ColorSetting chinaGradientColor = new ColorSetting(
      "Цвет 2", new Color(255, 255, 255), () -> this.mode.getValue().equals("China") && this.chinaGradient.getValue()
   );
   final NumberSetting chinaGradientSpeed = new NumberSetting(
      "Скорость вращения", 1.0, 0.1, 5.0, 0.1, () -> this.mode.getValue().equals("China") && this.chinaGradient.getValue()
   );
   final BooleanSetting nimbCustomColor = new BooleanSetting("Свой цвет", false, () -> this.mode.getValue().equals("Nimb"));
   final ColorSetting nimbColor = new ColorSetting(
      "Цвет", new Color(255, 225, 140), () -> this.mode.getValue().equals("Nimb") && this.nimbCustomColor.getValue()
   );
   final BooleanSetting nimbGradient = new BooleanSetting("Градиент", false, () -> this.mode.getValue().equals("Nimb"));
   final ColorSetting nimbGradientColor = new ColorSetting(
      "Цвет 2", new Color(255, 255, 255), () -> this.mode.getValue().equals("Nimb") && this.nimbGradient.getValue()
   );
   final BooleanSetting nimbRotate = new BooleanSetting("Вращать", true, () -> this.mode.getValue().equals("Nimb") && this.nimbGradient.getValue());
   final NumberSetting nimbRotateSpeed = new NumberSetting(
      "Скорость вращения", 1.0, 0.5, 2.5, 0.1, () -> this.mode.getValue().equals("Nimb") && this.nimbGradient.getValue() && this.nimbRotate.getValue()
   );
   final BooleanSetting crownCustomColor = new BooleanSetting("Свой цвет", false, () -> false);
   final ColorSetting crownColor = new ColorSetting("Цвет", new Color(255, 255, 255), () -> false);
   final NumberSetting spiritsSize = new NumberSetting("Размер", 1.0, 0.5, 1.5, 0.1, () -> this.mode.getValue().equals("Духи"));
   final NumberSetting spiritsSpeed = new NumberSetting("Скорость", 1.0, 0.5, 2.0, 0.1, () -> this.mode.getValue().equals("Духи"));
   final BooleanSetting spiritsSwitch = new BooleanSetting("Переходить к другим", true, () -> this.mode.getValue().equals("Духи"));
   final BooleanSetting spiritsCustomColor = new BooleanSetting("Свой цвет", false, () -> this.mode.getValue().equals("Духи"));
   final ColorSetting spiritsColor = new ColorSetting(
      "Цвет духов", new Color(255, 255, 255), () -> this.mode.getValue().equals("Духи") && this.spiritsCustomColor.getValue()
   );
   class_243 currentSpiritsCenter = null;
   class_1297 lockedSpiritsTarget = null;
   class_1297 currentSpiritsTarget = null;
   float spiritsTransitionBoost = 1.0F;
   float ghostAngle = 0.0F;
   long lastSpiritsTimeNs = 0L;
   float spiritsDelta = 0.016666668F;
   static final class_2960 GLOW_TEXTURE = class_2960.method_60655("snowvisuals", "textures/glow.png");
   final List<Hats$Ghost> ghosts = new ArrayList<>();
   static final double SPIRITS_DISTANCE = 0.4;
   static final double SPIRITS_HEIGHT = 0.3;
   static final double SPIRITS_TRANSITION_SPEED = 0.08;
   static final float BASE_PLAYER_WIDTH = 0.6F;
   static final float BASE_PLAYER_HEIGHT = 1.8F;

   public Hats() {
      super("Hats", "Красивые шляпы", Category.VISUALS);
      this.addSettings(
         this.mode,
         this.showOnOthers,
         this.glow,
         this.customColor,
         this.color,
         this.chinaAlpha,
         this.chinaGradient,
         this.chinaGradientColor,
         this.chinaGradientSpeed,
         this.nimbCustomColor,
         this.nimbColor,
         this.nimbGradient,
         this.nimbGradientColor,
         this.nimbRotate,
         this.nimbRotateSpeed,
         this.spiritsSize,
         this.spiritsSpeed,
         this.spiritsSwitch,
         this.spiritsCustomColor,
         this.spiritsColor
      );
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         String currentMode = this.mode.getValue();
         if (currentMode.equals("Духи")) {
            this.updateAndRenderSpirits(context, context.matrixStack());
         } else {
            for (class_1657 entity : this.mc.field_1687.method_18456()) {
               if ((entity == this.mc.field_1724 || !this.mode.getValue().equals("Nimb") && this.showOnOthers.getValue())
                  && (entity == this.mc.field_1724 || !entity.method_5767())
                  && (entity == this.mc.field_1724 || !(entity.method_5858(this.mc.field_1724) > 4096.0))
                  && (entity != this.mc.field_1724 || !this.mc.field_1690.method_31044().method_31034())
                  && (entity == this.mc.field_1724 || this.isVisibleToPlayer(entity))) {
                  class_4587 matrices = context.matrixStack();
                  class_243 cameraPos = context.camera().method_71156();
                  float tickDelta = context.tickCounter().method_60637(true);
                  double x = class_3532.method_16436(tickDelta, entity.field_6038, entity.method_23317()) - cameraPos.field_1352;
                  double y = class_3532.method_16436(tickDelta, entity.field_5971, entity.method_23318()) - cameraPos.field_1351;
                  double z = class_3532.method_16436(tickDelta, entity.field_5989, entity.method_23321()) - cameraPos.field_1350;
                  matrices.method_22903();

                  try {
                     matrices.method_22904(x, y, z);
                     if (currentMode.equals("China")) {
                        this.renderChinaHat(matrices, entity, tickDelta);
                     } else if (currentMode.equals("Nimb")) {
                        this.renderNimb(matrices, entity);
                     }
                  } finally {
                     matrices.method_22909();
                  }
               }
            }
         }
      }
   }

   void updateAndRenderSpirits(WorldRenderContext context, class_4587 matrices) {
      class_1297 target = null;
      if (this.spiritsSwitch.getValue()) {
         if (this.lockedSpiritsTarget != null
            && this.lockedSpiritsTarget.method_5805()
            && this.lockedSpiritsTarget != this.mc.field_1724
            && this.lockedSpiritsTarget.method_5739(this.mc.field_1724) <= 6.0) {
            target = this.lockedSpiritsTarget;
         }

         if (target == null) {
            target = this.mc
               .field_1687
               .method_18456()
               .stream()
               .filter(p -> p != this.mc.field_1724)
               .filter(p -> !p.method_5767())
               .filter(p -> p.method_5739(this.mc.field_1724) <= 4.0)
               .min(Comparator.comparingDouble(p -> p.method_5739(this.mc.field_1724)))
               .orElse(null);
         }
      }

      this.updateSpiritsDelta();
      if (target == null) {
         target = this.mc.field_1724;
      }

      if (!(
         target instanceof class_1309 livingTarget
            && target != this.mc.field_1724
            && !WorldOcclusion.isEntityVisible(livingTarget, context.camera().method_71156(), context.tickCounter().method_60637(true))
      )) {
         if (target == this.mc.field_1724 && this.mc.field_1690.method_31044().method_31034()) {
            this.currentSpiritsTarget = null;
            this.currentSpiritsCenter = null;
            this.lockedSpiritsTarget = null;
         } else {
            if (this.currentSpiritsTarget == null || this.currentSpiritsTarget != target) {
               this.currentSpiritsTarget = target;
               this.spiritsTransitionBoost = 1.0F;
            }

            double height = target.method_17682() + 0.24;
            float tickDelta = context.tickCounter().method_60637(true);
            class_243 lerpedPos = target.method_30950(tickDelta);
            class_243 targetPos = lerpedPos.method_1031(0.0, height, 0.0);
            if (this.currentSpiritsCenter == null) {
               this.currentSpiritsCenter = targetPos;
               this.lockedSpiritsTarget = target;
            } else {
               double dist = this.currentSpiritsCenter.method_1022(targetPos);
               if (dist < 0.5) {
                  this.currentSpiritsCenter = targetPos;
                  this.lockedSpiritsTarget = target;
                  this.spiritsTransitionBoost = 1.0F;
               } else {
                  this.spiritsTransitionBoost = class_3532.method_15363(this.spiritsTransitionBoost + 0.02F * this.spiritsDelta * 60.0F, 1.0F, 2.0F);
                  double speedFactor = 0.14600399999999997 * this.spiritsTransitionBoost;
                  double moveDist = dist * speedFactor * this.spiritsDelta * 60.0;
                  if (moveDist > dist) {
                     moveDist = dist;
                  }

                  class_243 dir = targetPos.method_1020(this.currentSpiritsCenter).method_1029();
                  this.currentSpiritsCenter = this.currentSpiritsCenter.method_1019(dir.method_1021(moveDist));
                  if (this.currentSpiritsCenter.method_1022(targetPos) < 0.5) {
                     this.lockedSpiritsTarget = target;
                  }
               }
            }

            this.renderGhosts(context, this.currentSpiritsCenter);
         }
      }
   }

   boolean isVisibleToPlayer(class_1309 entity) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_243 start = this.mc.field_1724.method_33571();
         class_3965 hit = this.mc
            .field_1687
            .method_17742(new class_3959(start, entity.method_33571(), class_3960.field_17558, class_242.field_1348, this.mc.field_1724));
         return hit.method_17783() == class_240.field_1333;
      } else {
         return true;
      }
   }

   void renderChinaHat(class_4587 matrices, class_1309 entity, float tickDelta) {
      Color baseColor = this.customColor.getValue()
         ? new Color(this.color.getColor().getRed(), this.color.getColor().getGreen(), this.color.getColor().getBlue())
         : new Color(ThemeManager.INSTANCE.getVisualModulesColor());
      Color altRaw = this.chinaGradientColor.getColor();
      Color altColor = this.chinaGradient.getValue() ? new Color(altRaw.getRed(), altRaw.getGreen(), altRaw.getBlue()) : baseColor;
      float alpha = this.chinaAlpha.getValue().floatValue();
      class_1657 player;
      class_1657 customPlayer = entity instanceof class_1657 && CustomModels.isReplacing(player = (class_1657)entity) ? player : null;
      float visualScale = customPlayer != null ? CustomModels.getVisualScale(customPlayer) : 1.0F;
      float visualWidth = this.getHatVisualWidth(entity, customPlayer);
      float visualHeight = this.getHatVisualHeight(entity, customPlayer);
      float radius = Math.max(0.55F, visualWidth * 0.95F);
      float height = Math.max(0.12F, visualHeight * 0.18F);
      float headYaw = customPlayer != null ? 0.0F : class_3532.method_16439(tickDelta, entity.field_6259, entity.field_6241);
      float headPitch = customPlayer != null ? 0.0F : class_3532.method_16439(tickDelta, entity.field_6004, entity.method_36455());
      float headPivot = customPlayer != null ? 1.8F - 0.42F * visualScale : entity.method_5751() - Math.min(0.18F, entity.method_17682() * 0.12F);
      float headTopOffset = customPlayer != null ? 0.14F * visualScale : Math.max(0.05F, entity.method_17682() - headPivot - 0.02F);
      boolean sneaking = entity.method_5715();
      float sneakModelOffset = sneaking ? -0.08F : 0.0F;
      float hatGap = sneaking ? 0.1F : 0.12F;
      if (this.hasHelmet(entity)) {
         hatGap += 0.07F;
      }

      float hatDrop = customPlayer != null ? -0.095F : -0.07F;
      matrices.method_22903();

      try {
         matrices.method_46416(0.0F, headPivot + sneakModelOffset, 0.0F);
         matrices.method_22907(class_7833.field_40716.rotationDegrees(-headYaw));
         matrices.method_22907(class_7833.field_40714.rotationDegrees(headPitch));
         matrices.method_46416(0.0F, headTopOffset + hatGap + hatDrop, 0.0F);
         this.drawConeHat(matrices, baseColor, altColor, this.chinaGradient.getValue(), radius, height, alpha);
      } finally {
         matrices.method_22909();
      }
   }

   boolean hasHelmet(class_1309 entity) {
      return entity != null && !entity.method_6118(class_1304.field_6169).method_7960();
   }

   void renderNimb(class_4587 matrices, class_1309 entity) {
      class_1657 player;
      class_1657 customPlayer = entity instanceof class_1657 && CustomModels.isReplacing(player = (class_1657)entity) ? player : null;
      float visualWidth = this.getHatVisualWidth(entity, customPlayer);
      float visualHeight = this.getHatVisualHeight(entity, customPlayer);
      float radius = Math.max(0.34F, visualWidth * 0.5F);
      float yOffset = visualHeight + (entity.method_5715() ? 0.175F : 0.235F) + (this.hasHelmet(entity) ? 0.1F : 0.0F) - (customPlayer != null ? 0.05F : 0.0F);
      float baseScale = Math.max(0.125F, visualWidth * 0.17F);
      float verticalThickness = Math.max(0.018F, visualHeight * 0.012F);
      boolean rotateEnabled = this.nimbGradient.getValue() && this.nimbRotate.getValue();
      float rotationPhase = rotateEnabled ? (float)Math.toRadians(System.currentTimeMillis() * 0.144 * this.nimbRotateSpeed.getValue() % 360.0) : 0.0F;
      int segments = 72;
      Color baseColor = this.nimbCustomColor.getValue() ? this.nimbColor.getColor() : new Color(ThemeManager.INSTANCE.getVisualModulesColor());
      Color gradientColor = this.nimbGradient.getValue() ? this.nimbGradientColor.getColor() : baseColor;
      class_289 tessellator = class_289.method_1348();
      class_287 coreBuffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);

      for (int layer = 0; layer < 2; layer++) {
         float layerYOffset = yOffset + (layer == 0 ? -verticalThickness : verticalThickness);
         float layerScale = layer == 0 ? 0.98F : 0.9F;

         for (int i = 0; i < segments; i++) {
            float trailT = (float)i / segments;
            float angle = -trailT * (float) (Math.PI * 2);
            float colorAngle = angle + (float) (Math.PI / 2) + rotationPhase;
            float mix = this.nimbGradient.getValue() ? this.smoothGradientT(colorAngle, 0.0F) : 0.0F;
            Color segmentColor = this.nimbGradient.getValue() ? this.blendColors(baseColor, gradientColor, mix) : baseColor;
            int outerAlpha = layer == 0 ? 30 : 22;
            int midAlpha = layer == 0 ? 58 : 42;
            int innerAlpha = layer == 0 ? 78 : 56;
            matrices.method_22903();

            try {
               matrices.method_46416(class_3532.method_15362(angle) * radius, layerYOffset, class_3532.method_15374(angle) * radius);
               matrices.method_22907(this.mc.field_1773.method_19418().method_23767());
               Matrix4f matrix = matrices.method_23760().method_23761();
               this.appendGlowQuad(coreBuffer, matrix, segmentColor, outerAlpha, baseScale * layerScale);
               this.appendGlowQuad(coreBuffer, matrix, this.blendColors(segmentColor, Color.WHITE, 0.28F), midAlpha, baseScale * 0.58F * layerScale);
               this.appendGlowQuad(coreBuffer, matrix, this.blendColors(segmentColor, Color.WHITE, 0.44F), innerAlpha, baseScale * 0.24F * layerScale);
            } finally {
               matrices.method_22909();
            }
         }
      }

      try {
         AuraRender.drawTextured(coreBuffer, AuraRender.POS_TEX_COLOR_QUADS, GLOW_TEXTURE);
      } catch (Exception var43) {
      }

      if (this.glow.getValue()) {
         class_287 glowBuffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);

         for (int i = 0; i < segments; i += 2) {
            float trailT = (float)i / segments;
            float angle = -trailT * (float) (Math.PI * 2);
            float colorAngle = angle + (float) (Math.PI / 2) + rotationPhase;
            float mix = this.nimbGradient.getValue() ? this.smoothGradientT(colorAngle, 0.0F) : 0.0F;
            Color segmentColor = this.nimbGradient.getValue() ? this.blendColors(baseColor, gradientColor, mix) : baseColor;
            int glowAlpha = 12;
            matrices.method_22903();

            try {
               matrices.method_46416(class_3532.method_15362(angle) * radius, yOffset, class_3532.method_15374(angle) * radius);
               matrices.method_22907(this.mc.field_1773.method_19418().method_23767());
               Matrix4f matrix = matrices.method_23760().method_23761();
               this.appendGlowQuad(glowBuffer, matrix, this.blendColors(segmentColor, Color.WHITE, 0.1F), glowAlpha, baseScale * 1.3F);
            } finally {
               matrices.method_22909();
            }
         }

         try {
            AuraRender.drawTextured(glowBuffer, AuraRender.POS_TEX_COLOR_QUADS_ADD, GLOW_TEXTURE);
         } catch (Exception var41) {
         }
      }
   }

   float getHatVisualWidth(class_1309 entity, class_1657 customPlayer) {
      return customPlayer != null ? 0.6F : entity.method_17681();
   }

   float getHatVisualHeight(class_1309 entity, class_1657 customPlayer) {
      if (customPlayer != null) {
         return entity.method_5715() ? 1.584F : 1.8F;
      } else {
         return entity.method_17682();
      }
   }

   void drawConeHat(class_4587 matrices, Color baseColor, Color altColor, boolean gradientEnabled, float radius, float coneHeight, float alpha) {
      float phaseAngle = (float)(System.currentTimeMillis() * 3.0E-4 * this.chinaGradientSpeed.getValue() * Math.PI * 2.0 % (Math.PI * 2));
      float apexA = class_3532.method_15363(alpha, 0.0F, 1.0F);
      int segments = 28;
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

      for (int i2 = 0; i2 < segments; i2++) {
         float angle1 = (float)((Math.PI * 2) * i2 / segments);
         float angle2 = (float)((Math.PI * 2) * (i2 + 1) / segments);
         float midAngle = (angle1 + angle2) * 0.5F;
         float t1 = gradientEnabled ? this.smoothGradientT(angle1, phaseAngle) : 0.0F;
         float t2 = gradientEnabled ? this.smoothGradientT(angle2, phaseAngle) : 0.0F;
         float tApex = gradientEnabled ? this.smoothGradientT(midAngle, phaseAngle) : 0.0F;
         Color c1 = gradientEnabled ? this.blendColors(baseColor, altColor, t1) : baseColor;
         Color c2 = gradientEnabled ? this.blendColors(baseColor, altColor, t2) : baseColor;
         Color cApex = gradientEnabled ? this.blendColors(baseColor, altColor, tApex) : baseColor;
         float x1 = radius * (float)Math.cos(angle1);
         float z1 = radius * (float)Math.sin(angle1);
         float x2 = radius * (float)Math.cos(angle2);
         float z2 = radius * (float)Math.sin(angle2);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(c1.getRed() / 255.0F, c1.getGreen() / 255.0F, c1.getBlue() / 255.0F, apexA);
         buffer.method_22918(matrix, x2, 0.0F, z2).method_22915(c2.getRed() / 255.0F, c2.getGreen() / 255.0F, c2.getBlue() / 255.0F, apexA);
         buffer.method_22918(matrix, 0.0F, coneHeight, 0.0F).method_22915(cApex.getRed() / 255.0F, cApex.getGreen() / 255.0F, cApex.getBlue() / 255.0F, apexA);
         buffer.method_22918(matrix, x2, 0.0F, z2).method_22915(c2.getRed() / 255.0F, c2.getGreen() / 255.0F, c2.getBlue() / 255.0F, apexA);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(c1.getRed() / 255.0F, c1.getGreen() / 255.0F, c1.getBlue() / 255.0F, apexA);
         buffer.method_22918(matrix, 0.0F, coneHeight, 0.0F).method_22915(cApex.getRed() / 255.0F, cApex.getGreen() / 255.0F, cApex.getBlue() / 255.0F, apexA);
      }

      AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRIS);
      buffer = class_289.method_1348().method_60827(class_5596.field_27381, class_290.field_1576);
      Color bottomCenter = gradientEnabled ? this.blendColors(baseColor, altColor, 0.5F) : baseColor;
      buffer.method_22918(matrix, 0.0F, 0.0F, 0.0F)
         .method_22915(bottomCenter.getRed() / 255.0F, bottomCenter.getGreen() / 255.0F, bottomCenter.getBlue() / 255.0F, apexA);

      for (int i = 0; i <= segments; i++) {
         float angle = (float)((Math.PI * 2) * i / segments);
         float x = radius * (float)Math.cos(angle);
         float z = radius * (float)Math.sin(angle);
         float t = gradientEnabled ? this.smoothGradientT(angle, phaseAngle) : 0.0F;
         Color c = gradientEnabled ? this.blendColors(baseColor, altColor, t) : baseColor;
         buffer.method_22918(matrix, x, 0.0F, z).method_22915(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, apexA);
      }

      AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRI_FAN);
      buffer = class_289.method_1348().method_60827(class_5596.field_29345, class_290.field_1576);

      for (int var36 = 0; var36 <= segments; var36++) {
         float angle = (float)((Math.PI * 2) * var36 / segments);
         float x = radius * (float)Math.cos(angle);
         float z = radius * (float)Math.sin(angle);
         float t = gradientEnabled ? this.smoothGradientT(angle, phaseAngle) : 0.0F;
         Color c = gradientEnabled ? this.blendColors(baseColor, altColor, t) : baseColor;
         buffer.method_22918(matrix, x, 0.0F, z).method_22915(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, 1.0F);
      }

      AuraRender.drawColorLines(buffer, AuraRender.POS_COLOR_LINE_STRIP, 1.0F);
   }

   float smoothGradientT(float angle, float phaseAngle) {
      return (float)((1.0 + Math.cos(angle + phaseAngle)) * 0.5);
   }

   Color blendColors(Color a, Color b, float t) {
      float clamped = class_3532.method_15363(t, 0.0F, 1.0F);
      int r = (int)(a.getRed() + (b.getRed() - a.getRed()) * clamped);
      int g = (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * clamped);
      int bl = (int)(a.getBlue() + (b.getBlue() - a.getBlue()) * clamped);
      int al = (int)(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * clamped);
      return new Color(r, g, bl, al);
   }

   void appendGlowQuad(class_287 buffer, Matrix4f matrix, Color color, int alpha, float halfSize) {
      int clampedAlpha = class_3532.method_15340(alpha, 0, 255);
      buffer.method_22918(matrix, -halfSize, halfSize, 0.0F)
         .method_22913(0.0F, 0.0F)
         .method_1336(color.getRed(), color.getGreen(), color.getBlue(), clampedAlpha);
      buffer.method_22918(matrix, -halfSize, -halfSize, 0.0F)
         .method_22913(0.0F, 1.0F)
         .method_1336(color.getRed(), color.getGreen(), color.getBlue(), clampedAlpha);
      buffer.method_22918(matrix, halfSize, -halfSize, 0.0F)
         .method_22913(1.0F, 1.0F)
         .method_1336(color.getRed(), color.getGreen(), color.getBlue(), clampedAlpha);
      buffer.method_22918(matrix, halfSize, halfSize, 0.0F)
         .method_22913(1.0F, 0.0F)
         .method_1336(color.getRed(), color.getGreen(), color.getBlue(), clampedAlpha);
   }

   void renderGhosts(WorldRenderContext context, class_243 centerPos) {
      class_4587 matrices = context.matrixStack();
      class_243 cameraPos = context.camera().method_71156();
      float speedValue = this.spiritsSpeed.getValue().floatValue() * 4.0F;
      this.ghostAngle = this.ghostAngle + speedValue * this.spiritsDelta * 60.0F;
      if (this.ghostAngle > 360.0F) {
         this.ghostAngle -= 360.0F;
      }

      int ghostCount = 3;

      while (this.ghosts.size() < ghostCount) {
         this.ghosts.add(new Hats$Ghost());
      }

      while (this.ghosts.size() > ghostCount) {
         this.ghosts.remove(this.ghosts.size() - 1);
      }

      double radius = 0.4;
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);
      int c = this.getSpiritsColor();
      int r = c >> 16 & 0xFF;
      int g = c >> 8 & 0xFF;
      int b = c & 0xFF;
      boolean hasVertices = false;
      ArrayList<float[]> glowPoints = new ArrayList<>();

      for (int i = 0; i < ghostCount; i++) {
         Hats$Ghost ghost = this.ghosts.get(i);
         double angleOffset = 360.0 / ghostCount * i;
         double angleRad = Math.toRadians(this.ghostAngle + angleOffset);
         double x = centerPos.field_1352 + Math.cos(angleRad) * radius;
         double z = centerPos.field_1350 + Math.sin(angleRad) * radius;
         double y = centerPos.field_1351;
         class_243 currentGhostPos = new class_243(x, y, z);
         ghost.update(currentGhostPos);
         List history = ghost.history;
         int historySize = history.size();

         for (int j = 0; j < historySize; j++) {
            float pointAlpha = (float)j / historySize;
            if (!(pointAlpha < 0.05F)) {
               int alphaVal = (int)(255.0F * pointAlpha);
               double anglePerTick = speedValue;
               double historyAngle = angleRad - Math.toRadians(anglePerTick * (historySize - 1 - j));
               double tx = centerPos.field_1352 + Math.cos(historyAngle) * radius;
               double tz = centerPos.field_1350 + Math.sin(historyAngle) * radius;
               double ty = centerPos.field_1351;
               class_243 trailPos = new class_243(tx, ty, tz);
               class_243 pos = trailPos.method_1020(cameraPos);
               matrices.method_22903();
               matrices.method_22904(pos.field_1352, pos.field_1351, pos.field_1350);
               matrices.method_22907(context.camera().method_23767());
               float scale = 0.45F * this.spiritsSize.getValue().floatValue() * (0.5F + 0.5F * pointAlpha);
               matrices.method_22905(scale, scale, scale);
               Matrix4f matrix = matrices.method_23760().method_23761();
               float w = 0.5F;
               float h = 0.5F;
               buffer.method_22918(matrix, -w, h, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, alphaVal);
               buffer.method_22918(matrix, -w, -h, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, alphaVal);
               buffer.method_22918(matrix, w, -h, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, alphaVal);
               buffer.method_22918(matrix, w, h, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, alphaVal);
               hasVertices = true;
               matrices.method_22909();
               if (this.glow.getValue() && j % 4 == 0) {
                  glowPoints.add(new float[]{(float)pos.field_1352, (float)pos.field_1351, (float)pos.field_1350, pointAlpha});
               }
            }
         }
      }

      if (hasVertices) {
         AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS, GLOW_TEXTURE);
      }

      if (!glowPoints.isEmpty()) {
         class_287 glowBuf = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);
         float glowScale = this.spiritsSize.getValue().floatValue() * 0.5F;

         for (float[] gp : glowPoints) {
            matrices.method_22903();
            matrices.method_46416(gp[0], gp[1], gp[2]);
            matrices.method_22907(context.camera().method_23767());
            matrices.method_22905(glowScale, glowScale, glowScale);
            Matrix4f gm = matrices.method_23760().method_23761();
            int ga = (int)(255.0F * gp[3] * 0.18F);
            if (ga < 1) {
               ga = 1;
            }

            glowBuf.method_22918(gm, -1.0F, 1.0F, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, ga);
            glowBuf.method_22918(gm, -1.0F, -1.0F, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, ga);
            glowBuf.method_22918(gm, 1.0F, -1.0F, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, ga);
            glowBuf.method_22918(gm, 1.0F, 1.0F, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, ga);
            matrices.method_22909();
         }

         try {
            AuraRender.drawTextured(glowBuf, AuraRender.POS_TEX_COLOR_QUADS_ADD, GLOW_TEXTURE);
         } catch (Exception var51) {
         }
      }
   }

   public static void renderInGui(class_332 context, class_1309 entity) {
      Hats module = ModuleManager.INSTANCE.getModule(Hats.class);
      if (module != null && module.isEnabled()) {
         class_4587 matrices = AuraRender.guiStack(context);
         class_4598 consumers = class_310.method_1551().method_22940().method_23000();
         matrices.method_22903();
         String currentMode = module.mode.getValue();
         matrices.method_22909();
      }
   }

   void renderCrown(class_4587 matrices, class_4597 consumers, float entityHeight) {
      class_4588 buffer = consumers.method_73477(class_12249.method_76003());
      Matrix4f matrix = matrices.method_23760().method_23761();
      float time = (float)(System.currentTimeMillis() % 2000L) / 1000.0F;
      float yOffset = entityHeight + 0.12F + class_3532.method_15374(time * (float) Math.PI) * 0.02F;
      int c = this.crownCustomColor.getValue() ? this.crownColor.getValue() : ThemeManager.INSTANCE.getVisualModulesColor();
      float a = 1.0F;
      float r = (c >> 16 & 0xFF) / 255.0F;
      float g = (c >> 8 & 0xFF) / 255.0F;
      float b = (c & 0xFF) / 255.0F;
      int segments = 8;
      float radius = 0.25F;
      float height = 0.25F;
      matrices.method_22903();

      try {
         long time2 = System.currentTimeMillis() % 3600L;
         float rotation = (float)time2 / 10.0F;
         matrices.method_46416(0.0F, yOffset, 0.0F);
         matrices.method_22907(class_7833.field_40716.rotationDegrees(rotation));
         matrix = matrices.method_23760().method_23761();

         for (int i = 0; i < segments; i++) {
            float angle1 = (float)(i * 2 * Math.PI / segments);
            float angle2 = (float)((i + 1) * 2 * Math.PI / segments);
            float x1 = class_3532.method_15362(angle1) * radius;
            float z1 = class_3532.method_15374(angle1) * radius;
            float x2 = class_3532.method_15362(angle2) * radius;
            float z2 = class_3532.method_15374(angle2) * radius;
            float bandHeight = 0.12F;
            buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, x1, bandHeight, z1).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, x2, bandHeight, z2).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, x2, 0.0F, z2).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, x2, 0.0F, z2).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
            buffer.method_22918(matrix, x2, bandHeight, z2).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
            buffer.method_22918(matrix, x1, bandHeight, z1).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
            buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
            float midAngle = (angle1 + angle2) / 2.0F;
            float spikeX = class_3532.method_15362(midAngle) * radius;
            float spikeZ = class_3532.method_15374(midAngle) * radius;
            buffer.method_22918(matrix, x1, bandHeight, z1).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, spikeX, bandHeight + height, spikeZ).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, x2, bandHeight, z2).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, x2, bandHeight, z2).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, 1.0F);
            buffer.method_22918(matrix, x2, bandHeight, z2).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
            buffer.method_22918(matrix, spikeX, bandHeight + height, spikeZ).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
            buffer.method_22918(matrix, x1, bandHeight, z1).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
            buffer.method_22918(matrix, x1, bandHeight, z1).method_22915(r, g, b, a).method_22914(0.0F, 0.0F, -1.0F);
         }
      } finally {
         matrices.method_22909();
      }
   }

   int getSpiritsColor() {
      return this.spiritsCustomColor.getValue() ? this.spiritsColor.getValue() : ThemeManager.INSTANCE.getVisualModulesColor();
   }

   void updateSpiritsDelta() {
      long now = System.nanoTime();
      if (this.lastSpiritsTimeNs == 0L) {
         this.lastSpiritsTimeNs = now;
         this.spiritsDelta = 0.016666668F;
      } else {
         float delta = (float)(now - this.lastSpiritsTimeNs) / 1.0E9F;
         this.lastSpiritsTimeNs = now;
         this.spiritsDelta = class_3532.method_15363(delta, 0.0F, 0.1F);
      }
   }
}
