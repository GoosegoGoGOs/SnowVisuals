package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.util.ServerPinHelper;
import net.minecraft.class_2561;
import net.minecraft.class_4185;
import net.minecraft.class_4267;
import net.minecraft.class_437;
import net.minecraft.class_500;
import net.minecraft.class_4267.class_4270;
import net.minecraft.class_4267.class_504;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_500.class)
public abstract class MultiplayerScreenMixin extends class_437 {
   @Shadow
   private class_4185 field_3041;
   @Shadow
   private class_4185 field_3047;
   @Shadow
   protected class_4267 field_3043;

   protected MultiplayerScreenMixin(class_2561 title) {
      super(title);
   }

   @Inject(method = "method_20121", at = @At("RETURN"))
   private void onUpdateButtonActivationStates(CallbackInfo ci) {
      class_4270 serverEntry;
      class_504 entry;
      if (this.field_3043 != null
         && (entry = (class_504)this.field_3043.method_25334()) instanceof class_4270
         && ServerPinHelper.isPinned((serverEntry = (class_4270)entry).method_20133())) {
         if (this.field_3041 != null) {
            this.field_3041.field_22763 = false;
         }

         if (this.field_3047 != null) {
            this.field_3047.field_22763 = false;
         }
      }
   }

   @Inject(method = "method_20378", at = @At("HEAD"), cancellable = true)
   private void onEditEntry(boolean confirmed, CallbackInfo ci) {
      class_4270 serverEntry;
      class_504 entry;
      if (this.field_3043 != null
         && (entry = (class_504)this.field_3043.method_25334()) instanceof class_4270
         && ServerPinHelper.isPinned((serverEntry = (class_4270)entry).method_20133())) {
         ci.cancel();
      }
   }

   @Inject(method = "method_20377", at = @At("HEAD"), cancellable = true)
   private void onRemoveEntry(boolean confirmed, CallbackInfo ci) {
      class_4270 serverEntry;
      class_504 entry;
      if (this.field_3043 != null
         && (entry = (class_504)this.field_3043.method_25334()) instanceof class_4270
         && ServerPinHelper.isPinned((serverEntry = (class_4270)entry).method_20133())) {
         ci.cancel();
      }
   }
}
