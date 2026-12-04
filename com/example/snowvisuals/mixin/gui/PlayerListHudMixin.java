package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.module.misc.Globals;
import com.example.snowvisuals.module.misc.StreamerMode;
import com.example.snowvisuals.util.registry.GlobalsIconText;
import com.example.snowvisuals.util.registry.GlobalsRegistry;
import net.minecraft.class_2561;
import net.minecraft.class_355;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_355.class)
public class PlayerListHudMixin {
   @Inject(method = "method_1918", at = @At("RETURN"), cancellable = true, require = 0)
   private void onGetPlayerName(class_640 entry, CallbackInfoReturnable<class_2561> cir) {
      class_2561 result = (class_2561)cir.getReturnValue();
      if (result != null) {
         result = StreamerMode.replaceInText(result);
         if (Globals.shouldShowIcon() && entry.method_2966() != null && GlobalsRegistry.isGlobalsPlayer(entry.method_2966().name())) {
            result = GlobalsIconText.prefix(result);
         }

         cir.setReturnValue(result);
      }
   }
}
