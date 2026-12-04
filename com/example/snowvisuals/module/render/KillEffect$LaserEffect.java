package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.theme.ThemeManager;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;

public final class KillEffect$LaserEffect {
   public final class_243 position;
   public final long startTime;

   public KillEffect$LaserEffect(KillEffect killEffect, class_243 position, long startTime) {
      this.position = position;
      this.startTime = startTime;
   }

   public void render(WorldRenderContext context, float progress) {
      int color = ThemeManager.INSTANCE.getVisualModulesColor();
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      float globalAlpha = progress < 0.15F ? progress / 0.15F : (progress > 0.75F ? (1.0F - progress) / 0.25F : 1.0F);
      class_4587 matrices = context.matrixStack();
      class_243 cam = context.camera().method_71156();
      float yaw = context.camera().method_19330();
      float pitch = context.camera().method_19329();
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);

      for (int i = 0; i < 40; i++) {
         float t = i / 40.0F;
         float y = t * 4.0F;
         float radius = 1.0F * class_3532.method_15374((float)(Math.PI * t));
         float sliceAlpha = (1.0F - Math.abs(2.0F * t - 1.0F) * 0.25F) * globalAlpha;
         class_243 pos = this.position.method_1031(0.0, y, 0.0);
         this.appendGlow(buffer, matrices, cam, yaw, pitch, pos, radius * 2.1F, r, g, b, sliceAlpha * 0.22F);
         this.appendGlow(buffer, matrices, cam, yaw, pitch, pos, radius * 1.15F, r, g, b, sliceAlpha * 0.48F);
         this.appendGlow(buffer, matrices, cam, yaw, pitch, pos, radius * 0.55F, r, g, b, sliceAlpha * 0.85F);
      }

      for (int var22 = 0; var22 < 10; var22++) {
         float t = var22 / 10.0F;
         float spread = 1.0F - t;
         float bottomRadius = 3.6F * spread;
         float bottomAlpha = spread * spread * globalAlpha * 0.38F;
         class_243 bPos = this.position.method_1031(0.0, t * 0.45F, 0.0);
         this.appendGlow(buffer, matrices, cam, yaw, pitch, bPos, bottomRadius, r, g, b, bottomAlpha);
         this.appendGlow(buffer, matrices, cam, yaw, pitch, bPos, bottomRadius * 0.35F, r, g, b, bottomAlpha * 1.7F);
      }

      try {
         AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS_ADD, KillEffect.BLOOM_TEX);
      } catch (Exception var20) {
      }
   }

   public void appendGlow(class_287 buffer, class_4587 matrices, class_243 cam, float yaw, float pitch, class_243 pos, float size, int r, int g, int b, float a) {
      if (!(a <= 0.01F)) {
         matrices.method_22903();

         try {
            matrices.method_22904(pos.field_1352 - cam.field_1352, pos.field_1351 - cam.field_1351, pos.field_1350 - cam.field_1350);
            matrices.method_22907(class_7833.field_40716.rotationDegrees(-yaw));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(pitch));
            Matrix4f matrix = matrices.method_23760().method_23761();
            float half = size * 0.5F;
            int ai = Math.max(0, Math.min(255, (int)(a * 255.0F)));
            buffer.method_22918(matrix, -half, -half, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, ai);
            buffer.method_22918(matrix, -half, half, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, ai);
            buffer.method_22918(matrix, half, half, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, ai);
            buffer.method_22918(matrix, half, -half, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, ai);
         } finally {
            matrices.method_22909();
         }
      }
   }
}
