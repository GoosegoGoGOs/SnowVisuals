package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.CustomModels;
import com.example.snowvisuals.module.render.HitColor;
import net.minecraft.class_10034;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_970;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_970.class)
public class ArmorFeatureRendererMixin {
   private static final String RENDER_DESC = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/BipedEntityRenderState;FF)V";

   @Inject(
      method = "method_17157(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10034;FF)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void onRenderHead(class_4587 matrices, class_11659 queue, int light, class_10034 state, float limbAngle, float limbDistance, CallbackInfo ci) {
      if (CustomModels.shouldReplaceState(state)) {
         ci.cancel();
      } else if (ModuleManager.INSTANCE != null) {
         HitColor hitColor = ModuleManager.INSTANCE.getModule(HitColor.class);
         if (hitColor != null && hitColor.isEnabled() && HitColor.colorArmor.getValue() && state.field_53460) {
            HitColor.armorTintActive = true;
            HitColor.armorTintColorValue = hitColor.getColorValue();
         }
      }
   }

   @Inject(method = "method_17157(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10034;FF)V", at = @At("RETURN"), require = 0)
   private void onRenderReturn(class_4587 matrices, class_11659 queue, int light, class_10034 state, float limbAngle, float limbDistance, CallbackInfo ci) {
      HitColor.armorTintActive = false;
   }
}
