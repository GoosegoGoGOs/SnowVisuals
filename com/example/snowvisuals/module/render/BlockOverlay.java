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
import com.example.snowvisuals.util.color.ColorUtil;
import com.example.snowvisuals.util.render.BlockOutlineShaderUtil;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_239.class_240;
import org.joml.Matrix4f;

public class BlockOverlay extends Module {
   private final ModeSetting mode = new ModeSetting("Режим", "Обычный", "Обычный", "Шейдер");
   private final ModeSetting shader = new ModeSetting(
      "Шейдер",
      "Волны",
      () -> this.mode.is("Шейдер"),
      "Волны",
      "Плазма",
      "Вода",
      "Тень",
      "Звёзды",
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
   private final NumberSetting shaderSpeed = new NumberSetting("Скорость шейдера", 1.0, 0.1, 1.0, 0.01, () -> this.mode.is("Шейдер"));
   private final NumberSetting alpha = new NumberSetting("Прозрачность контура", 150.0, 0.0, 255.0, 1.0, () -> !this.mode.is("Шейдер"));
   private final NumberSetting switchAnimationSpeed = new NumberSetting("Скорость анимации", 2.0, 1.0, 3.0, 0.1);
   private final BooleanSetting threeD = new BooleanSetting("3D", true);
   private final BooleanSetting fill = new BooleanSetting("Показывать заливку", true, () -> !this.mode.is("Шейдер"));
   private final NumberSetting fillAlpha = new NumberSetting(
      "Прозрачность заливки", 50.0, 0.0, 255.0, 1.0, () -> this.mode.is("Шейдер") || this.fill.getValue()
   );
   private final BooleanSetting customColor = new BooleanSetting("Свой цвет", false, () -> !this.mode.is("Шейдер"));
   private final ColorSetting color1 = new ColorSetting("Цвет 1", new Color(255, 255, 255), () -> !this.mode.is("Шейдер") && this.customColor.getValue());
   private final BooleanSetting useGradient = new BooleanSetting("Градиент", true, () -> !this.mode.is("Шейдер"));
   private final ColorSetting color2 = new ColorSetting("Цвет 2", new Color(0, 150, 255), () -> !this.mode.is("Шейдер") && this.useGradient.getValue());
   private static final float LINE_WIDTH = 6.5F;
   private static final float BASE_SWITCH_ANIMATION_MS = 140.0F;
   private class_2338 animatedBlockPos;
   private List<class_238> previousBoxes = new ArrayList<>();
   private List<class_238> targetBoxes = new ArrayList<>();
   private long switchStartedAt;

   public BlockOverlay() {
      super("BlockOverlay", "Обводка блоков", Category.VISUALS);
      this.addSettings(
         this.mode,
         this.shader,
         this.shaderSpeed,
         this.switchAnimationSpeed,
         this.alpha,
         this.threeD,
         this.fill,
         this.fillAlpha,
         this.customColor,
         this.color1,
         this.useGradient,
         this.color2
      );
   }

   public static boolean shouldHideVanillaOutline() {
      BlockOverlay module = ModuleManager.INSTANCE.getModule(BlockOverlay.class);
      return module != null && module.isEnabled();
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         boolean shaderMode = this.mode.is("Шейдер");
         boolean drawFill = (shaderMode || this.fill.getValue()) && this.fillAlpha.getIntValue() > 0;
         boolean drawOutline = !shaderMode && this.alpha.getIntValue() > 0;
         if (drawFill || drawOutline) {
            class_239 hitResult = this.mc.field_1765;
            if (hitResult != null && hitResult.method_17783() == class_240.field_1332) {
               class_3965 blockHitResult = (class_3965)hitResult;
               class_2338 blockPos = blockHitResult.method_17777();
               class_243 cameraPos = context.camera().method_71156();
               if (cameraPos.method_1028(blockPos.method_10263(), blockPos.method_10264(), blockPos.method_10260()) > 10000.0) {
                  this.resetSwitchAnimation();
               } else {
                  class_265 shape = this.mc.field_1687.method_8320(blockPos).method_26218(this.mc.field_1687, blockPos);
                  if (shape.method_1110()) {
                     this.resetSwitchAnimation();
                  } else {
                     ArrayList<class_238> rawBoxes = new ArrayList<>();
                     shape.method_1089(
                        (minX, minY, minZ, maxX, maxY, maxZ) -> rawBoxes.add(
                           new class_238(minX, minY, minZ, maxX, maxY, maxZ).method_996(blockPos).method_1014(0.002)
                        )
                     );
                     List<class_238> boxes = this.animateSwitch(blockPos, rawBoxes);
                     boolean depthTest = !this.threeD.getValue();
                     class_4587 matrices = context.matrixStack();
                     if (shaderMode) {
                        this.renderShaderFill(matrices, boxes, cameraPos);
                     } else {
                        if (drawFill) {
                           this.renderThemeFill(matrices, boxes, cameraPos, depthTest);
                        }

                        if (drawOutline) {
                           this.renderThemeOutline(matrices, boxes, cameraPos, depthTest);
                        }
                     }
                  }
               }
            } else {
               this.resetSwitchAnimation();
            }
         }
      }
   }

