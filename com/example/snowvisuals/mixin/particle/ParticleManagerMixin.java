package com.example.snowvisuals.mixin.particle;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.NoRender;
import com.example.snowvisuals.module.render.Particles;
import net.minecraft.class_1297;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_702.class)
public class ParticleManagerMixin {
   @Inject(method = "method_3056(Lnet/minecraft/class_2394;DDDDDD)Lnet/minecraft/class_703;", at = @At("HEAD"), cancellable = true, require = 0)
   private void onAddParticle(
      class_2394 parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<class_703> cir
   ) {
      Particles particlesModule = ModuleManager.INSTANCE.getModule(Particles.class);
      if (particlesModule != null
         && particlesModule.isEnabled()
         && Particles.triggers.isEnabled("Тотем")
         && parameters.method_10295() == class_2398.field_11220) {
         cir.setReturnValue(null);
      } else if (NoRender.shouldBlockParticle(parameters)) {
         cir.setReturnValue(null);
      }
   }

   @Inject(method = "method_3061(Lnet/minecraft/class_1297;Lnet/minecraft/class_2394;)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$noRenderEmitter(class_1297 entity, class_2394 parameters, CallbackInfo ci) {
      if (NoRender.shouldBlockParticle(parameters)) {
         ci.cancel();
      }
   }

   @Inject(method = "method_3051(Lnet/minecraft/class_1297;Lnet/minecraft/class_2394;I)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void aura$noRenderEmitterCount(class_1297 entity, class_2394 parameters, int maxAge, CallbackInfo ci) {
      if (NoRender.shouldBlockParticle(parameters)) {
         ci.cancel();
      }
   }
}
