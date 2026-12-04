package com.example.snowvisuals.mixin.world;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.CustomWorld;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_1959.class_1963;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1959.class)
public class BiomeWeatherMixin {
   @Inject(method = "method_48162", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$customPrecipitation(class_2338 pos, int seaLevel, CallbackInfoReturnable<class_1963> cir) {
      try {
         CustomWorld customWorld = ModuleManager.INSTANCE.getModule(CustomWorld.class);
         if (!CustomWorld.shouldOverrideWeather(customWorld)) {
            return;
         }

         if (CustomWorld.weatherMode.is("Ясно")) {
            cir.setReturnValue(class_1963.field_9384);
         } else if (CustomWorld.weatherMode.is("Снег")) {
            cir.setReturnValue(class_1963.field_9383);
         } else {
            cir.setReturnValue(class_1963.field_9382);
         }
      } catch (Throwable var5) {
      }
   }
}
