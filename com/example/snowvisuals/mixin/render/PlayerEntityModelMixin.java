package com.example.snowvisuals.mixin.render;

import net.minecraft.class_10055;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_591.class)
public class PlayerEntityModelMixin extends class_572<class_10055> {
   @Shadow
   @Final
   public class_630 field_3484;
   @Shadow
   @Final
   public class_630 field_3486;
   @Shadow
   @Final
   public class_630 field_3482;
   @Shadow
   @Final
   public class_630 field_3479;
   @Shadow
   @Final
   public class_630 field_3483;

   public PlayerEntityModelMixin(class_630 root) {
      super(root);
   }

   @Inject(method = "method_62110(Lnet/minecraft/class_10055;)V", at = @At("RETURN"), require = 0)
   private void snowvisuals$sync3DSkinLayers(class_10055 state, CallbackInfo ci) {
      copyPartTransform(this.field_3484, this.field_27433);
      copyPartTransform(this.field_3486, this.field_3401);
      copyPartTransform(this.field_3482, this.field_3397);
      copyPartTransform(this.field_3479, this.field_3392);
      copyPartTransform(this.field_3483, this.field_3391);
      copyPartTransform(this.field_3394, this.field_3398);
   }

   private static void copyPartTransform(class_630 dest, class_630 src) {
      if (dest != null && src != null) {
         dest.field_3654 = src.field_3654;
         dest.field_3675 = src.field_3675;
         dest.field_3674 = src.field_3674;
         dest.field_3657 = src.field_3657;
         dest.field_3656 = src.field_3656;
         dest.field_3655 = src.field_3655;
         dest.field_37938 = src.field_37938;
         dest.field_37939 = src.field_37939;
         dest.field_37940 = src.field_37940;
      }
   }
}
