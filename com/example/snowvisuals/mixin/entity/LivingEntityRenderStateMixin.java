package com.example.snowvisuals.mixin.entity;

import com.example.snowvisuals.util.render.RenderStateExtension;
import net.minecraft.class_10042;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(class_10042.class)
public class LivingEntityRenderStateMixin implements RenderStateExtension {
   @Unique
   private boolean isLocalPlayer;
   @Unique
   private boolean hiddenByKillEffect;

   @Override
   public void SnowVisuals$setIsLocalPlayer(boolean isLocalPlayer) {
      this.isLocalPlayer = isLocalPlayer;
   }

   @Override
   public boolean SnowVisuals$isLocalPlayer() {
      return this.isLocalPlayer;
   }

   @Override
   public void SnowVisuals$setHiddenByKillEffect(boolean hidden) {
      this.hiddenByKillEffect = hidden;
   }

   @Override
   public boolean SnowVisuals$isHiddenByKillEffect() {
      return this.hiddenByKillEffect;
   }
}
