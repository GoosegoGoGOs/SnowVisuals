package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.MultiBooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.render.BlockOutlineShaderUtil;
import com.example.snowvisuals.util.render.WorldOcclusion;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

public class CustomHitBox extends Module {
   private static final double MAX_RENDER_DISTANCE_SQ = 9216.0;
   private static final String RENDER_PLAYERS = "Игроки";
   private static final String RENDER_MOBS = "Мобы";
   private static final String RENDER_ANIMALS = "Животные";
   public final MultiBooleanSetting renderOn = new MultiBooleanSetting("Отображать на", "Игроки", "Мобы", "Животные");
   public final BooleanSetting fill = new BooleanSetting("Заливка", true);
   public final ModeSetting fillMode = new ModeSetting("Режим заливки", "Обычная", () -> this.fill.getValue(), "Обычная", "Шейдер");
   public final ModeSetting shader = new ModeSetting(
      "Шейдер",
      "Волны",
      () -> this.fill.getValue() && this.fillMode.is("Шейдер"),
      "Волны",
      "Плазма",
      "Вода",
      "Тень",
      "WebShader",
      "Aurora",
      "Pulse",
      "Neon",
      "Smoke",
      "Ripple",
      "Crystal",
      "Plasma2",
      "Nebula",
      "Galaxy",
      "Ocean",
      "Sunset",
      "Cloud",
      "Shimmer",
      "Prism",
      "Radiance"
   );
   public final NumberSetting shaderSpeed = new NumberSetting("Скорость шейдера", 1.0, 0.1, 1.0, 0.01, () -> this.fill.getValue() && this.fillMode.is("Шейдер"));
   public final NumberSetting shaderAlpha = new NumberSetting(
      "Прозрачность шейдера", 120.0, 0.0, 255.0, 1.0, () -> this.fill.getValue() && this.fillMode.is("Шейдер")
   );
   public final BooleanSetting customColor = new BooleanSetting("Свой цвет", false, () -> !this.isShaderFill());
   public final ColorSetting fillColor = new ColorSetting(
      "Цвет заливки", new Color(255, 255, 255, 90), () -> this.fill.getValue() && this.customColor.getValue() && !this.isShaderFill()
   );
   public final ColorSetting outlineColor = new ColorSetting(
      "Цвет обводки", new Color(255, 255, 255, 255), () -> this.customColor.getValue() && !this.isShaderFill()
   );

   public CustomHitBox() {
      super("CustomHitBox", "Кастомный цвет хитбоксов", Category.VISUALS);
      this.addSettings(
         this.renderOn, this.fill, this.fillMode, this.shader, this.shaderSpeed, this.shaderAlpha, this.customColor, this.fillColor, this.outlineColor
      );
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      this.renderCustomHitBoxDirect(context.matrixStack(), this.mc.method_61966().method_60637(true));
   }

   public static void renderInGui(class_332 context, class_1309 entity) {
      CustomHitBox module = ModuleManager.INSTANCE.getModule(CustomHitBox.class);
      if (module != null && module.isEnabled()) {
         class_4587 matrices = new class_4587();
         double w = entity.method_17681() / 2.0;
         double h = entity.method_17682();
         class_238 box = new class_238(-w, 0.0, -w, w, h, w);
         box = box.method_1014(0.002);
         if (module.fill.getValue()) {
            Color fColor = new Color(module.getActiveFillColor(), true);
            renderBoxFillGui(matrices, box, fColor);
         }

         if (!module.isShaderFill()) {
            Color oColor = new Color(module.getActiveOutlineColor(), true);
            renderBoxOutlineGui(matrices, box, oColor, 1.0F);
         }
      }
   }

   private int getActiveFillColor() {
      return this.customColor.getValue() ? this.fillColor.getValue() : this.applyThemeAlpha(this.fillColor.getValue());
   }

   private int getActiveOutlineColor() {
      return this.customColor.getValue() ? this.outlineColor.getValue() : this.applyThemeAlpha(this.outlineColor.getValue());
   }

   private int applyThemeAlpha(int baseColor) {
      int alpha = baseColor >> 24 & 0xFF;
      int themeColor = ThemeManager.INSTANCE.getVisualModulesColor();
      return alpha << 24 | themeColor & 16777215;
   }

   private boolean isShaderFill() {
      return this.fill.getValue() && this.fillMode.is("Шейдер");
   }

   private static void renderBoxFillGui(class_4587 matrices, class_238 box, Color color) {
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      float r = color.getRed() / 255.0F;
      float g = color.getGreen() / 255.0F;
      float b = color.getBlue() / 255.0F;
      float a = color.getAlpha() / 255.0F;
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      AuraRender.drawColor(buffer, AuraRender.POS_COLOR_QUADS);
   }

