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
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3966;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;

public class HitBubbles extends Module {
   static final String MODE_BUBBLE = "Пузырь";
   static final String MODE_GLASS = "Жидкое стекло";
   public static final ModeSetting mode = new ModeSetting("Вид", "Пузырь", "Пузырь", "Жидкое стекло");
   public static final BooleanSetting useCustomColor = new BooleanSetting("Свой цвет", false);
   public static final ColorSetting color = new ColorSetting("Цвет", new Color(120, 200, 255), () -> useCustomColor.getValue());
   public static final NumberSetting size = new NumberSetting("Размер", 1.0, 0.3, 3.0, 0.1, () -> mode.is("Пузырь"));
   public static final NumberSetting lifeTime = new NumberSetting("Время жизни", 1.6, 0.5, 4.0, 0.1, () -> mode.is("Пузырь"));
   public static final BooleanSetting additive = new BooleanSetting("Свечение", true, () -> mode.is("Пузырь"));
   public static final NumberSetting glassLifetime = new NumberSetting("Время жизни", 900.0, 200.0, 3000.0, 50.0, () -> mode.is("Жидкое стекло"));
   public static final NumberSetting glassSize = new NumberSetting("Размер стекла", 1.25, 0.35, 3.5, 0.05, () -> mode.is("Жидкое стекло"));
   public static final NumberSetting glassStrength = new NumberSetting("Сила искажения", 1.0, 0.05, 2.5, 0.05, () -> mode.is("Жидкое стекло"));
   static final class_2960 TEXTURE = class_2960.method_60655("snowvisuals", "textures/hitbubble.png");
   final CopyOnWriteArrayList<HitBubbles$Bubble> bubbles = new CopyOnWriteArrayList<>();
   final CopyOnWriteArrayList<HitBubbles$Lens> lenses = new CopyOnWriteArrayList<>();

   public HitBubbles() {
      super("HitBubbles", "Круг при ударе по игроку", Category.VISUALS);
      this.addSettings(mode, useCustomColor, color, size, lifeTime, additive, glassLifetime, glassSize, glassStrength);
   }

   @Override
   public void onDisable() {
      this.bubbles.clear();
      this.lenses.clear();
   }

   long lifeMs() {
      return (long)(lifeTime.getFloatValue() * 1000.0F);
   }

   public void onAttack(class_1657 attacker, class_1309 target) {
      if (attacker != null && target != null) {
         if (!mode.is("Жидкое стекло")) {
            class_243 sideDir = this.getHitSideDirection(target, attacker.method_73189());
            class_243 pos = this.resolveHitPoint(target, sideDir);
            float sideYaw = (float)Math.toDegrees(Math.atan2(sideDir.field_1352, sideDir.field_1350));
            this.bubbles.add(new HitBubbles$Bubble(pos, System.currentTimeMillis(), (float)(Math.random() * 360.0), sideYaw));
         } else {
            class_243 center = target.method_5829().method_1005();
            float hitboxRadius = Math.max(target.method_17681(), target.method_17682() * 0.62F);

            while (this.lenses.size() >= 6) {
               this.lenses.remove(0);
            }

            this.lenses.add(new HitBubbles$Lens(center, System.currentTimeMillis(), hitboxRadius, (float)(Math.random() * (float) (Math.PI * 2))));
         }
      }
   }

