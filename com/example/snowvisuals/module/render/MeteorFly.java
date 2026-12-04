package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.color.ColorUtil;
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
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;

public class MeteorFly extends Module {
   static final class_2960 GLOW_TEXTURE = class_2960.method_60655("snowvisuals", "textures/glow.png");
   static final float SPEED = 0.35F;
   static final float SPAWN_RADIUS = 35.0F;
   static final int TRAIL_LENGTH = 42;
   static final long MIN_LIFETIME_MS = 4000L;
   static final long MAX_LIFETIME_MS = 8000L;
   static final long FADE_IN_MS = 900L;
   static final long FADE_OUT_MS = 1800L;
   final NumberSetting count = new NumberSetting("Количество", 20.0, 10.0, 50.0, 1.0);
   final BooleanSetting glow = new BooleanSetting("Свечение", true);
   final BooleanSetting customColor = new BooleanSetting("Свой цвет", false);
   final ColorSetting color = new ColorSetting("Цвет", new Color(255, 110, 80), () -> this.customColor.getValue());
   final List<MeteorFly$MeteorParticle> particles = new ArrayList<>();
   final Random random = new Random();

   public MeteorFly() {
      super("MeteorFly", "Красивые метеориты в мире", Category.VISUALS);
      this.addSettings(this.count, this.glow, this.customColor, this.color);
   }

   @Override
   public void onEnable() {
      this.particles.clear();
   }

