package com.example.snowvisuals.mixin.world;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.CustomWorld;
import java.awt.Color;
import net.minecraft.class_12197;
import net.minecraft.class_12202;
import net.minecraft.class_12206;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_12202.class)
public class ClientWorldMixin {
   @Inject(method = "method_75689", at = @At("HEAD"), cancellable = true)
   private <Value> void snowvisuals$customSkyColor(class_12197<Value> attribute, float tickProgress, CallbackInfoReturnable<Value> cir) {
      if (attribute == class_12206.field_63746) {
         try {
            CustomWorld customWorld = ModuleManager.INSTANCE.getModule(CustomWorld.class);
            if (CustomWorld.shouldOverrideSky(customWorld)) {
               Color color = customWorld.getActiveSkyColor();
               Integer rgb = 0xFF000000 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
               cir.setReturnValue(rgb);
            }
         } catch (Throwable var7) {
         }
      }
   }
}
