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
import com.example.snowvisuals.util.render.ImpactLensRenderer;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import org.joml.Matrix4f;

public class Trails extends Module {
   static final String MODE_GLASS = "Жидкое стекло";
   static final String MODE_BUBBLES = "Пузыри";
   final ModeSetting mode = new ModeSetting("Режим", "Линия", "Линия", "Жидкое стекло", "Пузыри");
   final NumberSetting length = new NumberSetting("Длина", 500.0, 200.0, 1500.0, 100.0, () -> !this.mode.is("Пузыри"));
   final NumberSetting size = new NumberSetting("Размер", 2.0, 1.0, 3.0, 0.1);
   final BooleanSetting customColor = new BooleanSetting("Свой цвет", false);
   final ColorSetting colorSetting = new ColorSetting("Цвет", new Color(255, 255, 255), () -> this.customColor.getValue());
   final NumberSetting lineAlpha = new NumberSetting("Прозрачность", 1.0, 0.1, 1.0, 0.05, () -> this.mode.is("Линия"));
   final BooleanSetting lineGradient = new BooleanSetting("Градиент", false, () -> this.mode.is("Линия"));
   final ColorSetting lineGradientColor = new ColorSetting("Цвет 2", new Color(50, 50, 255), () -> this.mode.is("Линия") && this.lineGradient.getValue());
   final BooleanSetting hideIn1stPerson = new BooleanSetting("Скрывать от 1-го лица", true);
   final BooleanSetting glow = new BooleanSetting("Свечение", true, () -> !this.mode.is("Жидкое стекло"));
   final NumberSetting glassLifetime = new NumberSetting("Время жизни", 1200.0, 300.0, 4000.0, 50.0, () -> this.mode.is("Жидкое стекло"));
   final NumberSetting glassSize = new NumberSetting("Размер", 1.15, 0.4, 3.0, 0.05, () -> this.mode.is("Жидкое стекло"));
   final NumberSetting glassIntensity = new NumberSetting("Интенсивность", 1.0, 0.1, 2.0, 0.05, () -> this.mode.is("Жидкое стекло"));
   final NumberSetting bubbleAmount = new NumberSetting("Количество", 3.0, 1.0, 10.0, 1.0, () -> this.mode.is("Пузыри"));
   final NumberSetting bubbleLifetime = new NumberSetting("Время жизни", 1400.0, 300.0, 5000.0, 50.0, () -> this.mode.is("Пузыри"));
   final NumberSetting bubbleSize = new NumberSetting("Размер", 0.34, 0.08, 1.2, 0.02, () -> this.mode.is("Пузыри"));
   final NumberSetting bubbleRise = new NumberSetting("Подъём", 0.7, 0.05, 2.5, 0.05, () -> this.mode.is("Пузыри"));
   final NumberSetting bubbleSpread = new NumberSetting("Разброс", 0.38, 0.05, 1.5, 0.05, () -> this.mode.is("Пузыри"));
   static final long BUBBLE_DELAY_MS = 100L;
   static final class_2960 GLOW_TEXTURE = class_2960.method_60655("snowvisuals", "textures/glow.png");
   static final class_2960 TAIL_INNER_GLOW_TEXTURE = class_2960.method_60655("snowvisuals", "textures/particles/ghost-glow.png");
   static final class_2960 GLASS_TEXTURE = class_2960.method_60655("snowvisuals", "textures/jump2.png");
   static final class_2960 GLASS_RING_TEXTURE = class_2960.method_60655("snowvisuals", "textures/jump_circle_ring.png");
   final Map<Integer, List<Trails$Point>> trailsMap = new HashMap<>();
   final List<Trails$GlassStep> glassSteps = new ArrayList<>();
   final List<Trails$VaporParticle> vaporParticles = new ArrayList<>();
   final List<Trails$Point> renderPointsScratch = new ArrayList<>();
   final List<Trails$Point> densifiedPointsScratch = new ArrayList<>();
   static final long FADE_OUT_MS = 400L;
   static final int MAX_RECORDED_POINTS = 128;
   static final int MAX_DENSIFIED_POINTS = 320;
   class_243 lastGlassStepPos;
   int glassFootSide = 1;
   long lastVaporSpawnAt;

