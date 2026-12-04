package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.client.gui.AuraPauseScreen;
import net.minecraft.class_310;
import net.minecraft.class_433;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_433.class)
public class GameMenuScreenMixin {
   @Shadow
   @Final
   private boolean field_19319;

   @Inject(method = "method_25426", at = @At("RETURN"), require = 0)
   private void snowvisuals$openCustomPause(CallbackInfo ci) {
      if (this.field_19319) {
         class_310 client = class_310.method_1551();
         GameMenuScreenMixin self = this;
         client.execute(() -> {
            if (client.field_1755 == self) {
               client.method_1507(new AuraPauseScreen());
            }
         });
      }
   }
}
