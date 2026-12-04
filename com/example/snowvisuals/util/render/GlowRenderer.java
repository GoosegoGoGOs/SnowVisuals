package com.example.snowvisuals.util.render;

import com.example.snowvisuals.compat.AuraRender;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class GlowRenderer {
   public static void drawGlowingCircle(class_4587 matrices, float radius, int color) {
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_27381, class_290.field_1576);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float a = (color >> 24 & 0xFF) / 255.0F;
      buffer.method_22918(matrix, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
      int segments = 24;

      for (int i = 0; i <= segments; i++) {
         double angle = i * Math.PI * 2.0 / segments;
         float x = (float)Math.cos(angle) * radius;
         float y = (float)Math.sin(angle) * radius;
         buffer.method_22918(matrix, x, y, 0.0F).method_22915(r, g, b, 0.0F);
      }

      try {
         AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRI_FAN);
      } catch (Exception var16) {
      }
   }

   public static void drawVolumetricLine(class_4587 matrices, class_243 start, class_243 end, float width, int color, class_243 cameraPos) {
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_27380, class_290.field_1576);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float a = (color >> 24 & 0xFF) / 255.0F;
      class_243 dir = end.method_1020(start).method_1029();
      class_243 toCam = start.method_1020(cameraPos).method_1029();
      class_243 right = dir.method_1036(toCam).method_1029().method_1021(width * 0.5);
      Vector3f pos1 = new Vector3f(
         (float)(start.field_1352 + right.field_1352), (float)(start.field_1351 + right.field_1351), (float)(start.field_1350 + right.field_1350)
      );
      Vector3f pos2 = new Vector3f(
         (float)(start.field_1352 - right.field_1352), (float)(start.field_1351 - right.field_1351), (float)(start.field_1350 - right.field_1350)
      );
      new Vector3f((float)(end.field_1352 + right.field_1352), (float)(end.field_1351 + right.field_1351), (float)(end.field_1350 + right.field_1350));
      new Vector3f((float)(end.field_1352 - right.field_1352), (float)(end.field_1351 - right.field_1351), (float)(end.field_1350 - right.field_1350));
      buffer.method_22918(matrix, pos1.x, pos1.y, pos1.z).method_22915(r, g, b, 0.0F);
      buffer.method_22918(matrix, pos2.x, pos2.y, pos2.z).method_22915(r, g, b, a);
   }

   public static void renderRibbon(class_287 buffer, Matrix4f matrix, class_243 start, class_243 end, float width, int color, class_243 cameraPos) {
      class_243 dir = end.method_1020(start).method_1029();
      class_243 viewDir = start.method_1020(cameraPos).method_1029();
      class_243 right = dir.method_1036(viewDir).method_1029().method_1021(width * 0.5);
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float a = (color >> 24 & 0xFF) / 255.0F;
      buffer.method_22918(
            matrix, (float)(start.field_1352 + right.field_1352), (float)(start.field_1351 + right.field_1351), (float)(start.field_1350 + right.field_1350)
         )
         .method_22915(r, g, b, 0.0F);
      buffer.method_22918(matrix, (float)start.field_1352, (float)start.field_1351, (float)start.field_1350).method_22915(r, g, b, a);
      buffer.method_22918(
            matrix, (float)(end.field_1352 + right.field_1352), (float)(end.field_1351 + right.field_1351), (float)(end.field_1350 + right.field_1350)
         )
         .method_22915(r, g, b, 0.0F);
      buffer.method_22918(matrix, (float)end.field_1352, (float)end.field_1351, (float)end.field_1350).method_22915(r, g, b, a);
      buffer.method_22918(
            matrix, (float)(start.field_1352 - right.field_1352), (float)(start.field_1351 - right.field_1351), (float)(start.field_1350 - right.field_1350)
         )
         .method_22915(r, g, b, 0.0F);
      buffer.method_22918(matrix, (float)start.field_1352, (float)start.field_1351, (float)start.field_1350).method_22915(r, g, b, a);
      buffer.method_22918(
            matrix, (float)(end.field_1352 - right.field_1352), (float)(end.field_1351 - right.field_1351), (float)(end.field_1350 - right.field_1350)
         )
         .method_22915(r, g, b, 0.0F);
      buffer.method_22918(matrix, (float)end.field_1352, (float)end.field_1351, (float)end.field_1350).method_22915(r, g, b, a);
   }
}
