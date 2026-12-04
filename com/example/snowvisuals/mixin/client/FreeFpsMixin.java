package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.module.misc.FreeFPS;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_310.class)
public abstract class FreeFpsMixin {
   @ModifyReturnValue(method = "method_47599", at = @At("RETURN"))
   private int snowvisuals$fakeReportedFps(int actualFps) {
      return FreeFPS.displayFps(actualFps);
   }
}
