package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.util.ServerPinHelper;
import java.util.List;
import net.minecraft.class_641;
import net.minecraft.class_642;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_641.class)
public abstract class ServerListMixin {
   @Shadow
   @Final
   private List<class_642> field_3749;

   @Inject(method = "method_2981", at = @At("RETURN"))
   private void onLoadFile(CallbackInfo ci) {
      if (this.field_3749 != null) {
         this.field_3749.removeIf(ServerPinHelper::isPinned);
         this.field_3749.add(0, ServerPinHelper.createPinnedServer());
      }
   }

   @Inject(method = "method_2985", at = @At("HEAD"), cancellable = true)
   private void onSwapEntries(int index1, int index2, CallbackInfo ci) {
      if (index1 == 0 || index2 == 0) {
         ci.cancel();
      }
   }

   @Inject(method = "method_2983", at = @At("HEAD"), cancellable = true)
   private void onRemove(class_642 serverInfo, CallbackInfo ci) {
      if (ServerPinHelper.isPinned(serverInfo)) {
         ci.cancel();
      }
   }

   @Inject(method = "method_2980", at = @At("HEAD"), cancellable = true)
   private void onSet(int index, class_642 serverInfo, CallbackInfo ci) {
      if (index == 0 && !ServerPinHelper.isPinned(serverInfo)) {
         ci.cancel();
      }
   }
}
