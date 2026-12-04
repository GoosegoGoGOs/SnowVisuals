package com.example.snowvisuals.mixin.particle;

import net.minecraft.class_677.class_680;
import net.minecraft.class_677.class_681;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_681.class)
public class FireworksSparkFireworkParticleMixin {
   @Redirect(method = "method_3030", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_677$class_680;method_3027(Z)V"))
   private void snowvisuals$nullSafeSetTrail(class_680 explosion, boolean trail) {
      if (explosion != null) {
         explosion.method_3027(trail);
      }
   }

   @Redirect(method = "method_3030", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_677$class_680;method_3026(Z)V"))
   private void snowvisuals$nullSafeSetFlicker(class_680 explosion, boolean flicker) {
      if (explosion != null) {
         explosion.method_3026(flicker);
      }
   }
}
