package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.cosmetics.CosmeticFeatureRenderer;
import com.example.snowvisuals.mixin.accessor.LivingEntityRendererAccessor;
import com.example.snowvisuals.module.render.CustomModels;
import com.example.snowvisuals.util.graphics.WhiteTexture;
import net.minecraft.class_1007;
import net.minecraft.class_1058;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_3883;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_630;
import net.minecraft.class_5617.class_5618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1007.class)
public class PlayerEntityRendererMixin {
   @Inject(method = "<init>", at = @At("TAIL"))
   private void snowvisuals$addCosmeticFeature(class_5618 context, boolean thinArms, CallbackInfo ci) {
      class_3883 renderer = (class_3883)this;
      ((LivingEntityRendererAccessor)this).snowvisuals$addFeature(new CosmeticFeatureRenderer(renderer));
   }

   @Redirect(
      method = "method_23205",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_11659;method_73491(Lnet/minecraft/class_630;Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;IILnet/minecraft/class_1058;)V"
      ),
      require = 0
   )
   private void snowvisuals$renderPatrickFirstPersonArm(
      class_11659 queue, class_630 part, class_4587 matrices, class_1921 layer, int light, int overlay, class_1058 sprite
   ) {
      if (!CustomModels.shouldUsePatrickFirstPersonHands()) {
         queue.method_73491(part, matrices, layer, light, overlay, sprite);
      } else {
         queue.method_73492(part, matrices, class_12249.method_76000(WhiteTexture.get()), 15728880, class_4608.field_21444, null, -29818, null);
      }
   }
}
