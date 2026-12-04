package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.LabelSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.MultiBooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.render.BlockOutlineShaderUtil;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_2397;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

public class Wave extends Module {
   static final String MODE_JUMP = "Прыжок";
   static final String MODE_HIT = "Удар";
   static final float JUMP_THICKNESS = 2.5F;
   static final float HIT_THICKNESS = 1.15F;
   static final float BASE_RADIUS_SPEED = 0.02F;
   static final float HIT_SPEED_BALANCE = 0.82F;
   final MultiBooleanSetting modes = new MultiBooleanSetting("Режимы", "Прыжок", "Удар");
   final LabelSetting jumpLabel = new LabelSetting("Прыжок").centered();
   final NumberSetting jumpRange = new NumberSetting("jump_range", 25.0, 10.0, 50.0, 1.0, () -> this.modes.isEnabled("Прыжок"));
   final NumberSetting jumpSpeed = new NumberSetting("jump_speed", 1.0, 0.3, 2.0, 0.1, () -> this.modes.isEnabled("Прыжок"));
   final BooleanSetting jumpFill = new BooleanSetting("jump_fill", true, () -> this.modes.isEnabled("Прыжок"));
   final NumberSetting jumpFillAlpha = new NumberSetting(
      "jump_fill_alpha", 0.3, 0.0, 1.0, 0.05, () -> this.modes.isEnabled("Прыжок") && this.jumpFill.getValue()
   );
   final BooleanSetting jumpShaderFill = new BooleanSetting("jump_shader", false, () -> this.modes.isEnabled("Прыжок") && this.jumpFill.getValue());
   final ModeSetting jumpShaderMode = new ModeSetting(
      "jump_shader_mode",
      "Волны",
      () -> this.modes.isEnabled("Прыжок") && this.jumpFill.getValue() && this.jumpShaderFill.getValue(),
      "Волны",
      "Плазма",
      "Вода",
      "Тень"
   );
   final NumberSetting jumpShaderSpeed = new NumberSetting(
      "jump_shader_speed", 1.0, 0.1, 1.0, 0.01, () -> this.modes.isEnabled("Прыжок") && this.jumpFill.getValue() && this.jumpShaderFill.getValue()
   );
   final BooleanSetting jumpCustomColor = new BooleanSetting("jump_custom_color", false, () -> this.modes.isEnabled("Прыжок"));
   final ColorSetting jumpColor = new ColorSetting(
      "jump_color", new Color(255, 255, 255), () -> this.modes.isEnabled("Прыжок") && this.jumpCustomColor.getValue()
   );
   final LabelSetting hitLabel = new LabelSetting("Удар").centered();
   final NumberSetting hitRange = new NumberSetting("hit_range", 15.0, 5.0, 25.0, 1.0, () -> this.modes.isEnabled("Удар"));
   final NumberSetting hitSpeed = new NumberSetting("hit_speed", 0.8, 0.3, 2.0, 0.1, () -> this.modes.isEnabled("Удар"));
   final BooleanSetting hitFill = new BooleanSetting("hit_fill", true, () -> this.modes.isEnabled("Удар"));
   final NumberSetting hitFillAlpha = new NumberSetting("hit_fill_alpha", 0.3, 0.0, 1.0, 0.05, () -> this.modes.isEnabled("Удар") && this.hitFill.getValue());
   final BooleanSetting hitShaderFill = new BooleanSetting("hit_shader", false, () -> this.modes.isEnabled("Удар") && this.hitFill.getValue());
   final ModeSetting hitShaderMode = new ModeSetting(
      "hit_shader_mode",
      "Волны",
      () -> this.modes.isEnabled("Удар") && this.hitFill.getValue() && this.hitShaderFill.getValue(),
      "Волны",
      "Плазма",
      "Вода",
      "Тень"
   );
   final NumberSetting hitShaderSpeed = new NumberSetting(
      "hit_shader_speed", 1.0, 0.1, 1.0, 0.01, () -> this.modes.isEnabled("Удар") && this.hitFill.getValue() && this.hitShaderFill.getValue()
   );
   final BooleanSetting hitCustomColor = new BooleanSetting("hit_custom_color", false, () -> this.modes.isEnabled("Удар"));
   final ColorSetting hitColor = new ColorSetting("hit_color", new Color(255, 255, 255), () -> this.modes.isEnabled("Удар") && this.hitCustomColor.getValue());
   final List<Wave$WaveInstance> waves = new ArrayList<>();

