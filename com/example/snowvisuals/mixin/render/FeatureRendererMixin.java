package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.HitColor;
import com.example.snowvisuals.util.render.HitColorRenderLayers;
import net.minecraft.class_10042;
import net.minecraft.class_11659;
import net.minecraft.class_2960;
import net.minecraft.class_3879;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3887.class)
public abstract class FeatureRendererMixin {
   @Inject(method = "method_23199", at = @At("HEAD"), cancellable = true, require = 0)
   private static void snowvisuals$tintArmor(
      class_3879 model, class_2960 texture, class_4587 matrices, class_11659 queue, int light, class_10042 state, int color, int queueOrder, CallbackInfo ci
   ) {
      if (ModuleManager.INSTANCE != null) {
         HitColor hitColor = ModuleManager.INSTANCE.getModule(HitColor.class);
         if (hitColor != null
            && hitColor.isEnabled()
            && HitColor.colorArmor.getValue()
            && state != null
            && state.field_53460
            && texture != null
            && texture.method_12832().contains("armor")) {
            int tint = hitColor.getColorValue();
            queue.method_73529(queueOrder)
               .method_73490(
                  model,
                  state,
                  matrices,
                  HitColor.isFullPaintMode() ? HitColorRenderLayers.full(texture) : HitColorRenderLayers.tint(texture),
                  light,
                  class_922.method_23622(state, 0.0F),
                  tint,
                  null,
                  state.field_61821,
                  null
               );
            ci.cancel();
         }
      }
   }
}
