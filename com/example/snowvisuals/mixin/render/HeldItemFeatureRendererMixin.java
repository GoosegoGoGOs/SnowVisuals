package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.CustomModels;
import net.minecraft.class_10426;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_989;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_989.class)
public class HeldItemFeatureRendererMixin {
   @Redirect(
      method = "method_4192(Lnet/minecraft/class_10426;Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_1306;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_10444;method_65604(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;III)V")
   )
   private void snowvisuals$hideVanillaHeldItem(
      class_10444 itemState,
      class_4587 matrices,
      class_11659 queue,
      int light,
      int overlay,
      int outlineColor,
      class_10426 entityState,
      class_10444 originalItemState,
      class_1799 stack,
      class_1306 arm,
      class_4587 originalMatrices,
      class_11659 originalQueue,
      int originalLight
   ) {
      if (!CustomModels.shouldReplaceState(entityState)) {
         itemState.method_65604(matrices, queue, light, overlay, outlineColor);
      }
   }
}
