package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.Animations;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_332;
import net.minecraft.class_355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_355.class)
public class AnimationsMixin$PlayerListHudAnim {
   @Inject(method = "method_1919", at = @At("HEAD"), require = 0)
   public void snowvisuals$onRenderHead(class_332 context, int windowWidth, class_269 scoreboard, class_266 objective, CallbackInfo ci) {
      Animations anims = Animations.INSTANCE;
      float progress;
      if (anims != null && anims.isEnabled() && anims.isModeEnabled("Таб") && (progress = anims.getTabProgress()) < 1.0F) {
         context.method_51448().pushMatrix();
         float yOffset = -500.0F * (1.0F - progress);
         context.method_51448().translate(0.0F, yOffset);
      }
   }

   @Inject(method = "method_1919", at = @At("RETURN"), require = 0)
   public void snowvisuals$onRenderReturn(class_332 context, int windowWidth, class_269 scoreboard, class_266 objective, CallbackInfo ci) {
      Animations anims = Animations.INSTANCE;
      if (anims != null && anims.isEnabled() && anims.isModeEnabled("Таб") && anims.getTabProgress() < 1.0F) {
         context.method_51448().popMatrix();
      }
   }
}
