package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.Cape;
import com.example.snowvisuals.module.render.CustomModels;
import com.example.snowvisuals.util.render.RenderStateExtension;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_8685;
import net.minecraft.class_972;
import net.minecraft.class_12079.class_10726;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_972.class)
public class CapeFeatureRendererMixin {
   @Inject(
      method = "method_4177(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10055;FF)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void SnowVisuals$injectCape(
      class_4587 matrixStack, class_11659 vertexConsumerProvider, int light, class_10055 state, float limbAngle, float limbDistance, CallbackInfo ci
   ) {
      if (CustomModels.shouldReplaceState(state)) {
         ci.cancel();
      } else {
         Cape cape = ModuleManager.INSTANCE.getModule(Cape.class);
         if (cape != null && cape.isEnabled()) {
            class_310 mc = class_310.method_1551();
            if (mc.field_1724 != null) {
               RenderStateExtension ext;
               boolean isLocalPlayer = state instanceof RenderStateExtension && (ext = (RenderStateExtension)state).SnowVisuals$isLocalPlayer();
               if (!cape.onlyMe.getValue() || isLocalPlayer) {
                  state.field_53532 = true;
                  class_8685 old = state.field_53520;
                  if (old != null) {
                     state.field_53520 = new class_8685(
                        old.comp_1626(), new class_10726(cape.getCapeTexture(), cape.getCapeTexture()), old.comp_1628(), old.comp_1629(), old.comp_1630()
                     );
                  }
               }
            }
         }
      }
   }
}
