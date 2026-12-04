package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.WorldOcclusion;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

public class HitRange extends Module {
   private static final double RADIUS = 3.0;
   private static final int SEGMENTS = 192;
   public static final BooleanSetting showOnOthers = new BooleanSetting("Отображать на других", false);
   public static final NumberSetting height = new NumberSetting("Высота", 0.0, 0.0, 2.0, 0.05);

   public HitRange() {
      super("HitRange", "Показывает радиус удара", Category.VISUALS);
      this.addSettings(showOnOthers, height);
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_243 cam = context.camera().method_71156();
         float tickDelta = this.mc.method_61966().method_60637(true);
         this.renderForPlayer(context.matrixStack(), cam, this.mc.field_1724, tickDelta);
         if (showOnOthers.getValue()) {
            for (class_1657 p : this.mc.field_1687.method_18456()) {
               if (p != this.mc.field_1724 && !p.method_7325() && p.method_5805() && WorldOcclusion.isEntityVisible(p, cam, tickDelta)) {
                  this.renderForPlayer(context.matrixStack(), cam, p, tickDelta);
               }
            }
         }
      }
   }

   private void renderForPlayer(class_4587 matrices, class_243 cam, class_1657 centerPlayer, float tickDelta) {
      class_243 pos = getLerpedPos(centerPlayer, tickDelta);
      boolean touchesHitbox = false;

      for (class_1657 p : this.mc.field_1687.method_18456()) {
         if (p != centerPlayer && !p.method_7325() && p.method_5805() && circleTouchesPlayerHitboxXZ(pos.field_1352, pos.field_1350, 3.0, p.method_5829())) {
            touchesHitbox = true;
            break;
         }
      }

      Color color = touchesHitbox ? new Color(60, 255, 90, 200) : new Color(255, 60, 60, 200);
      float yOff = 0.02F + height.getValue().floatValue();
      matrices.method_22903();

      try {
         matrices.method_22904(pos.field_1352 - cam.field_1352, pos.field_1351 - cam.field_1351 + yOff, pos.field_1350 - cam.field_1350);
         Matrix4f matrix = matrices.method_23760().method_23761();
         float rr = color.getRed() / 255.0F;
         float gg = color.getGreen() / 255.0F;
         float bb = color.getBlue() / 255.0F;
         float aa = color.getAlpha() / 255.0F;
         class_289 tess = class_289.method_1348();
         class_287 buf = tess.method_60827(class_5596.field_29345, class_290.field_1576);
         double step = 0.032724923474893676;

         for (int i = 0; i <= 192; i++) {
            double a = i * step;
            float x = (float)(Math.cos(a) * 3.0);
            float z = (float)(Math.sin(a) * 3.0);
            buf.method_22918(matrix, x, 0.0F, z).method_22915(rr, gg, bb, aa);
         }

         AuraRender.drawColorLines(buf, AuraRender.POS_COLOR_LINE_STRIP, 2.0F);
      } finally {
         matrices.method_22909();
      }
   }

   private static class_243 getLerpedPos(class_1657 e, float tickDelta) {
      double x = class_3532.method_16436(tickDelta, e.field_6038, e.method_23317());
      double y = class_3532.method_16436(tickDelta, e.field_5971, e.method_23318());
      double z = class_3532.method_16436(tickDelta, e.field_5989, e.method_23321());
      return new class_243(x, y, z);
   }

   private static boolean circleTouchesPlayerHitboxXZ(double cx, double cz, double r, class_238 box) {
      double dxMin = 0.0;
      if (cx < box.field_1323) {
         dxMin = box.field_1323 - cx;
      } else if (cx > box.field_1320) {
         dxMin = cx - box.field_1320;
      }

      double dzMin = 0.0;
      if (cz < box.field_1321) {
         dzMin = box.field_1321 - cz;
      } else if (cz > box.field_1324) {
         dzMin = cz - box.field_1324;
      }

      double dMin2 = dxMin * dxMin + dzMin * dzMin;
      double r2 = r * r;
      return dMin2 <= r2;
   }
}
