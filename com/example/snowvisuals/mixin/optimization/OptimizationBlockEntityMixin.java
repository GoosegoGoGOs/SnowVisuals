package com.example.snowvisuals.mixin.optimization;

import com.example.snowvisuals.module.render.Optimization;
import net.minecraft.class_11954;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_824;
import net.minecraft.class_11683.class_11792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_824.class)
public abstract class OptimizationBlockEntityMixin {
   @Shadow
   private class_243 field_63069;

   @Inject(method = "method_74348", at = @At("HEAD"), cancellable = true, require = 0)
   private <E extends class_2586, S extends class_11954> void aura$cullDistantBlockEntities(
      E blockEntity, float partialTick, class_11792 crumblingOverlay, CallbackInfoReturnable<S> cir
   ) {
      if (this.field_63069 != null) {
         double distSq = blockEntity.method_11016().method_19770(this.field_63069);
         if (!Optimization.allowBlockEntity(distSq)) {
            cir.setReturnValue(null);
         }
      }
   }
}
