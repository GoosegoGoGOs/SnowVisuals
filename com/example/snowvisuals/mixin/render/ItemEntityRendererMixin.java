package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.ItemHelper;
import com.example.snowvisuals.module.render.ItemPhysic;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_10039;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1542;
import net.minecraft.class_1792;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_916;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_916.class)
public class ItemEntityRendererMixin {
   @Unique
   private final Map<class_10039, class_1792> snowvisuals$itemsByRenderState = new WeakHashMap<>();
   @Unique
   private boolean scalePushed = false;
   @Unique
   private boolean itemPhysicPushed = false;

   @Inject(method = "method_62470", at = @At("TAIL"), require = 0)
   private void onUpdateRenderState(class_1542 entity, class_10039 state, float tickDelta, CallbackInfo ci) {
      this.snowvisuals$itemsByRenderState.put(state, entity.method_6983().method_7909());
   }

   @Redirect(method = "method_3996", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_3532;sin(F)F"), require = 0)
   private float onItemBobbing(float value) {
      ItemPhysic physic = ModuleManager.INSTANCE.getModule(ItemPhysic.class);
      return physic != null && physic.isEnabled() ? 0.0F : (float)Math.sin(value);
   }

   @Redirect(method = "method_3996", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_7833;rotation(F)Lorg/joml/Quaternionf;"), require = 0)
   private Quaternionf onItemSpin(class_7833 axis, float angle) {
      ItemPhysic physic = ModuleManager.INSTANCE.getModule(ItemPhysic.class);
      return physic != null && physic.isEnabled() ? new Quaternionf() : axis.rotation(angle);
   }

   @Inject(method = "method_3996", at = @At("HEAD"), require = 0)
   private void onRenderHead(class_10039 state, class_4587 matrices, class_11659 queue, class_12075 camera, CallbackInfo ci) {
      this.itemPhysicPushed = false;
      ItemPhysic physic = ModuleManager.INSTANCE.getModule(ItemPhysic.class);
      if (physic != null && physic.isEnabled()) {
         matrices.method_22903();
         matrices.method_22907(class_7833.field_40714.rotationDegrees(90.0F));
         this.itemPhysicPushed = true;
      }

      this.scalePushed = false;
      class_1792 renderItem = this.snowvisuals$itemsByRenderState.get(state);
      float scale;
      ItemHelper helper;
      if (renderItem != null
         && (helper = ModuleManager.INSTANCE.getModule(ItemHelper.class)) != null
         && helper.isEnabled()
         && (scale = helper.getScale(renderItem)) != 1.0F) {
         matrices.method_22903();
         matrices.method_22905(scale, scale, scale);
         this.scalePushed = true;
      }
   }

   @Inject(method = "method_3996", at = @At("TAIL"), require = 0)
   private void onRenderTail(class_10039 state, class_4587 matrices, class_11659 queue, class_12075 camera, CallbackInfo ci) {
      if (this.scalePushed) {
         matrices.method_22909();
         this.scalePushed = false;
      }

      if (this.itemPhysicPushed) {
         matrices.method_22909();
         this.itemPhysicPushed = false;
      }
   }
}
