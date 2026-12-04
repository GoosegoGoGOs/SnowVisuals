package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.Globals;
import com.example.snowvisuals.module.render.CustomModels;
import com.example.snowvisuals.module.render.FrameESP;
import com.example.snowvisuals.module.render.HitColor;
import com.example.snowvisuals.module.render.KillEffect;
import com.example.snowvisuals.module.render.NameTag;
import com.example.snowvisuals.module.render.NoRender;
import com.example.snowvisuals.module.render.SeeInvisible;
import com.example.snowvisuals.util.registry.GlobalsIconText;
import com.example.snowvisuals.util.registry.GlobalsRegistry;
import com.example.snowvisuals.util.render.HitColorRenderLayers;
import com.example.snowvisuals.util.render.RenderStateExtension;
import net.minecraft.class_10042;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4608;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_922.class)
public abstract class LivingEntityRendererMixin {
   @Shadow
   public abstract class_2960 method_3885(class_10042 var1);

   @Inject(method = "method_23622", at = @At("HEAD"), cancellable = true, require = 0)
   private static void onGetOverlay(class_10042 state, float whiteOverlayProgress, CallbackInfoReturnable<Integer> cir) {
      if (ModuleManager.INSTANCE != null) {
         HitColor hitColor = ModuleManager.INSTANCE.getModule(HitColor.class);
         if (hitColor != null && hitColor.isEnabled() && state.field_53460) {
            cir.setReturnValue(class_4608.field_21444);
         }
      }
   }

   @Inject(method = "method_62484", at = @At("HEAD"), cancellable = true, require = 0)
   private void onGetMixColor(class_10042 state, CallbackInfoReturnable<Integer> cir) {
      if (ModuleManager.INSTANCE != null) {
         HitColor hitColor = ModuleManager.INSTANCE.getModule(HitColor.class);
         if (hitColor != null && hitColor.isEnabled() && state.field_53460) {
            cir.setReturnValue(hitColor.getColorValue());
         }
      }
   }

   @Inject(method = "method_24302", at = @At("HEAD"), cancellable = true, require = 0)
   private void onGetRenderLayer(class_10042 state, boolean showBody, boolean translucent, boolean showOutline, CallbackInfoReturnable<class_1921> cir) {
      RenderStateExtension extension;
      if (state instanceof RenderStateExtension && (extension = (RenderStateExtension)state).SnowVisuals$isHiddenByKillEffect()) {
         cir.setReturnValue(null);
      } else if (CustomModels.shouldReplaceState(state)) {
         cir.setReturnValue(null);
      } else {
         HitColor hitColor;
         if (ModuleManager.INSTANCE != null
            && state.field_53460
            && showBody
            && (hitColor = ModuleManager.INSTANCE.getModule(HitColor.class)) != null
            && hitColor.isEnabled()) {
            class_2960 texture = this.method_3885(state);
            cir.setReturnValue(HitColor.isFullPaintMode() ? HitColorRenderLayers.full(texture) : HitColorRenderLayers.tint(texture));
         }
      }
   }

   @Inject(method = "method_62483", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$hideKillEffectFeatures(class_10042 state, CallbackInfoReturnable<Boolean> cir) {
      RenderStateExtension extension;
      if (state instanceof RenderStateExtension && (extension = (RenderStateExtension)state).SnowVisuals$isHiddenByKillEffect()) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "method_4055(Lnet/minecraft/class_1309;D)Z", at = @At("HEAD"), cancellable = true, require = 0)
   private void onHasLabel(class_1309 entity, double squaredDistanceToCamera, CallbackInfoReturnable<Boolean> cir) {
      if (ModuleManager.INSTANCE != null) {
         NoRender noRender = ModuleManager.INSTANCE.getModule(NoRender.class);
         if (noRender != null && noRender.isEnabled() && NoRender.nameTags.getValue()) {
            cir.setReturnValue(false);
         } else {
            class_310 mc = class_310.method_1551();
            NameTag nameTag;
            if (entity == mc.field_1724
               && (nameTag = ModuleManager.INSTANCE.getModule(NameTag.class)) != null
               && nameTag.isEnabled()
               && !mc.field_1690.method_31044().method_31034()) {
               cir.setReturnValue(true);
            }
         }
      }
   }

   @Inject(method = "method_62355", at = @At("RETURN"), require = 0)
   private void onUpdateRenderState(class_1309 entity, class_10042 state, float tickDelta, CallbackInfo ci) {
      if (FrameESP.shouldOutline(entity)) {
         state.field_61821 = FrameESP.outlineColor(entity);
      } else if (FrameESP.manages(entity)) {
         state.field_61821 = 0;
      }

      class_1657 player;
      if (entity instanceof class_1657 && SeeInvisible.shouldReveal(player = (class_1657)entity)) {
         state.field_53461 = false;
      }

      if (entity instanceof class_1657 playerx
         && Globals.shouldShowIcon()
         && state.field_53337 != null
         && (
            playerx.method_7334() != null && GlobalsRegistry.isGlobalsPlayer(playerx.method_7334().name())
               || playerx.method_5477() != null && GlobalsRegistry.isGlobalsPlayer(playerx.method_5477().getString())
         )) {
         state.field_53337 = GlobalsIconText.prefix(state.field_53337);
      }

      if (state instanceof RenderStateExtension) {
         boolean isLocal = entity == class_310.method_1551().field_1724;
         RenderStateExtension extension = (RenderStateExtension)state;
         extension.SnowVisuals$setIsLocalPlayer(isLocal);
         boolean hiddenByKillEffect = KillEffect.shouldHideBody(entity);
         extension.SnowVisuals$setHiddenByKillEffect(hiddenByKillEffect);
         if (hiddenByKillEffect) {
            state.field_53333 = true;
            state.field_53461 = true;
            state.field_61821 = 0;
            state.field_61822 = 0.0F;
         }
      }
   }
}
