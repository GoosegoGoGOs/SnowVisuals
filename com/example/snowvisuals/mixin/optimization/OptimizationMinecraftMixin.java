package com.example.snowvisuals.mixin.optimization;

import com.example.snowvisuals.module.render.Optimization;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_310.class)
public abstract class OptimizationMinecraftMixin {
   @ModifyReturnValue(method = "method_29611", at = @At("RETURN"), require = 0)
   private static boolean aura$forceFastTransparency(boolean original) {
      return Optimization.shaderTransparency(original);
   }
}
