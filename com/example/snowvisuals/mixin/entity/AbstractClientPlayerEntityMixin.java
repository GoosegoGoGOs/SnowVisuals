package com.example.snowvisuals.mixin.entity;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.TotemTracker;
import net.minecraft.class_1297;
import net.minecraft.class_742;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public class AbstractClientPlayerEntityMixin {
   @Inject(method = "method_5711(B)V", at = @At("HEAD"), require = 0)
   private void onHandleStatus(byte status, CallbackInfo ci) {
      if (status == 35 && this instanceof class_742) {
         TotemTracker tracker = ModuleManager.INSTANCE.getModule(TotemTracker.class);
         if (tracker != null && tracker.isEnabled()) {
            tracker.onTotemPop((class_1297)this);
         }
      }
   }
}
