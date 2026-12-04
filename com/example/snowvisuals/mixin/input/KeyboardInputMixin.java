package com.example.snowvisuals.mixin.input;

import com.example.snowvisuals.mixin.accessor.InputAccessor;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.player.AutoSwap;
import net.minecraft.class_10185;
import net.minecraft.class_241;
import net.minecraft.class_315;
import net.minecraft.class_743;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_743.class)
public class KeyboardInputMixin {
   @Shadow
   @Final
   private class_315 field_3902;

   @Inject(method = "method_3129", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$suppressMovementDuringAutoSwap(CallbackInfo ci) {
      AutoSwap autoSwap = ModuleManager.INSTANCE.getModule(AutoSwap.class);
      if (autoSwap != null && autoSwap.shouldSuppressPacketInventoryMovement()) {
         InputAccessor input = (InputAccessor)this;
         input.snowvisuals$setPlayerInput(new class_10185(false, false, false, false, false, false, false));
         input.snowvisuals$setMovementVector(class_241.field_1340);
         ci.cancel();
      }
   }
}