   @Override
   public void onDisable() {
      this.particles.clear();
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_243 playerPos = this.mc.field_1724.method_73189();
         float maxSpeed = 0.525F;
         long now = System.currentTimeMillis();

         for (MeteorFly$MeteorParticle particle : this.particles) {
            particle.update(0.35F, maxSpeed, playerPos);
         }

         this.particles.removeIf(p -> p.isExpired(now) || p.isDead(playerPos.field_1352, playerPos.field_1351, playerPos.field_1350));
         int targetCount = this.count.getIntValue();

         while (this.particles.size() > targetCount) {
            this.particles.remove(this.particles.size() - 1);
         }

         while (this.particles.size() < targetCount) {
            this.spawnParticle(playerPos);
         }
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && !this.particles.isEmpty()) {
         this.renderMeteors(context.matrixStack(), context.camera(), context.tickCounter().method_60637(true));
      }
   }

   void spawnParticle(class_243 playerPos) {
      double distance = this.random.nextDouble() * 30.0 + 5.0;
      double yawRad = Math.toRadians(this.random.nextDouble() * 360.0);
      double xOffset = -Math.sin(yawRad) * distance;
      double zOffset = Math.cos(yawRad) * distance;
      double yOffset = (this.random.nextDouble() - 0.3) * 8.0 + 1.0;
      double velocityYaw = Math.toRadians(this.random.nextDouble() * 360.0);
      double velocityPitch = Math.toRadians((this.random.nextDouble() - 0.5) * 60.0);
      double velX = -Math.sin(velocityYaw) * Math.cos(velocityPitch) * 0.35F;
      double velY = Math.sin(velocityPitch) * 0.35F * 0.5;
      double velZ = Math.cos(velocityYaw) * Math.cos(velocityPitch) * 0.35F;
      int[] randomColors = new int[]{-10496, -256, -16711936, -16711681, -38476, -23296, -16728065};
      int randomColor = randomColors[this.random.nextInt(randomColors.length)];
      long lifetime = 4000L + (long)(this.random.nextDouble() * 4000.0);
      this.particles
         .add(
            new MeteorFly$MeteorParticle(
               playerPos.field_1352 + xOffset, playerPos.field_1351 + yOffset, playerPos.field_1350 + zOffset, velX, velY, velZ, randomColor, 42, lifetime
            )
         );
   }

   void renderMeteors(class_4587 stack, class_4184 camera, float tickDelta) {
      class_243 cameraPos = camera.method_71156();
      int theme = ThemeManager.INSTANCE.getVisualModulesColor();
      class_287 buffer = null;
      Matrix4f globalMatrix = stack.method_23760().method_23761();

      for (MeteorFly$MeteorParticle particle : this.particles) {
         float lifeAlpha = particle.getLifeAlpha();
         if (!(lifeAlpha <= 0.01F) && particle.trail.size() >= 2) {
            int renderColor = this.customColor.getValue() ? this.color.getValue() : theme;
            double px = particle.getInterpolatedX(tickDelta);
            double pz;
            double py;
            if (!(cameraPos.method_1028(px, py = particle.getInterpolatedY(tickDelta), pz = particle.getInterpolatedZ(tickDelta)) > 9216.0)) {
               int segments = particle.trail.size();
               double currentXWorld = px;
               double currentYWorld = py;
               double currentZWorld = pz;

               for (int i = 0; i < segments; i++) {
                  MeteorFly$TrailPoint point = particle.trail.get(i);
                  double nextXWorld = point.x;
                  double nextYWorld = point.y;
                  double nextZWorld = point.z;
                  float t1 = (float)i / segments;
                  float t2 = (float)(i + 1) / segments;
                  float w1 = 0.12F * (1.0F - t1);
                  float w2 = 0.12F * (1.0F - t2);
                  float alpha1 = (1.0F - t1) * (1.0F - t1) * lifeAlpha * 0.6F;
                  float alpha2 = (1.0F - t2) * (1.0F - t2) * lifeAlpha * 0.6F;
                  double dirZ;
                  double dirY;
                  double dirX;
                  class_243 dir;
                  if ((!(alpha1 <= 0.01F) || !(alpha2 <= 0.01F))
                     && !(
                        (dir = new class_243(dirX = currentXWorld - nextXWorld, dirY = currentYWorld - nextYWorld, dirZ = currentZWorld - nextZWorld))
                              .method_1027()
                           < 1.0E-4
                     )) {
                     class_243 cross1 = dir.method_1036(
                        new class_243(cameraPos.field_1352 - currentXWorld, cameraPos.field_1351 - currentYWorld, cameraPos.field_1350 - currentZWorld)
                     );
                     class_243 cross2 = dir.method_1036(
                        new class_243(cameraPos.field_1352 - nextXWorld, cameraPos.field_1351 - nextYWorld, cameraPos.field_1350 - nextZWorld)
                     );
                     if (!(cross1.method_1027() < 1.0E-4) && !(cross2.method_1027() < 1.0E-4)) {
                        class_243 right1 = cross1.method_1029().method_1021(w1);
                        class_243 right2 = cross2.method_1029().method_1021(w2);
                        int c1 = ColorUtil.withAlpha(renderColor, (int)(alpha1 * 255.0F));
                        int c2 = ColorUtil.withAlpha(renderColor, (int)(alpha2 * 255.0F));
                        double currentX = currentXWorld - cameraPos.field_1352;
                        double currentY = currentYWorld - cameraPos.field_1351;
                        double currentZ = currentZWorld - cameraPos.field_1350;
                        double nextX = nextXWorld - cameraPos.field_1352;
                        double nextY = nextYWorld - cameraPos.field_1351;
                        double nextZ = nextZWorld - cameraPos.field_1350;
                        if (buffer == null) {
                           buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
                        }

                        buffer.method_22918(
                              globalMatrix, (float)(currentX + right1.field_1352), (float)(currentY + right1.field_1351), (float)(currentZ + right1.field_1350)
                           )
                           .method_22913(0.0F, t1)
                           .method_39415(c1);
                        buffer.method_22918(
                              globalMatrix, (float)(currentX - right1.field_1352), (float)(currentY - right1.field_1351), (float)(currentZ - right1.field_1350)
                           )
                           .method_22913(1.0F, t1)
                           .method_39415(c1);
                        buffer.method_22918(
                              globalMatrix, (float)(nextX - right2.field_1352), (float)(nextY - right2.field_1351), (float)(nextZ - right2.field_1350)
                           )
                           .method_22913(1.0F, t2)
                           .method_39415(c2);
                        buffer.method_22918(
                              globalMatrix, (float)(nextX + right2.field_1352), (float)(nextY + right2.field_1351), (float)(nextZ + right2.field_1350)
                           )
                           .method_22913(0.0F, t2)
                           .method_39415(c2);
                        currentXWorld = nextXWorld;
                        currentYWorld = nextYWorld;
                        currentZWorld = nextZWorld;
                     }
                  }
               }
            }
         }
      }

      for (MeteorFly$MeteorParticle particle : this.particles) {
         float lifeAlpha = particle.getLifeAlpha();
         float finalAlpha;
         if (!(lifeAlpha <= 0.01F) && !((finalAlpha = particle.getPulseAlpha() / 255.0F * lifeAlpha) <= 0.01F)) {
            int renderColor = this.customColor.getValue() ? this.color.getValue() : theme;
            double px = particle.getInterpolatedX(tickDelta);
            double py = particle.getInterpolatedY(tickDelta);
            double pz = particle.getInterpolatedZ(tickDelta);
            stack.method_22903();
            stack.method_22904(px - cameraPos.field_1352, py - cameraPos.field_1351, pz - cameraPos.field_1350);
            stack.method_22907(class_7833.field_40716.rotationDegrees(-camera.method_19330()));
            stack.method_22907(class_7833.field_40714.rotationDegrees(camera.method_19329()));
            Matrix4f localMatrix = stack.method_23760().method_23761();
            if (buffer == null) {
               buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
            }

            if (this.glow.getValue()) {
               this.drawQuad(buffer, localMatrix, 0.35F, renderColor, finalAlpha * 0.6F);
               this.drawQuad(buffer, localMatrix, 0.22F, renderColor, finalAlpha);
            }

            this.drawQuad(buffer, localMatrix, 0.1F, -1, finalAlpha);
            stack.method_22909();
         }
      }

      if (buffer != null) {
         AuraRender.drawTextured(buffer, this.glow.getValue() ? AuraRender.POS_TEX_COLOR_QUADS_ADD : AuraRender.POS_TEX_COLOR_QUADS, GLOW_TEXTURE);
      }
   }

   void drawQuad(class_287 buffer, Matrix4f matrix, float size, int color, float alphaMod) {
      if (!(alphaMod <= 0.01F)) {
         int finalColor = ColorUtil.withAlpha(color, (int)(alphaMod * 255.0F));
         buffer.method_22918(matrix, -size, -size, 0.0F).method_22913(0.0F, 0.0F).method_39415(finalColor);
         buffer.method_22918(matrix, -size, size, 0.0F).method_22913(0.0F, 1.0F).method_39415(finalColor);
         buffer.method_22918(matrix, size, size, 0.0F).method_22913(1.0F, 1.0F).method_39415(finalColor);
         buffer.method_22918(matrix, size, -size, 0.0F).method_22913(1.0F, 0.0F).method_39415(finalColor);
      }
   }
}
