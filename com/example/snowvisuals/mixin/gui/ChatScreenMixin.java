package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.client.gui.hud.HudEditor;
import com.example.snowvisuals.module.misc.ChatHelper;
import com.example.snowvisuals.module.misc.NoCapsLock;
import com.example.snowvisuals.module.render.ViewModel;
import net.minecraft.class_11909;
import net.minecraft.class_342;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_408.class)
public class ChatScreenMixin {
   @Shadow
   private class_342 field_2382;

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true)
   private void snowvisuals$viewModelClick(class_11909 click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      if (HudEditor.handleChatMouseClick(click)) {
         cir.setReturnValue(true);
      } else if (ViewModel.handleEditorClick(click)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "method_25401", at = @At("HEAD"), cancellable = true)
   private void snowvisuals$viewModelScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount, CallbackInfoReturnable<Boolean> cir) {
      if (ViewModel.handleEditorScroll(mouseX, mouseY, verticalAmount)) {
         cir.setReturnValue(true);
      }
   }

   @ModifyVariable(method = "method_44056", at = @At("HEAD"), argsOnly = true, require = 0)
   private String snowvisuals$noCapsChatField(String chatText) {
      return NoCapsLock.normalizeOutgoingChat(ChatHelper.correctCommandLayout(chatText));
   }

   @Inject(method = "method_23945", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$correctCommandWhileTyping(String chatText, CallbackInfo ci) {
      String corrected = ChatHelper.correctCommandLayout(chatText);
      if (corrected != null && !corrected.equals(chatText)) {
         int cursor = this.field_2382.method_1881();
         this.field_2382.method_1852(corrected);
         this.field_2382.method_1883(Math.min(cursor, corrected.length()), false);
         ci.cancel();
      }
   }
}