   private List<class_238> animateSwitch(class_2338 blockPos, List<class_238> newBoxes) {
      if (newBoxes.isEmpty()) {
         this.resetSwitchAnimation();
         return newBoxes;
      }

      if (this.animatedBlockPos == null) {
         this.animatedBlockPos = blockPos.method_10062();
         this.previousBoxes = this.copyBoxes(newBoxes);
         this.targetBoxes = this.copyBoxes(newBoxes);
         this.switchStartedAt = System.currentTimeMillis() - this.getSwitchAnimationDurationMs();
         return this.targetBoxes;
      }

      if (!this.animatedBlockPos.equals(blockPos)) {
         List<class_238> currentBoxes = this.currentAnimatedBoxes();
         this.previousBoxes = currentBoxes.isEmpty() ? this.copyBoxes(newBoxes) : currentBoxes;
         this.targetBoxes = this.copyBoxes(newBoxes);
         this.animatedBlockPos = blockPos.method_10062();
         this.switchStartedAt = System.currentTimeMillis();
      } else if (!this.sameBoxes(this.targetBoxes, newBoxes)) {
         this.previousBoxes = this.currentAnimatedBoxes();
         this.targetBoxes = this.copyBoxes(newBoxes);
         this.switchStartedAt = System.currentTimeMillis();
      }

      return this.currentAnimatedBoxes();
   }

   private List<class_238> currentAnimatedBoxes() {
      if (this.targetBoxes.isEmpty()) {
         return this.targetBoxes;
      }

      if (this.previousBoxes.size() != this.targetBoxes.size()) {
         return this.targetBoxes;
      }

      float progress = (float)(System.currentTimeMillis() - this.switchStartedAt) / (float)this.getSwitchAnimationDurationMs();
      if (progress >= 1.0F) {
         return this.targetBoxes;
      }

      progress = this.smoothStep(Math.max(0.0F, Math.min(1.0F, progress)));
      ArrayList<class_238> boxes = new ArrayList<>(this.targetBoxes.size());

      for (int i = 0; i < this.targetBoxes.size(); i++) {
         boxes.add(this.lerpBox(this.previousBoxes.get(i), this.targetBoxes.get(i), progress));
      }

      return boxes;
   }

   private class_238 lerpBox(class_238 from, class_238 to, float progress) {
      return new class_238(
         this.lerp(from.field_1323, to.field_1323, progress),
         this.lerp(from.field_1322, to.field_1322, progress),
         this.lerp(from.field_1321, to.field_1321, progress),
         this.lerp(from.field_1320, to.field_1320, progress),
         this.lerp(from.field_1325, to.field_1325, progress),
         this.lerp(from.field_1324, to.field_1324, progress)
      );
   }

   private double lerp(double from, double to, float progress) {
      return from + (to - from) * progress;
   }

