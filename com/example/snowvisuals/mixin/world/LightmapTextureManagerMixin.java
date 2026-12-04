package com.example.snowvisuals.mixin.world;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.Gamma;
import net.minecraft.class_310;
import net.minecraft.class_7172;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_765.class)
public class LightmapTextureManagerMixin {
   @Redirect(method = "method_3313", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_7172;method_41753()Ljava/lang/Object;"), require = 0)
   private Object snowvisuals$forceGamma(class_7172<?> option) {
      Object value = option.method_41753();
      class_310 mc = class_310.method_1551();
      return mc.field_1690 != null && option == mc.field_1690.method_42473() && this.isGammaEnabled() ? 1000.0 : value;
   }

   private boolean isGammaEnabled() {
      if (ModuleManager.INSTANCE == null) {
         return false;
      }

      Gamma gamma = ModuleManager.INSTANCE.getModule(Gamma.class);
      return gamma != null && gamma.isEnabled();
   }
}
