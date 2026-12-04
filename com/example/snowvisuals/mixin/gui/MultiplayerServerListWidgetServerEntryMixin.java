package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.mixin.accessor.MultiplayerScreenAccessor;
import com.example.snowvisuals.util.ServerPinHelper;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_12293;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4267;
import net.minecraft.class_500;
import net.minecraft.class_642;
import net.minecraft.class_4267.class_4270;
import net.minecraft.class_4267.class_504;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_4270.class)
public abstract class MultiplayerServerListWidgetServerEntryMixin extends class_504 implements class_12293 {
   @Shadow
   @Final
   private class_500 field_19118;
   @Shadow
   @Final
   private class_642 field_19120;

   @Inject(method = "method_22110", at = @At("HEAD"), cancellable = true)
   private void onSwapEntries(int i, int j, CallbackInfo ci) {
      if (i == 0 || j == 0) {
         ci.cancel();
      }
   }

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true)
   private void onMouseClicked(class_11909 click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      class_4267 widget = ((MultiplayerScreenAccessor)this.field_19118).getServerListWidget();
      if (widget != null) {
         int i = widget.method_25396().indexOf(this);
         int mouseX = (int)click.comp_4798() - this.method_73380();
         int mouseY = (int)click.comp_4799() - this.method_73382();
         if (i == 0 && ServerPinHelper.isPinned(this.field_19120)) {
            if (this.method_76268(mouseX, mouseY, 32)) {
               cir.setReturnValue(true);
            }
         } else if (i == 1 && this.method_76267(mouseX, mouseY, 32)) {
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(method = "method_25404", at = @At("HEAD"), cancellable = true)
   private void onKeyPressed(class_11908 keyInput, CallbackInfoReturnable<Boolean> cir) {
      if (keyInput.method_74239()) {
         class_4267 widget = ((MultiplayerScreenAccessor)this.field_19118).getServerListWidget();
         if (widget == null) {
            return;
         }

         int i = widget.method_25396().indexOf(this);
         if (i == 0 && ServerPinHelper.isPinned(this.field_19120) && keyInput.method_74235()) {
            cir.setReturnValue(true);
         } else if (i == 1 && keyInput.method_74234()) {
            cir.setReturnValue(true);
         }
      }
   }

   @Redirect(
      method = "method_25343",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V")
   )
   private void redirectDrawTexture(class_332 context, RenderPipeline pipeline, class_2960 texture, int x, int y, int width, int height) {
      if (texture != null) {
         String path = texture.method_12832();
         if (path.contains("move_down") && ServerPinHelper.isPinned(this.field_19120)) {
            return;
         }

         class_4267 widget;
         if (path.contains("move_up")
            && (widget = ((MultiplayerScreenAccessor)this.field_19118).getServerListWidget()) != null
            && widget.method_25396().indexOf(this) <= 1) {
            return;
         }
      }

      context.method_52706(pipeline, texture, x, y, width, height);
   }

   @Redirect(method = "method_25343", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4267$class_4270;method_76268(III)Z"))
   private boolean redirectIsTopLeft(class_4270 entry, int mouseX, int mouseY, int size) {
      return ServerPinHelper.isPinned(this.field_19120) ? false : entry.method_76268(mouseX, mouseY, size);
   }

   @Redirect(method = "method_25343", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4267$class_4270;method_76267(III)Z"))
   private boolean redirectIsBottomLeft(class_4270 entry, int mouseX, int mouseY, int size) {
      class_4267 widget = ((MultiplayerScreenAccessor)this.field_19118).getServerListWidget();
      return widget != null && widget.method_25396().indexOf(this) <= 1 ? false : entry.method_76267(mouseX, mouseY, size);
   }
}
