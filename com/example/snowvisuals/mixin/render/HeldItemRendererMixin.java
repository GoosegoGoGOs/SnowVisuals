package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.mixin.accessor.HeldItemRendererAccessor;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.ChangeHand;
import com.example.snowvisuals.module.render.CustomModels;
import com.example.snowvisuals.module.render.SwingAnimation;
import com.example.snowvisuals.module.render.ViewModel;
import com.example.snowvisuals.util.render.HandFxPipeline;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_759;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_759.class)
public class HeldItemRendererMixin {
   @Unique
   private boolean snowvisuals$patrickArmTransform;
   @Unique
   private boolean snowvisuals$patrickHoldingArmTransform;

   @Inject(
      method = "method_22976(FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_746;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_759;method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
         ordinal = 0,
         shift = Shift.AFTER
      ),
      require = 0
   )
   private void snowvisuals$captureMainHandSplit(float tickProgress, class_4587 matrices, class_11659 queue, class_746 player, int light, CallbackInfo ci) {
      if (HandFxPipeline.isCaptureArmed()) {
         class_310 client = class_310.method_1551();
         client.field_1773.method_72911().method_73002();
         client.method_22940().method_23000().method_22993();
         HandFxPipeline.captureMainHandSplit();
      }
   }

   @ModifyVariable(method = "method_3228", at = @At("STORE"), ordinal = 0, require = 0)
   private class_1306 snowvisuals$swapRenderedArm(class_1306 arm) {
      ChangeHand module = ModuleManager.INSTANCE.getModule(ChangeHand.class);
      return module != null && module.isVisuallySwapped() ? arm.method_5928() : arm;
   }

   @Redirect(
      method = "method_3228",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_759;method_65816(FLnet/minecraft/class_4587;ILnet/minecraft/class_1306;)V", ordinal = 2),
      require = 0
   )
   private void snowvisuals$redirectSwingArm(class_759 instance, float swingProgress, class_4587 matrices, int armX, class_1306 arm) {
      if (ViewModel.isEditorSessionActive()) {
         ((HeldItemRendererAccessor)instance).invokeSwingArm(0.0F, matrices, armX, arm);
      } else {
         class_310 mc = class_310.method_1551();
         boolean mainHand = mc.field_1724 != null && arm == mc.field_1724.method_6068();
         SwingAnimation module = ModuleManager.INSTANCE.getModule(SwingAnimation.class);
         if (mainHand && module != null && module.isEnabled()) {
            SwingAnimation.applyAnimation(matrices, class_1268.field_5808, swingProgress);
         } else {
            ((HeldItemRendererAccessor)instance).invokeSwingArm(swingProgress, matrices, armX, arm);
         }
      }
   }

   @Inject(
      method = "method_3233(Lnet/minecraft/class_1309;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
      at = @At("HEAD"),
      require = 0
   )
   private void snowvisuals$applyViewModel(
      class_1309 entity, class_1799 stack, class_811 renderMode, class_4587 matrices, class_11659 queue, int light, CallbackInfo ci
   ) {
      ViewModel viewModel = ModuleManager.INSTANCE.getModule(ViewModel.class);
      if (viewModel != null && viewModel.isEnabled()) {
         if (renderMode == class_811.field_4322) {
            matrices.method_22904(ViewModel.renderedX(true), ViewModel.renderedY(true), ViewModel.renderedZ(true));
            float s = ViewModel.renderedScale(true);
            matrices.method_22905(s, s, s);
         } else if (renderMode == class_811.field_4321) {
            matrices.method_22904(ViewModel.renderedX(false), ViewModel.renderedY(false), ViewModel.renderedZ(false));
            float s = ViewModel.renderedScale(false);
            matrices.method_22905(s, s, s);
         }
      }
   }

   @Inject(method = "method_3216(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_1306;)V", at = @At("HEAD"), require = 0)
   private void snowvisuals$patrickArmHead(class_4587 matrices, class_11659 queue, int light, class_1306 arm, CallbackInfo ci) {
      this.snowvisuals$patrickArmTransform = false;
      if (CustomModels.shouldUsePatrickFirstPersonHands()) {
         float side = arm == class_1306.field_6183 ? 1.0F : -1.0F;
         matrices.method_22903();
         matrices.method_46416(side * 0.015F, -0.015F, -0.035F);
         matrices.method_22907(class_7833.field_40718.rotationDegrees(side * 2.5F));
         matrices.method_22905(1.13F, 1.13F, 1.13F);
         this.snowvisuals$patrickArmTransform = true;
      }
   }

   @Inject(method = "method_3216(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_1306;)V", at = @At("RETURN"), require = 0)
   private void snowvisuals$patrickArmReturn(class_4587 matrices, class_11659 queue, int light, class_1306 arm, CallbackInfo ci) {
      if (this.snowvisuals$patrickArmTransform) {
         matrices.method_22909();
         this.snowvisuals$patrickArmTransform = false;
      }
   }

   @Inject(method = "method_3219(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;IFFLnet/minecraft/class_1306;)V", at = @At("HEAD"), require = 0)
   private void snowvisuals$patrickHoldingArmHead(
      class_4587 matrices, class_11659 queue, int light, float equipProgress, float swingProgress, class_1306 arm, CallbackInfo ci
   ) {
      this.snowvisuals$patrickHoldingArmTransform = false;
      if (CustomModels.shouldUsePatrickFirstPersonHands()) {
         float side = arm == class_1306.field_6183 ? 1.0F : -1.0F;
         matrices.method_22903();
         matrices.method_46416(side * 0.02F, -0.02F, -0.045F);
         matrices.method_22907(class_7833.field_40718.rotationDegrees(side * 2.0F));
         matrices.method_22905(1.14F, 1.14F, 1.14F);
         this.snowvisuals$patrickHoldingArmTransform = true;
      }
   }

   @Inject(method = "method_3219(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;IFFLnet/minecraft/class_1306;)V", at = @At("RETURN"), require = 0)
   private void snowvisuals$patrickHoldingArmReturn(
      class_4587 matrices, class_11659 queue, int light, float equipProgress, float swingProgress, class_1306 arm, CallbackInfo ci
   ) {
      if (this.snowvisuals$patrickHoldingArmTransform) {
         matrices.method_22909();
         this.snowvisuals$patrickHoldingArmTransform = false;
      }
   }
}
