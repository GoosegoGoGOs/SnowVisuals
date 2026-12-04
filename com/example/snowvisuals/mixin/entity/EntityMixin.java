package com.example.snowvisuals.mixin.entity;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.FakePlayer;
import com.example.snowvisuals.module.render.NoRender;
import com.example.snowvisuals.module.render.Particles;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1297.class)
public class EntityMixin {
   private static class_1297 snowvisuals$getActiveFakePlayerEntity() {
      FakePlayer mod = ModuleManager.INSTANCE.getModule(FakePlayer.class);
      return mod != null && mod.isEnabled() ? mod.getFakePlayer() : null;
   }

   @Inject(method = "method_30949", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$fakePlayerNoCollideBox(class_1297 other, CallbackInfoReturnable<Boolean> cir) {
      if (other != null) {
         class_1297 fake = snowvisuals$getActiveFakePlayerEntity();
         if (fake != null) {
            class_1297 self = (class_1297)this;
            if (self == fake || other == fake) {
               cir.setReturnValue(false);
            }
         }
      }
   }

   @Inject(method = "method_5697", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$fakePlayerNoPush(class_1297 other, CallbackInfo ci) {
      if (other != null) {
         class_1297 fake = snowvisuals$getActiveFakePlayerEntity();
         if (fake != null) {
            class_1297 self = (class_1297)this;
            if (self == fake || other == fake) {
               ci.cancel();
            }
         }
      }
   }

   @Inject(method = "method_5711", at = @At("HEAD"), require = 0)
   private void onHandleStatus(byte status, CallbackInfo ci) {
      if (status == 35) {
         Particles particles = ModuleManager.INSTANCE.getModule(Particles.class);
         if (particles != null && particles.isEnabled()) {
            particles.spawnTotemParticles((class_1297)this);
         }

         if (NoRender.isActive(NoRender.totemAnimation)) {
            return;
         }
      }
   }
}
