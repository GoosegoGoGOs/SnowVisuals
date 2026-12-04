package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.Xeaklt;
import net.minecraft.class_1113;
import net.minecraft.class_1144;
import net.minecraft.class_2960;
import net.minecraft.class_3417;
import net.minecraft.class_1140.class_11518;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1144.class)
public class SoundManagerMixin {
   @Inject(method = "method_4873(Lnet/minecraft/class_1113;)Lnet/minecraft/class_1140$class_11518;", at = @At("HEAD"), cancellable = true, require = 0)
   private void onPlay(class_1113 sound, CallbackInfoReturnable<class_11518> cir) {
      class_2960 critId = class_3417.field_15016.comp_3319();
      Xeaklt xeaklt;
      if (sound.method_4775().equals(critId)
         && (xeaklt = ModuleManager.INSTANCE.getModule(Xeaklt.class)) != null
         && xeaklt.isEnabled()
         && xeaklt.critSound.getValue()
         && (xeaklt.shouldReplaceCritSound() || xeaklt.wasCustomCritJustPlayed() || xeaklt.wasLocalAttackJustPerformed())) {
         cir.setReturnValue(class_11518.field_60956);
         if (!xeaklt.wasCustomCritJustPlayed()) {
            xeaklt.onCrit();
         }
      }
   }
}
