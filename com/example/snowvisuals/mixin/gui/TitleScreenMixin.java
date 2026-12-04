package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.client.gui.AuraMainMenuScreen;
import com.example.snowvisuals.module.render.MainMenu;
import net.minecraft.class_310;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_442.class)
public class TitleScreenMixin {
   @Inject(method = "method_25426", at = @At("RETURN"), require = 0)
   private void aura$openCustomMainMenu(CallbackInfo ci) {
      class_310 client = class_310.method_1551();
      TitleScreenMixin self = this;
      client.execute(() -> {
         if (client.field_1755 == self && MainMenu.shouldUseAuraMenu()) {
            client.method_1507(new AuraMainMenuScreen());
         }
      });
   }
}
