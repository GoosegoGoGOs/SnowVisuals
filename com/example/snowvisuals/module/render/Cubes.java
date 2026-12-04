package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;

public class Cubes extends Module {
   static final class_2960 GLOW_TEX = class_2960.method_60655("snowvisuals", "textures/glow.png");
   static final float DEFAULT_SPAWN_RADIUS = 12.0F;
   static final float PARTICLE_SIZE = 0.18F;
   static final float PARTICLE_SPEED = 0.25F;
   static final float TICK_SIMULATION_SCALE = 3.0F;
   static final float GLOW_INTENSITY = 1.7F;
   static final byte[][] CUBE_EDGES = new byte[][]{
      {-1, -1, -1, 1, -1, -1},
      {1, -1, -1, 1, -1, 1},
      {1, -1, 1, -1, -1, 1},
      {-1, -1, 1, -1, -1, -1},
      {-1, 1, -1, 1, 1, -1},
      {1, 1, -1, 1, 1, 1},
      {1, 1, 1, -1, 1, 1},
      {-1, 1, 1, -1, 1, -1},
      {-1, -1, -1, -1, 1, -1},
      {1, -1, -1, 1, 1, -1},
      {1, -1, 1, 1, 1, 1},
      {-1, -1, 1, -1, 1, 1}
   };
   static final byte[][] TRIANGLE_EDGES = new byte[][]{{0, 1}, {0, 2}, {0, 3}, {0, 4}, {1, 2}, {2, 3}, {3, 4}, {4, 1}};
   static final float[] GLOW_SCALES = new float[]{10.0F, 6.0F, 3.5F};
   static final float[] GLOW_ALPHA_SCALES = new float[]{0.06F, 0.14F, 0.25F};
   public static final ModeSetting animation = new ModeSetting("Анимация", "Разлет", "Разлет", "Падение");
   public static final ModeSetting shape = new ModeSetting("Форма", "Кубы", "Кубы", "Треугольники");
   public static final NumberSetting count = new NumberSetting("Количество", 30.0, 5.0, 100.0, 1.0);
   public static final NumberSetting size = new NumberSetting("Размер", 1.0, 0.1, 3.0, 0.1);
   public static final NumberSetting speed = new NumberSetting("Скорость", 1.0, 0.1, 5.0, 0.1);
   public static final NumberSetting distance = new NumberSetting("Дальность от игрока", 12.0, 5.0, 24.0, 0.5);
   public static final NumberSetting glowStrength = new NumberSetting("Сила свечения", 1.0, 0.5, 1.5, 0.05);
   public static final BooleanSetting useCustomColor = new BooleanSetting("Свой цвет", false);
   public static final ColorSetting color = new ColorSetting("Цвет", new Color(120, 200, 255), () -> useCustomColor.getValue());
   final List<Cubes$CubeParticle> cubes = new ArrayList<>();
   final List<Cubes$CubeParticle> visibleCubes = new ArrayList<>();
   final Random random = new Random();
   boolean lastAttackPressed;
   float cr;
   float cg;
   float cb;

   public Cubes() {
      super("Cubes", "3D Кубы по миру", Category.VISUALS);
      this.addSettings(animation, shape, count, size, speed, distance, glowStrength, useCustomColor, color);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.cubes.clear();
   }

