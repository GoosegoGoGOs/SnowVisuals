package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.Animations;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(class_4184.class)
public class AnimationsMixin$CameraAnim {
   @ModifyArg(method = "method_19321", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4184;method_19318(F)F"), index = 0, require = 0)
   public float snowvisuals$modifyCameraDistance(float originalDistance) {
      Animations anims = Animations.INSTANCE;
      return anims != null && anims.isEnabled() && anims.isModeEnabled("Смена перспективы") ? anims.getPerspectiveDistance() : originalDistance;
   }
}
