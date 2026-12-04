package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.emotions.EmotionWheelManager;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_572;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_572.class)
public class BipedEntityModelMixin {
   @Shadow
   public class_630 field_3398;
   @Shadow
   public class_630 field_3394;
   @Shadow
   public class_630 field_3391;
   @Shadow
   public class_630 field_3401;
   @Shadow
   public class_630 field_27433;
   @Shadow
   public class_630 field_3392;
   @Shadow
   public class_630 field_3397;

   @Inject(method = "method_17087(Lnet/minecraft/class_10034;)V", at = @At("RETURN"), require = 0)
   private void snowvisuals$emotionsAfterSetAngles(class_10034 state, CallbackInfo ci) {
      if (state instanceof class_10055 playerState) {
         EmotionWheelManager.INSTANCE
            .applyToModel(playerState, this.field_3398, this.field_3394, this.field_3391, this.field_3401, this.field_27433, this.field_3392, this.field_3397);
      }
   }
}