   @Override
   public void onDisable() {
      this.cubes.clear();
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_4184 camera = context.camera();
         boolean attackPressed = this.mc.field_1690.field_1886.method_1434();
         if (attackPressed && !this.lastAttackPressed) {
            this.applyHitImpulseFromCrosshair(camera);
         }

         this.lastAttackPressed = attackPressed;
         this.renderCubes(context, camera);
      }
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         this.updateCubes();
      }
   }

   int themeColor() {
      return useCustomColor.getValue() ? color.getValue() & 16777215 : ThemeManager.INSTANCE.getVisualModulesColor() & 16777215;
   }

   void applyHitImpulseFromCrosshair(class_4184 camera) {
      if (!this.cubes.isEmpty() && camera != null) {
         class_243 origin = camera.method_71156();
         float yaw = (float)Math.toRadians(camera.method_19330());
         float pitch = (float)Math.toRadians(camera.method_19329());
         double dirX = -class_3532.method_15374(yaw) * class_3532.method_15362(pitch);
         double dirY = -class_3532.method_15374(pitch);
         double dirZ = class_3532.method_15362(yaw) * class_3532.method_15362(pitch);
         Cubes$CubeParticle best = null;
         double bestT = Double.MAX_VALUE;
         int sz = this.cubes.size();

         for (int i = 0; i < sz; i++) {
            Cubes$CubeParticle p = this.cubes.get(i);
            double opX = p.x - origin.field_1352;
            double opY = p.y - origin.field_1351;
            double opZ = p.z - origin.field_1350;
            double t = opX * dirX + opY * dirY + opZ * dirZ;
            double closestZ;
            double dz;
            double closestY;
            double dy;
            double closestX;
            double dx;
            if (!(t < 0.0)
               && !(t > 128.0)
               && !(
                  (dx = p.x - (closestX = origin.field_1352 + dirX * t)) * dx
                        + (dy = p.y - (closestY = origin.field_1351 + dirY * t)) * dy
                        + (dz = p.z - (closestZ = origin.field_1350 + dirZ * t)) * dz
                     > 1.32
               )
               && !(t >= bestT)) {
               bestT = t;
               best = p;
            }
         }

         if (best != null) {
            double force = 0.08 * speed.getFloatValue();
            best.vx = (float)(best.vx + dirX * force);
            best.vy = (float)(best.vy + (dirY * force + 0.02));
            best.vz = (float)(best.vz + dirZ * force);
         }
      }
   }

   void updateCubes() {
      int target = count.getIntValue();
      int currentSize = this.cubes.size();
      if (currentSize < target) {
         int toAdd = Math.min(target - currentSize, 10);

         for (int i = 0; i < toAdd; i++) {
            this.cubes.add(this.spawnCube());
         }
      } else if (currentSize > target) {
         this.cubes.subList(target, currentSize).clear();
      }

      float spd = 0.25F * speed.getFloatValue() * 3.0F;
      float maxR = distance.getFloatValue();
      boolean falling = animation.is("Падение");
      class_243 playerPos = this.mc.field_1724.method_73189();
      double recycleRadius = maxR * 1.75;
      double maxRSq = recycleRadius * recycleRadius;

      for (int i = this.cubes.size() - 1; i >= 0; i--) {
         Cubes$CubeParticle p = this.cubes.get(i);
         p.prevX = p.x;
         p.prevY = p.y;
         p.prevZ = p.z;
         p.prevRotX = p.rotX;
         p.prevRotY = p.rotY;
         p.prevRotZ = p.rotZ;
         if (falling) {
            p.wobblePhase += 0.06F * spd;
            p.x = p.x + (p.vx * spd + Math.sin(p.wobblePhase + p.wobbleOffset) * 0.0024F * spd);
            p.y = p.y + p.vy * spd;
            p.z = p.z + (p.vz * spd + Math.cos(p.wobblePhase * 0.8F + p.wobbleOffset) * 0.002F * spd);
            p.vy = Math.max(p.vy - 8.0E-5F * spd, -0.032F);
            p.rotX = p.rotX + p.rotSpeedX * 0.2F * spd;
            p.rotY = p.rotY + p.rotSpeedY * 0.2F * spd;
            p.rotZ = p.rotZ + p.rotSpeedZ * 0.2F * spd;
         } else {
            p.x = p.x + p.vx * spd;
            p.y = p.y + p.vy * spd;
            p.z = p.z + p.vz * spd;
            p.rotX = p.rotX + p.rotSpeedX * spd;
            p.rotY = p.rotY + p.rotSpeedY * spd;
            p.rotZ = p.rotZ + p.rotSpeedZ * spd;
            p.vx *= 0.995F;
            p.vy *= 0.995F;
            p.vz *= 0.995F;
         }

         p.life--;
         double dx = p.x - playerPos.field_1352;
         double dy = p.y - playerPos.field_1351;
         double dz = p.z - playerPos.field_1350;
         double distSq = dx * dx + dy * dy + dz * dz;
         if (p.life <= 0 || distSq > maxRSq || falling && p.y < playerPos.field_1351 - 2.5) {
            this.cubes.remove(i);
            this.cubes.add(this.spawnCube());
         }
      }
   }

   void renderCubes(WorldRenderContext context, class_4184 camera) {
      if (this.mc.field_1724 != null) {
         class_4587 ms = context.matrixStack();
         class_243 cam = camera.method_71156();
         float s = 0.18F * size.getFloatValue();
         float glow = 1.7F * glowStrength.getFloatValue();
         float tickDelta = context.tickCounter().method_60637(true);
         int baseRGB = this.themeColor();
         this.cr = (baseRGB >> 16 & 0xFF) / 255.0F;
         this.cg = (baseRGB >> 8 & 0xFF) / 255.0F;
         this.cb = (baseRGB & 0xFF) / 255.0F;
         this.visibleCubes.clear();
         float yaw = (float)Math.toRadians(camera.method_19330());
         float pitch = (float)Math.toRadians(camera.method_19329());
         double lookX = -class_3532.method_15374(yaw) * class_3532.method_15362(pitch);
         double lookY = -class_3532.method_15374(pitch);
         double lookZ = class_3532.method_15362(yaw) * class_3532.method_15362(pitch);
         float maxRenderDistance = Math.max(30.0F, distance.getFloatValue() * 1.55F);
         float maxRenderDistanceSq = maxRenderDistance * maxRenderDistance;
         int sz = this.cubes.size();

         for (int i = 0; i < sz; i++) {
            Cubes$CubeParticle p = this.cubes.get(i);
            p.renderX = p.prevX + (p.x - p.prevX) * tickDelta;
            p.renderY = p.prevY + (p.y - p.prevY) * tickDelta;
            p.renderZ = p.prevZ + (p.z - p.prevZ) * tickDelta;
            p.renderRotX = p.prevRotX + (p.rotX - p.prevRotX) * tickDelta;
            p.renderRotY = p.prevRotY + (p.rotY - p.prevRotY) * tickDelta;
            p.renderRotZ = p.prevRotZ + (p.rotZ - p.prevRotZ) * tickDelta;
            double dx = p.renderX - cam.field_1352;
            double dy = p.renderY - cam.field_1351;
            double dz = p.renderZ - cam.field_1350;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (!(distSq > maxRenderDistanceSq) && !(dx * lookX + dy * lookY + dz * lookZ < -1.0)) {
               p.renderAlpha = this.getAlpha(p);
               if (!(p.renderAlpha < 0.01F)) {
                  this.visibleCubes.add(p);
               }
            }
         }

         if (!this.visibleCubes.isEmpty()) {
            if (glow > 0.001F) {
               this.drawGlowBatch(ms, camera, cam, s, glow);
            }

            boolean isCubes = shape.is("Кубы");
            boolean isTriangles = shape.is("Треугольники");
            if (isCubes) {
               this.drawCubeFacesBatch(ms, cam, s);
               this.drawCubeDashedEdgesBatch(ms, cam, s);
            } else if (isTriangles) {
               this.drawTriangleFacesBatch(ms, cam, s);
               this.drawTriangleDashedEdgesBatch(ms, cam, s);
            }
         }
      }
   }

   void drawGlowBatch(class_4587 ms, class_4184 camera, class_243 cam, float s, float glow) {
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      int sz = this.visibleCubes.size();

      for (int particleIndex = 0; particleIndex < sz; particleIndex++) {
         Cubes$CubeParticle p = this.visibleCubes.get(particleIndex);
         float alpha = p.renderAlpha;
         if (!(alpha < 0.01F)) {
            ms.method_22903();
            ms.method_22904(p.renderX - cam.field_1352, p.renderY - cam.field_1351, p.renderZ - cam.field_1350);
            ms.method_22907(class_7833.field_40716.rotationDegrees(-camera.method_19330()));
            ms.method_22907(class_7833.field_40714.rotationDegrees(camera.method_19329()));
            Matrix4f matrix = ms.method_23760().method_23761();
            float scale = s * 5.0F * glow;
            float a = class_3532.method_15363(alpha * 0.45F * glow, 0.0F, 1.0F);
            float hs = scale * 0.5F;
            builder.method_22918(matrix, -hs, hs, 0.0F).method_22913(0.0F, 1.0F).method_22915(this.cr, this.cg, this.cb, a);
            builder.method_22918(matrix, hs, hs, 0.0F).method_22913(1.0F, 1.0F).method_22915(this.cr, this.cg, this.cb, a);
            builder.method_22918(matrix, hs, -hs, 0.0F).method_22913(1.0F, 0.0F).method_22915(this.cr, this.cg, this.cb, a);
            builder.method_22918(matrix, -hs, -hs, 0.0F).method_22913(0.0F, 0.0F).method_22915(this.cr, this.cg, this.cb, a);
            ms.method_22909();
         }
      }

      try {
         AuraRender.drawTextured(builder, AuraRender.POS_TEX_COLOR_QUADS_ADD, GLOW_TEX);
      } catch (Exception var15) {
      }
   }

   float getAlpha(Cubes$CubeParticle p) {
      float lifePct = class_3532.method_15363((float)p.life / p.maxLife, 0.0F, 1.0F);
      float fadeIn = Math.min(1.0F, (p.maxLife - p.life) / 10.0F);
      return lifePct * fadeIn;
   }

   void drawCubeFacesBatch(class_4587 ms, class_243 cam, float s) {
      if (this.hasFaceRenderableParticles()) {
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         int sz = this.visibleCubes.size();

         for (int i = 0; i < sz; i++) {
            Cubes$CubeParticle p = this.visibleCubes.get(i);
            float alpha = p.renderAlpha * 0.4F;
            if (!(alpha < 0.01F)) {
               ms.method_22903();
               ms.method_22904(p.renderX - cam.field_1352, p.renderY - cam.field_1351, p.renderZ - cam.field_1350);
               ms.method_22907(class_7833.field_40714.rotationDegrees(p.renderRotX));
               ms.method_22907(class_7833.field_40716.rotationDegrees(p.renderRotY));
               ms.method_22907(class_7833.field_40718.rotationDegrees(p.renderRotZ));
               this.appendCubeFaces(buffer, ms.method_23760().method_23761(), s, alpha);
               ms.method_22909();
            }
         }

         try {
            AuraRender.drawColor(buffer, AuraRender.POS_COLOR_QUADS);
         } catch (Exception var9) {
         }
      }
   }

   void drawTriangleFacesBatch(class_4587 ms, class_243 cam, float s) {
      if (this.hasFaceRenderableParticles()) {
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         int sz = this.visibleCubes.size();

         for (int i = 0; i < sz; i++) {
            Cubes$CubeParticle p = this.visibleCubes.get(i);
            float alpha = p.renderAlpha * 0.4F;
            if (!(alpha < 0.01F)) {
               ms.method_22903();
               ms.method_22904(p.renderX - cam.field_1352, p.renderY - cam.field_1351, p.renderZ - cam.field_1350);
               ms.method_22907(class_7833.field_40714.rotationDegrees(p.renderRotX));
               ms.method_22907(class_7833.field_40716.rotationDegrees(p.renderRotY));
               ms.method_22907(class_7833.field_40718.rotationDegrees(p.renderRotZ));
               this.appendTriangleFaces(buffer, ms.method_23760().method_23761(), s, alpha);
               ms.method_22909();
            }
         }

         try {
            AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRIS);
         } catch (Exception var9) {
         }
      }
   }

   boolean hasFaceRenderableParticles() {
      int sz = this.visibleCubes.size();

      for (int i = 0; i < sz; i++) {
         if (this.visibleCubes.get(i).renderAlpha >= 0.025F) {
            return true;
         }
      }

      return false;
   }

   void appendCubeFaces(class_287 buffer, Matrix4f m, float s, float a) {
      buffer.method_22918(m, -s, -s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, -s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, -s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, -s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, -s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, -s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, -s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, -s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, -s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, -s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, s, s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, -s, -s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, -s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, s, s).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -s, s, -s).method_22915(this.cr, this.cg, this.cb, a);
   }

   void appendTriangleFaces(class_287 buffer, Matrix4f m, float s, float a) {
      float top = s;
      float bottom = -s;
      float halfBase = s * 0.866F;
      buffer.method_22918(m, 0.0F, top, 0.0F).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -halfBase, bottom, halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, halfBase, bottom, halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, 0.0F, top, 0.0F).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, halfBase, bottom, halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, halfBase, bottom, -halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, 0.0F, top, 0.0F).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, halfBase, bottom, -halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -halfBase, bottom, -halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, 0.0F, top, 0.0F).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -halfBase, bottom, -halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -halfBase, bottom, halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -halfBase, bottom, halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, halfBase, bottom, halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, halfBase, bottom, -halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -halfBase, bottom, halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, halfBase, bottom, -halfBase).method_22915(this.cr, this.cg, this.cb, a);
      buffer.method_22918(m, -halfBase, bottom, -halfBase).method_22915(this.cr, this.cg, this.cb, a);
   }

   void drawCubeDashedEdgesBatch(class_4587 ms, class_243 cam, float s) {
      class_287 buf = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
      int lineCount = 0;
      int sz = this.visibleCubes.size();

      for (int i = 0; i < sz; i++) {
         Cubes$CubeParticle p = this.visibleCubes.get(i);
         float alpha = p.renderAlpha;
         ms.method_22903();
         ms.method_22904(p.renderX - cam.field_1352, p.renderY - cam.field_1351, p.renderZ - cam.field_1350);
         ms.method_22907(class_7833.field_40714.rotationDegrees(p.renderRotX));
         ms.method_22907(class_7833.field_40716.rotationDegrees(p.renderRotY));
         ms.method_22907(class_7833.field_40718.rotationDegrees(p.renderRotZ));
         lineCount += this.appendCubeDashedEdges(buf, ms.method_23760().method_23761(), s, alpha);
         ms.method_22909();
      }

      if (lineCount > 0) {
         try {
            AuraRender.drawColorAuto(buf, true, true, 1.5F);
         } catch (Exception var10) {
         }
      }
   }

   void drawTriangleDashedEdgesBatch(class_4587 ms, class_243 cam, float s) {
      class_287 buf = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
      int lineCount = 0;
      int sz = this.visibleCubes.size();

      for (int i = 0; i < sz; i++) {
         Cubes$CubeParticle p = this.visibleCubes.get(i);
         float alpha = p.renderAlpha;
         ms.method_22903();
         ms.method_22904(p.renderX - cam.field_1352, p.renderY - cam.field_1351, p.renderZ - cam.field_1350);
         ms.method_22907(class_7833.field_40714.rotationDegrees(p.renderRotX));
         ms.method_22907(class_7833.field_40716.rotationDegrees(p.renderRotY));
         ms.method_22907(class_7833.field_40718.rotationDegrees(p.renderRotZ));
         lineCount += this.appendTriangleDashedEdges(buf, ms.method_23760().method_23761(), s, alpha);
         ms.method_22909();
      }

      if (lineCount > 0) {
         try {
            AuraRender.drawColorAuto(buf, true, true, 1.5F);
         } catch (Exception var10) {
         }
      }
   }

   int appendCubeDashedEdges(class_287 buf, Matrix4f mat, float s, float alpha) {
      int colorInt = colorToInt(Math.min(1.0F, this.cr * 1.5F), Math.min(1.0F, this.cg * 1.5F), Math.min(1.0F, this.cb * 1.5F), alpha);
      float dashLen = s * 0.3F;
      float gapLen = s * 0.25F;
      int lineCount = 0;

      for (byte[] edge : CUBE_EDGES) {
         float x2 = edge[3] * s;
         float x1 = edge[0] * s;
         float dx = x2 - x1;
         float y2 = edge[4] * s;
         float y1 = edge[1] * s;
         float dy = y2 - y1;
         float z2 = edge[5] * s;
         float z1 = edge[2] * s;
         float dz = z2 - z1;
         float len = class_3532.method_15355(dx * dx + dy * dy + dz * dz);
         if (!(len < 0.001F)) {
            float nx = dx / len;
            float ny = dy / len;
            float nz = dz / len;
            float pos = 0.0F;

            for (boolean drawing = true; pos < len; drawing = !drawing) {
               float segLen = drawing ? dashLen : gapLen;
               float end = Math.min(pos + segLen, len);
               if (drawing) {
                  buf.method_22918(mat, x1 + nx * pos, y1 + ny * pos, z1 + nz * pos).method_39415(colorInt);
                  buf.method_22918(mat, x1 + nx * end, y1 + ny * end, z1 + nz * end).method_39415(colorInt);
                  lineCount++;
               }

               pos = end;
            }
         }
      }

      return lineCount;
   }

   int appendTriangleDashedEdges(class_287 buf, Matrix4f mat, float s, float alpha) {
      int colorInt = colorToInt(Math.min(1.0F, this.cr * 1.5F), Math.min(1.0F, this.cg * 1.5F), Math.min(1.0F, this.cb * 1.5F), alpha);
      float dashLen = s * 0.3F;
      float gapLen = s * 0.25F;
      int lineCount = 0;
      float top = s;
      float bottom = -s;
      float halfBase = s * 0.866F;

      for (byte[] edge : TRIANGLE_EDGES) {
         float x1 = this.trianglePointX(edge[0], halfBase);
         float y1 = edge[0] == 0 ? top : bottom;
         float z1 = this.trianglePointZ(edge[0], halfBase);
         float x2 = this.trianglePointX(edge[1], halfBase);
         float dx = x2 - x1;
         float dz;
         float y2;
         float dy;
         float len = class_3532.method_15355(
            dx * dx + (dy = (y2 = edge[1] == 0 ? top : bottom) - y1) * dy + (dz = this.trianglePointZ(edge[1], halfBase) - z1) * dz
         );
         if (!(len < 0.001F)) {
            float nx = dx / len;
            float ny = dy / len;
            float nz = dz / len;
            float pos = 0.0F;

            for (boolean drawing = true; pos < len; drawing = !drawing) {
               float segLen = drawing ? dashLen : gapLen;
               float end = Math.min(pos + segLen, len);
               if (drawing) {
                  buf.method_22918(mat, x1 + nx * pos, y1 + ny * pos, z1 + nz * pos).method_39415(colorInt);
                  buf.method_22918(mat, x1 + nx * end, y1 + ny * end, z1 + nz * end).method_39415(colorInt);
                  lineCount++;
               }

               pos = end;
            }
         }
      }

      return lineCount;
   }

   float trianglePointX(int index, float halfBase) {
      return switch (index) {
         case 1, 4 -> -halfBase;
         case 2, 3 -> halfBase;
         default -> 0.0F;
      };
   }

   float trianglePointZ(int index, float halfBase) {
      return switch (index) {
         case 1, 2 -> halfBase;
         case 3, 4 -> -halfBase;
         default -> 0.0F;
      };
   }

   Cubes$CubeParticle spawnCube() {
      float r = distance.getFloatValue();
      boolean falling = animation.is("Падение");
      int life = falling ? 260 + this.random.nextInt(220) : 420 + this.random.nextInt(420);
      double x = this.mc.field_1724.method_23317() + (this.random.nextDouble() * 2.0 - 1.0) * r;
      double y = falling
         ? this.mc.field_1724.method_23318() + 4.0 + this.random.nextDouble() * (r * 0.55)
         : this.mc.field_1724.method_23318() + 2.0 + this.random.nextDouble() * (r * 0.8);
      double z = this.mc.field_1724.method_23321() + (this.random.nextDouble() * 2.0 - 1.0) * r;
      float speedMult = speed.getFloatValue();
      float vz;
      float vy;
      float vx;
      if (falling) {
         vx = (this.random.nextFloat() - 0.5F) * 0.008F * speedMult;
         vy = (-0.012F - this.random.nextFloat() * 0.012F) * speedMult;
         vz = (this.random.nextFloat() - 0.5F) * 0.008F * speedMult;
      } else {
         float yaw = this.random.nextFloat() * 360.0F;
         float vel = (0.01F + this.random.nextFloat() * 0.02F) * speedMult;
         vx = -class_3532.method_15374((float)Math.toRadians(yaw)) * vel;
         vz = class_3532.method_15362((float)Math.toRadians(yaw)) * vel;
         vy = (this.random.nextFloat() - 0.5F) * 0.01F * speedMult;
      }

      return new Cubes$CubeParticle(
         x,
         y,
         z,
         vx,
         vy,
         vz,
         this.random.nextFloat() * 360.0F,
         this.random.nextFloat() * 360.0F,
         this.random.nextFloat() * 360.0F,
         (this.random.nextFloat() - 0.5F) * 1.5F,
         (this.random.nextFloat() - 0.5F) * 1.5F,
         (this.random.nextFloat() - 0.5F) * 1.5F,
         life,
         (float)(this.random.nextDouble() * Math.PI * 2.0),
         this.random.nextFloat() * 10.0F
      );
   }

   static int colorToInt(float r, float g, float b, float a) {
      return (int)(a * 255.0F) << 24 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
   }
}
