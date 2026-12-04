package com.example.snowvisuals.mixin.client;

import com.example.snowvisuals.module.misc.StreamerMode;
import com.example.snowvisuals.util.language.LanguageManager;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(class_2561.class)
public interface TextMixin {
   @ModifyVariable(method = "method_30163(Ljava/lang/String;)Lnet/minecraft/class_2561;", at = @At("HEAD"), argsOnly = true, require = 0)
   private static String onOf(String string) {
      return LanguageManager.repairIrcMojibake(StreamerMode.getReplacedName(string));
   }

   @ModifyVariable(method = "method_43470(Ljava/lang/String;)Lnet/minecraft/class_5250;", at = @At("HEAD"), argsOnly = true, require = 0)
   private static String onLiteral(String string) {
      return LanguageManager.repairIrcMojibake(StreamerMode.getReplacedName(string));
   }
}
