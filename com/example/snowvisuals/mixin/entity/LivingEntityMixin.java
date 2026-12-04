package com.example.snowvisuals.mixin.entity;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.JumpCircle;
import com.example.snowvisuals.module.render.KillEffect;
import com.example.snowvisuals.module.render.Particles;
import com.example.snowvisuals.module.render.SwingAnimation;
import com.example.snowvisuals.module.render.Wave;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1309.class)
public class LivingEntityMixin {
   @Inject(method = "method_6028", at = @At("HEAD"), cancellable = true, require = 0)
   private void onGetHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
      SwingAnimation swingAnimation;
      if (this == class_310.method_1551().field_1724
         && (swingAnimation = ModuleManager.INSTANCE.getModule(SwingAnimation.class)) != null
         && swingAnimation.isEnabled()) {
         cir.setReturnValue(SwingAnimation.getSwingDurationOverride());
      }
   }

   @Inject(method = "method_6043()V", at = @At("HEAD"), require = 0)
   private void onJump(CallbackInfo ci) {
      if (this == class_310.method_1551().field_1724) {
         JumpCircle jumpCircle = ModuleManager.INSTANCE.getModule(JumpCircle.class);
         if (jumpCircle != null && jumpCircle.isEnabled()) {
            jumpCircle.onJump();
         }

         Wave wave;
         if ((wave = ModuleManager.INSTANCE.getModule(Wave.class)) != null && wave.isEnabled()) {
            wave.onJump();
         }

         Particles particles;
         if ((particles = ModuleManager.INSTANCE.getModule(Particles.class)) != null && particles.isEnabled()) {
            class_1309 self = (class_1309)this;
            particles.onEvent("Прыжок", self.method_73189().method_1031(0.0, 0.1, 0.0));
         }
      }
   }

   @Inject(method = "method_5711", at = @At("HEAD"), require = 0)
   private void snowvisuals$onHandleStatus(byte status, CallbackInfo ci) {
      KillEffect killEffect;
      if (status == 3 && (killEffect = ModuleManager.INSTANCE.getModule(KillEffect.class)) != null && killEffect.isEnabled()) {
         killEffect.onEntityDeath((class_1297)this);
      }
   }
}
