package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.AutoMessage;
import com.example.snowvisuals.module.misc.Xeaklt;
import com.example.snowvisuals.module.player.ShiftTap;
import com.example.snowvisuals.module.render.Firefly;
import com.example.snowvisuals.module.render.HitBubbles;
import com.example.snowvisuals.module.render.HitCounter;
import com.example.snowvisuals.module.render.KillEffect;
import com.example.snowvisuals.module.render.Particles;
import com.example.snowvisuals.module.render.Split;
import com.example.snowvisuals.module.render.TargetESP;
import com.example.snowvisuals.module.render.Wave;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_636.class)
public class ClientPlayerInteractionManagerMixin {
   @Inject(method = "method_2918", at = @At("TAIL"), require = 0)
   private void snowvisuals$hitCounterAttackPlayerTail(class_1657 player, class_1297 target, CallbackInfo ci) {
      if (player == class_310.method_1551().field_1724 && target instanceof class_1657 victim) {
         HitCounter hitCounter = ModuleManager.INSTANCE.getModule(HitCounter.class);
         if (hitCounter != null && hitCounter.isEnabled()) {
            hitCounter.onLocalMeleeHitPlayer(victim);
         }
      }
   }

   @Inject(method = "method_2918", at = @At("HEAD"), require = 0)
   private void onAttackEntity(class_1657 player, class_1297 target, CallbackInfo ci) {
      if (player == class_310.method_1551().field_1724) {
         AutoMessage autoMessage = ModuleManager.INSTANCE.getModule(AutoMessage.class);
         if (autoMessage != null && autoMessage.isEnabled()) {
            autoMessage.setTarget(target);
         }

         if (target instanceof class_1309 living) {
            TargetESP targetESP = ModuleManager.INSTANCE.getModule(TargetESP.class);
            if (targetESP != null) {
               targetESP.onAttack(living);
            }

            HitBubbles hitBubbles;
            if ((hitBubbles = ModuleManager.INSTANCE.getModule(HitBubbles.class)) != null && hitBubbles.isEnabled()) {
               hitBubbles.onAttack(player, living);
            }

            KillEffect killEffect;
            if ((killEffect = ModuleManager.INSTANCE.getModule(KillEffect.class)) != null && killEffect.isEnabled()) {
               killEffect.setTarget(living);
            }
         }

         ShiftTap shiftTap;
         if (target instanceof class_1657 && (shiftTap = ModuleManager.INSTANCE.getModule(ShiftTap.class)) != null && shiftTap.isEnabled()) {
            ShiftTap.onHitPlayer();
         }

         Xeaklt xeaklt;
         if ((xeaklt = ModuleManager.INSTANCE.getModule(Xeaklt.class)) != null && xeaklt.isEnabled()) {
            xeaklt.onAttackEntity(player, target);
         }

         Particles particles;
         if ((particles = ModuleManager.INSTANCE.getModule(Particles.class)) != null && particles.isEnabled()) {
            class_243 at = target.method_73189().method_1031(0.0, target.method_17682() * 0.5, 0.0);
            particles.onEvent("Удар", at);
         }

         Split split;
         if ((split = ModuleManager.INSTANCE.getModule(Split.class)) != null && split.isEnabled()) {
            split.onAttack();
         }

         Wave wave;
         if ((wave = ModuleManager.INSTANCE.getModule(Wave.class)) != null && wave.isEnabled()) {
            wave.onAttack(target.method_73189());
         }

         Firefly firefly;
         if ((firefly = ModuleManager.INSTANCE.getModule(Firefly.class)) != null && firefly.isEnabled()) {
            firefly.onAttack(target);
         }
      }
   }
}
