package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.util.language.LanguageManager;
import net.minecraft.class_327;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(class_327.class)
public abstract class TextRendererMixin {
   @ModifyVariable(
      method = {
            "method_27521(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/class_4597;Lnet/minecraft/class_327$class_6415;II)V",
            "method_1727(Ljava/lang/String;)I"
      },
      at = @At("HEAD"),
      argsOnly = true,
      require = 0
   )
   private String snowvisuals$repairString(String text) {
      return LanguageManager.repairIrcMojibake(text);
   }
}
