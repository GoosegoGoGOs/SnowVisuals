package com.example.snowvisuals.mixin.world;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.CustomWorld;
import net.minecraft.class_638.class_5271;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_5271.class)
public abstract class ClientWorldPropertiesMixin {
   @Shadow
   private long field_24439;

   @Inject(method = "method_165", at = @At("HEAD"), cancellable = true, require = 0)
   public void setTimeOfDayHook(long timeOfDay, CallbackInfo ci) {
      CustomWorld customWorld = ModuleManager.INSTANCE.getModule(CustomWorld.class);
      if (CustomWorld.shouldOverrideTime(customWorld)) {
         this.field_24439 = CustomWorld.time.getValue().longValue();
         ci.cancel();
      }
   }

   @Inject(method = "method_217", at = @At("HEAD"), cancellable = true, require = 0)
   public void getTimeOfDayHook(CallbackInfoReturnable<Long> cir) {
      CustomWorld customWorld = ModuleManager.INSTANCE.getModule(CustomWorld.class);
      if (CustomWorld.shouldOverrideTime(customWorld)) {
         cir.setReturnValue(CustomWorld.time.getValue().longValue());
      }
   }
}