   private float smoothStep(float value) {
      return value * value * (3.0F - 2.0F * value);
   }

   private long getSwitchAnimationDurationMs() {
      float speed = Math.max(1.0F, Math.min(3.0F, this.switchAnimationSpeed.getFloatValue()));
      return Math.max(35L, Math.round(280.0F / speed));
   }

   private boolean sameBoxes(List<class_238> first, List<class_238> second) {
      if (first.size() != second.size()) {
         return false;
      }

      for (int i = 0; i < first.size(); i++) {
         class_238 a = first.get(i);
         class_238 b = second.get(i);
         if (Math.abs(a.field_1323 - b.field_1323) > 1.0E-5
            || Math.abs(a.field_1322 - b.field_1322) > 1.0E-5
            || Math.abs(a.field_1321 - b.field_1321) > 1.0E-5
            || Math.abs(a.field_1320 - b.field_1320) > 1.0E-5
            || Math.abs(a.field_1325 - b.field_1325) > 1.0E-5
            || Math.abs(a.field_1324 - b.field_1324) > 1.0E-5) {
            return false;
         }
      }

      return true;
   }

   private List<class_238> copyBoxes(List<class_238> boxes) {
      return new ArrayList<>(boxes);
   }

   private void resetSwitchAnimation() {
      this.animatedBlockPos = null;
      this.previousBoxes.clear();
      this.targetBoxes.clear();
   }

   @Override
   public void onDisable() {
      this.resetSwitchAnimation();
   }

   private void renderThemeFill(class_4587 matrices, List<class_238> boxes, class_243 cameraPos, boolean depthTest) {
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);

      for (class_238 box : boxes) {
         this.renderBoxFill(buffer, matrices, box, cameraPos, this.fillAlpha.getIntValue());
      }

