package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.FakePlayer;
import com.example.snowvisuals.module.misc.Xeaklt;
import com.example.snowvisuals.module.render.FrameESP;
import com.example.snowvisuals.module.render.HitCounter;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_745;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_310.class)
public abstract class MixinMinecraftClient {
   @Shadow
   public class_1297 field_1692;

   @Shadow
   public abstract boolean method_1536();

   @Inject(method = "method_27022", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$frameEspOutline(class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
      if (FrameESP.shouldOutline(entity)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "method_1536", at = @At("HEAD"), require = 0)
   private void onDoAttack(CallbackInfoReturnable<Boolean> cir) {
      FakePlayer fakePlayerModule;
      if (this.field_1692 != null
         && this.field_1692 instanceof class_745
         && (fakePlayerModule = ModuleManager.INSTANCE.getModule(FakePlayer.class)) != null
         && fakePlayerModule.isEnabled()
         && fakePlayerModule.getFakePlayer() == this.field_1692) {
         ((class_1309)this.field_1692).method_5879(0.0F);
         Xeaklt clientSounds = ModuleManager.INSTANCE.getModule(Xeaklt.class);
         if (clientSounds != null && clientSounds.isEnabled()) {
            clientSounds.onAttackEntity(class_310.method_1551().field_1724, this.field_1692);
         }
      }

      HitCounter hitCounter;
      if ((hitCounter = ModuleManager.INSTANCE.getModule(HitCounter.class)) != null) {
         hitCounter.onLocalAttackSwing();
      }
   }

   @Inject(method = "method_24287", at = @At("RETURN"), cancellable = true, require = 0)
   private void onGetWindowTitle(CallbackInfoReturnable<String> cir) {
      cir.setReturnValue("SnowVisuals");
   }
}
