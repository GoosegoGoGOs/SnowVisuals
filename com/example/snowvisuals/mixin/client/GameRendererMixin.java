package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.compat.ProjectionHolder;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.AspectRatio;
import com.example.snowvisuals.module.render.CustomHand;
import com.example.snowvisuals.module.render.FriendScreen;
import com.example.snowvisuals.module.render.NoRender;
import com.example.snowvisuals.module.render.ViewModel;
import com.example.snowvisuals.module.render.Zoom;
import com.example.snowvisuals.util.render.HandFxPipeline;
import com.example.snowvisuals.util.render.HandsFlamePipeline;
import com.example.snowvisuals.util.render.MirageGlassPipeline;
import net.minecraft.class_11228;
import net.minecraft.class_11246;
import net.minecraft.class_11684;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4599;
import net.minecraft.class_757;
import net.minecraft.class_758;
import net.minecraft.class_9779;
import net.minecraft.class_758.class_4596;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_757.class)
public class GameRendererMixin {
   @Shadow
   @Final
   private class_11228 field_59965;
   @Shadow
   @Final
   private class_11246 field_59966;
   @Shadow
   @Final
   private class_758 field_60793;
   @Shadow
   @Final
   private class_11684 field_61734;
   @Shadow
   @Final
   private class_4599 field_20948;

   @Inject(method = "method_3192", at = @At("HEAD"), require = 0)
   private void snowvisuals$beginStableGlassFrame(class_9779 tickCounter, boolean tick, CallbackInfo ci) {
      MirageGlassPipeline.beginRenderFrame();
   }

