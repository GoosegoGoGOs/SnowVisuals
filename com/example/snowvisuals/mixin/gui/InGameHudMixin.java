package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.Animations;
import com.example.snowvisuals.module.render.Cooldowns;
import com.example.snowvisuals.module.render.Crosshair;
import com.example.snowvisuals.module.render.Hud;
import com.example.snowvisuals.module.render.ItemHelper;
import com.example.snowvisuals.module.render.NoRender;
import com.example.snowvisuals.module.render.Scoreboard;
import com.example.snowvisuals.module.render.Zoom;
import com.example.snowvisuals.util.render.MirageGlassPipeline;
import com.example.snowvisuals.util.render.RenderUtil;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_10799;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public abstract class InGameHudMixin {
   private static final class_2960 HOTBAR_SELECTION = class_2960.method_60655("minecraft", "hud/hotbar_selection");

   @Inject(method = "method_1753", at = @At("HEAD"), require = 0)
   private void snowvisuals$captureStableGlassFrame(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      MirageGlassPipeline.captureHudFrame();
   }

   @Inject(method = "method_1759", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$replaceVanillaHotbar(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      class_310 client = class_310.method_1551();
      if (Hud.customHotbar.getValue() && client.field_1724 != null && !client.field_1724.method_7325()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_1736", at = @At("HEAD"), cancellable = true, require = 0)
   private void onRenderCrosshair(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      try {
         if (class_310.method_1551().field_1755 != null) {
            ci.cancel();
            return;
         }

         if (ModuleManager.INSTANCE != null
            && ModuleManager.INSTANCE.getModule(Crosshair.class) != null
            && ModuleManager.INSTANCE.getModule(Crosshair.class).isEnabled()) {
            ci.cancel();
         }
      } catch (Throwable var5) {
      }
   }

   @Inject(method = "method_32598", at = @At("HEAD"), cancellable = true, require = 0)
   private void onRenderSpyglassOverlay(class_332 context, float scale, CallbackInfo ci) {
      try {
         if (ModuleManager.INSTANCE != null) {
            NoRender noRender = ModuleManager.INSTANCE.getModule(NoRender.class);
            if (noRender != null && noRender.isEnabled() && NoRender.pumpkin.getValue()) {
               ci.cancel();
               return;
            }

            Zoom zoom = ModuleManager.INSTANCE.getModule(Zoom.class);
            if (zoom != null && zoom.isZooming()) {
               ci.cancel();
            }
         }
      } catch (Throwable var6) {
      }
   }

   @Inject(method = "method_31977", at = @At("HEAD"), cancellable = true, require = 0)
   private void onRenderOverlay(class_332 context, class_2960 texture, float opacity, CallbackInfo ci) {
      try {
         NoRender noRender;
         if (texture != null
            && texture.method_12832().contains("pumpkinblur")
            && ModuleManager.INSTANCE != null
            && (noRender = ModuleManager.INSTANCE.getModule(NoRender.class)) != null
            && noRender.isEnabled()
            && NoRender.pumpkin.getValue()) {
            ci.cancel();
         }
      } catch (Throwable var6) {
      }
   }

   @Inject(method = "method_55803", at = @At("HEAD"), cancellable = true, require = 0)
   private void onRenderScoreboardSidebar(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      try {
         if (ModuleManager.INSTANCE != null
            && (
               ModuleManager.INSTANCE.getModule(NoRender.class).isEnabled() && NoRender.scoreboard.getValue()
                  || ModuleManager.INSTANCE.getModule(Scoreboard.class) != null && ModuleManager.INSTANCE.getModule(Scoreboard.class).isEnabled()
            )) {
            ci.cancel();
         }
      } catch (Throwable var5) {
      }
   }

   @Inject(method = "method_1759", at = @At("TAIL"), require = 0)
   private void onRenderHotbarTail(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      try {
         if (Hud.customHotbar.getValue()) {
            return;
         }

         Animations module = ModuleManager.INSTANCE.getModule(Animations.class);
         if (module == null || !module.isEnabled() || !module.isModeEnabled("Смена слотов")) {
            return;
         }

         if (class_310.method_1551().field_1724 == null) {
            return;
         }

         int center = context.method_51421() / 2;
         int y = context.method_51443() - 23;
         float slot = module.getSmoothedSlot();
         int x = Math.round(center - 91 + slot * 20.0F);
         context.method_52706(class_10799.field_56883, HOTBAR_SELECTION, x - 1, y - 1, 24, 23);
      } catch (Throwable var9) {
      }
   }

   @Redirect(
      method = "method_1759",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/class_2960;IIII)V"),
      require = 0
   )
   private void snowvisuals$redirectHotbarSelection(class_332 context, RenderPipeline renderLayers, class_2960 texture, int x, int y, int width, int height) {
      try {
         Animations module = ModuleManager.INSTANCE.getModule(Animations.class);
         boolean smoothSlots = module != null && module.isEnabled() && module.isModeEnabled("Смена слотов");
         if (smoothSlots && HOTBAR_SELECTION.equals(texture)) {
            return;
         }
      } catch (Throwable var10) {
      }

      context.method_52706(renderLayers, texture, x, y, width, height);
   }

   @Inject(method = "method_1762", at = @At("HEAD"), require = 0)
   private void onRenderHotbarItem(class_332 context, int x, int y, class_9779 tickCounter, class_1657 player, class_1799 stack, int seed, CallbackInfo ci) {
      try {
         int color;
         ItemHelper itemHelper;
         if (ModuleManager.INSTANCE != null
            && (itemHelper = ModuleManager.INSTANCE.getModule(ItemHelper.class)) != null
            && itemHelper.isEnabled()
            && (color = itemHelper.getColor(stack.method_7909())) != -1) {
            float radius = itemHelper.isCircleShape() ? 6.0F : 0.0F;
            RenderUtil.drawRoundedRect(context, x, y, 16.0F, 16.0F, radius, color);
         }
      } catch (Throwable var12) {
      }
   }

   @Inject(method = "method_1762", at = @At("TAIL"), require = 0)
   private void snowvisuals$renderHotbarCooldown(
      class_332 context, int x, int y, class_9779 tickCounter, class_1657 player, class_1799 stack, int seed, CallbackInfo ci
   ) {
      Cooldowns.renderHotbarCooldown(context, stack, x, y);
   }
}
