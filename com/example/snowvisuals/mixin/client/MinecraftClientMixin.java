package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.client.gui.AuraPauseScreen;
import com.example.snowvisuals.client.gui.screen.PvPExitConfirmScreen;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.PvPSafe;
import com.example.snowvisuals.util.server.AutoReconnectTracker;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public class MinecraftClientMixin {
   @Inject(method = "method_76795(Lnet/minecraft/class_437;Z)V", at = @At("HEAD"), require = 0)
   private void snowvisuals$markManualDisconnect(class_437 screen, boolean transferring, CallbackInfo ci) {
      class_310 client = (class_310)this;
      if (client.field_1755 instanceof class_433 && client.method_1558() != null) {
         AutoReconnectTracker.markManualDisconnect();
      }
   }

   @Inject(method = "method_76795(Lnet/minecraft/class_437;Z)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void onDisconnect(class_437 screen, boolean transferring, CallbackInfo ci) {
      PvPSafe pvpSafe = ModuleManager.INSTANCE.getModule(PvPSafe.class);
      if (pvpSafe != null && pvpSafe.isEnabled() && pvpSafe.isPvpActive() && !pvpSafe.isBypassing()) {
         class_310 client = (class_310)this;
         client.method_1507(new PvPExitConfirmScreen(screen, pvpSafe.getPvpStatusText()));
         ci.cancel();
      }
   }

   @Inject(method = "method_73360(Lnet/minecraft/class_2561;)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void onDisconnectWithReason(class_2561 reason, CallbackInfo ci) {
      class_310 client = (class_310)this;
      if (reason == class_638.field_61021) {
         if (client.field_1755 instanceof AuraPauseScreen || client.field_1755 instanceof class_433) {
            PvPSafe pvpSafe = ModuleManager.INSTANCE.getModule(PvPSafe.class);
            if (pvpSafe != null && pvpSafe.isEnabled() && pvpSafe.isPvpActive() && !pvpSafe.isBypassing()) {
               client.method_1507(new PvPExitConfirmScreen(reason, pvpSafe.getPvpStatusText()));
               ci.cancel();
            }
         }
      }
   }
}
