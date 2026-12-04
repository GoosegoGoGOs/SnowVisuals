package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.misc.Globals;
import com.example.snowvisuals.util.registry.GlobalsIconText;
import com.example.snowvisuals.util.registry.GlobalsRegistry;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_4587;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_897.class)
public class GlobalsNametagMixin {
   @Inject(
      method = "method_3926(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V",
      at = @At("HEAD")
   )
   private void snowvisuals$markGlobalsNametag(class_10017 state, class_4587 matrices, class_11659 queue, class_12075 cameraState, CallbackInfo ci) {
      if (state instanceof class_10055 pState
         && Globals.shouldShowIcon()
         && state.field_53337 != null
         && pState.field_53525 != null
         && !pState.field_53525.getString().isEmpty()
         && GlobalsRegistry.isGlobalsPlayer(pState.field_53525.getString())) {
         state.field_53337 = GlobalsIconText.prefix(state.field_53337);
      }
   }
}
