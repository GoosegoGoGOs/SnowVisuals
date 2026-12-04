package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

public final class KillEffect$KillGhost {
   public final class_243 origin;
   public final float width;
   public final float height;
   public final long startTime = System.currentTimeMillis();
   public double yOffset = 0.0;

   public KillEffect$KillGhost(KillEffect killEffect, class_1309 entity) {
      this.origin = entity.method_73189();
      this.width = entity.method_17681();
      this.height = entity.method_17682();
   }

   public boolean update() {
      long elapsed = System.currentTimeMillis() - this.startTime;
      if (elapsed > 2200L) {
         return true;
      }

      this.yOffset = this.yOffset - 0.018 * KillEffect.speed.getValue();
      return false;
   }

   public boolean render(WorldRenderContext context) {
      long elapsed = System.currentTimeMillis() - this.startTime;
      if (elapsed > 2200L) {
         return true;
      }

      float progress = class_3532.method_15363((float)elapsed / 2200.0F, 0.0F, 1.0F);
      float fade = 1.0F - progress;
      class_243 cameraPos = context.camera().method_71156();
      double x = this.origin.field_1352 - cameraPos.field_1352;
      double y = this.origin.field_1351 + this.yOffset - cameraPos.field_1351;
      double z = this.origin.field_1350 - cameraPos.field_1350;
      float halfW = Math.max(0.25F, this.width * 0.6F);
      float boxH = Math.max(1.0F, this.height) * (1.0F - progress * 0.15F);
      int outlineA = Math.max(0, Math.min(255, (int)(170.0F * fade)));
      class_4587 matrices = context.matrixStack();
      matrices.method_22903();

      try {
         matrices.method_22904(x, y, z);
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_289 tessellator = class_289.method_1348();
         class_287 outline = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
         this.appendOutline(outline, matrix, halfW, boxH, 255, 255, 255, outlineA);
         AuraRender.drawColorLines(outline, AuraRender.POS_COLOR_LINES, 2.2F);
      } finally {
         matrices.method_22909();
      }

      return false;
   }

   public void appendBox(class_287 buffer, Matrix4f matrix, float halfW, float boxH, int r, int g, int b, int a) {
      float minX = -halfW;
      float maxX = halfW;
      float minZ = -halfW;
      float maxZ = halfW;
      float minY = 0.0F;
      float maxY = boxH;
      this.quad(buffer, matrix, minX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
      this.quad(buffer, matrix, minX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
      this.side(buffer, matrix, minX, minY, minZ, minX, maxY, maxZ, r, g, b, a);
      this.side(buffer, matrix, maxX, minY, minZ, maxX, maxY, maxZ, r, g, b, a);
      this.front(buffer, matrix, minX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
      this.front(buffer, matrix, minX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
   }

   public void quad(class_287 buffer, Matrix4f matrix, float x1, float y, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
      buffer.method_22918(matrix, x1, y, z1).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x1, y, z2).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, z2).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, z1).method_1336(r, g, b, a);
   }

   public void side(class_287 buffer, Matrix4f matrix, float x, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
      buffer.method_22918(matrix, x, y1, z1).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x, y2, z1).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, z2).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x2, y1, z2).method_1336(r, g, b, a);
   }

   public void front(class_287 buffer, Matrix4f matrix, float x1, float y1, float z, float x2, float y2, float z2, int r, int g, int b, int a) {
      buffer.method_22918(matrix, x1, y1, z).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x1, y2, z).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, z2).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x2, y1, z2).method_1336(r, g, b, a);
   }

   public void appendOutline(class_287 buffer, Matrix4f matrix, float halfW, float boxH, int r, int g, int b, int a) {
      float minX = -halfW;
      float maxX = halfW;
      float minZ = -halfW;
      float maxZ = halfW;
      float minY = 0.0F;
      float maxY = boxH;
      this.line(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
      this.line(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
      this.line(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
      this.line(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
      this.line(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
      this.line(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
      this.line(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
      this.line(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
      this.line(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
      this.line(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
      this.line(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
      this.line(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
   }

   public void line(class_287 buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int b, int a) {
      buffer.method_22918(matrix, x1, y1, z1).method_1336(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, z2).method_1336(r, g, b, a);
   }
}
