package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.CustomModels;
import net.minecraft.class_10034;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_979;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_979.class)
public class ElytraFeatureRendererMixin {
   @Inject(
      method = "method_17161(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10034;FF)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void onRenderHead(class_4587 matrices, class_11659 queue, int light, class_10034 state, float limbAngle, float limbDistance, CallbackInfo ci) {
      if (CustomModels.shouldReplaceState(state)) {
         ci.cancel();
      }
   }
}