   @Inject(method = "method_3188", at = @At("RETURN"), require = 0)
   private void snowvisuals$captureFriendScreenWorldView(class_9779 tickCounter, CallbackInfo ci) {
      try {
         FriendScreen friendScreen = ModuleManager.INSTANCE.getModule(FriendScreen.class);
         if (friendScreen != null && friendScreen.isEnabled()) {
            friendScreen.captureWorldView();
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(method = "method_3192", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_11228;method_70879()V", shift = Shift.AFTER), require = 0)
   private void snowvisuals$captureFriendScreenAfterGuiFlush(class_9779 tickCounter, boolean tick, CallbackInfo ci) {
      try {
         FriendScreen friendScreen = ModuleManager.INSTANCE.getModule(FriendScreen.class);
         if (friendScreen == null || !friendScreen.isEnabled()) {
            return;
         }

         this.field_59966.method_70926();
         class_310 client = class_310.method_1551();
         class_332 friendContext = new class_332(
            client, this.field_59966, (int)client.field_1729.method_68879(client.method_22683()), (int)client.field_1729.method_68883(client.method_22683())
         );
         friendScreen.renderAfterVanillaHud(friendContext);
         this.field_59965.method_70890(this.field_60793.method_71109(class_4596.field_60101));
         this.field_59965.method_70879();
         friendScreen.captureHudView();
      } catch (Throwable var7) {
      }
   }

   @Inject(method = "method_3188", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4597$class_4598;method_22993()V", shift = Shift.AFTER))
   private void snowvisuals$afterFirstPersonFlush(class_9779 tickCounter, CallbackInfo ci) {
      HandsFlamePipeline.captureAfterHands();
      HandsFlamePipeline.renderReadyHandsFlame();
      HandFxPipeline.renderPendingCustomHandEffects();
   }

   @Inject(
      method = "method_3188",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_757;method_3172(FZLorg/joml/Matrix4f;)V", shift = Shift.AFTER),
      require = 0
   )
   private void snowvisuals$captureIsolatedFirstPersonItems(class_9779 tickCounter, CallbackInfo ci) {
      if (HandFxPipeline.isCaptureArmed()) {
         this.field_61734.method_73002();
         this.field_20948.method_23000().method_22993();
         HandFxPipeline.captureAfter();
      }
   }

   @Inject(method = "method_74751", at = @At("RETURN"), require = 0)
   private void snowvisuals$captureProjection(float f, CallbackInfoReturnable<Matrix4f> cir) {
      try {
         Matrix4f m = (Matrix4f)cir.getReturnValue();
         if (m != null) {
            ProjectionHolder.lastProjectionMatrix = new Matrix4f(m);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(method = "method_3172", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4597$class_4598;method_22993()V", shift = Shift.AFTER))
   private void snowvisuals$prepareHandCaptures(float tickProgress, boolean sleeping, Matrix4f positionMatrix, CallbackInfo ci) {
      CustomHand module = ModuleManager.INSTANCE.getModule(CustomHand.class);
      boolean customHandEffect = module != null && module.isEnabled() && (CustomHand.blur.getValue() || CustomHand.itemOutline.getValue());
      if (customHandEffect || ViewModel.isEditorSessionActive()) {
         HandFxPipeline.captureBefore();
      }

      if (module != null && module.isEnabled() && module.flameActive()) {
         module.syncFlame();
         HandsFlamePipeline.captureBeforeHandRender();
         HandsFlamePipeline.renderCapturedHandsFlame();
      }
   }

   @Inject(method = "method_3196", at = @At("RETURN"), cancellable = true, require = 0)
   private void onGetFov(class_4184 camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
      try {
         if (ModuleManager.INSTANCE == null) {
            return;
         }

         Zoom zoom = ModuleManager.INSTANCE.getModule(Zoom.class);
         if (zoom == null || !zoom.isEnabled()) {
            return;
         }

         float vanilla = (Float)cir.getReturnValue();
         float z = zoom.getSmoothedFov(vanilla);
         if (z > 0.0F && z < 180.0F) {
            cir.setReturnValue(z);
         }
      } catch (Throwable var8) {
      }
   }

   @Inject(method = "method_3189", at = @At("HEAD"), cancellable = true, require = 0)
   private void onShowFloatingItem(class_1799 floatingItem, CallbackInfo ci) {
      NoRender noRender;
      if (ModuleManager.INSTANCE != null
         && (noRender = ModuleManager.INSTANCE.getModule(NoRender.class)) != null
         && noRender.isEnabled()
         && NoRender.totemAnimation.getValue()
         && floatingItem.method_7909() == class_1802.field_8288) {
         ci.cancel();
      }
   }

   @Inject(method = "method_3186", at = @At("HEAD"), cancellable = true, require = 0)
   private void onBobView(class_4587 matrices, float tickDelta, CallbackInfo ci) {
      try {
         NoRender noRender;
         if (ModuleManager.INSTANCE != null
            && (noRender = ModuleManager.INSTANCE.getModule(NoRender.class)) != null
            && noRender.isEnabled()
            && NoRender.hurtCam.getValue()) {
            ci.cancel();
         }
      } catch (Throwable var5) {
      }
   }

   @Inject(method = "method_3198", at = @At("HEAD"), cancellable = true, require = 0)
   private void onTiltViewWhenHurt(class_4587 matrices, float tickDelta, CallbackInfo ci) {
      try {
         if (ModuleManager.INSTANCE != null) {
            float ratio;
            if (ModuleManager.INSTANCE.getModule(AspectRatio.class) != null
               && ModuleManager.INSTANCE.getModule(AspectRatio.class).isEnabled()
               && (ratio = AspectRatio.getAspectRatio()) != -1.0F) {
               float currentRatio = (float)class_310.method_1551().method_22683().method_4489() / class_310.method_1551().method_22683().method_4506();
               float scale = currentRatio / ratio;
               matrices.method_22905(scale, 1.0F, 1.0F);
            }

            NoRender noRender;
            if ((noRender = ModuleManager.INSTANCE.getModule(NoRender.class)) != null && noRender.isEnabled() && NoRender.hurtCam.getValue()) {
               ci.cancel();
            }
         }
      } catch (Throwable var7) {
      }
   }
}