   public Wave() {
      super("Wave", "Волны при прыжке или ударе", Category.VISUALS);
      this.jumpRange.setDisplayName("Дальность");
      this.jumpSpeed.setDisplayName("Скорость");
      this.jumpFill.setDisplayName("Заливка");
      this.jumpFillAlpha.setDisplayName("Прозрачность заливки");
      this.jumpShaderFill.setDisplayName("Шейдер");
      this.jumpShaderMode.setDisplayName("Режим шейдера");
      this.jumpShaderSpeed.setDisplayName("Скорость шейдера");
      this.jumpCustomColor.setDisplayName("Свой цвет");
      this.jumpColor.setDisplayName("Цвет");
      this.hitRange.setDisplayName("Дальность");
      this.hitSpeed.setDisplayName("Скорость");
      this.hitFill.setDisplayName("Заливка");
      this.hitFillAlpha.setDisplayName("Прозрачность заливки");
      this.hitShaderFill.setDisplayName("Шейдер");
      this.hitShaderMode.setDisplayName("Режим шейдера");
      this.hitShaderSpeed.setDisplayName("Скорость шейдера");
      this.hitCustomColor.setDisplayName("Свой цвет");
      this.hitColor.setDisplayName("Цвет");
      this.jumpLabel.setDependency(() -> this.modes.isEnabled("Прыжок"));
      this.hitLabel.setDependency(() -> this.modes.isEnabled("Удар"));
      this.addSettings(
         this.modes,
         this.jumpLabel,
         this.jumpRange,
         this.jumpSpeed,
         this.jumpFill,
         this.jumpFillAlpha,
         this.jumpShaderFill,
         this.jumpShaderMode,
         this.jumpShaderSpeed,
         this.jumpCustomColor,
         this.jumpColor,
         this.hitLabel,
         this.hitRange,
         this.hitSpeed,
         this.hitFill,
         this.hitFillAlpha,
         this.hitShaderFill,
         this.hitShaderMode,
         this.hitShaderSpeed,
         this.hitCustomColor,
         this.hitColor
      );
   }

   public void onJump() {
      if (this.modes.isEnabled("Прыжок") && this.mc.field_1724 != null) {
         this.trimWaves(6);
         this.waves.add(new Wave$WaveInstance(this.mc.field_1724.method_73189(), "Прыжок"));
      }
   }

   public void onAttack(class_243 pos) {
      if (this.modes.isEnabled("Удар") && pos != null) {
         this.trimWaves(6);
         this.waves.add(new Wave$WaveInstance(pos, "Удар"));
      }
   }

   @Override
   public void onDisable() {
      this.waves.clear();
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (!this.waves.isEmpty()) {
         this.cleanupWaves();
         class_4587 matrices = context.matrixStack();
         class_243 cam = context.camera().method_71156();
         class_289 tessellator = class_289.method_1348();
         if (this.hasAnyFillEnabled()) {
            if (this.hasAnyShaderFillEnabled()) {
               this.renderShaderFill(matrices, cam);
            }

            if (this.hasAnyNormalFillEnabled()) {
               class_287 fillBuffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

               for (Wave$WaveInstance wave : this.waves) {
                  if (this.isFillEnabled(wave.kind) && !this.isShaderFillEnabled(wave.kind)) {
                     this.renderWave(wave, fillBuffer, matrices, cam, false, 1.0F);
                  }
               }

               try {
                  AuraRender.drawColor(fillBuffer, AuraRender.POS_COLOR_QUADS);
               } catch (Exception var9) {
               }
            }
         }

         class_287 lineBuffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

         for (Wave$WaveInstance wave : this.waves) {
            this.renderWave(wave, lineBuffer, matrices, cam, true, 1.0F);
         }

         try {
            AuraRender.drawColorLines(lineBuffer, AuraRender.POS_COLOR_LINES, 6.0F);
         } catch (Exception var8) {
         }
      }
   }

