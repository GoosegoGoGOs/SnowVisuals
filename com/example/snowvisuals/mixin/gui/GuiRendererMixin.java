package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.client.gui.hud.HudItemFilter;
import net.minecraft.class_11228;
import net.minecraft.class_11245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_11228.class)
public class GuiRendererMixin {
   @ModifyArg(
      method = "method_70887",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_11241;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_11231;Lorg/joml/Matrix3x2f;IIIIFFFFILnet/minecraft/class_8030;Lnet/minecraft/class_8030;)V"
      ),
      index = 11
   )
   private int fadeHudItem(int color) {
      return HudItemFilter.preparedColor(color);
   }

   @Inject(method = "method_70887", at = @At("HEAD"))
   private void beginHudItemFilter(class_11245 state, float x, float y, int atlasX, int atlasY, CallbackInfo ci) {
      HudItemFilter.beginPreparing(state);
   }

   @Inject(method = "method_70887", at = @At("RETURN"))
   private void endHudItemFilter(class_11245 state, float x, float y, int atlasX, int atlasY, CallbackInfo ci) {
      HudItemFilter.endPreparing();
   }
}
