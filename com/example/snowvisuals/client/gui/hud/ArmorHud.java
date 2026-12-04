package com.example.snowvisuals.client.gui.hud;

import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_746;

public final class ArmorHud implements HudElement {
   public static final ArmorHud INSTANCE = new ArmorHud();
   private static final float X = 40.0F;
   private static final float Y = 930.0F;
   private static final float WIDTH = 178.0F;
   private static final float HEIGHT = 48.0F;
   private static final float RADIUS = 10.0F;
   private static final float SLOT_X = 10.0F;
   private static final float SLOT_Y = 6.0F;
   private static final float SLOT_STEP = 41.0F;
   private static final float ITEM_SIZE = 30.0F;
   private static final float BAR_Y = 39.0F;
   private static final float BAR_WIDTH = 30.0F;
   private static final float BAR_HEIGHT = 3.0F;
   private static final class_1304[] SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};

   private ArmorHud() {
   }

   @Override
   public String id() {
      return "armor_hud";
   }

   @Override
   public float x() {
      return 40.0F;
   }

   @Override
   public float y() {
      return 930.0F;
   }

   @Override
   public float width() {
      return 178.0F;
   }

   @Override
   public float height() {
      return 48.0F;
   }

   @Override
   public boolean hasContent() {
      class_746 player = class_310.method_1551().field_1724;
      if (player == null) {
         return false;
      }

      for (class_1304 slot : SLOTS) {
         if (!player.method_6118(slot).method_7960()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void render(class_332 context, Hud hud) {
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         hud.panel(context, 40.0F, 930.0F, 178.0F, 48.0F, 10.0F);

         for (int index = 0; index < SLOTS.length; index++) {
            class_1799 stack = player.method_6118(SLOTS[index]);
            float slotX = 50.0F + index * 41.0F;
            if (!stack.method_7960()) {
               Hud.item(context, stack, slotX, 936.0F, 30.0F);
            }

            float durability = durability(stack);
            RoundedRenderer.drawRoundedRect(context, slotX, 969.0F, 30.0F, 3.0F, 1.5F, Hud.animatedColor(553648127));
            if (durability > 0.0F) {
               float filled = Math.max(3.0F, 30.0F * durability);
               RoundedRenderer.drawRoundedRect(context, slotX, 969.0F, filled, 3.0F, 1.5F, Hud.animatedColor(durabilityColor(durability)));
            }
         }
      }
   }

   private static float durability(class_1799 stack) {
      if (!stack.method_7960() && stack.method_7963() && stack.method_7936() > 0) {
         return class_3532.method_15363(1.0F - (float)stack.method_7919() / stack.method_7936(), 0.0F, 1.0F);
      } else {
         return stack.method_7960() ? 0.0F : 1.0F;
      }
   }

   private static int durabilityColor(float durability) {
      float red = class_3532.method_15363((1.0F - durability) * 2.0F, 0.0F, 1.0F);
      float green = class_3532.method_15363(durability * 2.0F, 0.0F, 1.0F);
      int r = Math.round(class_3532.method_16439(red, 92.0F, 255.0F));
      int g = Math.round(class_3532.method_16439(green, 76.0F, 224.0F));
      return 0xFF000000 | r << 16 | g << 8 | 88;
   }
}
