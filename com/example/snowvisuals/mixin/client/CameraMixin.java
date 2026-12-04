package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.Freelook;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4184.class)
public abstract class CameraMixin {
   @Shadow
   private float field_18717;
   @Shadow
   private float field_18718;

   @Shadow
   protected abstract void method_19325(float var1, float var2);

   @Inject(method = "method_19321", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4184;method_19325(FF)V", shift = Shift.AFTER), require = 0)
   private void onUpdate(class_1937 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      Freelook freelook = ModuleManager.INSTANCE.getModule(Freelook.class);
      if (freelook != null && freelook.isEnabled() && Freelook.isActive) {
         this.method_19325(freelook.getCameraYaw(), freelook.getCameraPitch());
      }
   }
}
