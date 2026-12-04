package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.NameTag;
import com.example.snowvisuals.module.render.NoRender;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_897.class)
public class EntityRendererMixin<T extends class_1297> {
   @Inject(method = "method_3921", at = @At("HEAD"), cancellable = true, require = 0)
   private void onHasLabel(T entity, double squaredDistanceToCamera, CallbackInfoReturnable<Boolean> cir) {
      if (ModuleManager.INSTANCE != null) {
         NoRender noRender = ModuleManager.INSTANCE.getModule(NoRender.class);
         if (noRender != null && noRender.isEnabled() && NoRender.nameTags.getValue()) {
            cir.setReturnValue(false);
         } else {
            class_310 mc = class_310.method_1551();
            NameTag nameTag;
            if (entity == mc.field_1724
               && (nameTag = ModuleManager.INSTANCE.getModule(NameTag.class)) != null
               && nameTag.isEnabled()
               && !mc.field_1690.method_31044().method_31034()) {
               cir.setReturnValue(true);
            }
         }
      }
   }
}
