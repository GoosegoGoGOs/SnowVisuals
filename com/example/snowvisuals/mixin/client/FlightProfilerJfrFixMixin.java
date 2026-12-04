package com.example.snowvisuals.mixin.client;

import java.util.Optional;
import net.minecraft.class_6611;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_6611.class)
public interface FlightProfilerJfrFixMixin {
   @Redirect(method = "<clinit>", at = @At(value = "INVOKE", target = "Ljava/lang/ModuleLayer;findModule(Ljava/lang/String;)Ljava/util/Optional;"))
   private static Optional<Module> snowvisuals$hideJfr(ModuleLayer layer, String name) {
      return "jdk.jfr".equals(name) ? Optional.empty() : layer.findModule(name);
   }
}
