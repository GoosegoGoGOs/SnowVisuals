package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2868;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import org.joml.Matrix4f;

public class FTHelper extends Module {
   public final BindSetting disorientationKey = new BindSetting("Кнопка дезориентации", -1);
   public final BindSetting trapKey = new BindSetting("Кнопка трапки", -1);
   public final BindSetting blatantKey = new BindSetting("Кнопка явной пыли", -1);
   public final BindSetting auraKey = new BindSetting("Кнопка божьей ауры", -1);
   public final BindSetting plastKey = new BindSetting("Кнопка пласта", -1);
   public final BooleanSetting drawRadius = new BooleanSetting("Рисовать радиус", false);
   public final NumberSetting alpha = new NumberSetting("Прозрачность", 100.0, 0.0, 255.0, 1.0);
   final Map<BindSetting, FTHelper$Action> keyActionMap = new HashMap<>();
   final Map<BindSetting, Boolean> keyStateMap = new HashMap<>();

   public FTHelper() {
      super("FT Helper", "Помощник для FunTime", Category.MISC);
      this.addSettings(this.disorientationKey, this.trapKey, this.blatantKey, this.auraKey, this.plastKey, this.drawRadius, this.alpha);
      this.keyActionMap.put(this.disorientationKey, FTHelper$Action.DISORIENTATION);
      this.keyActionMap.put(this.trapKey, FTHelper$Action.TRAP);
      this.keyActionMap.put(this.blatantKey, FTHelper$Action.BLATANT);
      this.keyActionMap.put(this.auraKey, FTHelper$Action.AURA);
      this.keyActionMap.put(this.plastKey, FTHelper$Action.PLAST);
   }

