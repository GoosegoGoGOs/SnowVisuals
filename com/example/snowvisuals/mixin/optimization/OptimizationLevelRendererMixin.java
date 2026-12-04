package com.example.snowvisuals.mixin.optimization;

import com.example.snowvisuals.module.render.Optimization;
import com.example.snowvisuals.util.optimization.OcclusionCuller;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_761.class)
public abstract class OptimizationLevelRendererMixin {
   @Inject(method = "method_72917", at = @At("HEAD"), require = 0)
   private void aura$beginCullFrame(CallbackInfo ci) {
      OcclusionCuller.beginFrame();
   }

   @ModifyArg(method = "method_72917", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1297;method_5840(D)V"), index = 0, require = 0)
   private double aura$scaleEntityDistance(double original) {
      return Optimization.scaleEntityViewScale(original);
   }

   @Inject(method = "method_62204", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$skipClouds(CallbackInfo ci) {
      if (Optimization.cullClouds()) {
         ci.cancel();
      }
   }
}