      AuraRender.drawColor(buffer, depthTest ? AuraRender.POS_COLOR_QUADS : AuraRender.POS_COLOR_QUADS_NODEPTH);
   }

   private void renderThemeOutline(class_4587 matrices, List<class_238> boxes, class_243 cameraPos, boolean depthTest) {
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);

      for (class_238 box : boxes) {
         this.renderBoxOutline(buffer, matrices, box, cameraPos, this.alpha.getIntValue());
      }

      AuraRender.drawColorLines(buffer, depthTest ? AuraRender.POS_COLOR_LINES : AuraRender.POS_COLOR_LINES_NODEPTH, 6.5F);
   }

   private void renderShaderFill(class_4587 matrices, List<class_238> boxes, class_243 cameraPos) {
      Matrix4f matrix = matrices.method_23760().method_23761();
      ArrayList<Float> vertices = new ArrayList<>();

      for (class_238 box : boxes) {
         this.addShaderFill(vertices, box, cameraPos);
      }

      int tint = this.customColor.getValue() ? this.color1.getColor().getRGB() & 16777215 : ThemeManager.INSTANCE.getVisualModulesColor() & 16777215;
      BlockOutlineShaderUtil.render(
         this.toArray(vertices),
         4,
         matrix,
         this.fillAlpha.getIntValue() / 255.0F,
         6.5F,
         this.shader.getValue(),
         this.shaderSpeed.getFloatValue(),
         0.0F,
         tint,
         this.threeD.getValue()
      );
   }

   private int getColor(double x, double y, double z, int alphaVal) {
      int color = this.customColor.getValue() ? this.color1.getColor().getRGB() : ThemeManager.INSTANCE.getVisualModulesColor();
      if (this.useGradient.getValue()) {
         int second = this.customColor.getValue() ? this.color2.getColor().getRGB() : ColorUtil.brighten(color, 0.45F);
         float phase = (float)((Math.sin((x + y + z + System.currentTimeMillis() * 0.004) * 0.7) + 1.0) * 0.5);
         color = ColorUtil.lerpColor(color, second, phase);
      }

      return alphaVal << 24 | color & 16777215;
   }

   private void vertex(class_287 buffer, Matrix4f matrix, double x, double y, double z, int alphaValue) {
      int color = this.getColor(x, y, z, alphaValue);
      buffer.method_22918(matrix, (float)x, (float)y, (float)z)
         .method_22915((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >> 24 & 0xFF) / 255.0F);
   }

   private void renderBoxFill(class_287 buffer, class_4587 matrices, class_238 box, class_243 cam, int alphaValue) {
      Matrix4f mat = matrices.method_23760().method_23761();
      double minX = box.field_1323 - cam.field_1352;
      double minY = box.field_1322 - cam.field_1351;
      double minZ = box.field_1321 - cam.field_1350;
      double maxX = box.field_1320 - cam.field_1352;
      double maxY = box.field_1325 - cam.field_1351;
      double maxZ = box.field_1324 - cam.field_1350;
      if (this.threeD.getValue() || cam.field_1351 < box.field_1322) {
         this.vertex(buffer, mat, minX, minY, minZ, alphaValue);
         this.vertex(buffer, mat, maxX, minY, minZ, alphaValue);
         this.vertex(buffer, mat, maxX, minY, maxZ, alphaValue);
         this.vertex(buffer, mat, minX, minY, maxZ, alphaValue);
      }

      if (this.threeD.getValue() || cam.field_1351 > box.field_1325) {
         this.vertex(buffer, mat, minX, maxY, minZ, alphaValue);
         this.vertex(buffer, mat, minX, maxY, maxZ, alphaValue);
         this.vertex(buffer, mat, maxX, maxY, maxZ, alphaValue);
         this.vertex(buffer, mat, maxX, maxY, minZ, alphaValue);
      }

      if (this.threeD.getValue() || cam.field_1350 < box.field_1321) {
         this.vertex(buffer, mat, minX, minY, minZ, alphaValue);
         this.vertex(buffer, mat, minX, maxY, minZ, alphaValue);
         this.vertex(buffer, mat, maxX, maxY, minZ, alphaValue);
         this.vertex(buffer, mat, maxX, minY, minZ, alphaValue);
      }

      if (this.threeD.getValue() || cam.field_1350 > box.field_1324) {
         this.vertex(buffer, mat, maxX, minY, maxZ, alphaValue);
         this.vertex(buffer, mat, maxX, maxY, maxZ, alphaValue);
         this.vertex(buffer, mat, minX, maxY, maxZ, alphaValue);
         this.vertex(buffer, mat, minX, minY, maxZ, alphaValue);
      }

      if (this.threeD.getValue() || cam.field_1352 < box.field_1323) {
         this.vertex(buffer, mat, minX, minY, maxZ, alphaValue);
         this.vertex(buffer, mat, minX, maxY, maxZ, alphaValue);
         this.vertex(buffer, mat, minX, maxY, minZ, alphaValue);
         this.vertex(buffer, mat, minX, minY, minZ, alphaValue);
      }

      if (this.threeD.getValue() || cam.field_1352 > box.field_1320) {
         this.vertex(buffer, mat, maxX, minY, minZ, alphaValue);
         this.vertex(buffer, mat, maxX, maxY, minZ, alphaValue);
         this.vertex(buffer, mat, maxX, maxY, maxZ, alphaValue);
         this.vertex(buffer, mat, maxX, minY, maxZ, alphaValue);
      }
   }

   private void renderBoxOutline(class_287 buffer, class_4587 matrices, class_238 box, class_243 cam, int alphaValue) {
      Matrix4f mat = matrices.method_23760().method_23761();
      double minX = box.field_1323 - cam.field_1352;
      double minY = box.field_1322 - cam.field_1351;
      double minZ = box.field_1321 - cam.field_1350;
      double maxX = box.field_1320 - cam.field_1352;
      double maxY = box.field_1325 - cam.field_1351;
      double maxZ = box.field_1324 - cam.field_1350;
      this.addLine(buffer, mat, minX, minY, minZ, maxX, minY, minZ, alphaValue);
      this.addLine(buffer, mat, maxX, minY, minZ, maxX, minY, maxZ, alphaValue);
      this.addLine(buffer, mat, maxX, minY, maxZ, minX, minY, maxZ, alphaValue);
      this.addLine(buffer, mat, minX, minY, maxZ, minX, minY, minZ, alphaValue);
      this.addLine(buffer, mat, minX, maxY, minZ, maxX, maxY, minZ, alphaValue);
      this.addLine(buffer, mat, maxX, maxY, minZ, maxX, maxY, maxZ, alphaValue);
      this.addLine(buffer, mat, maxX, maxY, maxZ, minX, maxY, maxZ, alphaValue);
      this.addLine(buffer, mat, minX, maxY, maxZ, minX, maxY, minZ, alphaValue);
      this.addLine(buffer, mat, minX, minY, minZ, minX, maxY, minZ, alphaValue);
      this.addLine(buffer, mat, maxX, minY, minZ, maxX, maxY, minZ, alphaValue);
      this.addLine(buffer, mat, maxX, minY, maxZ, maxX, maxY, maxZ, alphaValue);
      this.addLine(buffer, mat, minX, minY, maxZ, minX, maxY, maxZ, alphaValue);
   }

   private void addLine(class_287 buffer, Matrix4f matrix, double x1, double y1, double z1, double x2, double y2, double z2, int alphaValue) {
      this.vertex(buffer, matrix, x1, y1, z1, alphaValue);
      this.vertex(buffer, matrix, x2, y2, z2, alphaValue);
   }

   private void addShaderFill(List<Float> out, class_238 box, class_243 cam) {
      double minX = box.field_1323 - cam.field_1352;
      double minY = box.field_1322 - cam.field_1351;
      double minZ = box.field_1321 - cam.field_1350;
      double maxX = box.field_1320 - cam.field_1352;
      double maxY = box.field_1325 - cam.field_1351;
      double maxZ = box.field_1324 - cam.field_1350;
      if (this.threeD.getValue() || cam.field_1351 < box.field_1322) {
         this.addFace(out, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
      }

      if (this.threeD.getValue() || cam.field_1351 > box.field_1325) {
         this.addFace(out, minX, minY, minZ, maxX, maxY, maxZ, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
      }

      if (this.threeD.getValue() || cam.field_1350 < box.field_1321) {
         this.addFace(out, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ);
      }

      if (this.threeD.getValue() || cam.field_1350 > box.field_1324) {
         this.addFace(out, minX, minY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ);
      }

      if (this.threeD.getValue() || cam.field_1352 < box.field_1323) {
         this.addFace(out, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ);
      }

      if (this.threeD.getValue() || cam.field_1352 > box.field_1320) {
         this.addFace(out, minX, minY, minZ, maxX, maxY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ);
      }
   }

   private void addFace(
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
      this.addPoint(out, x1, y1, z1, minX, minY, minZ, maxX, maxY, maxZ);
      this.addPoint(out, x2, y2, z2, minX, minY, minZ, maxX, maxY, maxZ);
      this.addPoint(out, x3, y3, z3, minX, minY, minZ, maxX, maxY, maxZ);
      this.addPoint(out, x1, y1, z1, minX, minY, minZ, maxX, maxY, maxZ);
      this.addPoint(out, x3, y3, z3, minX, minY, minZ, maxX, maxY, maxZ);
      this.addPoint(out, x4, y4, z4, minX, minY, minZ, maxX, maxY, maxZ);
   }

   private void addPoint(List<Float> out, double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      out.add((float)x);
      out.add((float)y);
      out.add((float)z);
      out.add(this.normalizeLocal(x, minX, maxX));
      out.add(this.normalizeLocal(y, minY, maxY));
      out.add(this.normalizeLocal(z, minZ, maxZ));
   }

   private float normalizeLocal(double value, double min, double max) {
      double size = max - min;
      return Math.abs(size) < 1.0E-6 ? 0.0F : (float)((value - min) / size);
   }

   private float[] toArray(List<Float> values) {
      float[] result = new float[values.size()];

      for (int i = 0; i < values.size(); i++) {
         result[i] = values.get(i);
      }

      return result;
   }
}
