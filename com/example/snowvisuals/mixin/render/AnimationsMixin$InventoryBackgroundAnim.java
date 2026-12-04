package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.Animations;
import net.minecraft.class_332;
import net.minecraft.class_465;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_465.class)
public class AnimationsMixin$InventoryBackgroundAnim {
   @Unique
   public boolean snowvisuals$inventoryBackgroundPushed = false;

   @Inject(
      method = "method_25420",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_465;method_2389(Lnet/minecraft/class_332;FII)V", shift = Shift.BEFORE),
      require = 0
   )
   public void snowvisuals$beforeInventoryBackground(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      this.snowvisuals$inventoryBackgroundPushed = false;
      if (this instanceof class_490) {
         Animations anims = Animations.INSTANCE;
         if (anims != null && anims.isEnabled() && anims.isModeEnabled("Открытие инвентаря")) {
            float progress = anims.getInventoryProgress();
            if (!(progress <= 0.02F) && !(progress >= 1.0F)) {
               int width = ((class_465)this).field_22789;
               int height = ((class_465)this).field_22790;
               context.method_51448().pushMatrix();
               context.method_51448().translate(width / 2.0F, height / 2.0F);
               float scale = 0.88F + 0.12F * progress;
               context.method_51448().scale(scale, scale);
               context.method_51448().translate(-width / 2.0F, -height / 2.0F);
               this.snowvisuals$inventoryBackgroundPushed = true;
            }
         }
      }
   }

   @Inject(method = "method_25420", at = @At("RETURN"), require = 0)
   public void snowvisuals$afterInventoryBackground(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (this.snowvisuals$inventoryBackgroundPushed) {
         context.method_51448().popMatrix();
         this.snowvisuals$inventoryBackgroundPushed = false;
      }
   }
}
