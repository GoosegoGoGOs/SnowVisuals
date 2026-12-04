package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.module.misc.ServerPackUnlocker;
import com.google.common.hash.HashCode;
import java.net.URL;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.class_9039;
import net.minecraft.class_9044;
import net.minecraft.class_9039.class_9040;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_9044.class)
public class ServerResourcePackManagerMixin {
   @Shadow
   @Final
   class_9039 field_47630;

   @Inject(method = "method_55558(Ljava/util/UUID;Ljava/net/URL;Lcom/google/common/hash/HashCode;)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$blockRemoteServerPack(UUID id, URL url, HashCode hashCode, CallbackInfo ci) {
      if (ServerPackUnlocker.shouldBlockServerPacks()) {
         this.field_47630.method_55619(id, class_9040.field_47623);
         ci.cancel();
      }
   }

   @Inject(method = "method_55559(Ljava/util/UUID;Ljava/nio/file/Path;)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$blockLocalServerPack(UUID id, Path path, CallbackInfo ci) {
      if (ServerPackUnlocker.shouldBlockServerPacks()) {
         this.field_47630.method_55619(id, class_9040.field_47623);
         ci.cancel();
      }
   }
}
