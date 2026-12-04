package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.client.gui.font.icon.IconTtfBridge;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.AnarchyFinder;
import net.minecraft.class_10799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_465.class)
public abstract class AnarchyFinderHandledScreenMixin extends class_437 {
   @Unique
   private static final class_2960 SEARCH_ICON = class_2960.method_60655("snowvisuals", "textures/search.png");
   @Shadow
   protected int field_2776;
   @Shadow
   protected int field_2800;
   @Shadow
   protected int field_2792;
   @Unique
   private class_4185 anarchyFinderModeButton;
   @Unique
   private class_4185 anarchyFinderConnectLeftButton;
   @Unique
   private class_4185 anarchyFinderConnectButton;

   protected AnarchyFinderHandledScreenMixin(class_2561 title) {
      super(title);
   }

   @Inject(method = "method_25394", at = @At("HEAD"), require = 0)
   private void snowvisuals$onRender(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      AnarchyFinder module = ModuleManager.INSTANCE.getModule(AnarchyFinder.class);
      if (module != null && module.isEnabled()) {
         boolean shouldShowButton = AnarchyFinder.isModeContainerTitle(this.method_25440());
         if (shouldShowButton) {
            int buttonWidth = 12;
            int buttonHeight = 12;
            int buttonX = this.field_2776 + this.field_2792 - buttonWidth - 6;
            int buttonY = this.field_2800 + 5;
            if (this.anarchyFinderModeButton == null) {
               this.anarchyFinderModeButton = class_4185.method_46430(class_2561.method_30163(""), button -> module.startScan())
                  .method_46434(buttonX, buttonY, buttonWidth, buttonHeight)
                  .method_46431();
               this.method_37063(this.anarchyFinderModeButton);
            } else {
               this.anarchyFinderModeButton.method_46421(buttonX);
               this.anarchyFinderModeButton.method_46419(buttonY);
               this.anarchyFinderModeButton.field_22763 = !module.isScanInProgress();
            }

            this.anarchyFinderModeButton.field_22764 = true;
         } else if (this.anarchyFinderModeButton != null) {
            this.anarchyFinderModeButton.field_22764 = false;
         }

         if (module.isResultReady()) {
            int centerX = this.field_2776 + this.field_2792 / 2;
            int titleY = this.field_2800 - 28;
            int valuesY = this.field_2800 - 12;
            int titleColor = -6684775;
            int verLeftColor = -32640;
            int verRightColor = -5103070;
            int onlineColor = -171;
            int cmdColor = -1;
            context.method_25300(this.field_22793, "Минимальный онлайн:", centerX, titleY, titleColor);
            int first = module.getFirstMinOnline();
            int second = module.getSecondMinOnline();
            String firstId = module.getFirstAnarchyId();
            String secondId = module.getSecondAnarchyId();
            String leftOnline = first > 0 ? String.valueOf(first) : "не найден";
            String rightOnline = second > 0 ? String.valueOf(second) : "не найден";
            Object leftCmd = firstId != null ? "(/an" + firstId + ")" : "(/an?)";
            Object rightCmd = secondId != null ? "(/an" + secondId + ")" : "(/an?)";
            int leftX = this.field_2776 - 58;
            int rightX = this.field_2776 + this.field_2792 - 85;
            String leftPrefix = "1.16.5 - ";
            context.method_25303(this.field_22793, leftPrefix, leftX, valuesY, verLeftColor);
            int leftAfterPrefix = leftX + this.field_22793.method_1727(leftPrefix);
            context.method_25303(this.field_22793, leftOnline, leftAfterPrefix, valuesY, onlineColor);
            int leftAfterOnline = leftAfterPrefix + this.field_22793.method_1727(leftOnline);
            context.method_25303(this.field_22793, " " + (String)leftCmd, leftAfterOnline, valuesY, cmdColor);
            String rightPrefix = "1.21.8 - ";
            context.method_25303(this.field_22793, rightPrefix, rightX, valuesY, verRightColor);
            int rightAfterPrefix = rightX + this.field_22793.method_1727(rightPrefix);
            context.method_25303(this.field_22793, rightOnline, rightAfterPrefix, valuesY, onlineColor);
            int rightAfterOnline = rightAfterPrefix + this.field_22793.method_1727(rightOnline);
            context.method_25303(this.field_22793, " " + (String)rightCmd, rightAfterOnline, valuesY, cmdColor);
            int btnW = 14;
            int btnH = 12;
            int btnY = valuesY - 2;
            int leftBtnX = leftAfterOnline + this.field_22793.method_1727(" " + (String)leftCmd) + 4;
            if (this.anarchyFinderConnectLeftButton == null) {
               this.anarchyFinderConnectLeftButton = class_4185.method_46430(class_2561.method_30163("->"), button -> {
                  if (this.field_22787 != null && this.field_22787.field_1724 != null) {
                     String id = module.getFirstAnarchyId();
                     if (id != null && !id.isEmpty()) {
                        this.field_22787.field_1724.method_7346();
                        this.field_22787.method_1507(null);
                        if (this.field_22787.field_1724.field_3944 != null) {
                           this.field_22787.field_1724.field_3944.method_45729("/an" + id);
                        }
                     }
                  }
               }).method_46434(leftBtnX, btnY, btnW, btnH).method_46431();
               this.method_37063(this.anarchyFinderConnectLeftButton);
            } else {
               this.anarchyFinderConnectLeftButton.method_46421(leftBtnX);
               this.anarchyFinderConnectLeftButton.method_46419(btnY);
            }

            this.anarchyFinderConnectLeftButton.field_22763 = this.anarchyFinderConnectLeftButton.field_22764 = firstId != null && !firstId.isEmpty();
            int btnX = rightAfterOnline + this.field_22793.method_1727(" " + (String)rightCmd) + 4;
            if (this.anarchyFinderConnectButton == null) {
               this.anarchyFinderConnectButton = class_4185.method_46430(class_2561.method_30163("->"), button -> {
                  if (this.field_22787 != null && this.field_22787.field_1724 != null) {
                     String id = module.getSecondAnarchyId();
                     if (id != null && !id.isEmpty()) {
                        this.field_22787.field_1724.method_7346();
                        this.field_22787.method_1507(null);
                        if (this.field_22787.field_1724.field_3944 != null) {
                           this.field_22787.field_1724.field_3944.method_45729("/an" + id);
                        }
                     }
                  }
               }).method_46434(btnX, btnY, btnW, btnH).method_46431();
               this.method_37063(this.anarchyFinderConnectButton);
            } else {
               this.anarchyFinderConnectButton.method_46421(btnX);
               this.anarchyFinderConnectButton.method_46419(btnY);
            }

            this.anarchyFinderConnectButton.field_22763 = this.anarchyFinderConnectButton.field_22764 = secondId != null && !secondId.isEmpty();
         } else {
            if (this.anarchyFinderConnectButton != null) {
               this.anarchyFinderConnectButton.field_22764 = false;
               this.anarchyFinderConnectButton.field_22763 = false;
            }

            if (this.anarchyFinderConnectLeftButton != null) {
               this.anarchyFinderConnectLeftButton.field_22764 = false;
               this.anarchyFinderConnectLeftButton.field_22763 = false;
            }
         }
      } else {
         this.snowvisuals$hideFinderWidgets();
      }
   }

