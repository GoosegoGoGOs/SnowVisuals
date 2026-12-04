package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.HitColor;
import com.example.snowvisuals.util.render.HitColorRenderLayers;
import net.minecraft.class_10197;
import net.minecraft.class_1058;
import net.minecraft.class_11785;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_11683.class_11792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_10197.class)
public class EquipmentRendererMixin {
   private static final String RENDER = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V";
   private static final String SUBMIT = "Lnet/minecraft/client/render/command/RenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/texture/Sprite;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V";

   @Redirect(
      method = "method_64078(Lnet/minecraft/class_10186$class_10190;Lnet/minecraft/class_5321;Lnet/minecraft/class_3879;Ljava/lang/Object;Lnet/minecraft/class_1799;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_2960;II)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_12249;method_75966(Lnet/minecraft/class_2960;)Lnet/minecraft/class_1921;"),
      require = 0
   )
   private class_1921 snowvisuals$hitColorArmorLayer(class_2960 texture) {
      if (!HitColor.armorTintActive) {
         return class_12249.method_75966(texture);
      } else {
         return HitColor.isFullPaintMode() ? HitColorRenderLayers.full(texture) : HitColorRenderLayers.tint(texture);
      }
   }

   @Redirect(
      method = "method_64078(Lnet/minecraft/class_10186$class_10190;Lnet/minecraft/class_5321;Lnet/minecraft/class_3879;Ljava/lang/Object;Lnet/minecraft/class_1799;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_2960;II)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_11785;method_73490(Lnet/minecraft/class_3879;Ljava/lang/Object;Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;IIILnet/minecraft/class_1058;ILnet/minecraft/class_11683$class_11792;)V"
      ),
      require = 0
   )
   private void snowvisuals$renderHitColoredArmor(
      class_11785 queue,
      class_3879 model,
      Object state,
      class_4587 matrices,
      class_1921 layer,
      int light,
      int overlay,
      int color,
      class_1058 sprite,
      int outlineColor,
      class_11792 crumblingOverlay
   ) {
      if (!HitColor.armorTintActive) {
         queue.method_73490(model, state, matrices, layer, light, overlay, color, sprite, outlineColor, crumblingOverlay);
      } else {
         queue.method_73490(model, state, matrices, layer, light, overlay, HitColor.armorTintColorValue, sprite, outlineColor, crumblingOverlay);
      }
   }
}
