package com.example.snowvisuals.mixin.world;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.BlockOverlay;
import com.example.snowvisuals.module.render.CustomWorld;
import net.minecraft.class_4587;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_761.class)
public class WorldRendererMixin {
   @Inject(method = "method_22712", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$hideVanillaBlockOutline(CallbackInfo ci) {
      if (BlockOverlay.shouldHideVanillaOutline()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_22979", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$checkEmpty(class_4587 matrices, CallbackInfo ci) {
      try {
         while (true) {
            if (!matrices.method_67795()) {
               matrices.method_22909();
            } else {
               ci.cancel();
               break;
            }
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(method = "method_62204", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$hideClouds(CallbackInfo ci) {
      CustomWorld module = ModuleManager.INSTANCE.getModule(CustomWorld.class);
      if (CustomWorld.shouldHideClouds(module)) {
         ci.cancel();
      }
   }
}
