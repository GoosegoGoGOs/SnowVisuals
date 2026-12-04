package com.example.snowvisuals.mixin.entity;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.TotemTracker;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1657.class)
public class PlayerEntityMixin {
   @Inject(method = "method_5711", at = @At("HEAD"), require = 0)
   private void snowvisuals$onHandleStatus(byte status, CallbackInfo ci) {
      if (status == 35) {
         TotemTracker tracker = ModuleManager.INSTANCE.getModule(TotemTracker.class);
         if (tracker != null && tracker.isEnabled()) {
            tracker.onTotemPop((class_1297)this);
         }
      }
   }
}