   class_243 resolveHitPoint(class_1309 target, class_243 sideDir) {
      class_239 hr = this.mc.field_1765;
      class_3966 ehr;
      if (hr instanceof class_3966 && (ehr = (class_3966)hr).method_17782() == target) {
         return ehr.method_17784().method_1019(sideDir.method_1021(0.1));
      }

      class_243 center = new class_243(target.method_23317(), target.method_23318() + target.method_17682() * 0.5, target.method_23321());
      return center.method_1019(sideDir.method_1021(0.1));
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if ((!this.bubbles.isEmpty() || !this.lenses.isEmpty()) && this.mc.field_1724 != null) {
         long now = System.currentTimeMillis();
         this.bubbles.removeIf(b -> now - b.spawnTime >= this.lifeMs());
         this.lenses.removeIf(l -> now - l.spawnTime >= Math.max(1L, glassLifetime.getValue().longValue()));
         class_4587 stack = context.matrixStack();
         class_243 cam = context.camera().method_71156();
         if (!this.lenses.isEmpty()) {
            this.renderLenses(context, now, cam);
         }

         if (!this.bubbles.isEmpty()) {
            class_289 tessellator = class_289.method_1348();
            class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);
            boolean any = false;

            for (HitBubbles$Bubble bubble : this.bubbles) {
               any |= this.appendBubble(buffer, stack, cam, bubble, now);
            }

            if (any) {
               try {
                  AuraRender.drawTextured(buffer, additive.getValue() ? AuraRender.POS_TEX_COLOR_QUADS_ADD : AuraRender.POS_TEX_COLOR_QUADS, TEXTURE);
               } catch (Exception var11) {
               }
            }
         }
      }
   }

   void renderLenses(WorldRenderContext context, long now, class_243 cam) {
      Matrix4f modelView = context.matrixStack().method_23760().method_23761();
      int distortionOnlyColor = (useCustomColor.getValue() ? color.getValue() : ThemeManager.INSTANCE.getVisualModulesColor()) & 16777215;
      float life = Math.max(1.0F, glassLifetime.getFloatValue());

      for (HitBubbles$Lens lens : this.lenses) {
         float raw;
         float fade;
         if (!(lens.pos.method_1025(cam) > 9216.0) && !((fade = liquidFade(raw = clamp01((float)(now - lens.spawnTime) / life))) <= 0.003F)) {
            float expansion = 0.72F + 0.38F * easeOutCubic(raw);
            float radius = lens.hitboxRadius * glassSize.getFloatValue() * expansion;
            ImpactLensRenderer.render(
               modelView, context.camera(), lens.pos, radius, raw, glassStrength.getFloatValue(), fade, lens.spinSeed, distortionOnlyColor
            );
         }
      }
   }

   boolean appendBubble(class_287 buffer, class_4587 stack, class_243 cam, HitBubbles$Bubble bubble, long now) {
      float progress = (float)(now - bubble.spawnTime) / (float)this.lifeMs();
      if (progress >= 1.0F) {
         return false;
      }

      float inPhase = clamp01(progress / 0.22F);
      float outPhase = clamp01((progress - 0.225F) / 0.4F);
      float scaleIn = inPhase * inPhase * (3.0F - 2.0F * inPhase);
      float scaleOut = 1.0F - outPhase * outPhase;
      float scale = (0.02F + 1.55F * scaleIn * scaleOut) * size.getFloatValue();
      float alpha = 1.0F - outPhase * outPhase * outPhase;
      if (alpha <= 0.0F) {
         return false;
      }

      float rotation = (float)(now - bubble.spawnTime) / 1.5F + bubble.spinSeed;
      int rgb = (useCustomColor.getValue() ? color.getValue() : ThemeManager.INSTANCE.getVisualModulesColor()) & 16777215;
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int b = rgb & 0xFF;
      int a = (int)(alpha * 255.0F);
      class_243 rel = bubble.pos.method_1020(cam);
      stack.method_22903();

      try {
         stack.method_22904(rel.field_1352, rel.field_1351, rel.field_1350);
         stack.method_22907(class_7833.field_40716.rotationDegrees(bubble.sideYaw));
         stack.method_22907(class_7833.field_40714.rotationDegrees(-210.0F));
         stack.method_22907(class_7833.field_40718.rotationDegrees(rotation));
         Matrix4f mat = stack.method_23760().method_23761();
         float h = scale * 0.5F;
         buffer.method_22918(mat, -h, -h, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, a);
         buffer.method_22918(mat, -h, h, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, a);
         buffer.method_22918(mat, h, h, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, a);
         buffer.method_22918(mat, h, -h, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, a);
      } finally {
         stack.method_22909();
      }

      return true;
   }

   static float clamp01(float v) {
      return Math.max(0.0F, Math.min(1.0F, v));
   }

   static float liquidFade(float raw) {
      float appear = smooth(raw / 0.12F);
      float disappear = smooth((1.0F - raw) / 0.76F);
      return clamp01(appear * disappear);
   }

   static float smooth(float value) {
      float t = clamp01(value);
      return t * t * (3.0F - 2.0F * t);
   }

   static float easeOutCubic(float value) {
      float inverse = 1.0F - clamp01(value);
      return 1.0F - inverse * inverse * inverse;
   }

   class_243 getHitSideDirection(class_1309 target, class_243 attackerPos) {
      class_243 dir = attackerPos.method_1020(target.method_73189());
      dir = new class_243(dir.field_1352, 0.0, dir.field_1350);
      if (dir.method_1027() < 1.0E-4) {
         class_243 fallback = target.method_5720();
         dir = new class_243(fallback.field_1352, 0.0, fallback.field_1350);
      }

      if (dir.method_1027() < 1.0E-4) {
         dir = new class_243(0.0, 0.0, 1.0);
      }

      return dir.method_1029();
   }
}
