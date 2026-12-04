package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.Animations;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_355;
import net.minecraft.class_8646;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public abstract class AnimationsMixin$GlobalUpdate {
   @Shadow
   public class_355 field_2015;

   @Inject(method = "method_1753", at = @At("HEAD"), require = 0)
   public void snowvisuals$updateAnimations(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      Animations anims = Animations.INSTANCE;
      if (anims != null && anims.isEnabled()) {
         anims.updateAnimations();
         class_310 mc = class_310.method_1551();
         if (anims.forceTabRender && !mc.field_1690.field_1907.method_1434() && mc.field_1687 != null) {
            class_269 scoreboard = mc.field_1687.method_8428();
            class_266 objective = scoreboard.method_1189(class_8646.field_45156);
            this.field_2015.method_1919(context, context.method_51421(), scoreboard, objective);
         }
      }
   }
}