   @Override
   public void onDisable() {
      this.keyStateMap.clear();
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.method_1562() != null) {
         boolean screenOpen = this.mc.field_1755 != null;

         for (Entry<BindSetting, FTHelper$Action> entry : this.keyActionMap.entrySet()) {
            BindSetting bind = entry.getKey();
            FTHelper$Action action = entry.getValue();
            int key = bind.getValue();
            if (key != -1) {
               boolean isPressed = !screenOpen && BindSetting.isPressed(this.mc.method_22683().method_4490(), key);
               boolean wasPressed = this.keyStateMap.getOrDefault(bind, false);
               if (isPressed && !wasPressed) {
                  this.startAction(action);
               }

               this.keyStateMap.put(bind, isPressed);
            }
         }
      } else {
         this.keyStateMap.clear();
      }
   }

   void startAction(FTHelper$Action action) {
      int slot = this.findItemSlot(action.item);
      if (slot != -1) {
         this.mc.field_1724.method_31548().method_61496(slot);
         this.mc.field_1724.field_3944.method_52787(new class_2868(slot));
      }
   }

   int findItemSlot(class_1792 item) {
      for (int i = 0; i < 9; i++) {
         if (this.mc.field_1724.method_31548().method_5438(i).method_7909() == item) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.drawRadius.getValue() && this.mc.field_1724 != null) {
         class_1792 mainItem = this.mc.field_1724.method_6047().method_7909();
         class_1792 offItem = this.mc.field_1724.method_6079().method_7909();
         class_1792 activeItem = null;
         if (this.hasRadius(mainItem)) {
            activeItem = mainItem;
         } else if (this.hasRadius(offItem)) {
            activeItem = offItem;
         }

         if (activeItem != null) {
            if (activeItem != class_1802.field_22021 && activeItem != class_1802.field_8551) {
               float radius = this.getRadius(activeItem);
               if (radius > 0.0F) {
                  this.drawCircle(context, radius);
               }
            } else {
               this.drawTrapBox(context);
            }
         }
      }
   }

   boolean isPlayerInRadius(float radius) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         for (class_1657 player : this.mc.field_1687.method_18456()) {
            if (player != this.mc.field_1724 && this.mc.field_1724.method_5739(player) <= radius) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   boolean hasRadius(class_1792 item) {
      return item == class_1802.field_8449
         || item == class_1802.field_8479
         || item == class_1802.field_8614
         || item == class_1802.field_8626
         || item == class_1802.field_22021
         || item == class_1802.field_8551
         || item == class_1802.field_8543;
   }

   float getRadius(class_1792 item) {
      if (item == class_1802.field_8449) {
         return 10.0F;
      } else if (item == class_1802.field_8479) {
         return 10.0F;
      } else if (item == class_1802.field_8614) {
         return 2.0F;
      } else {
         return item != class_1802.field_8626 && item != class_1802.field_8543 ? 0.0F : 7.0F;
      }
   }

   void drawCircle(WorldRenderContext context, float radius) {
      class_4587 matrices = context.matrixStack();
      class_243 cameraPos = context.camera().method_71156();
      float tickDelta = context.tickCounter().method_60637(true);
      double x = class_3532.method_16436(tickDelta, this.mc.field_1724.field_6038, this.mc.field_1724.method_23317()) - cameraPos.field_1352;
      double y = class_3532.method_16436(tickDelta, this.mc.field_1724.field_5971, this.mc.field_1724.method_23318()) - cameraPos.field_1351;
      double z = class_3532.method_16436(tickDelta, this.mc.field_1724.field_5989, this.mc.field_1724.method_23321()) - cameraPos.field_1350;
      boolean danger = this.isPlayerInRadius(radius);
      float red = danger ? 0.0F : 1.0F;
      float green = danger ? 0.8F : 0.0F;
      float blue = 0.0F;
      float alphaValue = this.alpha.getValue().floatValue() / 255.0F;
      int segments = 64;
      matrices.method_22903();

      try {
         matrices.method_22904(x, y, z);
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_289 tessellator = class_289.method_1348();
         class_287 buffer = tessellator.method_60827(class_5596.field_27381, class_290.field_1576);
         buffer.method_22918(matrix, 0.0F, 0.1F, 0.0F).method_22915(red, green, blue, alphaValue);

         for (int i = 0; i <= segments; i++) {
            double angle = Math.toRadians(i * 360.0 / segments);
            float px = (float)(Math.cos(angle) * radius);
            float pz = (float)(Math.sin(angle) * radius);
            buffer.method_22918(matrix, px, 0.1F, pz).method_22915(red, green, blue, alphaValue);
         }

         AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRI_FAN_NODEPTH);
         buffer = tessellator.method_60827(class_5596.field_29345, class_290.field_1576);

         for (int var32 = 0; var32 <= segments; var32++) {
            double angle = Math.toRadians(var32 * 360.0 / segments);
            float px = (float)(Math.cos(angle) * radius);
            float pz = (float)(Math.sin(angle) * radius);
            buffer.method_22918(matrix, px, 0.1F, pz).method_22915(red, green, blue, 1.0F);
         }

         AuraRender.drawColorLines(buffer, AuraRender.POS_COLOR_LINE_STRIP_NODEPTH, 3.0F);
      } finally {
         matrices.method_22909();
      }
   }

   void drawTrapBox(WorldRenderContext context) {
      class_4587 matrices = context.matrixStack();
      class_243 cameraPos = context.camera().method_71156();
      int bx = class_3532.method_15357(this.mc.field_1724.method_23317());
      int by = class_3532.method_15357(this.mc.field_1724.method_23318());
      int bz = class_3532.method_15357(this.mc.field_1724.method_23321());
      double ox = bx - cameraPos.field_1352;
      double oy = by - cameraPos.field_1351;
      double oz = bz - cameraPos.field_1350;
      boolean danger = false;

      for (class_1657 player : this.mc.field_1687.method_18456()) {
         if (player != this.mc.field_1724 && this.mc.field_1724.method_5739(player) <= 1.5) {
            danger = true;
            break;
         }
      }

      float red = danger ? 0.0F : 1.0F;
      float green = danger ? 0.8F : 0.0F;
      float blue = 0.0F;
      float fillAlpha = this.alpha.getValue().floatValue() / 255.0F * 0.3F;
      float lineAlpha = 1.0F;
      float x0 = -2.0F;
      float z0 = -2.0F;
      float x1 = 3.0F;
      float z1 = 3.0F;
      float wallHeight = 4.0F;
      matrices.method_22903();

      try {
         matrices.method_22904(ox, oy, oz);
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_289 tessellator = class_289.method_1348();
         class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
         buffer.method_22918(matrix, x0, 0.01F, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, 0.01F, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, 0.01F, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, 0.01F, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, wallHeight, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, wallHeight, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, wallHeight, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, wallHeight, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, 0.0F, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, wallHeight, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, wallHeight, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, 0.0F, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, 0.0F, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, wallHeight, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, wallHeight, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, 0.0F, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, 0.0F, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, wallHeight, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, wallHeight, z0).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, 0.0F, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x0, wallHeight, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, wallHeight, z1).method_22915(red, green, blue, fillAlpha);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_22915(red, green, blue, fillAlpha);
         AuraRender.drawColor(buffer, AuraRender.POS_COLOR_QUADS_NODEPTH);
         buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
         this.drawEdgeLine(buffer, matrix, x0, 0.0F, z0, x1, 0.0F, z0, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x1, 0.0F, z0, x1, 0.0F, z1, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x1, 0.0F, z1, x0, 0.0F, z1, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x0, 0.0F, z1, x0, 0.0F, z0, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x0, wallHeight, z0, x1, wallHeight, z0, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x1, wallHeight, z0, x1, wallHeight, z1, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x1, wallHeight, z1, x0, wallHeight, z1, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x0, wallHeight, z1, x0, wallHeight, z0, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x0, 0.0F, z0, x0, wallHeight, z0, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x1, 0.0F, z0, x1, wallHeight, z0, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x1, 0.0F, z1, x1, wallHeight, z1, red, green, blue, lineAlpha);
         this.drawEdgeLine(buffer, matrix, x0, 0.0F, z1, x0, wallHeight, z1, red, green, blue, lineAlpha);
         AuraRender.drawColorLines(buffer, AuraRender.POS_COLOR_LINES_NODEPTH, 2.0F);
      } finally {
         matrices.method_22909();
      }
   }

   void drawEdgeLine(
      class_287 buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float red, float green, float blue, float alphaValue
   ) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(red, green, blue, alphaValue);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(red, green, blue, alphaValue);
   }
}
