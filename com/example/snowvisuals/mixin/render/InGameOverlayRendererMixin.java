package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.HWHelper;
import com.example.snowvisuals.module.render.NoFluids;
import com.example.snowvisuals.module.render.NoRender;
import net.minecraft.class_1058;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4603.class)
public class InGameOverlayRendererMixin {
   @ModifyVariable(method = "method_70938", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
   private class_1799 snowvisuals$applyTalismanFloatingVisual(class_1799 stack) {
      return HWHelper.INSTANCE == null ? stack : HWHelper.INSTANCE.applyTalismanVisual(stack);
   }

   @Inject(method = "method_23070", at = @At("HEAD"), cancellable = true, require = 0)
   private static void onRenderFireOverlay(class_4587 matrices, class_4597 vertexConsumers, class_1058 sprite, CallbackInfo ci) {
      if (ModuleManager.INSTANCE.getModule(NoRender.class).isEnabled() && NoRender.fire.getValue()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_23069", at = @At("HEAD"), cancellable = true, require = 0)
   private static void snowvisuals$onRenderUnderwaterOverlay(class_310 client, class_4587 matrices, class_4597 vertexConsumers, CallbackInfo ci) {
      if (NoFluids.isActive(NoFluids.water)) {
         ci.cancel();
      }
   }

   @Inject(method = "method_23068", at = @At("HEAD"), cancellable = true, require = 0)
   private static void snowvisuals$onRenderInWallOverlay(class_1058 sprite, class_4587 matrices, class_4597 vertexConsumers, CallbackInfo ci) {
      class_310 client = class_310.method_1551();
      if (client.field_1724 != null && client.field_1724.method_5777(class_3486.field_15518) && NoFluids.isActive(NoFluids.lava)) {
         ci.cancel();
      }
   }
}
