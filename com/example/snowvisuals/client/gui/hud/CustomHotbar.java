package com.example.snowvisuals.client.gui.hud;

import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.client.gui.render.ShadowRender;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.Animations;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_746;

public final class CustomHotbar implements HudElement {
   public static final CustomHotbar INSTANCE = new CustomHotbar();
   private static final float X = 769.0F;
   private static final float Y = 1032.0F;
   private static final float WIDTH = 382.0F;
   private static final float HEIGHT = 48.0F;
   private static final float RADIUS = 13.0F;
   private static final float SLOT_X = 11.0F;
   private static final float SLOT_Y = 5.0F;
   private static final float SLOT_STEP = 40.0F;
   private static final float SLOT_SIZE = 38.0F;
   private static final float ITEM_INSET = 3.0F;
   private static final float ITEM_SIZE = 32.0F;
   static final float FIXED_SCREEN_WIDTH = 182.0F;
   private float selectedSlot = Float.NaN;

   private CustomHotbar() {
   }

   @Override
   public String id() {
      return "custom_hotbar";
   }

   @Override
   public float x() {
      return 769.0F;
   }

   @Override
   public float y() {
      return 1032.0F;
   }

   @Override
   public float width() {
      return 382.0F;
   }

   @Override
   public float height() {
      return 48.0F;
   }

   @Override
   public boolean hasContent() {
      class_746 player = class_310.method_1551().field_1724;
      return player != null && !player.method_7325();
   }

   @Override
   public void render(class_332 context, Hud hud) {
      class_310 client = class_310.method_1551();
      class_746 player = client.field_1724;
      if (player != null) {
         hud.panel(context, 769.0F, 1032.0F, 382.0F, 48.0F, 13.0F);
         float targetSlot = player.method_31548().method_67532();
         Animations animations = ModuleManager.INSTANCE.getModule(Animations.class);
         if (animations != null && animations.isEnabled() && animations.isModeEnabled("Смена слотов")) {
            targetSlot = animations.getSmoothedSlot();
         }

         if (!Float.isFinite(this.selectedSlot)) {
            this.selectedSlot = targetSlot;
         }

         this.selectedSlot = class_3532.method_16439(0.24F, this.selectedSlot, targetSlot);
         if (Math.abs(this.selectedSlot - targetSlot) < 0.01F) {
            this.selectedSlot = targetSlot;
         }

         float selectionX = 780.0F + this.selectedSlot * 40.0F;
         int accent = Hud.animatedColor(Hud.accent());
         ShadowRender.draw(context, selectionX, 1037.0F, 38.0F, 38.0F, 10.0F, 9.0F, Hud.fade(1426063360 | accent & 16777215, Hud.animatedOpacity()));
         RoundedRenderer.drawRoundedRect(context, selectionX, 1037.0F, 38.0F, 38.0F, 10.0F, Hud.animatedColor(419430399));
         RoundedRenderer.drawAntialiasedRoundedOutline(context, selectionX, 1037.0F, 38.0F, 38.0F, 10.0F, 2.0F, accent);

         for (int slot = 0; slot < 9; slot++) {
            class_1799 stack = player.method_31548().method_5438(slot);
            float itemX = 780.0F + slot * 40.0F + 3.0F;
            float itemY = 1040.0F;
            drawStack(context, stack, itemX, itemY, 32.0F);
         }
      }
   }

   private static void drawStack(class_332 context, class_1799 stack, float x, float y, float size) {
      if (!stack.method_7960()) {
         Hud.item(context, stack, x, y, size);
         float scale = size / 16.0F;
         context.method_51448().pushMatrix();
         context.method_51448().translate(x, y);
         context.method_51448().scale(scale, scale);
         class_310 client = class_310.method_1551();
         context.method_51431(client.field_1772, stack, 0, 0);
         com.example.snowvisuals.module.render.Cooldowns.renderHotbarCooldown(context, stack, 0, 0);
         context.method_51448().popMatrix();
      }
   }
}
