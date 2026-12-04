package com.example.snowvisuals.mixin.optimization;

import com.example.snowvisuals.module.render.Optimization;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_897.class)
public abstract class OptimizationEntityShadowMixin {
   @Inject(method = "method_73154", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$skipShadow(CallbackInfo ci) {
      if (Optimization.hideEntityShadows()) {
         ci.cancel();
      }
   }
}
