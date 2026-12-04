package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.Animations;
import net.minecraft.class_332;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_490.class)
public class AnimationsMixin$InventoryScreenAnim {
   @Unique
   public boolean snowvisuals$inventoryAnimPushed = false;

   @Inject(method = "method_25394", at = @At("HEAD"), require = 0)
   public void snowvisuals$onRenderHead(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      Animations anims = Animations.INSTANCE;
      if (anims != null && anims.isEnabled()) {
         anims.updateAnimations();
      }

      this.snowvisuals$inventoryAnimPushed = false;
      this.snowvisuals$inventoryAnimPushed = this.snowvisuals$pushInventoryScale(context);
   }

   @Unique
   public boolean snowvisuals$pushInventoryScale(class_332 context) {
      Animations anims = Animations.INSTANCE;
      if (anims != null && anims.isEnabled() && anims.isModeEnabled("Открытие инвентаря")) {
         float progress = anims.getInventoryProgress();
         if (!(progress <= 0.02F) && !(progress >= 1.0F)) {
            int width = ((class_490)this).field_22789;
            int height = ((class_490)this).field_22790;
            context.method_51448().pushMatrix();
            context.method_51448().translate(width / 2.0F, height / 2.0F);
            float scale = 0.88F + 0.12F * progress;
            context.method_51448().scale(scale, scale);
            context.method_51448().translate(-width / 2.0F, -height / 2.0F);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Inject(method = "method_25394", at = @At("RETURN"), require = 0)
   public void snowvisuals$onRenderReturn(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (this.snowvisuals$inventoryAnimPushed) {
         context.method_51448().popMatrix();
         this.snowvisuals$inventoryAnimPushed = false;
      }
   }
}
