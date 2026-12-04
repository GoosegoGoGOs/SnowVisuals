package com.example.snowvisuals.mixin.optimization;

import com.example.snowvisuals.module.render.Optimization;
import net.minecraft.class_238;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_702.class)
public abstract class OptimizationParticleMixin {
   @Inject(method = "method_3058(Lnet/minecraft/class_703;)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$cullDistantParticles(class_703 particle, CallbackInfo ci) {
      class_238 box = particle.method_3064();
      double x = (box.field_1323 + box.field_1320) * 0.5;
      double y = (box.field_1322 + box.field_1325) * 0.5;
      double z = (box.field_1321 + box.field_1324) * 0.5;
      if (!Optimization.allowParticle(x, y, z)) {
         ci.cancel();
      }
   }
}
