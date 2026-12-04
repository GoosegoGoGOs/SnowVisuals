package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.player.QuickRespawn;
import net.minecraft.class_310;
import net.minecraft.class_418;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_418.class)
public class DeathScreenMixin {
   @Inject(method = "method_25393", at = @At("HEAD"), require = 0)
   private void onTick(CallbackInfo ci) {
      if (ModuleManager.INSTANCE.getModule(QuickRespawn.class).isEnabled() && class_310.method_1551().field_1724 != null) {
         class_310.method_1551().field_1724.method_7331();
         class_310.method_1551().method_1507(null);
      }
   }
}
