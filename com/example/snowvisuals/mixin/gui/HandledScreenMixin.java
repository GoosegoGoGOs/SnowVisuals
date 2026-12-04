package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.compat.Inputs;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.InventoryManager;
import com.example.snowvisuals.module.player.AutoSwap;
import com.example.snowvisuals.module.player.ItemScroller;
import com.example.snowvisuals.module.render.Cooldowns;
import com.example.snowvisuals.module.render.GuiCustomized;
import com.example.snowvisuals.module.render.ItemHelper;
import com.example.snowvisuals.module.render.PotionHighlight;
import com.example.snowvisuals.module.render.ShulkerPreview;
import com.example.snowvisuals.util.render.RenderUtil;
import com.example.snowvisuals.util.render.gui.GifOption;
import com.example.snowvisuals.util.render.gui.Gifs;
import net.minecraft.class_10799;
import net.minecraft.class_11909;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_465;
import net.minecraft.class_490;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_465.class)
public abstract class HandledScreenMixin {
   @Shadow
   protected int field_2776;
   @Shadow
   protected int field_2800;
   @Shadow
   protected int field_2792;
   @Shadow
   protected int field_2779;
   @Shadow
   @Nullable
   protected class_1735 field_2787;
   @Shadow
   protected class_1703 field_2797;