   void renderWave(Wave$WaveInstance wave, class_287 buffer, class_4587 matrices, class_243 cameraPos, boolean outline, float alphaMultiplier) {
      if (!(wave.pos.method_1025(cameraPos) > 9216.0)) {
         float currentRadius = this.getCurrentRadius(wave);
         double maxRange;
         if (!(currentRadius > (maxRange = this.getRange(wave.kind)))) {
            float thickness = this.getThickness(wave.kind);
            int radCeil = Math.min((int)Math.ceil(currentRadius), 42);
            class_2338 origin = class_2338.method_49638(wave.pos);
            Color activeColor = this.getActiveColor(wave.kind);
            float r = activeColor.getRed() / 255.0F;
            float g = activeColor.getGreen() / 255.0F;
            float b = activeColor.getBlue() / 255.0F;
            float alpha = 1.0F - currentRadius / (float)maxRange;
            if (!(alpha <= 0.0F)) {
               float finalAlpha = (outline ? alpha : alpha * this.getFillAlpha(wave.kind)) * alphaMultiplier;
               if (!(finalAlpha <= 0.005F)) {
                  for (int x = -radCeil; x <= radCeil; x++) {
                     for (int z = -radCeil; z <= radCeil; z++) {
                        double dist = Math.sqrt(x * x + z * z);
                        class_2338 finalPos;
                        if (!(dist < currentRadius - thickness) && !(dist > currentRadius) && (finalPos = this.findBlockPos(origin, x, z)) != null) {
                           boolean drawNorth = !this.isSolid(finalPos.method_10095());
                           boolean drawSouth = !this.isSolid(finalPos.method_10072());
                           boolean drawWest = !this.isSolid(finalPos.method_10067());
                           boolean drawEast = !this.isSolid(finalPos.method_10078());
                           matrices.method_22903();

                           try {
                              matrices.method_22904(
                                 finalPos.method_10263() - cameraPos.field_1352,
                                 finalPos.method_10264() - cameraPos.field_1351,
                                 finalPos.method_10260() - cameraPos.field_1350
                              );
                              Matrix4f matrix = matrices.method_23760().method_23761();
                              if (outline) {
                                 this.drawOutlineTop(buffer, matrix, r, g, b, finalAlpha);
                                 if (drawNorth) {
                                    this.drawOutlineSide(buffer, matrix, 2, r, g, b, finalAlpha);
                                 }

                                 if (drawSouth) {
                                    this.drawOutlineSide(buffer, matrix, 3, r, g, b, finalAlpha);
                                 }

                                 if (drawWest) {
                                    this.drawOutlineSide(buffer, matrix, 4, r, g, b, finalAlpha);
                                 }

                                 if (drawEast) {
                                    this.drawOutlineSide(buffer, matrix, 5, r, g, b, finalAlpha);
                                 }
                              } else {
                                 this.drawFilledBoxTop(buffer, matrix, r, g, b, finalAlpha);
                                 if (drawNorth) {
                                    this.drawFilledSide(buffer, matrix, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, r, g, b, finalAlpha);
                                 }

                                 if (drawSouth) {
                                    this.drawFilledSide(buffer, matrix, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, r, g, b, finalAlpha);
                                 }

                                 if (drawWest) {
                                    this.drawFilledSide(buffer, matrix, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, r, g, b, finalAlpha);
                                 }

                                 if (drawEast) {
                                    this.drawFilledSide(buffer, matrix, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, r, g, b, finalAlpha);
                                 }
                              }
                           } finally {
                              matrices.method_22909();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   double getRange(String kind) {
      return "Удар".equals(kind) ? this.hitRange.getValue() : this.jumpRange.getValue();
   }

   float getSpeedFactor(String kind) {
      return "Удар".equals(kind) ? this.hitSpeed.getFloatValue() * 0.82F : this.jumpSpeed.getFloatValue();
   }

   float getThickness(String kind) {
      return "Удар".equals(kind) ? 1.15F : 2.5F;
   }

   Color getActiveColor(String kind) {
      if ("Удар".equals(kind)) {
         return this.hitCustomColor.getValue() ? this.hitColor.getColor() : new Color(ThemeManager.INSTANCE.getVisualModulesColor(), true);
      } else {
         return this.jumpCustomColor.getValue() ? this.jumpColor.getColor() : new Color(ThemeManager.INSTANCE.getVisualModulesColor(), true);
      }
   }

   boolean isFillEnabled(String kind) {
      return "Удар".equals(kind) ? this.hitFill.getValue() : this.jumpFill.getValue();
   }

   float getFillAlpha(String kind) {
      return "Удар".equals(kind) ? this.hitFillAlpha.getFloatValue() : this.jumpFillAlpha.getFloatValue();
   }

   boolean isShaderFillEnabled(String kind) {
      return "Удар".equals(kind) ? this.hitShaderFill.getValue() : this.jumpShaderFill.getValue();
   }

   String getShaderMode(String kind) {
      return "Удар".equals(kind) ? this.hitShaderMode.getValue() : this.jumpShaderMode.getValue();
   }

   float getShaderSpeed(String kind) {
      return "Удар".equals(kind) ? this.hitShaderSpeed.getFloatValue() : this.jumpShaderSpeed.getFloatValue();
   }

   boolean hasAnyFillEnabled() {
      return this.modes.isEnabled("Прыжок") && this.jumpFill.getValue() || this.modes.isEnabled("Удар") && this.hitFill.getValue();
   }

   boolean hasAnyShaderFillEnabled() {
      return this.modes.isEnabled("Прыжок") && this.jumpFill.getValue() && this.jumpShaderFill.getValue()
         || this.modes.isEnabled("Удар") && this.hitFill.getValue() && this.hitShaderFill.getValue();
   }

   boolean hasAnyNormalFillEnabled() {
      return this.modes.isEnabled("Прыжок") && this.jumpFill.getValue() && !this.jumpShaderFill.getValue()
         || this.modes.isEnabled("Удар") && this.hitFill.getValue() && !this.hitShaderFill.getValue();
   }

   void renderShaderFill(class_4587 matrices, class_243 cameraPos) {
      Matrix4f matrix = matrices.method_23760().method_23761();

      for (Wave$WaveInstance wave : this.waves) {
         float opacity;
         if (this.isFillEnabled(wave.kind)
            && this.isShaderFillEnabled(wave.kind)
            && !((opacity = this.getWaveOpacity(wave, cameraPos) * this.getFillAlpha(wave.kind)) <= 0.005F)) {
            ArrayList<Float> vertices = new ArrayList<>();
            this.addShaderWaveFill(wave, vertices, cameraPos);
            if (!vertices.isEmpty()) {
               BlockOutlineShaderUtil.render(
                  this.toArray(vertices), 4, matrix, opacity, 6.0F, this.getShaderMode(wave.kind), this.getShaderSpeed(wave.kind), this.getShaderSeed(wave)
               );
            }
         }
      }
   }

   void addShaderWaveFill(Wave$WaveInstance wave, List<Float> out, class_243 cameraPos) {
      if (!(wave.pos.method_1025(cameraPos) > 9216.0)) {
         float currentRadius = this.getCurrentRadius(wave);
         if (!(currentRadius > this.getRange(wave.kind))) {
            float thickness = this.getThickness(wave.kind);
            int radCeil = Math.min((int)Math.ceil(currentRadius), 42);
            class_2338 origin = class_2338.method_49638(wave.pos);

            for (int x = -radCeil; x <= radCeil; x++) {
               for (int z = -radCeil; z <= radCeil; z++) {
                  double dist = Math.sqrt(x * x + z * z);
                  class_2338 finalPos;
                  if (!(dist < currentRadius - thickness) && !(dist > currentRadius) && (finalPos = this.findBlockPos(origin, x, z)) != null) {
                     double minX = finalPos.method_10263() - cameraPos.field_1352;
                     double minY = finalPos.method_10264() - cameraPos.field_1351;
                     double minZ = finalPos.method_10260() - cameraPos.field_1350;
                     double maxX = minX + 1.0;
                     double maxY = minY + 1.0;
                     double maxZ = minZ + 1.0;
                     this.addShaderBlock(
                        out,
                        minX,
                        minY,
                        minZ,
                        maxX,
                        maxY,
                        maxZ,
                        !this.isSolid(finalPos.method_10095()),
                        !this.isSolid(finalPos.method_10072()),
                        !this.isSolid(finalPos.method_10067()),
                        !this.isSolid(finalPos.method_10078())
                     );
                  }
               }
            }
         }
      }
   }

   float getWaveOpacity(Wave$WaveInstance wave, class_243 cameraPos) {
      if (wave.pos.method_1025(cameraPos) > 9216.0) {
         return 0.0F;
      }

      float currentRadius = this.getCurrentRadius(wave);
      double maxRange;
      return currentRadius > (maxRange = this.getRange(wave.kind)) ? 0.0F : Math.max(0.0F, 1.0F - currentRadius / (float)maxRange);
   }

   float getCurrentRadius(Wave$WaveInstance wave) {
      long age = System.currentTimeMillis() - wave.creationTime;
      return (float)age * 0.02F * this.getSpeedFactor(wave.kind);
   }

   float getShaderSeed(Wave$WaveInstance wave) {
      double value = wave.pos.field_1352 * 31.0 + wave.pos.field_1351 * 17.0 + wave.pos.field_1350 * 13.0;
      return (float)(value - Math.floor(value / 997.0) * 997.0);
   }

   void addShaderBlock(
      List<Float> out, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, boolean north, boolean south, boolean west, boolean east
   ) {
      double topY = maxY + 0.001;
      this.addShaderFace(out, minX, minY, minZ, maxX, topY, maxZ, minX, topY, minZ, minX, topY, maxZ, maxX, topY, maxZ, maxX, topY, minZ);
      if (north) {
         this.addShaderFace(out, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ);
      }

      if (south) {
         this.addShaderFace(out, minX, minY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ);
      }

      if (west) {
         this.addShaderFace(out, minX, minY, minZ, maxX, maxY, maxZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ);
      }

      if (east) {
         this.addShaderFace(out, minX, minY, minZ, maxX, maxY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ);
      }
   }

   void addShaderFace(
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

   void addShaderPoint(List<Float> out, double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      out.add((float)x);
      out.add((float)y);
      out.add((float)z);
      out.add(this.normalizeLocal(x, minX, maxX));
      out.add(this.normalizeLocal(y, minY, maxY));
      out.add(this.normalizeLocal(z, minZ, maxZ));
   }

   float normalizeLocal(double value, double min, double max) {
      double size = max - min;
      return Math.abs(size) < 1.0E-6 ? 0.0F : (float)((value - min) / size);
   }

   float[] toArray(List<Float> values) {
      float[] result = new float[values.size()];

      for (int i = 0; i < values.size(); i++) {
         result[i] = values.get(i);
      }

      return result;
   }

   class_2338 findBlockPos(class_2338 origin, int x, int z) {
      int scanRange = 18;

      for (int dy = 0; dy <= scanRange; dy++) {
         class_2338 checkDown = origin.method_10069(x, -1 - dy, z);
         if (this.isSolid(checkDown) && !this.isSolid(checkDown.method_10084())) {
            return checkDown;
         }

         class_2338 checkUp;
         if (dy > 0 && this.isSolid(checkUp = origin.method_10069(x, -1 + dy, z)) && !this.isSolid(checkUp.method_10084())) {
            return checkUp;
         }
      }

      return null;
   }

   void drawFilledBoxTop(class_287 buffer, Matrix4f mat, float r, float g, float b, float a) {
      buffer.method_22918(mat, 0.0F, 1.001F, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 0.0F, 1.001F, 1.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 1.0F, 1.001F, 1.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 1.0F, 1.001F, 0.0F).method_22915(r, g, b, a);
   }

   void drawFilledSide(class_287 buffer, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
      if (x1 == x2) {
         buffer.method_22918(mat, x1, y1, z2).method_22915(r, g, b, a);
         buffer.method_22918(mat, x1, y2, z2).method_22915(r, g, b, a);
         buffer.method_22918(mat, x1, y2, z1).method_22915(r, g, b, a);
         buffer.method_22918(mat, x1, y1, z1).method_22915(r, g, b, a);
      } else if (z1 == z2) {
         buffer.method_22918(mat, x1, y1, z1).method_22915(r, g, b, a);
         buffer.method_22918(mat, x1, y2, z1).method_22915(r, g, b, a);
         buffer.method_22918(mat, x2, y2, z1).method_22915(r, g, b, a);
         buffer.method_22918(mat, x2, y1, z1).method_22915(r, g, b, a);
      }
   }

   void drawOutlineTop(class_287 buffer, Matrix4f mat, float r, float g, float b, float a) {
      buffer.method_22918(mat, 0.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 1.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 1.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 1.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 1.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 0.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 0.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
      buffer.method_22918(mat, 0.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
   }

   void drawOutlineSide(class_287 buffer, Matrix4f mat, int side, float r, float g, float b, float a) {
      if (side == 2) {
         buffer.method_22918(mat, 0.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
      } else if (side == 3) {
         buffer.method_22918(mat, 0.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
      } else if (side == 4) {
         buffer.method_22918(mat, 0.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 0.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
      } else if (side == 5) {
         buffer.method_22918(mat, 1.0F, 1.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 1.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(mat, 1.0F, 1.0F, 0.0F).method_22915(r, g, b, a);
      }
   }

   boolean isSolid(class_2338 pos) {
      if (this.mc.field_1687 == null) {
         return false;
      } else {
         class_2680 state = this.mc.field_1687.method_8320(pos);
         if (state.method_26215()) {
            return false;
         } else {
            return state.method_26204() instanceof class_2397 ? false : state.method_26234(this.mc.field_1687, pos) && state.method_26216();
         }
      }
   }

   void cleanupWaves() {
      this.waves.removeIf(wave -> {
         long age = System.currentTimeMillis() - wave.creationTime;
         float radius = (float)age * 0.02F * this.getSpeedFactor(wave.kind);
         return radius > this.getRange(wave.kind) + 5.0;
      });
   }

   void trimWaves(int max) {
      while (this.waves.size() >= max) {
         this.waves.remove(0);
      }
   }
}
