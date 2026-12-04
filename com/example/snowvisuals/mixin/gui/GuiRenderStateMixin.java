package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.client.gui.hud.HudItemFilter;
import net.minecraft.class_11245;
import net.minecraft.class_11246;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_11246.class)
public class GuiRenderStateMixin {
   @Inject(method = "method_70920", at = @At("HEAD"))
   private void captureHudItem(class_11245 state, CallbackInfo ci) {
      HudItemFilter.capture(state);
   }
}
