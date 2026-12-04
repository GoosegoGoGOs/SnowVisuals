package com.example.snowvisuals.mixin.input;

import com.example.snowvisuals.client.gui.IrcChatMessengerScreen;
import com.example.snowvisuals.emotions.EmotionWheelManager;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.Freelook;
import com.example.snowvisuals.module.player.AutoSwap;
import com.example.snowvisuals.module.render.FriendScreen;
import com.example.snowvisuals.module.render.Karaoke;
import com.example.snowvisuals.module.render.Zoom;
import net.minecraft.class_11910;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_312.class)
public class MouseMixin {
   @Inject(method = "method_1601", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$clickIrcToast(long window, class_11910 input, int action, CallbackInfo ci) {
      int button = input.comp_4801();
      AutoSwap autoSwap = ModuleManager.INSTANCE.getModule(AutoSwap.class);
      if (autoSwap != null && autoSwap.shouldConsumeTripleOverlayMouseButton(button, action)) {
         ci.cancel();
      } else {
         Karaoke worldLyrics = ModuleManager.INSTANCE.getModule(Karaoke.class);
         if (worldLyrics != null && worldLyrics.handleWorldMouseButton(button, action)) {
            ci.cancel();
         } else {
            FriendScreen friendScreen = ModuleManager.INSTANCE.getModule(FriendScreen.class);
            if (friendScreen != null && friendScreen.handleWorldMouseButton(button, action)) {
               ci.cancel();
            } else if (button == 0 && action == 1) {
               class_310 mc = class_310.method_1551();
               if (mc != null && mc.method_22683() != null) {
                  double scaledX = mc.field_1729.method_1603() * mc.method_22683().method_4486() / mc.method_22683().method_4480();
                  double scaledY = mc.field_1729.method_1604() * mc.method_22683().method_4502() / mc.method_22683().method_4507();

                  try {
                     if (IrcChatMessengerScreen.handleToastClick(scaledX, scaledY)) {
                        ci.cancel();
                     }
                  } catch (LinkageError var16) {
                  }
               }
            }
         }
      }
   }

   @Inject(method = "method_1612", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$cancelLockForTripleAutoSwap(CallbackInfo ci) {
      AutoSwap autoSwap = ModuleManager.INSTANCE.getModule(AutoSwap.class);
      if (autoSwap != null && autoSwap.shouldSuppressCursorLockWhileTripleOverlay()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_1610", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$keepCursorLockedForHiddenAutoSwap(CallbackInfo ci) {
      AutoSwap autoSwap = ModuleManager.INSTANCE.getModule(AutoSwap.class);
      if (autoSwap != null && autoSwap.shouldKeepCursorLockedForHiddenAutoSwap()) {
         ci.cancel();
      }
   }

   @Redirect(method = "method_1606", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_746;method_5872(DD)V"), require = 0)
   private void redirectChangeLookDirection(class_746 player, double cursorDeltaX, double cursorDeltaY) {
      if (!EmotionWheelManager.INSTANCE.isWheelOpen()) {
         Freelook freelook = ModuleManager.INSTANCE.getModule(Freelook.class);
         if (freelook != null && freelook.isEnabled() && Freelook.isActive) {
            float sensitivity = Freelook.speed.getValue().floatValue() * 0.5F;
            float newYaw = freelook.getCameraYaw() + (float)cursorDeltaX * sensitivity;
            float newPitch = freelook.getCameraPitch() + (float)cursorDeltaY * sensitivity;
            newPitch = Math.max(-90.0F, Math.min(90.0F, newPitch));
            freelook.setCameraYaw(newYaw);
            freelook.setCameraPitch(newPitch);
         } else {
            player.method_5872(cursorDeltaX, cursorDeltaY);
         }
      }
   }

   @Inject(method = "method_1598", at = @At("HEAD"), cancellable = true, require = 0)
   private void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (mc != null && mc.method_22683() != null) {
         Karaoke worldLyrics = ModuleManager.INSTANCE.getModule(Karaoke.class);
         if (worldLyrics != null && worldLyrics.handleWorldScroll(vertical)) {
            ci.cancel();
            return;
         }

         FriendScreen friendScreen = ModuleManager.INSTANCE.getModule(FriendScreen.class);
         if (friendScreen != null && friendScreen.handleWorldScroll(vertical)) {
            ci.cancel();
            return;
         }

         double scaledX = mc.field_1729.method_1603() * mc.method_22683().method_4486() / mc.method_22683().method_4480();
         double scaledY = mc.field_1729.method_1604() * mc.method_22683().method_4502() / mc.method_22683().method_4507();
         if (friendScreen != null && friendScreen.handleChatScroll(scaledX, scaledY, vertical)) {
            ci.cancel();
            return;
         }
      }

      Zoom zoom;
      if ((zoom = ModuleManager.INSTANCE.getModule(Zoom.class)) != null && zoom.isZooming() && vertical != 0.0) {
         zoom.adjustZoomByScroll(vertical);
         ci.cancel();
      }
   }
}