   private static void renderBoxOutlineGui(class_4587 matrices, class_238 box, Color color, float lineWidth) {
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      float r = color.getRed() / 255.0F;
      float g = color.getGreen() / 255.0F;
      float b = color.getBlue() / 255.0F;
      float a = color.getAlpha() / 255.0F;
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      AuraRender.drawColorLines(buffer, AuraRender.POS_COLOR_LINES, lineWidth);
   }

   private void renderCustomHitBoxDirect(class_4587 matrices, float tickDelta) {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null && this.mc.field_1773 != null && this.mc.field_1773.method_19418() != null) {
         class_243 cameraPos = this.mc.field_1773.method_19418().method_71156();
         boolean shaderFill = this.isShaderFill();
         boolean doFill = this.fill.getValue();
         float lw = 1.0F;
         Color fColor = !shaderFill && doFill ? new Color(this.getActiveFillColor(), true) : null;
         Color oColor = !shaderFill ? new Color(this.getActiveOutlineColor(), true) : null;

         for (class_1297 entity : this.mc.field_1687.method_18112()) {
            class_1657 player;
            if (this.isRenderableEntity(entity, cameraPos)
               && (!(entity instanceof class_1657) || WorldOcclusion.isEntityVisible(player = (class_1657)entity, cameraPos, tickDelta))) {
               try {
                  class_238 worldBox = entity.method_5829();
                  if (worldBox != null) {
                     worldBox = worldBox.method_1014(0.002);
                     class_243 interpolatedPos = entity.method_30950(tickDelta);
                     class_238 interpolatedBox;
                     if (this.isFinite(interpolatedPos)
                        && this.isFinite(interpolatedBox = worldBox.method_997(interpolatedPos.method_1020(entity.method_73189())))) {
                        if (shaderFill) {
                           this.renderEntityBoxShaderFill(matrices, interpolatedBox, cameraPos, entity);
                        } else if (doFill) {
                           this.renderEntityBoxFill(matrices, interpolatedBox, fColor);
                        }

                        if (!shaderFill) {
                           this.renderEntityBoxOutline(matrices, interpolatedBox, oColor, lw);
                        }
                     }
                  }
               } catch (Throwable var15) {
               }
            }
         }
      }
   }

   private boolean isRenderableEntity(class_1297 entity, class_243 cameraPos) {
      if (entity == null || entity == this.mc.field_1724) {
         return false;
      }

      if (entity.method_31481() || !entity.method_5805()) {
         return false;
      }

      if (entity.method_5767()) {
         return false;
      }

      class_1309 living;
      if (entity instanceof class_1309 && (living = (class_1309)entity).method_6059(class_1294.field_5905)) {
         return false;
      }

      if (!this.shouldRenderType(entity)) {
         return false;
      }

      class_243 entityPos = entity.method_73189();
      return !this.isFinite(entityPos) ? false : !(cameraPos.method_1025(entityPos) > 9216.0);
   }

   private boolean shouldRenderType(class_1297 entity) {
      if (entity instanceof class_1657) {
         return this.renderOn.isEnabled("Игроки");
      } else if (entity instanceof class_1429) {
         return this.renderOn.isEnabled("Животные");
      } else {
         return entity instanceof class_1308 ? this.renderOn.isEnabled("Мобы") : false;
      }
   }

   private boolean isFinite(class_243 vec) {
      return vec != null && Double.isFinite(vec.field_1352) && Double.isFinite(vec.field_1351) && Double.isFinite(vec.field_1350);
   }

   private boolean isFinite(class_238 box) {
      return box != null
         && Double.isFinite(box.field_1323)
         && Double.isFinite(box.field_1322)
         && Double.isFinite(box.field_1321)
         && Double.isFinite(box.field_1320)
         && Double.isFinite(box.field_1325)
         && Double.isFinite(box.field_1324);
   }

   private void renderEntityBoxFill(class_4587 matrices, class_238 box, Color color) {
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_243 camera = this.mc.field_1773.method_19418().method_71156();
      float minX = (float)(box.field_1323 - camera.field_1352);
      float minY = (float)(box.field_1322 - camera.field_1351);
      float minZ = (float)(box.field_1321 - camera.field_1350);
      float maxX = (float)(box.field_1320 - camera.field_1352);
      float maxY = (float)(box.field_1325 - camera.field_1351);
      float maxZ = (float)(box.field_1324 - camera.field_1350);
      float r = color.getRed() / 255.0F;
      float g = color.getGreen() / 255.0F;
      float b = color.getBlue() / 255.0F;
      float a = color.getAlpha() / 255.0F;
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      AuraRender.drawColor(buffer, AuraRender.POS_COLOR_QUADS);
   }

   private void renderEntityBoxShaderFill(class_4587 matrices, class_238 box, class_243 camera, class_1297 entity) {
      Matrix4f matrix = matrices.method_23760().method_23761();
      ArrayList<Float> vertices = new ArrayList<>();
      double minX = box.field_1323 - camera.field_1352;
      double minY = box.field_1322 - camera.field_1351;
      double minZ = box.field_1321 - camera.field_1350;
      double maxX = box.field_1320 - camera.field_1352;
      double maxY = box.field_1325 - camera.field_1351;
      double maxZ = box.field_1324 - camera.field_1350;
      this.addShaderFace(vertices, minX, minY, minZ, maxX, maxY, maxZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, minX, maxY, maxZ);
      this.addShaderFace(vertices, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, maxZ, maxX, minY, maxZ, maxX, minY, minZ, minX, minY, minZ);
      this.addShaderFace(vertices, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, minZ, maxX, minY, minZ, maxX, maxY, minZ, minX, maxY, minZ);
      this.addShaderFace(vertices, minX, minY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, minX, minY, maxZ, minX, maxY, maxZ, maxX, maxY, maxZ);
      this.addShaderFace(vertices, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, maxZ, minX, minY, minZ, minX, maxY, minZ, minX, maxY, maxZ);
      this.addShaderFace(vertices, minX, minY, minZ, maxX, maxY, maxZ, maxX, minY, minZ, maxX, minY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
      BlockOutlineShaderUtil.render(
         this.toFloatArray(vertices),
         4,
         matrix,
         this.shaderAlpha.getIntValue() / 255.0F,
         1.0F,
         this.shader.getValue(),
         this.shaderSpeed.getFloatValue(),
         this.getShaderSeed(entity),
         this.getActiveFillColor() & 16777215
      );
   }

   private float getShaderSeed(class_1297 entity) {
      if (entity == null) {
         return 0.0F;
      }

      float h = (float)Math.sin(entity.method_5628() * 12.9898F) * 43758.547F;
      return h - (float)Math.floor(h);
   }

   private void renderEntityBoxOutline(class_4587 matrices, class_238 box, Color color, float lineWidth) {
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_243 camera = this.mc.field_1773.method_19418().method_71156();
      float adjustedLineWidth = Math.max(1.0F, Math.min(8.0F, lineWidth));
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
      float minX = (float)(box.field_1323 - camera.field_1352);
      float minY = (float)(box.field_1322 - camera.field_1351);
      float minZ = (float)(box.field_1321 - camera.field_1350);
      float maxX = (float)(box.field_1320 - camera.field_1352);
      float maxY = (float)(box.field_1325 - camera.field_1351);
      float maxZ = (float)(box.field_1324 - camera.field_1350);
      float r = color.getRed() / 255.0F;
      float g = color.getGreen() / 255.0F;
      float b = color.getBlue() / 255.0F;
      float a = color.getAlpha() / 255.0F;
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      AuraRender.drawColorLines(buffer, AuraRender.POS_COLOR_LINES, adjustedLineWidth);
   }

   private void addShaderFace(
      List<Float> out,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      double x1,
      double y1,
      double z1,
      double x2,
      double y2,
      double z2,
      double x3,
      double y3,
      double z3,
      double x4,
      double y4,
      double z4
   ) {
      this.addShaderPoint(out, x1, y1, z1, minX, minY, minZ, maxX, maxY, maxZ);
      this.addShaderPoint(out, x2, y2, z2, minX, minY, minZ, maxX, maxY, maxZ);
      this.addShaderPoint(out, x3, y3, z3, minX, minY, minZ, maxX, maxY, maxZ);
      this.addShaderPoint(out, x1, y1, z1, minX, minY, minZ, maxX, maxY, maxZ);
      this.addShaderPoint(out, x3, y3, z3, minX, minY, minZ, maxX, maxY, maxZ);
      this.addShaderPoint(out, x4, y4, z4, minX, minY, minZ, maxX, maxY, maxZ);
   }

   private void addShaderPoint(List<Float> out, double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      out.add((float)x);
      out.add((float)y);
      out.add((float)z);
      out.add(this.normalizeShaderLocal(x, minX, maxX));
      out.add(this.normalizeShaderLocal(y, minY, maxY));
      out.add(this.normalizeShaderLocal(z, minZ, maxZ));
   }

   private float normalizeShaderLocal(double value, double min, double max) {
      double size = max - min;
      return Math.abs(size) < 1.0E-6 ? 0.0F : (float)((value - min) / size);
   }

   private float[] toFloatArray(List<Float> values) {
      float[] result = new float[values.size()];

      for (int i = 0; i < values.size(); i++) {
         result[i] = values.get(i);
      }

      return result;
   }
}
