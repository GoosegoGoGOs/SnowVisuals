package com.example.snowvisuals.mixin.world;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.CustomWorld;
import net.minecraft.class_1937;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1937.class)
public class WorldWeatherMixin {
   @Inject(method = "method_8430", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$customRainGradient(float delta, CallbackInfoReturnable<Float> cir) {
      if (this instanceof class_638) {
         try {
            CustomWorld customWorld = ModuleManager.INSTANCE.getModule(CustomWorld.class);
            if (CustomWorld.shouldOverrideWeather(customWorld)) {
               cir.setReturnValue(CustomWorld.getRainGradientOverride());
            }
         } catch (Throwable var4) {
         }
      }
   }

   @Inject(method = "method_8478", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$customThunderGradient(float delta, CallbackInfoReturnable<Float> cir) {
      if (this instanceof class_638) {
         try {
            CustomWorld customWorld = ModuleManager.INSTANCE.getModule(CustomWorld.class);
            if (CustomWorld.shouldOverrideWeather(customWorld)) {
               cir.setReturnValue(CustomWorld.getThunderGradientOverride());
            }
         } catch (Throwable var4) {
         }
      }
   }
}
