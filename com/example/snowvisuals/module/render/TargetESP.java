package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.WorldOcclusion;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.Random;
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
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TargetESP extends Module {
   static final String MODE_CRYSTALS = "Кристаллы";
   static final String MODE_RHOMB = "Ромб";
   static final String MODE_RHOMB_2 = "Ромб 2";
   static final String MODE_GHOST = "Призраки";
   static final String MODE_CHAIN = "Цепь";
   static final String MODE_SKULL = "Череп";
   static final String MODE_VORTEX = "Вихрь";
   public static final ModeSetting mode = new ModeSetting("Режим", "Кристаллы", "Кристаллы", "Ромб", "Ромб 2", "Призраки", "Цепь", "Череп", "Вихрь");
   public static final ColorSetting color1 = new TargetESP$1("Цвет 1", new Color(127, 242, 255, 136));
   public static final ColorSetting color2 = new ColorSetting("Цвет 2", new Color(255, 50, 150, 255), TargetESP::usesTwoColors);
   public static final BooleanSetting changeColorOnHit = new BooleanSetting("Менять цвет при ударе", true);
   public static final ColorSetting hitColor = new ColorSetting("Цвет при ударе", new Color(255, 55, 55), () -> changeColorOnHit.getValue());
   public static final BooleanSetting crystalGlow = new BooleanSetting("Свечение", true, () -> mode.is("Кристаллы"));
   public static final NumberSetting ghostSize = new NumberSetting("Размер", 0.9, 0.5, 1.5, 0.05, () -> mode.is("Призраки"));
   public static final NumberSetting ghostSpeed = new NumberSetting("Скорость", 1.3, 0.75, 2.5, 0.05, () -> mode.is("Призраки"));
   static final class_2960 RHOMB_TEXTURE = class_2960.method_60655("snowvisuals", "textures/world/cube.png");
   static final class_2960 MARKER_TEXTURE = class_2960.method_60655("snowvisuals", "textures/features/targetesp/marker.png");
   static final class_2960 CHAIN_TEXTURE = class_2960.method_60655("snowvisuals", "textures/features/targetesp/chain.png");
   static final class_2960 SKULL_TEXTURE = class_2960.method_60655("snowvisuals", "textures/features/targetesp/skull.png");
   static final class_2960 VORTEX_TEXTURE = class_2960.method_60655("snowvisuals", "textures/features/targetesp/vortex.png");
   static final class_2960 BLOOM_TEXTURE = class_2960.method_60655("snowvisuals", "textures/bloom_polairis.png");
   static final class_2960 GLOW_TEXTURE = class_2960.method_60655("snowvisuals", "textures/particles/polairis_glow.png");
   static final class_2960 GHOST_TEXTURE = class_2960.method_60655("snowvisuals", "textures/particles/ghost-glow.png");
   static final Vector3f[] CRYSTAL_VERTICES = new Vector3f[]{
      new Vector3f(0.0F, 1.5F, 0.0F),
      new Vector3f(0.0F, -1.5F, 0.0F),
      new Vector3f(1.0F, 0.0F, 0.0F),
      new Vector3f(-1.0F, 0.0F, 0.0F),
      new Vector3f(0.0F, 0.0F, 1.0F),
      new Vector3f(0.0F, 0.0F, -1.0F)
   };
   static final int[][] CRYSTAL_FACES = new int[][]{{0, 2, 4}, {0, 4, 3}, {0, 3, 5}, {0, 5, 2}, {1, 4, 2}, {1, 3, 4}, {1, 5, 3}, {1, 2, 5}};
   static final float[] CRYSTAL_BRIGHTNESS = new float[]{1.0F, 0.8F, 0.6F, 0.9F, 0.7F, 0.5F, 0.4F, 0.6F};
   static final int VORTEX_LAYERS = 3;
   static final long MODULE_START_MS = System.currentTimeMillis();
   static final Random RANDOM = new Random();
   final float[] vortexRotSpeed = new float[3];
   final float[] vortexPitchSpeed = new float[3];
   final float[] vortexPitchPhase = new float[3];
   final float[] vortexYawBase = new float[3];
   class_1309 currentTarget;
   class_1309 lastTarget;
   class_1309 vortexSeededFor;
   class_243 smoothedPos;
   float alpha;
   float hurtProgress;
   float chainImpactProgress;
   long hitColorStartedMs = Long.MIN_VALUE;
   int lastHurtTime;
   float frameScale = 1.0F;
   long lastFrameMs = System.currentTimeMillis();

   public TargetESP() {
      super("TargetESP", "Красивая анимация на таргет", Category.VISUALS);
      this.addSettings(mode, color1, color2, changeColorOnHit, hitColor, crystalGlow, ghostSize, ghostSpeed);
      this.reseedVortex(null);
   }

   public void onAttack(class_1309 attacked) {
      if (this.isEnabled() && changeColorOnHit.getValue() && attacked != null) {
         class_1309 selected = this.resolveTarget();
         if (attacked == this.currentTarget || attacked == selected) {
            this.hitColorStartedMs = System.currentTimeMillis();
         }
      }
   }

   @Override
   public void onDisable() {
      this.currentTarget = null;
      this.lastTarget = null;
      this.vortexSeededFor = null;
      this.smoothedPos = null;
      this.alpha = 0.0F;
      this.hurtProgress = 0.0F;
      this.chainImpactProgress = 0.0F;
      this.hitColorStartedMs = Long.MIN_VALUE;
      this.lastHurtTime = 0;
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         long frameMs = System.currentTimeMillis();
         float delta = class_3532.method_15363((float)(frameMs - this.lastFrameMs) / 16.666666F, 0.0F, 3.0F);
         this.lastFrameMs = frameMs;
         this.frameScale = delta;
         float tickDelta = context.tickCounter().method_60637(true);
         class_1309 target = this.resolveTarget();
         if (target != null && target.method_5805()) {
            this.currentTarget = target;
            if (this.lastTarget == target && this.smoothedPos != null) {
               class_243 targetPos = target.method_30950(tickDelta);
               float smoothing = Math.min(1.0F, Math.max(0.12F, tickDelta * 1.5F));
               this.smoothedPos = new class_243(
                  this.smoothedPos.field_1352 + (targetPos.field_1352 - this.smoothedPos.field_1352) * smoothing,
                  this.smoothedPos.field_1351 + (targetPos.field_1351 - this.smoothedPos.field_1351) * smoothing,
                  this.smoothedPos.field_1350 + (targetPos.field_1350 - this.smoothedPos.field_1350) * smoothing
               );
            } else {
               this.lastTarget = target;
               this.smoothedPos = target.method_30950(tickDelta);
               this.lastHurtTime = 0;
               this.hitColorStartedMs = Long.MIN_VALUE;
            }

            this.alpha = approach(this.alpha, 1.0F, 0.1F * delta);
         } else {
            this.alpha = approach(this.alpha, 0.0F, 0.1F * delta);
         }

         if (!(this.alpha <= 0.01F) && this.currentTarget != null && this.smoothedPos != null) {
            if (this.currentTarget.field_6235 > this.lastHurtTime) {
               this.hitColorStartedMs = frameMs;
            }

            this.lastHurtTime = this.currentTarget.field_6235;
            this.hurtProgress = changeColorOnHit.getValue() ? this.hitColorProgress(frameMs) : 0.0F;
            float impactTarget = this.currentTarget.field_6235 > 0 ? 1.0F : 0.0F;
            float impactStep = (impactTarget > this.chainImpactProgress ? 0.3F : 0.1F) * delta;
            this.chainImpactProgress = approach(this.chainImpactProgress, impactTarget, impactStep);
            class_243 camera = context.camera().method_71156();
            if (WorldOcclusion.isEntityVisible(this.currentTarget, camera, tickDelta)) {
               float cameraFade = this.computeCameraFade(this.currentTarget, camera, this.smoothedPos);
               float renderAlpha = this.alpha * cameraFade;
               if (!(renderAlpha <= 0.01F)) {
                  class_4587 matrices = context.matrixStack();
                  matrices.method_22903();

                  try {
                     matrices.method_22904(
                        this.smoothedPos.field_1352 - camera.field_1352,
                        this.smoothedPos.field_1351 - camera.field_1351,
                        this.smoothedPos.field_1350 - camera.field_1350
                     );
                     String value = mode.getValue();
                     if ("Кристаллы".equals(value)) {
                        this.renderCrystals(matrices, this.currentTarget, renderAlpha, frameMs);
                     } else if ("Ромб".equals(value)) {
                        this.renderRhomb(matrices, this.currentTarget, renderAlpha, frameMs);
                     } else if ("Ромб 2".equals(value)) {
                        this.renderMarker(matrices, this.currentTarget, renderAlpha, frameMs);
                     } else if ("Призраки".equals(value)) {
                        this.renderGhost(matrices, this.currentTarget, renderAlpha, frameMs);
                     } else if ("Цепь".equals(value)) {
                        this.renderChain(matrices, this.currentTarget, renderAlpha, tickDelta);
                     } else if ("Череп".equals(value)) {
                        this.renderSkull(matrices, this.currentTarget, renderAlpha);
                     } else if ("Вихрь".equals(value)) {
                        this.renderVortex(matrices, this.currentTarget, renderAlpha, frameMs, VORTEX_TEXTURE);
                     }
                  } finally {
                     matrices.method_22909();
                  }
               }
            }
         }
      }
   }

   class_1309 resolveTarget() {
      class_1297 pointed = this.mc.field_1692;
      class_1309 living;
      if (pointed instanceof class_1309 && this.isValidTarget(living = (class_1309)pointed) && this.mc.field_1724.method_5739(living) <= 4.0F) {
         return living;
      }

      if (this.currentTarget != null && this.isValidTarget(this.currentTarget) && this.mc.field_1724.method_5739(this.currentTarget) <= 10.0F) {
         return this.currentTarget;
      }

      class_1309 closest = null;
      double closestDistanceSq = 16.0;

      for (class_1309 entity : this.mc.field_1687.method_8390(class_1309.class, this.mc.field_1724.method_5829().method_1014(4.0), this::isValidTarget)) {
         double distanceSq = entity.method_5858(this.mc.field_1724);
         if (distanceSq <= closestDistanceSq) {
            closestDistanceSq = distanceSq;
            closest = entity;
         }
      }

      return closest;
   }

   boolean isValidTarget(class_1309 entity) {
      return entity != null && entity != this.mc.field_1724 && entity.method_5805() && !entity.method_5767()
         ? entity instanceof class_1657 || entity instanceof class_1308 || entity instanceof class_1429
         : false;
   }

   float computeCameraFade(class_1309 target, class_243 camera, class_243 targetPos) {
      class_238 dangerZone = target.method_5829().method_1014(0.35);
      if (dangerZone.method_1006(camera)) {
         return 0.0F;
      }

      double distance = camera.method_1022(targetPos);
      float fadeStart = Math.max(1.25F, target.method_17681() * 1.6F);
      float fadeEnd = fadeStart + 0.9F;
      return class_3532.method_15363((float)((distance - fadeStart) / (fadeEnd - fadeStart)), 0.0F, 1.0F);
   }

   void renderRhomb(class_4587 matrices, class_1309 target, float alpha, long frameMs) {
      float timeRotation = (float)(frameMs % 6283L) / 1000.0F;
      float rotation = class_3532.method_15374(timeRotation) * 360.0F;
      int c1 = withAlpha(this.animatedColor(color1.getValue()), (int)(255.0F * alpha));
      int c2 = withAlpha(this.animatedColor(color2.getValue()), (int)(255.0F * alpha));
      this.billboardGradient(matrices, RHOMB_TEXTURE, target.method_17682() / 2.0F, 0.35F, rotation, c2, c1, c2, c1);
   }

   void renderMarker(class_4587 matrices, class_1309 target, float alpha, long frameMs) {
      float rotation = (float)(frameMs % 3600L) / 3600.0F * 360.0F;
      float pulse = 1.0F + class_3532.method_15374((float)(frameMs % 1400L) / 1400.0F * (float) (Math.PI * 2)) * 0.08F;
      int c1 = withAlpha(this.animatedColor(color1.getValue()), (int)(255.0F * alpha));
      int c2 = withAlpha(this.animatedColor(color2.getValue()), (int)(255.0F * alpha));
      int c3 = withAlpha(this.animatedColor(color1.getValue()), (int)(215.0F * alpha));
      int c4 = withAlpha(this.animatedColor(color2.getValue()), (int)(215.0F * alpha));
      this.billboardGradient(matrices, MARKER_TEXTURE, target.method_17682() / 2.0F, 0.65F * pulse, rotation, c1, c2, c3, c4);
   }

   void renderSkull(class_4587 matrices, class_1309 target, float alpha) {
      float impact = easeOutCubic(this.chainImpactProgress);
      float scale = 0.48F * (1.0F - 0.14F * impact);
      float strongAlpha = Math.min(1.0F, alpha * 1.85F);
      int c1 = withAlpha(this.animatedColor(color1.getValue()), (int)(255.0F * strongAlpha));
      int c2 = withAlpha(this.animatedColor(color2.getValue()), (int)(255.0F * strongAlpha));
      int c3 = withAlpha(this.animatedColor(color1.getValue()), (int)(250.0F * strongAlpha));
      int c4 = withAlpha(this.animatedColor(color2.getValue()), (int)(250.0F * strongAlpha));
      this.billboardGradient(matrices, SKULL_TEXTURE, target.method_17682() * 0.5F, scale, 180.0F, c1, c2, c3, c4);
   }

   void renderGhost(class_4587 matrices, class_1309 target, float alpha, long frameMs) {
      matrices.method_22903();
      matrices.method_46416(0.0F, target.method_17682() * 0.6F, 0.0F);
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      this.ghostParticle(matrices, buffer, alpha, frameMs, 0);
      this.ghostParticle(matrices, buffer, alpha, frameMs, 1);
      this.ghostParticle(matrices, buffer, alpha, frameMs, 2);
      AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS_ADD_NODEPTH, GHOST_TEXTURE);
      matrices.method_22909();
   }

   void ghostParticle(class_4587 matrices, class_287 buffer, float alpha, long frameMs, int transform) {
      double radius = 0.8 * (1.0 + (ghostSize.getFloatValue() - 0.9) * 0.18);
      double distance = 20.0;
      float particleSize = ghostSize.getFloatValue();
      float speed = ghostSpeed.getFloatValue();
      int count = Math.max(4, Math.round(10.0F * alpha));
      Quaternionf cameraRotation = class_310.method_1551().field_1773.method_19418().method_23767();

      for (int i = 0; i < count; i++) {
         double angle = 0.2 * (frameMs * 0.55 * speed - i * distance) / 40.0;
         double sin = Math.sin(angle) * radius;
         double cos = Math.cos(angle) * radius;

         class_243 trans = switch (transform) {
            case 0 -> new class_243(sin, cos, -cos);
            case 1 -> new class_243(-sin, sin, -cos);
            default -> new class_243(-sin, -sin, cos);
         };
         matrices.method_22903();
         matrices.method_22904(trans.field_1352, trans.field_1351, trans.field_1350);
         matrices.method_22907(cameraRotation);
         matrices.method_22907(class_7833.field_40718.rotationDegrees((float)frameMs * 0.1F * speed - i * 10.0F));
         matrices.method_46416(particleSize / 2.0F, particleSize / 2.0F, 0.0F);
         int a = class_3532.method_15340((int)((255 - i) * alpha), 0, 255);
         int start = withAlpha(this.animatedColor(color1.getValue()), a);
         int end = withAlpha(this.animatedColor(color2.getValue()), a);
         Matrix4f matrix = matrices.method_23760().method_23761();
         vertex(buffer, matrix, 0.0F, -particleSize, 0.0F, 0.0F, 0.0F, end);
         vertex(buffer, matrix, -particleSize, -particleSize, 0.0F, 0.0F, 1.0F, end);
         vertex(buffer, matrix, -particleSize, 0.0F, 0.0F, 1.0F, 1.0F, start);
         vertex(buffer, matrix, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, start);
         matrices.method_22909();
      }
   }

   void renderChain(class_4587 matrices, class_1309 target, float alpha, float tickDelta) {
      float animationTime = target.field_6012 + tickDelta;
      float impact = easeOutCubic(this.chainImpactProgress);
      float baseRadius = target.method_17681() * 1.35F;
      float bandHeight = Math.max(0.9F, target.method_17682() * 0.54F);
      float compressedRadius = baseRadius * (1.0F - impact * 0.18F);
      float primaryBandHeight = bandHeight * (1.0F - impact * 0.08F);
      float secondaryBandHeight = bandHeight * 0.8F * (1.0F - impact * 0.12F);
      float roll = class_3532.method_15374(animationTime * 0.22F) * 18.0F;
      float pitch = class_3532.method_15362(animationTime * 0.18F) * 18.0F;
      float spin = animationTime * 5.0F;
      int start = this.animatedColor(color1.getValue());
      int end = this.animatedColor(color2.getValue());
      matrices.method_22903();
      matrices.method_46416(0.0F, target.method_17682() * 0.52F, 0.0F);
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      this.renderChainBand(matrices, buffer, compressedRadius * 0.9F, primaryBandHeight, roll, pitch, spin, alpha, start, end, 0.0F);
      this.renderChainBand(matrices, buffer, compressedRadius * 0.98F, secondaryBandHeight, -roll, -pitch, -spin * 0.92F, alpha * 0.92F, end, start, 0.38F);
      AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS_NODEPTH, CHAIN_TEXTURE);
      matrices.method_22909();
   }

   void renderChainBand(
      class_4587 matrices,
      class_287 buffer,
      float radius,
      float bandHeight,
      float roll,
      float pitch,
      float spin,
      float alpha,
      int startColor,
      int endColor,
      float uvOffset
   ) {
      matrices.method_22903();
      matrices.method_22907(class_7833.field_40718.rotationDegrees(roll));
      matrices.method_22907(class_7833.field_40714.rotationDegrees(pitch));
      Matrix4f matrix = matrices.method_23760().method_23761();
      float bottomY = -bandHeight * 0.5F;
      float topY = bandHeight * 0.5F;
      int segments = 64;
      float uvRepeats = 4.0F;

      for (int i = 0; i < segments; i++) {
         float p0 = (float)i / segments;
         float p1 = (float)(i + 1) / segments;
         float a0 = (float)Math.toRadians(p0 * 360.0F + spin);
         float a1 = (float)Math.toRadians(p1 * 360.0F + spin);
         float x0 = class_3532.method_15374(a0) * radius;
         float z0 = class_3532.method_15362(a0) * radius;
         float x1 = class_3532.method_15374(a1) * radius;
         float z1 = class_3532.method_15362(a1) * radius;
         float wobble0 = class_3532.method_15374(p0 * (float) (Math.PI * 2) + spin * 0.05F) * 0.06F;
         float wobble1 = class_3532.method_15374(p1 * (float) (Math.PI * 2) + spin * 0.05F) * 0.06F;
         int c0 = scaleAlpha(lerpColor(startColor, endColor, p0), alpha);
         int c1 = scaleAlpha(lerpColor(startColor, endColor, p1), alpha);
         float u0 = p0 * uvRepeats + uvOffset;
         float u1 = p1 * uvRepeats + uvOffset;
         vertex(buffer, matrix, x0, bottomY + wobble0, z0, u0, 0.0F, c0);
         vertex(buffer, matrix, x1, bottomY + wobble1, z1, u1, 0.0F, c1);
         vertex(buffer, matrix, x1, topY + wobble1, z1, u1, 1.0F, c1);
         vertex(buffer, matrix, x0, topY + wobble0, z0, u0, 1.0F, c0);
      }

      matrices.method_22909();
   }

   void renderVortex(class_4587 matrices, class_1309 target, float alpha, long frameMs, class_2960 texture) {
      if (this.vortexSeededFor != target) {
         this.reseedVortex(target);
      }

      float time = (float)(frameMs - MODULE_START_MS) / 1000.0F;
      float speed = 1.0F;
      float sizeMul = 1.0F;
      float half = target.method_17681() * 2.5F * sizeMul;
      float baseY = target.method_17682() * 0.62F - 0.006F;
      int baseColor = this.animatedColor(color1.getValue());
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);

      for (int pass = 0; pass < 2; pass++) {
         float passAlpha = pass == 0 ? 1.0F : 0.85F;

         for (int i = 0; i < 3; i++) {
            float pulse = (class_3532.method_15374(time * speed * 3.4F + i * (float) (Math.PI * 2.0 / 3.0)) + 1.0F) * 0.5F;
            float layerAlpha = class_3532.method_16439(pulse, 0.35F, 1.0F);
            float yaw = -time * 140.0F * speed * this.vortexRotSpeed[i] + this.vortexYawBase[i];
            float pitch = class_3532.method_15374(time * this.vortexPitchSpeed[i] + this.vortexPitchPhase[i]) * 30.0F;
            int color = withAlpha(baseColor, (int)(255.0F * alpha * layerAlpha * passAlpha));
            this.drawVortexLayer(matrices, buffer, half, baseY + 0.006F * i, yaw, pitch, color);
         }
      }

      AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS_NODEPTH, texture);
   }

   void drawVortexLayer(class_4587 matrices, class_287 buffer, float half, float y, float yaw, float pitch, int color) {
      matrices.method_22903();
      matrices.method_46416(0.0F, y, 0.0F);
      matrices.method_22907(class_7833.field_40716.rotationDegrees(90.0F + yaw));
      matrices.method_22907(class_7833.field_40714.rotationDegrees(pitch));
      Matrix4f matrix = matrices.method_23760().method_23761();
      vertex(buffer, matrix, -half, 0.0F, -half, 0.0F, 0.0F, color);
      vertex(buffer, matrix, -half, 0.0F, half, 0.0F, 1.0F, color);
      vertex(buffer, matrix, half, 0.0F, half, 1.0F, 1.0F, color);
      vertex(buffer, matrix, half, 0.0F, -half, 1.0F, 0.0F, color);
      matrices.method_22909();
   }

   void renderCrystals(class_4587 matrices, class_1309 target, float alpha, long frameMs) {
      float anim = class_3532.method_15363(alpha, 0.0F, 1.0F);
      float moving = (float)(frameMs % 100000L) * 0.2F;
      float width = target.method_17681() * 1.5F;
      float height = target.method_17682();
      int rgb = this.animatedColor(color1.getValue()) | 0xFF000000;
      int baseColor = withAlpha(rgb, Math.round(255.0F * anim));
      int bloomColor = withAlpha(rgb, Math.round(255.0F * anim * 0.38F));
      class_287 crystal = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

      for (int i = 0; i < 360; i += 20) {
         float val = 1.2F - 0.5F * anim;
         float angle = (float)Math.toRadians(i + moving * 0.3F);
         float sin = (float)(Math.sin(angle) * width * val);
         float cos = (float)(Math.cos(angle) * width * val);
         float y = 0.1F + height * Math.abs((float)Math.sin(i));
         matrices.method_22903();
         matrices.method_46416(sin, y, cos);
         Vector3f dir = new Vector3f(-sin, height * 0.5F - 1.0F, -cos);
         if (dir.lengthSquared() < 1.0E-8F) {
            dir.set(0.0F, 1.0F, 0.0F);
         } else {
            dir.normalize();
         }

         matrices.method_22907(new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), dir));
         this.renderCrystalMesh(matrices, crystal, 0.1F, baseColor);
         matrices.method_22909();
      }

      AuraRender.drawColor(crystal, AuraRender.POS_COLOR_TRIS_NODEPTH);
      if (crystalGlow.getValue()) {
         Quaternionf cameraRotation = class_310.method_1551().field_1773.method_19418().method_23767();
         class_287 bloom = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);

         for (int i = 0; i < 360; i += 20) {
            float val = 1.2F - 0.5F * anim;
            float angle = (float)Math.toRadians(i + moving * 0.3F);
            float sin = (float)(Math.sin(angle) * width * val);
            float cos = (float)(Math.cos(angle) * width * val);
            float y = 0.1F + height * Math.abs((float)Math.sin(i));
            this.appendSprite(matrices, bloom, cameraRotation, sin, y, cos, 0.62F, bloomColor);
            this.appendSprite(matrices, bloom, cameraRotation, sin, y, cos, 0.34F, withAlpha(rgb, Math.round(255.0F * anim * 0.62F)));
         }

         AuraRender.drawTextured(bloom, AuraRender.POS_TEX_COLOR_QUADS_ADD_NODEPTH, GLOW_TEXTURE);
      }
   }

   void renderCrystalMesh(class_4587 matrices, class_287 buffer, float scale, int color) {
      matrices.method_22903();
      matrices.method_22905(scale, scale, scale);
      Matrix4f matrix = matrices.method_23760().method_23761();

      for (int i = 0; i < CRYSTAL_FACES.length; i++) {
         int shaded = applyBrightness(color, CRYSTAL_BRIGHTNESS[i]);

         for (int index : CRYSTAL_FACES[i]) {
            Vector3f v = CRYSTAL_VERTICES[index];
            buffer.method_22918(matrix, v.x, v.y, v.z).method_39415(shaded);
         }
      }

      matrices.method_22909();
   }

   void billboardGradient(class_4587 matrices, class_2960 texture, float y, float scale, float rotation, int c1, int c2, int c3, int c4) {
      matrices.method_22903();
      matrices.method_46416(0.0F, y, 0.0F);
      matrices.method_22907(class_310.method_1551().field_1773.method_19418().method_23767());
      if (rotation != 0.0F) {
         matrices.method_22907(class_7833.field_40718.rotationDegrees(rotation));
      }

      matrices.method_22905(scale, scale, 1.0F);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      vertex(buffer, matrix, -1.0F, -1.0F, 0.0F, 0.0F, 0.0F, c1);
      vertex(buffer, matrix, -1.0F, 1.0F, 0.0F, 0.0F, 1.0F, c2);
      vertex(buffer, matrix, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, c3);
      vertex(buffer, matrix, 1.0F, -1.0F, 0.0F, 1.0F, 0.0F, c4);
      AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS_NODEPTH, texture);
      matrices.method_22909();
   }

   void appendSprite(class_4587 matrices, class_287 buffer, Quaternionf cameraRotation, float x, float y, float z, float size, int color) {
      if ((color >>> 24 & 0xFF) > 0) {
         matrices.method_22903();
         matrices.method_46416(x, y, z);
         matrices.method_22907(cameraRotation);
         Matrix4f matrix = matrices.method_23760().method_23761();
         float h = size * 0.5F;
         vertex(buffer, matrix, -h, -h, 0.0F, 0.0F, 0.0F, color);
         vertex(buffer, matrix, h, -h, 0.0F, 1.0F, 0.0F, color);
         vertex(buffer, matrix, h, h, 0.0F, 1.0F, 1.0F, color);
         vertex(buffer, matrix, -h, h, 0.0F, 0.0F, 1.0F, color);
         matrices.method_22909();
      }
   }

   void reseedVortex(class_1309 target) {
      this.vortexSeededFor = target;

      for (int i = 0; i < 3; i++) {
         this.vortexRotSpeed[i] = 0.75F + RANDOM.nextFloat() * 0.5F;
         this.vortexPitchSpeed[i] = 0.8F + RANDOM.nextFloat() * 0.8F;
         this.vortexPitchPhase[i] = RANDOM.nextFloat() * (float) (Math.PI * 2);
      }

      for (int attempt = 0; attempt < 64; attempt++) {
         for (int i = 0; i < 3; i++) {
            this.vortexYawBase[i] = -30.0F + RANDOM.nextFloat() * 60.0F;
         }

         boolean ok = true;

         for (int a = 0; a < 3 && ok; a++) {
            for (int b = a + 1; b < 3; b++) {
               if (Math.abs(this.vortexYawBase[a] - this.vortexYawBase[b]) < 22.0F) {
                  ok = false;
                  break;
               }
            }
         }

         if (ok) {
            return;
         }
      }

      this.vortexYawBase[0] = -30.0F + RANDOM.nextFloat() * 4.0F;
      this.vortexYawBase[1] = -2.0F + RANDOM.nextFloat() * 4.0F;
      this.vortexYawBase[2] = 30.0F - RANDOM.nextFloat() * 4.0F;
   }

   static void vertex(class_287 buffer, Matrix4f matrix, float x, float y, float z, float u, float v, int color) {
      buffer.method_22918(matrix, x, y, z).method_22913(u, v).method_39415(color);
   }

   public static boolean usesTwoColors() {
      return !mode.is("Кристаллы") && !mode.is("Вихрь");
   }

   float hitColorProgress(long nowMs) {
      if (this.hitColorStartedMs == Long.MIN_VALUE) {
         return 0.0F;
      } else {
         long elapsed = nowMs - this.hitColorStartedMs;
         if (elapsed < 0L || elapsed >= 700L) {
            return 0.0F;
         } else if (elapsed < 180L) {
            return smoothStep((float)elapsed / 180.0F);
         } else {
            return elapsed < 500L ? 1.0F : smoothStep(1.0F - (float)(elapsed - 500L) / 200.0F);
         }
      }
   }

   int animatedColor(int baseColor) {
      return changeColorOnHit.getValue() && !(this.hurtProgress <= 0.0F) ? lerpColor(baseColor, hitColor.getValue(), this.hurtProgress) : baseColor;
   }

   static float smoothStep(float value) {
      float t = class_3532.method_15363(value, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   static float approach(float current, float target, float delta) {
      return current < target ? Math.min(current + delta, target) : Math.max(current - delta, target);
   }

   static float easeOutCubic(float value) {
      float clamped = class_3532.method_15363(value, 0.0F, 1.0F);
      float inv = 1.0F - clamped;
      return 1.0F - inv * inv * inv;
   }

   static int withAlpha(int color, int alpha) {
      return class_3532.method_15340(alpha, 0, 255) << 24 | color & 16777215;
   }

   static int scaleAlpha(int color, float scale) {
      int alpha = color >>> 24 & 0xFF;
      return withAlpha(color, Math.round(alpha * class_3532.method_15363(scale, 0.0F, 1.0F)));
   }

   static int rgba(int r, int g, int b, int a) {
      return class_3532.method_15340(a, 0, 255) << 24
         | class_3532.method_15340(r, 0, 255) << 16
         | class_3532.method_15340(g, 0, 255) << 8
         | class_3532.method_15340(b, 0, 255);
   }

   static int lerpColor(int start, int end, float progress) {
      float t = class_3532.method_15363(progress, 0.0F, 1.0F);
      int sa = start >>> 24 & 0xFF;
      int sr = start >>> 16 & 0xFF;
      int sg = start >>> 8 & 0xFF;
      int sb = start & 0xFF;
      int ea = end >>> 24 & 0xFF;
      int er = end >>> 16 & 0xFF;
      int eg = end >>> 8 & 0xFF;
      int eb = end & 0xFF;
      return rgba(
         Math.round(class_3532.method_48781(t, sr, er)),
         Math.round(class_3532.method_48781(t, sg, eg)),
         Math.round(class_3532.method_48781(t, sb, eb)),
         Math.round(class_3532.method_48781(t, sa, ea))
      );
   }

   static int applyBrightness(int color, float brightness) {
      int a = color >>> 24 & 0xFF;
      int r = class_3532.method_15340((int)((color >>> 16 & 0xFF) * brightness), 0, 255);
      int g = class_3532.method_15340((int)((color >>> 8 & 0xFF) * brightness), 0, 255);
      int b = class_3532.method_15340((int)((color & 0xFF) * brightness), 0, 255);
      return rgba(r, g, b, a);
   }
}
