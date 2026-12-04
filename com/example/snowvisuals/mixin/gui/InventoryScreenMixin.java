package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.GuiCustomized;
import com.example.snowvisuals.util.render.RenderUtil;
import com.example.snowvisuals.util.render.gui.GifOption;
import com.example.snowvisuals.util.render.gui.Gifs;
import net.minecraft.class_10799;
import net.minecraft.class_1661;
import net.minecraft.class_1723;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_465;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_490.class)
public abstract class InventoryScreenMixin extends class_465<class_1723> {
   private static final class_2960 OVERLAY = class_2960.method_60655("snowvisuals", "textures/gui/inventory_overlay.png");

   public InventoryScreenMixin(class_1723 handler, class_1661 inventory, class_2561 title) {
      super(handler, inventory, title);
   }

   @Inject(
      method = "method_2389",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_332;method_25290(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIFFIIII)V",
         shift = Shift.AFTER
      ),
      require = 0
   )
   private void snowvisuals$onDrawBackground(class_332 context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
      GuiCustomized mod = ModuleManager.INSTANCE.getModule(GuiCustomized.class);
      if (mod != null && mod.isEnabled()) {
         GifOption cur = Gifs.current();
         if (cur != null) {
            long animationTime = (long)(System.currentTimeMillis() * GuiCustomized.speed.getValue());
            class_2960 frame = cur.frameAt(animationTime);
            if (frame != null) {
               int x = this.field_2776;
               int y = this.field_2800;
               float opacity = GuiCustomized.opacity.getValue().floatValue();
               RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, opacity);
               context.method_25302(class_10799.field_56883, frame, x, y, 0.0F, 0.0F, 176, 166, cur.frameW, cur.frameH, cur.frameW, cur.frameH);
               RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               context.method_25290(class_10799.field_56883, OVERLAY, x, y, 0.0F, 0.0F, 176, 166, 176, 166);
            }
         }
      }
   }
}
