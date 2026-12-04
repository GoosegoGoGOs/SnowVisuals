package com.example.snowvisuals.mixin.network;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.NoCapsLock;
import com.example.snowvisuals.module.misc.PickUpLogger;
import com.example.snowvisuals.module.misc.PvPSafe;
import com.example.snowvisuals.module.misc.TotemTracker;
import com.example.snowvisuals.module.render.HitCounter;
import com.example.snowvisuals.module.render.TrapTimer;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2616;
import net.minecraft.class_2663;
import net.minecraft.class_2765;
import net.minecraft.class_2767;
import net.minecraft.class_2775;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_8143;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public class ClientPlayNetworkHandlerMixin {
   @ModifyVariable(method = "method_45729", at = @At("HEAD"), argsOnly = true, require = 0)
   private String snowvisuals$noCapsOutgoingChat(String message) {
      return NoCapsLock.normalizeOutgoingChat(message);
   }

   @Inject(method = "method_11160", at = @At("HEAD"), require = 0)
   private void snowvisuals$hitCounterOnEntityAnimation(class_2616 packet, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && mc.field_1687 != null) {
         int anim = packet.method_11267();
         if ((anim == 0 || anim == 3) && mc.field_1687.method_8469(packet.method_11269()) instanceof class_1657 swinger) {
            HitCounter hitCounter = ModuleManager.INSTANCE.getModule(HitCounter.class);
            if (hitCounter != null && hitCounter.isEnabled()) {
               hitCounter.onNetworkArmSwing(swinger);
            }
         }
      }
   }

   @Inject(method = "method_49034", at = @At("HEAD"), require = 0)
   private void snowvisuals$hitCounterOnEntityDamage(class_8143 packet, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != null && mc.field_1724 != null) {
         HitCounter hitCounter = ModuleManager.INSTANCE.getModule(HitCounter.class);
         if (hitCounter != null && hitCounter.isEnabled()) {
            hitCounter.onEntityDamageS2C(packet, mc.field_1687);
         }
      }
   }

   @Inject(method = "method_11148", at = @At("TAIL"), require = 0)
   private void snowvisuals$totemTrackerOnEntityStatus(class_2663 packet, CallbackInfo ci) {
      if (packet.method_11470() == 35) {
         TotemTracker tracker = ModuleManager.INSTANCE.getModule(TotemTracker.class);
         if (tracker != null && tracker.isEnabled()) {
            class_310 mc = class_310.method_1551();
            if (mc.field_1687 != null && mc.field_1724 != null) {
               class_1297 entity = packet.method_11469(mc.field_1687);
               if (entity != null) {
                  tracker.onTotemPop(entity);
               }
            }
         }
      }
   }

   @Inject(method = "method_11150", at = @At("HEAD"), require = 0)
   private void snowvisuals$pickupLoggerOnPickup(class_2775 packet, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_1297 collector = mc.field_1687.method_8469(packet.method_11912());
         if (collector == mc.field_1724 && mc.field_1687.method_8469(packet.method_11915()) instanceof class_1542 itemEntity) {
            class_1799 stack = itemEntity.method_6983();
            if (!stack.method_7960()) {
               int pickedAmount = Math.min(packet.method_11913(), stack.method_7947());
               if (pickedAmount > 0) {
                  PickUpLogger logger = ModuleManager.INSTANCE.getModule(PickUpLogger.class);
                  if (logger != null && logger.isEnabled()) {
                     class_1799 pickedStack = stack.method_7972();
                     pickedStack.method_7939(pickedAmount);
                     logger.handlePickup(pickedStack, packet.method_11915(), pickedAmount);
                  }
               }
            }
         }
      }
   }

   @Inject(method = "method_11146", at = @At("HEAD"), require = 0)
   private void snowvisuals$structureTimerOnPlaySound(class_2767 packet, CallbackInfo ci) {
      TrapTimer timer = ModuleManager.INSTANCE.getModule(TrapTimer.class);
      if (timer != null && timer.isEnabled()) {
         timer.onPlaySound(packet);
      }
   }

   @Inject(method = "method_11125", at = @At("HEAD"), require = 0)
   private void snowvisuals$structureTimerOnPlaySoundFromEntity(class_2765 packet, CallbackInfo ci) {
      TrapTimer timer = ModuleManager.INSTANCE.getModule(TrapTimer.class);
      if (timer != null && timer.isEnabled()) {
         timer.onPlaySoundFromEntity(packet);
      }
   }

   @Inject(method = "method_45730", at = @At("HEAD"), cancellable = true, require = 0)
   private void onSendChatCommand(String command, CallbackInfo ci) {
      PvPSafe pvpSafe = ModuleManager.INSTANCE.getModule(PvPSafe.class);
      if (pvpSafe != null && pvpSafe.shouldBlockCommand(command)) {
         class_310.method_1551().field_1705.method_1743().method_1812(class_2561.method_43470("§c[PvPSafe] Команда заблокирована!"));
         ci.cancel();
      }
   }
}
