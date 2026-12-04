package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.misc.CustomSword;
import com.example.snowvisuals.module.misc.HWHelper;
import net.minecraft.class_10442;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(class_10442.class)
public abstract class ItemModelResolverMixin {
   @ModifyVariable(method = "method_65597", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
   private class_1799 snowvisuals$customSwordLiving(class_1799 stack) {
      return applyVisuals(stack);
   }

   @ModifyVariable(method = "method_65595", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
   private class_1799 snowvisuals$customSwordNonLiving(class_1799 stack) {
      return applyVisuals(stack);
   }

   @ModifyVariable(method = "method_65598", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
   private class_1799 snowvisuals$customSwordClearAndUpdate(class_1799 stack) {
      return applyVisuals(stack);
   }

   @ModifyVariable(method = "method_65596", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
   private class_1799 snowvisuals$customSwordUpdate(class_1799 stack) {
      return applyVisuals(stack);
   }

   private static class_1799 applyVisuals(class_1799 stack) {
      class_1799 result = CustomSword.INSTANCE == null ? stack : CustomSword.INSTANCE.getRenderStack(stack);
      return HWHelper.INSTANCE == null ? result : HWHelper.INSTANCE.applyTalismanVisual(result);
   }
}
