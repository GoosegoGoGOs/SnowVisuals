package com.example.snowvisuals.mixin.optimization;

import com.example.snowvisuals.module.render.Optimization;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_1297;
import net.minecraft.class_4604;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_898.class)
public abstract class OptimizationEntityCullingMixin {
   @ModifyReturnValue(method = "method_3950", at = @At("RETURN"), require = 0)
   private boolean aura$occlusionCull(boolean original, class_1297 entity, class_4604 frustum, double camX, double camY, double camZ) {
      return Optimization.shouldRenderEntity(original, entity, camX, camY, camZ);
   }
}
