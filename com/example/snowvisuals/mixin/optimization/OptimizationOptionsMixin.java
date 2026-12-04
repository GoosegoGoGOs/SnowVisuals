package com.example.snowvisuals.mixin.optimization;

import com.example.snowvisuals.module.render.Optimization;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_315;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_315.class)
public abstract class OptimizationOptionsMixin {
   @ModifyReturnValue(method = "method_38521", at = @At("RETURN"), require = 0)
   private int aura$capRenderDistance(int original) {
      return Optimization.capEffectiveRenderDistance(original);
   }
}
