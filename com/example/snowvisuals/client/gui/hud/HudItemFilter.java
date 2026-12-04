package com.example.snowvisuals.client.gui.hud;

import com.example.snowvisuals.mixin.accessor.AbstractTextureAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1044;
import net.minecraft.class_10725;
import net.minecraft.class_11245;
import net.minecraft.class_12137;
import net.minecraft.class_310;

public final class HudItemFilter {
   private static final Set<class_11245> HUD_ITEMS = Collections.newSetFromMap(new IdentityHashMap<>());
   private static final Map<class_11245, Float> HUD_ITEM_OPACITY = new IdentityHashMap<>();
   private static boolean capturing;
   private static class_1044 activeAtlas;
   private static class_12137 previousSampler;
   private static class_1044 cachedItemAtlas;
   private static class_12137 cachedLinearSampler;
   private static float activeOpacity = 1.0F;

   private HudItemFilter() {
   }

   public static void beginCapture() {
      capturing = true;
   }

   public static void endCapture() {
      capturing = false;
   }

   public static void capture(class_11245 state) {
      if (capturing) {
         HUD_ITEMS.add(state);
         HUD_ITEM_OPACITY.put(state, Hud.animatedOpacity());
      }
   }

   public static void beginPreparing(class_11245 state) {
      if (!HUD_ITEMS.remove(state)) {
         activeOpacity = 1.0F;
      } else {
         activeOpacity = HUD_ITEM_OPACITY.remove(state);
         if (cachedItemAtlas == null) {
            cachedItemAtlas = class_310.method_1551().method_72703().method_73025(class_10725.field_64477);
         }

         if (cachedLinearSampler == null) {
            cachedLinearSampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
         }

         if ((previousSampler = (activeAtlas = cachedItemAtlas).method_75484()) != cachedLinearSampler) {
            ((AbstractTextureAccessor)activeAtlas).snowvisuals$setSampler(cachedLinearSampler);
         }
      }
   }

   public static void endPreparing() {
      if (activeAtlas == null) {
         activeOpacity = 1.0F;
      } else {
         if (previousSampler != cachedLinearSampler) {
            ((AbstractTextureAccessor)activeAtlas).snowvisuals$setSampler(previousSampler);
         }

         activeAtlas = null;
         previousSampler = null;
         activeOpacity = 1.0F;
      }
   }

   public static int preparedColor(int original) {
      if (activeOpacity >= 0.999F) {
         return original;
      }

      int alpha = Math.max(0, Math.min(255, Math.round(activeOpacity * 255.0F)));
      return alpha << 24 | alpha << 16 | alpha << 8 | alpha;
   }
}
