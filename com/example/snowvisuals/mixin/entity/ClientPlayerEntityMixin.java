package com.example.snowvisuals.mixin.entity;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.player.LockSlot;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_746.class)
public class ClientPlayerEntityMixin {
   @Inject(method = "method_7290", at = @At("HEAD"), cancellable = true, require = 0)
   private void onDropSelectedItem(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
      LockSlot lockSlot = ModuleManager.INSTANCE.getModule(LockSlot.class);
      class_746 player;
      if (lockSlot != null && lockSlot.isEnabled() && lockSlot.isSlotLocked((player = (class_746)this).method_31548().method_67532())) {
         cir.setReturnValue(false);
      }
   }
}
