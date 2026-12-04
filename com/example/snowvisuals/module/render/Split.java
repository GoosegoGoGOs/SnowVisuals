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
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_583;
import net.minecraft.class_591;
import net.minecraft.class_7833;
import net.minecraft.class_897;
import net.minecraft.class_898;
import net.minecraft.class_922;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Split extends Module {
   static final String MODE_TIME = "Time";
   static final String MODE_ON_HIT = "Attack";
   final ModeSetting mode = new ModeSetting("Режим", "Time", "Time", "Attack");
   final NumberSetting delay = new NumberSetting("Интервал (мс)", 200.0, 50.0, 2000.0, 50.0, () -> this.mode.is("Time"));
   final NumberSetting lifetime = new NumberSetting("Время жизни", 1000.0, 100.0, 5000.0, 100.0);
   final BooleanSetting useCustomColor = new BooleanSetting("Свой цвет", false);
   final ColorSetting color = new ColorSetting("Цвет", new Color(0, 255, 255, 100), () -> this.useCustomColor.getValue());
   final BooleanSetting firstPerson = new BooleanSetting("Первое лицо", true);
   final List<Split$Ghost> ghosts = new ArrayList<>();
   long lastSplitTime = 0L;

   public Split() {
      super("Split", "Оставляет красивую копию игрока", Category.VISUALS);
      this.addSettings(this.mode, this.delay, this.lifetime, this.useCustomColor, this.color, this.firstPerson);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         if (this.mode.is("Time")) {
            boolean isMoving = this.mc.field_1724.method_18798().method_37268() > 1.0E-4;
            if (isMoving && System.currentTimeMillis() - this.lastSplitTime > this.delay.getValue()) {
               this.createGhost(this.mc.field_1724);
               this.lastSplitTime = System.currentTimeMillis();
            }
         }

         this.ghosts.removeIf(ghost -> System.currentTimeMillis() - ghost.creationTime > this.lifetime.getValue());
      }
   }

   public void onAttack() {
      if ((this.mode.is("Attack") || this.mode.is("Attack")) && this.mc.field_1724 != null) {
         this.createGhost(this.mc.field_1724);
      }
   }

   void createGhost(class_1657 player) {
      while (this.ghosts.size() >= 8) {
         this.ghosts.remove(0);
      }

      class_898 dispatcher = this.mc.method_1561();
      class_897 class_8972 = dispatcher.method_3953(player);
      class_922 renderer;
      class_583 class_5832;
      if (class_8972 instanceof class_922 && (class_5832 = (renderer = (class_922)class_8972).method_4038()) instanceof class_591) {
         class_591 model = (class_591)class_5832;
         this.ghosts.add(new Split$Ghost(this, player, model));
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && !this.ghosts.isEmpty() && (this.firstPerson.getValue() || !this.mc.field_1690.method_31044().method_31034())) {
         class_4587 matrices = context.matrixStack();
         class_243 cameraPos = context.camera().method_71156();
         class_289 tessellator = class_289.method_1348();
         class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

         for (Split$Ghost ghost : this.ghosts) {
            this.renderGhost(ghost, matrices, buffer, cameraPos);
         }

         try {
            AuraRender.drawColor(buffer, AuraRender.POS_COLOR_QUADS);
         } catch (Exception var8) {
         }
      }
   }

   void renderGhost(Split$Ghost ghost, class_4587 matrices, class_287 buffer, class_243 cameraPos) {
      if (!this.isCameraInsideGhost(ghost, cameraPos)) {
         double dx = ghost.x - cameraPos.field_1352;
         double dy = ghost.y - cameraPos.field_1351;
         double dz = ghost.z - cameraPos.field_1350;
         if (!(dx * dx + dy * dy + dz * dz > 9216.0)) {
            long age = System.currentTimeMillis() - ghost.creationTime;
            float alphaFactor = 1.0F - (float)(age / this.lifetime.getValue());
            if (!(alphaFactor <= 0.0F)) {
               int c = this.getActiveColor();
               float r = (c >> 16 & 0xFF) / 255.0F;
               float g = (c >> 8 & 0xFF) / 255.0F;
               float b = (c & 0xFF) / 255.0F;
               float a = (c >> 24 & 0xFF) / 255.0F * alphaFactor;
               matrices.method_22903();

               try {
                  matrices.method_22904(ghost.x - cameraPos.field_1352, ghost.y - cameraPos.field_1351, ghost.z - cameraPos.field_1350);
                  float s = 0.9375F;
                  matrices.method_22907(class_7833.field_40715.rotationDegrees(ghost.bodyYaw));
                  if (ghost.swimming) {
                     matrices.method_22904(0.0, 0.5, 0.0);
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(ghost.pitch - 90.0F));
                     matrices.method_22904(0.0, -0.5, 0.0);
                     matrices.method_22904(0.0, -0.8, 0.2);
                  } else if (ghost.sneaking) {
                     matrices.method_22904(0.0, -0.15, 0.0);
                  }

                  matrices.method_22905(s, -s, -s);
                  if (!ghost.swimming) {
                     matrices.method_22904(0.0, -1.501, 0.0);
                  } else {
                     matrices.method_22904(0.0, -0.2, 0.0);
                  }

                  Matrix4f matrix = matrices.method_23760().method_23761();

                  for (Split$TransformedQuad quad : ghost.quads) {
                     for (Vector3f v : quad.vertices) {
                        Vector3f pos = new Vector3f(v);
                        matrix.transformPosition(pos);
                        buffer.method_22912(pos.x(), pos.y(), pos.z()).method_22915(r, g, b, a);
                     }
                  }
               } finally {
                  matrices.method_22909();
               }
            }
         }
      }
   }

   boolean isCameraInsideGhost(Split$Ghost ghost, class_243 cam) {
      double width = 0.4;
      double height = ghost.swimming ? 0.6 : (ghost.sneaking ? 1.5 : 1.8);
      return cam.field_1352 >= ghost.x - width
         && cam.field_1352 <= ghost.x + width
         && cam.field_1351 >= ghost.y
         && cam.field_1351 <= ghost.y + height
         && cam.field_1350 >= ghost.z - width
         && cam.field_1350 <= ghost.z + width;
   }

   int getActiveColor() {
      return this.useCustomColor.getValue() ? this.color.getValue() : ThemeManager.INSTANCE.getVisualModulesColor();
   }
}