   public Trails() {
      super("Trails", "Оставляет красивый след за собой", Category.VISUALS);
      this.addSettings(
         this.mode,
         this.length,
         this.customColor,
         this.colorSetting,
         this.lineAlpha,
         this.lineGradient,
         this.lineGradientColor,
         this.glassLifetime,
         this.glassSize,
         this.glassIntensity,
         this.bubbleAmount,
         this.bubbleLifetime,
         this.bubbleSize,
         this.bubbleRise,
         this.bubbleSpread,
         this.glow,
         this.hideIn1stPerson
      );
   }

   int getActiveColor() {
      return this.customColor.getValue() ? this.colorSetting.getValue() : ThemeManager.INSTANCE.getVisualModulesColor();
   }

   @Override
   public void onEnable() {
      this.trailsMap.clear();
      this.glassSteps.clear();
      this.vaporParticles.clear();
      this.lastGlassStepPos = null;
      this.lastVaporSpawnAt = 0L;
   }

   @Override
   public void onDisable() {
      this.trailsMap.clear();
      this.glassSteps.clear();
      this.vaporParticles.clear();
      this.lastGlassStepPos = null;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         if (this.mode.is("Пузыри")) {
            this.trailsMap.clear();
            this.glassSteps.clear();
            this.lastGlassStepPos = null;
            this.updateVaporParticles();
         } else {
            this.vaporParticles.clear();
            if (this.mode.is("Жидкое стекло")) {
               this.trailsMap.clear();
               this.updateGlassSteps();
            } else {
               this.glassSteps.clear();
               this.lastGlassStepPos = null;
               int selfId = this.mc.field_1724.method_5628();
               this.trailsMap.keySet().removeIf(id -> id != selfId || this.mc.field_1687.method_8469(id) == null);
               List<Trails$Point> points = this.trailsMap.computeIfAbsent(selfId, k -> new ArrayList<>());
               class_243 pos = this.mc.field_1724.method_73189();
               if (points.isEmpty() || points.get(points.size() - 1).pos.method_1025(pos) > 0.0036) {
                  points.add(new Trails$Point(pos, this.mc.field_1724.method_17682()));
                  int pointLimit = Optimization.trailPointLimit(128);
                  if (points.size() > pointLimit) {
                     points.subList(0, points.size() - pointLimit).clear();
                  }
               }

               long maxTime = this.length.getValue().longValue();
               points.removeIf(p -> System.currentTimeMillis() - p.time > maxTime + 400L);
            }
         }
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      class_4587 matrices = context.matrixStack();
      class_243 cameraPos = context.camera().method_71156();
      float tickDelta = context.tickCounter().method_60637(true);
      class_289 tessellator = class_289.method_1348();
      class_746 player = this.mc.field_1724;
      if (player != null) {
         boolean isFirstPerson = this.mc.field_1690.method_31044().method_31034();
         if (!isFirstPerson || !this.hideIn1stPerson.getValue()) {
            if (this.mode.is("Пузыри")) {
               this.renderVaporParticles(context, matrices, cameraPos);
            } else if (this.mode.is("Жидкое стекло")) {
               this.renderGlassSteps(context, matrices, cameraPos);
            } else {
               List<Trails$Point> recordedPoints = this.trailsMap.get(player.method_5628());
               if (recordedPoints != null && !recordedPoints.isEmpty()) {
                  double x = class_3532.method_16436(tickDelta, player.field_6038, player.method_23317());
                  List<Trails$Point> points = this.buildRenderPoints(
                     recordedPoints,
                     new class_243(
                        x,
                        class_3532.method_16436(tickDelta, player.field_5971, player.method_23318()),
                        class_3532.method_16436(tickDelta, player.field_5989, player.method_23321())
                     ),
                     player.method_17682()
                  );
                  if (points.size() >= 2) {
                     if (this.mode.is("Линия")) {
                        class_287 buffer = tessellator.method_60827(class_5596.field_27380, class_290.field_1576);
                        Matrix4f matrix = matrices.method_23760().method_23761();
                        List<Trails$Point> linePoints = this.densifyPoints(points, 0.18F);
                        long now = System.currentTimeMillis();
                        long maxTime = this.length.getValue().longValue();
                        float maxAlpha = this.lineAlpha.getValue().floatValue();
                        boolean useGradient = this.lineGradient.getValue();
                        int gradColor = useGradient ? this.lineGradientColor.getValue() : 0;
                        int gr2 = gradColor >> 16 & 0xFF;
                        int gg2 = gradColor >> 8 & 0xFF;
                        int gb2 = gradColor & 0xFF;

                        for (int i = 0; i < linePoints.size(); i++) {
                           Trails$Point point = linePoints.get(i);
                           double px = point.pos.field_1352 - cameraPos.field_1352;
                           double py = point.pos.field_1351 - cameraPos.field_1351;
                           double pz = point.pos.field_1350 - cameraPos.field_1350;
                           float age = (float)(now - point.time);
                           float progress = 1.0F - class_3532.method_15363(age / (float)maxTime, 0.0F, 1.0F);
                           int color = this.getActiveColor();
                           float fade = 1.0F - class_3532.method_15363((age - (float)maxTime) / 400.0F, 0.0F, 1.0F);
                           float sp = progress * progress * progress * (progress * (progress * 6.0F - 15.0F) + 10.0F);
                           float alpha = sp * fade * maxAlpha;
                           int r = color >> 16 & 0xFF;
                           int g = color >> 8 & 0xFF;
                           int b = color & 0xFF;
                           int a = (int)(alpha * 255.0F);
                           buffer.method_22918(matrix, (float)px, (float)py, (float)pz).method_1336(r, g, b, a);
                           if (useGradient) {
                              buffer.method_22918(matrix, (float)px, (float)py + point.height, (float)pz).method_1336(gr2, gg2, gb2, a);
                           } else {
                              buffer.method_22918(matrix, (float)px, (float)py + point.height, (float)pz).method_1336(r, g, b, a);
                           }
                        }

                        AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRI_STRIP);
                     } else if (this.mode.is("Хвост")) {
                        class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);
                        Matrix4f matrix = matrices.method_23760().method_23761();
                        float baseSize = this.size.getValue().floatValue() * 0.5F;
                        List<Trails$Point> smoothPoints = this.densifyPoints(points, this.getTailSpacing());
                        if (smoothPoints.size() < 2) {
                           AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS, GLOW_TEXTURE);
                           return;
                        }

                        long now = System.currentTimeMillis();
                        long maxTime = this.length.getValue().longValue();
                        class_243 look = player.method_5828(tickDelta);
                        class_243 backOffset = new class_243(look.field_1352, 0.0, look.field_1350);
                        if (backOffset.method_1027() > 1.0E-4) {
                           backOffset = backOffset.method_1029().method_1021(-0.35);
                        }

                        for (int i = 0; i < smoothPoints.size(); i++) {
                           Trails$Point point = smoothPoints.get(i);
                           double px = point.pos.field_1352 - cameraPos.field_1352 + backOffset.field_1352;
                           double py = point.pos.field_1351 - cameraPos.field_1351 + backOffset.field_1351;
                           double pz = point.pos.field_1350 - cameraPos.field_1350 + backOffset.field_1350;
                           float progress = (float)i / (smoothPoints.size() - 1);
                           int color = this.getActiveColor();
                           float age = (float)(now - point.time) / (float)maxTime;
                           float fade = class_3532.method_15363(1.0F - age, 0.0F, 1.0F);
                           float tailFade = 1.0F - class_3532.method_15363((float)(now - point.time - maxTime) / 400.0F, 0.0F, 1.0F);
                           float smoothFade = fade * fade * (3.0F - 2.0F * fade);
                           float alpha = progress * smoothFade * tailFade;
                           float scale = baseSize * (this.glow.getValue() ? 0.5F + 0.5F * alpha : 0.55F);
                           int r = color >> 16 & 0xFF;
                           int g = color >> 8 & 0xFF;
                           int b = color & 0xFF;
                           int a = (int)(alpha * 255.0F);
                           matrices.method_22903();

                           try {
                              matrices.method_22904(px, py + point.height * 0.35 + 0.15, pz);
                              matrices.method_22907(context.camera().method_23767());
                              matrices.method_22905(scale, scale, scale);
                              Matrix4f m = matrices.method_23760().method_23761();
                              buffer.method_22918(m, -0.5F, 0.5F, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, a);
                              buffer.method_22918(m, -0.5F, -0.5F, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, a);
                              buffer.method_22918(m, 0.5F, -0.5F, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, a);
                              buffer.method_22918(m, 0.5F, 0.5F, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, a);
                           } finally {
                              matrices.method_22909();
                           }
                        }

                        AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS, GLOW_TEXTURE);
                        if (this.glow.getValue()) {
                           class_287 innerGlow = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);
                           this.appendTailInnerGlow(innerGlow, context, matrices, cameraPos, smoothPoints, baseSize, now, maxTime, backOffset);
                           AuraRender.drawTextured(innerGlow, AuraRender.POS_TEX_COLOR_QUADS_ADD, TAIL_INNER_GLOW_TEXTURE);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   void appendTailInnerGlow(
      class_287 buffer,
      WorldRenderContext context,
      class_4587 matrices,
      class_243 cameraPos,
      List<Trails$Point> points,
      float baseSize,
      long now,
      long maxTime,
      class_243 backOffset
   ) {
      for (int i = 0; i < points.size(); i++) {
         Trails$Point point = points.get(i);
         float progress = (float)i / (points.size() - 1);
         float age = (float)(now - point.time) / (float)maxTime;
         float fade = class_3532.method_15363(1.0F - age, 0.0F, 1.0F);
         float tailFade = 1.0F - class_3532.method_15363((float)(now - point.time - maxTime) / 400.0F, 0.0F, 1.0F);
         float smoothFade = fade * fade * (3.0F - 2.0F * fade);
         float alpha = progress * smoothFade * tailFade;
         float scale = baseSize * (0.5F + 0.5F * alpha);
         int color = this.getActiveColor();
         int red = color >> 16 & 0xFF;
         int green = color >> 8 & 0xFF;
         int blue = color & 0xFF;
         int outAlpha = class_3532.method_15340((int)(alpha * 235.0F), 0, 255);
         matrices.method_22903();

         try {
            matrices.method_22904(
               point.pos.field_1352 - cameraPos.field_1352 + backOffset.field_1352,
               point.pos.field_1351 - cameraPos.field_1351 + backOffset.field_1351 + point.height * 0.35 + 0.15,
               point.pos.field_1350 - cameraPos.field_1350 + backOffset.field_1350
            );
            matrices.method_22907(context.camera().method_23767());
            matrices.method_22905(scale, scale, scale);
            Matrix4f matrix = matrices.method_23760().method_23761();
            float core = 0.31F;
            buffer.method_22918(matrix, -core, core, 0.006F).method_22913(0.0F, 0.0F).method_1336(red, green, blue, outAlpha);
            buffer.method_22918(matrix, -core, -core, 0.006F).method_22913(0.0F, 1.0F).method_1336(red, green, blue, outAlpha);
            buffer.method_22918(matrix, core, -core, 0.006F).method_22913(1.0F, 1.0F).method_1336(red, green, blue, outAlpha);
            buffer.method_22918(matrix, core, core, 0.006F).method_22913(1.0F, 0.0F).method_1336(red, green, blue, outAlpha);
         } finally {
            matrices.method_22909();
         }
      }
   }

   void updateGlassSteps() {
      long now = System.currentTimeMillis();
      long lifetime = Math.max(1L, this.glassLifetime.getValue().longValue());
      this.glassSteps.removeIf(step -> now - step.createdAt >= lifetime);
      class_243 playerPos = this.mc.field_1724.method_73189();
      class_243 horizontal = new class_243(playerPos.field_1352, 0.0, playerPos.field_1350);
      double spacing = Math.max(0.14, this.glassSize.getValue() * 0.22);
      if (this.mc.field_1724.method_24828() && (this.lastGlassStepPos == null || !(this.lastGlassStepPos.method_1025(horizontal) < spacing * spacing))) {
         float yaw = this.mc.field_1724.method_36454();
         double yawRad = Math.toRadians(yaw);
         class_243 right = new class_243(Math.cos(yawRad), 0.0, Math.sin(yawRad));
         class_243 stepPos = playerPos.method_1019(right.method_1021(this.glassFootSide * 0.14));
         this.glassFootSide = -this.glassFootSide;
         this.glassSteps.add(new Trails$GlassStep(stepPos, now, -yaw));
         int stepLimit = Optimization.transientEffectLimit(96);
         if (this.glassSteps.size() > stepLimit) {
            this.glassSteps.subList(0, this.glassSteps.size() - stepLimit).clear();
         }

         this.lastGlassStepPos = horizontal;
      }
   }

   void renderGlassSteps(WorldRenderContext context, class_4587 matrices, class_243 cameraPos) {
      if (!this.glassSteps.isEmpty()) {
         long now = System.currentTimeMillis();
         float lifetime = Math.max(1.0F, this.glassLifetime.getFloatValue());
         int color = this.getActiveColor();
         float intensity = this.glassIntensity.getFloatValue();
         Matrix4f modelView = matrices.method_23760().method_23761();

         for (Trails$GlassStep step : this.glassSteps) {
            float progress = class_3532.method_15363((float)(now - step.createdAt) / lifetime, 0.0F, 1.0F);
            float fade = 1.0F - progress;
            fade *= fade * (3.0F - 2.0F * fade);
            float scale = this.glassSize.getFloatValue() * (0.82F + progress * 0.28F);
            ImpactLensRenderer.renderHorizontal(
               modelView,
               context.camera(),
               step.pos.method_1031(0.0, 0.035, 0.0),
               scale * 0.5F,
               progress,
               intensity,
               fade,
               step.rotation / 360.0F,
               color & 16777215
            );
         }
      }
   }

   void updateVaporParticles() {
      long now = System.currentTimeMillis();
      long lifeMs = Math.max(1L, this.bubbleLifetime.getValue().longValue());
      this.vaporParticles.removeIf(particle -> now - particle.createdAt >= lifeMs);
      class_243 velocity = this.mc.field_1724.method_18798();
      boolean moving = velocity.field_1352 * velocity.field_1352 + velocity.field_1350 * velocity.field_1350 > 9.0E-4;
      if (moving && now - this.lastVaporSpawnAt >= 100L) {
         this.lastVaporSpawnAt = now;
         ThreadLocalRandom random = ThreadLocalRandom.current();
         double spread = this.bubbleSpread.getValue();

         for (int i = 0; i < this.bubbleAmount.getIntValue(); i++) {
            double angle = random.nextDouble(Math.PI * 2);
            double distance = Math.sqrt(random.nextDouble()) * spread;
            class_243 origin = this.mc
               .field_1724
               .method_73189()
               .method_1031(Math.cos(angle) * distance, 0.04 + random.nextDouble(0.08), Math.sin(angle) * distance);
            double drift = spread * 0.18;
            class_243 motion = new class_243(
               random.nextDouble(-drift, drift), this.bubbleRise.getValue() * random.nextDouble(0.72, 1.18), random.nextDouble(-drift, drift)
            );
            this.vaporParticles.add(new Trails$VaporParticle(origin, motion, now, random.nextFloat() * 360.0F, random.nextFloat() * 0.45F + 0.78F));
         }

         int particleLimit = Optimization.transientEffectLimit(256);
         if (this.vaporParticles.size() > particleLimit) {
            this.vaporParticles.subList(0, this.vaporParticles.size() - particleLimit).clear();
         }
      }
   }

   void renderVaporParticles(WorldRenderContext context, class_4587 matrices, class_243 cameraPos) {
      if (!this.vaporParticles.isEmpty()) {
         long now = System.currentTimeMillis();
         float lifeMs = Math.max(1.0F, this.bubbleLifetime.getFloatValue());
         int activeColor = this.getActiveColor();
         int red = activeColor >> 16 & 0xFF;
         int green = activeColor >> 8 & 0xFF;
         int blue = activeColor & 0xFF;
         class_287 glass = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);

         for (Trails$VaporParticle particle : this.vaporParticles) {
            this.appendVaporParticle(glass, context, matrices, cameraPos, particle, now, lifeMs, red, green, blue, 1.0F, false);
         }

         AuraRender.drawTextured(glass, AuraRender.POS_TEX_COLOR_QUADS, GLASS_TEXTURE);
         if (this.glow.getValue()) {
            class_287 halo = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);

            for (Trails$VaporParticle particle : this.vaporParticles) {
               this.appendVaporParticle(halo, context, matrices, cameraPos, particle, now, lifeMs, red, green, blue, 1.28F, true);
            }

            AuraRender.drawTextured(halo, AuraRender.POS_TEX_COLOR_QUADS_ADD, GLASS_RING_TEXTURE);
         }
      }
   }

   void appendVaporParticle(
      class_287 buffer,
      WorldRenderContext context,
      class_4587 matrices,
      class_243 cameraPos,
      Trails$VaporParticle particle,
      long now,
      float lifeMs,
      int red,
      int green,
      int blue,
      float sizeMultiplier,
      boolean halo
   ) {
      float progress = class_3532.method_15363((float)(now - particle.createdAt) / lifeMs, 0.0F, 1.0F);
      float appear = smoothVapor(Math.min(1.0F, progress / 0.14F));
      float disappear = smoothVapor(Math.min(1.0F, (1.0F - progress) / 0.58F));
      float alpha = appear * disappear * (halo ? 0.38F : 0.82F);
      float seconds = (float)(now - particle.createdAt) / 1000.0F;
      class_243 worldPos = particle.origin
         .method_1019(particle.motion.method_1021(seconds))
         .method_1031(Math.sin(seconds * 3.1F + particle.rotation) * 0.025, 0.0, Math.cos(seconds * 2.7F + particle.rotation) * 0.025);
      float particleSize = this.bubbleSize.getFloatValue() * particle.sizeSeed * sizeMultiplier * (0.72F + progress * 0.55F);
      int outAlpha = (int)(class_3532.method_15363(alpha, 0.0F, 1.0F) * 255.0F);
      matrices.method_22903();

      try {
         matrices.method_22904(
            worldPos.field_1352 - cameraPos.field_1352, worldPos.field_1351 - cameraPos.field_1351, worldPos.field_1350 - cameraPos.field_1350
         );
         matrices.method_22907(context.camera().method_23767());
         matrices.method_22905(particleSize, particleSize, particleSize);
         Matrix4f matrix = matrices.method_23760().method_23761();
         buffer.method_22918(matrix, -0.5F, 0.5F, 0.0F).method_22913(0.0F, 0.0F).method_1336(red, green, blue, outAlpha);
         buffer.method_22918(matrix, -0.5F, -0.5F, 0.0F).method_22913(0.0F, 1.0F).method_1336(red, green, blue, outAlpha);
         buffer.method_22918(matrix, 0.5F, -0.5F, 0.0F).method_22913(1.0F, 1.0F).method_1336(red, green, blue, outAlpha);
         buffer.method_22918(matrix, 0.5F, 0.5F, 0.0F).method_22913(1.0F, 0.0F).method_1336(red, green, blue, outAlpha);
      } finally {
         matrices.method_22909();
      }
   }

   static float smoothVapor(float value) {
      float t = class_3532.method_15363(value, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   List<Trails$Point> buildRenderPoints(List<Trails$Point> recordedPoints, class_243 currentPos, float height) {
      this.renderPointsScratch.clear();
      this.renderPointsScratch.addAll(recordedPoints);
      if (this.renderPointsScratch.isEmpty()) {
         return this.renderPointsScratch;
      }

      this.renderPointsScratch.set(this.renderPointsScratch.size() - 1, new Trails$Point(currentPos, height, System.currentTimeMillis()));
      return this.renderPointsScratch;
   }

   List<Trails$Point> densifyPoints(List<Trails$Point> points, float spacing) {
      if (points.size() < 2) {
         return points;
      }

      this.densifiedPointsScratch.clear();
      int pointLimit = Optimization.densifiedTrailPointLimit(320);
      Trails$Point prev = points.get(0);
      this.densifiedPointsScratch.add(prev);

      for (int i = 1; i < points.size(); i++) {
         Trails$Point next = points.get(i);
         double dist = prev.pos.method_1022(next.pos);
         int steps = Math.min(8, (int)(dist / spacing));

         for (int s = 1; s <= steps; s++) {
            double t = (double)s / (steps + 1);
            double ix = class_3532.method_16436(t, prev.pos.field_1352, next.pos.field_1352);
            double iy = class_3532.method_16436(t, prev.pos.field_1351, next.pos.field_1351);
            double iz = class_3532.method_16436(t, prev.pos.field_1350, next.pos.field_1350);
            float ih = (float)class_3532.method_16436(t, prev.height, next.height);
            long it = (long)(prev.time + (next.time - prev.time) * t);
            this.densifiedPointsScratch.add(new Trails$Point(new class_243(ix, iy, iz), ih, it));
            if (this.densifiedPointsScratch.size() >= pointLimit) {
               return this.densifiedPointsScratch;
            }
         }

         this.densifiedPointsScratch.add(next);
         prev = next;
         if (this.densifiedPointsScratch.size() >= pointLimit) {
            return this.densifiedPointsScratch;
         }
      }

      return this.densifiedPointsScratch;
   }

   float getTailSpacing() {
      return class_3532.method_15363(this.size.getValue().floatValue() * 0.12F, 0.06F, 0.18F);
   }
}
