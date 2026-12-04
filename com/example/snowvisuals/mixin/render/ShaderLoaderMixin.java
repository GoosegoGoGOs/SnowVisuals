package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.util.render.FrameEspGlow;
import java.util.Set;
import net.minecraft.class_10151;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_10151.class)
public class ShaderLoaderMixin {
   @Inject(method = "method_62941(Lnet/minecraft/class_2960;Ljava/util/Set;)Lnet/minecraft/class_279;", at = @At("RETURN"), require = 0)
   private void snowvisuals$captureEntityOutline(class_2960 id, Set<class_2960> targets, CallbackInfoReturnable<class_279> cir) {
      if (id != null && "minecraft".equals(id.method_12836()) && "entity_outline".equals(id.method_12832())) {
         FrameEspGlow.setProcessor((class_279)cir.getReturnValue());
      }
   }
}