   @Inject(method = "method_25394", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$hideAutoSwapInventoryRender(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (this instanceof class_490) {
         AutoSwap autoSwap = ModuleManager.INSTANCE.getModule(AutoSwap.class);
         if (autoSwap != null && autoSwap.shouldHideAutoSwapInventoryScreen()) {
            ci.cancel();
         }
      }
   }

   @Inject(
      method = "method_25394",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_465;method_2389(Lnet/minecraft/class_332;FII)V", shift = Shift.AFTER),
      require = 0
   )
   private void snowvisuals$drawCustomContainerBackground(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (!(this instanceof class_490) && GuiCustomized.allContainers.getValue()) {
         GuiCustomized module = ModuleManager.INSTANCE.getModule(GuiCustomized.class);
         GifOption current = Gifs.current();
         if (module != null && module.isEnabled() && current != null) {
            class_2960 frame = current.frameAt((long)(System.currentTimeMillis() * GuiCustomized.speed.getValue()));
            if (frame != null) {
               float opacity = GuiCustomized.opacity.getValue().floatValue();
               RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, opacity);
               context.method_25302(
                  class_10799.field_56883,
                  frame,
                  this.field_2776,
                  this.field_2800,
                  0.0F,
                  0.0F,
                  this.field_2792,
                  this.field_2779,
                  current.frameW,
                  current.frameH,
                  current.frameW,
                  current.frameH
               );
               RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }
   }

   @Inject(method = "method_25394", at = @At("TAIL"), require = 0)
   private void onRender(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (ItemScroller.isDragging()) {
         if (!Inputs.hasShiftDown()) {
            ItemScroller.stopDrag();
         } else if (this.field_2787 != null) {
            ItemScroller.onDragOver(this.field_2787, this.field_2797);
         }
      }

      ShulkerPreview shulkerPreview;
      if ((shulkerPreview = ModuleManager.INSTANCE.getModule(ShulkerPreview.class)) != null
         && shulkerPreview.isEnabled()
         && this.field_2787 != null
         && this.field_2787.method_7681()
         && shulkerPreview.shouldPreview()) {
         ShulkerPreview.renderPreview(context, this.field_2787.method_7677(), mouseX, mouseY);
      }

      if (this instanceof class_490) {
         InventoryManager.renderInventoryOverlay(context, mouseX, mouseY, this.field_2776, this.field_2800, this.field_2792);
      }
   }

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, require = 0)
   private void onMouseClicked(class_11909 click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      double mouseX = click.comp_4798();
      double mouseY = click.comp_4799();
      int button = click.method_74245();
      AutoSwap autoSwap = ModuleManager.INSTANCE.getModule(AutoSwap.class);
      if (autoSwap != null && autoSwap.tryConsumeTriplePickClick((class_465<?>)this, mouseX, mouseY, button)) {
         cir.setReturnValue(true);
      } else if (this instanceof class_490
         && InventoryManager.mouseClickedInventoryOverlay(mouseX, mouseY, button, this.field_2776, this.field_2800, this.field_2792)) {
         cir.setReturnValue(true);
      } else {
         ItemScroller scroller;
         if (button == 0 && Inputs.hasShiftDown() && (scroller = ModuleManager.INSTANCE.getModule(ItemScroller.class)) != null && scroller.isEnabled()) {
            ItemScroller.startDrag(this.field_2787);
         }
      }
   }

   @Inject(method = "method_25401", at = @At("HEAD"), cancellable = true, require = 0)
   private void snowvisuals$inventoryManagerScroll(
      double mouseX, double mouseY, double horizontalAmount, double verticalAmount, CallbackInfoReturnable<Boolean> cir
   ) {
      if (this instanceof class_490
         && InventoryManager.mouseScrolledInventoryOverlay(mouseX, mouseY, verticalAmount, this.field_2776, this.field_2800, this.field_2792)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "method_25406", at = @At("HEAD"), cancellable = true, require = 0)
   private void onMouseReleased(class_11909 click, CallbackInfoReturnable<Boolean> cir) {
      int button = click.method_74245();
      if (button == 0 && ItemScroller.isDragging()) {
         ItemScroller.stopDrag();
      }
   }

   @Inject(method = "method_25403", at = @At("HEAD"), cancellable = true, require = 0)
   private void onMouseDragged(class_11909 click, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
      int button = click.method_74245();
      if (button == 0 && ItemScroller.isDragging() && Inputs.hasShiftDown() && this.field_2787 != null) {
         ItemScroller.onDragOver(this.field_2787, this.field_2797);
      }
   }

   @Inject(method = "method_2385", at = @At("HEAD"), require = 0)
   private void onDrawSlot(class_332 context, class_1735 slot, int mouseX, int mouseY, CallbackInfo ci) {
      GuiCustomized guiCustom = ModuleManager.INSTANCE.getModule(GuiCustomized.class);
      if (guiCustom != null && guiCustom.isEnabled() && GuiCustomized.darkSlots.getValue()) {
         RenderUtil.drawRoundedRect(context, slot.field_7873 - 1.0F, slot.field_7872 - 1.0F, 18.0F, 18.0F, 2.5F, 1140850688);
      }

      int color;
      class_1799 stack;
      ItemHelper itemHelper;
      if ((itemHelper = ModuleManager.INSTANCE.getModule(ItemHelper.class)) != null
         && itemHelper.isEnabled()
         && !(stack = slot.method_7677()).method_7960()
         && (color = itemHelper.getColor(stack.method_7909())) != -1) {
         float radius = itemHelper.isCircleShape() ? 4.0F : 0.0F;
         RenderUtil.drawRoundedRect(context, slot.field_7873, slot.field_7872, 16.0F, 16.0F, radius, color);
      }

      PotionHighlight.renderSlotHighlight(context, slot);
   }

   @Inject(method = "method_2385", at = @At("TAIL"), require = 0)
   private void snowvisuals$renderInventoryCooldown(class_332 context, class_1735 slot, int mouseX, int mouseY, CallbackInfo ci) {
      Cooldowns.renderInventoryCooldown(context, slot.method_7677(), slot.field_7873, slot.field_7872);
   }

   @Inject(method = "method_2380", at = @At("HEAD"), cancellable = true, require = 0)
   private void onDrawMouseoverTooltip(class_332 context, int x, int y, CallbackInfo ci) {
      if (this.field_2787 != null && this.field_2787.method_7681()) {
         class_1799 stack = this.field_2787.method_7677();
         ShulkerPreview module = ModuleManager.INSTANCE.getModule(ShulkerPreview.class);
         if (module != null && module.isEnabled() && module.shouldPreview() && ShulkerPreview.isPreviewableShulker(stack)) {
            ci.cancel();
         }
      }
   }
}