   @Inject(method = "method_25394", at = @At("TAIL"), require = 0)
   private void snowvisuals$drawSearchIconOnTop(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      AnarchyFinder module = ModuleManager.INSTANCE.getModule(AnarchyFinder.class);
      if (module != null && module.isEnabled() && this.anarchyFinderModeButton != null && this.anarchyFinderModeButton.field_22764) {
         int iconX = this.anarchyFinderModeButton.method_46426() + 1;
         int iconY = this.anarchyFinderModeButton.method_46427() + 2;
         int iconW = Math.max(8, this.anarchyFinderModeButton.method_25368() - 2);
         int iconH = Math.max(8, this.anarchyFinderModeButton.method_25364() - 2);
         int iconSz = Math.max(4, Math.round(Math.min(iconW, iconH) * 0.52F));
         int iconCol = -1;
         int off = (Math.min(iconW, iconH) - iconSz) / 2;
         if (!IconTtfBridge.tryDrawIconsFontChar(context, 'e', iconX + off, iconY + off, iconSz, iconCol)) {
            context.method_25290(class_10799.field_56883, SEARCH_ICON, iconX + off, iconY + off, 0.0F, 0.0F, iconSz, iconSz, iconSz, iconSz);
         }
      }
   }

   @Unique
   private void snowvisuals$hideFinderWidgets() {
      if (this.anarchyFinderModeButton != null) {
         this.anarchyFinderModeButton.field_22764 = false;
      }

      if (this.anarchyFinderConnectButton != null) {
         this.anarchyFinderConnectButton.field_22764 = false;
         this.anarchyFinderConnectButton.field_22763 = false;
      }

      if (this.anarchyFinderConnectLeftButton != null) {
         this.anarchyFinderConnectLeftButton.field_22764 = false;
         this.anarchyFinderConnectLeftButton.field_22763 = false;
      }
   }
}
