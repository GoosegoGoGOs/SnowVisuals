package com.example.snowvisuals.mixin.render;

import com.example.snowvisuals.module.render.Hands;
import java.util.Random;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1747;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1803;
import net.minecraft.class_1828;
import net.minecraft.class_1839;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2286;
import net.minecraft.class_243;
import net.minecraft.class_2459;
import net.minecraft.class_2462;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3922;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5134;
import net.minecraft.class_742;
import net.minecraft.class_759;
import net.minecraft.class_776;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import net.minecraft.class_9285;
import net.minecraft.class_9334;
import net.minecraft.class_9285.class_9287;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_759.class)
public abstract class HeldItemRendererHmiMixin {
   private float f;
   private float h;
   @Unique
   boolean hmi$repPower = false;
   @Unique
   float hmi$prevAge = 0.0F;
   @Unique
   double hmi$previousRotation = 0.0;
   @Unique
   float hmi$swingAngleY = 0.0F;
   @Unique
   float hmi$swingAngleX = 0.0F;
   @Unique
   float hmi$swingVelocityY = 0.0F;
   @Unique
   float hmi$swingVelocityX = 0.0F;
   @Unique
   float hmi$swingVelocityZ = 0.0F;
   @Unique
   float hmi$vertAngleY = 0.0F;
   @Unique
   float hmi$vertVelocityY = 0.0F;
   @Unique
   float hmi$vertVelocityYSlime = 0.0F;
   @Unique
   float hmi$vertAngleYSlime = 0.0F;
   @Unique
   float hmi$riptideCounter = 0.0F;
   @Unique
   float hmi$netherCounter = 0.0F;
   @Unique
   float hmi$fallCounter = 0.0F;
   @Unique
   float hmi$inWaterCounter = 0.0F;
   @Unique
   float hmi$inspect = 0.0F;
   @Unique
   float hmi$tilt = 0.0F;
   @Unique
   float hmi$freezeCounter = 0.0F;
   @Unique
   float hmi$clCount = 0.0F;
   @Unique
   float hmi$crawlCount = 0.0F;
   @Unique
   float hmi$directionalCrawlCount = 0.0F;
   @Unique
   float hmi$climbCount = 0.0F;
   @Unique
   float hmi$mouseHolding = 1.0F;
   @Unique
   boolean hmi$isSwinging = false;
   @Unique
   float hmi$swingProgress = 0.0F;
   @Unique
   boolean hmi$isForward = false;
   @Unique
   boolean hmi$isAttacking = false;
   @Unique
   boolean hmi$left = false;
   @Shadow
   class_1799 field_4047;
   @Shadow
   @Final
   class_310 field_4050;

   @Shadow
   protected abstract void method_3216(class_4587 var1, class_11659 var2, int var3, class_1306 var4);

   @Shadow
   protected abstract void method_3219(class_4587 var1, class_11659 var2, int var3, float var4, float var5, class_1306 var6);

   @Shadow
   protected abstract void method_3222(class_4587 var1, class_11659 var2, int var3, float var4, class_1306 var5, float var6, class_1799 var7);

   @Shadow
   protected abstract void method_3231(class_4587 var1, class_11659 var2, int var3, float var4, float var5, float var6);

   @Shadow
   protected abstract void method_3224(class_4587 var1, class_1306 var2, float var3);

   @Shadow
   protected abstract void method_65816(float var1, class_4587 var2, int var3, class_1306 var4);

   @Shadow
   public abstract void method_3233(class_1309 var1, class_1799 var2, class_811 var3, class_4587 var4, class_11659 var5, int var6);

   @Unique
   float hmiEaseInOutBack(float x) {
      float c1 = 1.70158F;
      float c2 = c1 * 1.525F;
      return (float)(
         x < 0.5
            ? Math.pow(2.0 * x, 2.0) * ((c2 + 1.0F) * 2.0F * x - c2) / 2.0
            : (Math.pow(2.0 * x - 2.0, 2.0) * ((c2 + 1.0F) * (x * 2.0F - 2.0F) + c2) + 2.0) / 2.0
      );
   }

   @Unique
   float hmiGetAttackDamage(class_1799 stack) {
      class_9285 modifiers = (class_9285)stack.method_57353().method_58694(class_9334.field_49636);
      if (modifiers == null) {
         return 0.0F;
      }

      float totalDamage = 0.0F;

      for (class_9287 entry : modifiers.comp_2393()) {
         if (entry.comp_2395().comp_349() == class_5134.field_23721.comp_349()) {
            totalDamage += (float)entry.comp_2396().comp_2449();
         }
      }

      return totalDamage;
   }

   @Unique
   boolean hmiIsSharpAnimation(Hands config) {
      return config != null && config.hmiAnimationType.getSelected().equals("Шарп");
   }

   @Unique
   void hmiAltSwing(class_4587 matrices, class_1306 arm, float swingProgress, class_1799 item) {
      int i = arm == class_1306.field_6183 ? 1 : -1;
      float f = class_3532.method_15374(swingProgress * 3.14F);
      matrices.method_22907(class_7833.field_40716.rotationDegrees(i * (45.0F + f * 0.0F)));
      matrices.method_22907(class_7833.field_40716.rotationDegrees(i * -45.0F));
   }

   @Inject(method = "method_3228", at = @At("HEAD"), cancellable = true)
   void hmiOnRenderFirstPersonItem(
      class_742 player,
      float tickDelta,
      float pitch,
      class_1268 hand,
      float swingProgress,
      class_1799 item,
      float equipProgress,
      class_4587 matrices,
      class_11659 orderedRenderCommandQueue,
      int light,
      CallbackInfo ci
   ) {
      Hands swings = Hands.getInstance();
      if (swings.isState() && swings.hmiEnable.isValue()) {
         boolean isMainHand = hand == class_1268.field_5808;
         class_1306 arm = isMainHand ? player.method_6068() : player.method_6068().method_5928();
         float sideFactor = isMainHand ? 1.0F : -1.0F;
         if (swings.swapHands.isValue()) {
            arm = arm.method_5928();
            sideFactor *= -1.0F;
         }

         this.hmiRenderCustomFirstPersonItem(
            player, tickDelta, pitch, hand, arm, sideFactor, swingProgress, item, equipProgress, matrices, orderedRenderCommandQueue, light
         );
         ci.cancel();
      }
   }

   @Unique
   void hmiRenderCustomFirstPersonItem(
      class_742 player,
      float tickDelta,
      float pitch,
      class_1268 hand,
      class_1306 arm,
      float sideFactor,
      float swingProgress,
      class_1799 item,
      float equipProgress,
      class_4587 matrices,
      class_11659 orderedRenderCommandQueue,
      int light
   ) {
      Hands swings = Hands.getInstance();
      if (swings.isState() && swings.hmiEnable.isValue()) {
         boolean isUsingSpyglass = player.method_6115() && player.method_6030().method_31574(class_1802.field_27070);
         if (!isUsingSpyglass) {
            Hands config = Hands.getInstance();
            float yaw = player.method_36454();
            double radians = Math.toRadians(yaw);
            double forwardX = -Math.sin(radians);
            double forwardZ = Math.cos(radians);
            class_243 horizontalVelocity = player.method_18798();
            double dotProduct = horizontalVelocity.field_1352 * forwardX + horizontalVelocity.field_1350 * forwardZ;
            double crossProduct = player.method_18798().method_61890().field_1352 * forwardZ - horizontalVelocity.field_1350 * forwardX;
            float al = player.method_36455() != 0.0F ? 90.0F / player.method_36455() / 10.0F : 1.0F;
            if (al > 1.0F) {
               al = 1.0F;
            }

            if (al < 0.0F) {
               al = 1.0F;
            }

            boolean bl2 = hand == class_1268.field_5808;
            matrices.method_22903();
            matrices.method_22903();
            double tt = 1.0 / Math.max(class_310.method_1551().method_47599(), 1) * 30.0;
            float smoothness = class_3532.method_15363(config.hmiSmoothness.getFloatValue(), 0.35F, 2.5F);
            float hmiProgress = (float)Math.pow(class_3532.method_15363(swingProgress, 0.0F, 1.0F), smoothness);
            float swing_rot = hmiProgress < 0.6
               ? class_3532.method_15374(class_3532.method_15363(hmiProgress, 0.0F, 0.12506F) * 12.56F)
               : class_3532.method_15374(class_3532.method_15363(hmiProgress, 0.62532F, 0.75038F) * 12.56F);
            float swing = class_3532.method_15374(hmiProgress * 3.14F);
            swing = this.hmiEaseInOutBack(swing);
            boolean sharpSword = item.method_31573(class_3489.field_42611) && this.hmiIsSharpAnimation(config);
            if ((
                  item.method_31574(class_1802.field_8287)
                     || item.method_31574(class_1802.field_49098)
                     || item.method_31574(class_1802.field_8803)
                     || item.method_31574(class_1802.field_8449)
                     || item.method_31574(class_1802.field_8543)
                     || item.method_7909() instanceof class_1828
                     || item.method_7909() instanceof class_1803
               )
               && player.method_6079().method_7960()
               && item.method_7976() != class_1839.field_8951
               && !item.method_31574(class_1802.field_8814)
               && !player.method_5681()
               && !player.method_20448()
               && !player.method_6101()) {
               if (player.method_6068() == class_1306.field_6182) {
                  bl2 = !bl2;
               }

               matrices.method_22903();
               matrices.method_22907(class_7833.field_40716.rotationDegrees(-25.0F * sideFactor));
               matrices.method_22907(class_7833.field_40714.rotationDegrees(-10.0F));
               matrices.method_22907(class_7833.field_40716.rotationDegrees(25.0F * sideFactor * swing));
               matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F * swing));
               matrices.method_22904(-0.15 * sideFactor, 0.1, 0.1);
               matrices.method_22904(0.0, -0.55 * swing, 0.4 * swing * 3.14F);
               this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, 0.0F, arm.method_5928());
               matrices.method_22909();
            }

            if (this.field_4050.field_1690.field_1886.method_1434() && !this.hmi$isAttacking && swingProgress == 0.0) {
               boolean bl23 = this.hmi$left = !this.hmi$left;
            }

            if (!item.method_7960()) {
               if (player.method_6068() == class_1306.field_6182) {
                  bl2 = !bl2;
               }

               if ((
                     this.hmi$left
                        || item.method_31573(class_3489.field_42612)
                        || item.method_7976() == class_1839.field_8951
                        || item.method_7976() == class_1839.field_8949
                  )
                  && !item.method_31573(class_3489.field_42615)) {
                  if (sharpSword) {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.5 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-30.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-20.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                  } else if (item.method_31573(class_3489.field_42611) || item.method_31573(class_3489.field_42612)) {
                     matrices.method_22904(0.8 * sideFactor * swing_rot, 0.3 * swing_rot, -0.5 * swing);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(15.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-20.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-70.0F * swing_rot * sideFactor));
                     if (item.method_31573(class_3489.field_42611)) {
                        matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                     } else {
                        matrices.method_22907(class_7833.field_40713.rotationDegrees(30.0F * swing));
                     }
                  } else if (item.method_7976() == class_1839.field_8951) {
                     matrices.method_22904(0.0, 0.0, 0.45 * swing_rot);
                     matrices.method_22904(-0.25 * sideFactor * swing, -0.35 * swing_rot, -0.6 * swing);
                     matrices.method_22904(0.0, 0.1 * swing, 0.0);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(15.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(30.0F * swing_rot * sideFactor));
                  } else if (item.method_31573(ConventionalItemTags.TOOLS)
                     && item.method_7976() != class_1839.field_8949
                     && !item.method_31573(class_3489.field_42615)) {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.5 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-30.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-20.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                  } else if (item.method_7976() != class_1839.field_8949) {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.1 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-30.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-10.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(10.0F * swing * sideFactor));
                  } else {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.2 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-10.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-10.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(20.0F * swing));
                  }
               } else if (!item.method_31573(class_3489.field_42615)) {
                  if (sharpSword) {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.5 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-30.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-20.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                  } else if (item.method_31573(class_3489.field_42611)) {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.5 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-30.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-20.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                  } else if (item.method_31573(ConventionalItemTags.TOOLS) && !item.method_31573(class_3489.field_42615)) {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.5 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-30.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-20.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                  } else {
                     matrices.method_22904(0.1 * sideFactor * swing_rot, 0.1 * swing_rot, -0.1 * swing);
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(-30.0F * swing_rot));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-10.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40713.rotationDegrees(40.0F * swing));
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(10.0F * swing * sideFactor));
                  }
               } else if (item.method_31573(class_3489.field_42615)) {
                  matrices.method_22904(0.0, 0.15 * swing_rot, -0.25 * swing_rot);
                  matrices.method_22904(0.0, 0.0, -0.2 * swing);
                  matrices.method_22907(class_7833.field_40716.rotationDegrees(15.0F * swing_rot));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(-35.0F * swing_rot));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F * swing));
               }
            } else if (class_2248.method_9503(item.method_7909()) != class_2246.field_10124
               && (
                  !item.method_31573(ConventionalItemTags.TOOLS)
                     || item.method_31573(class_3489.field_41890)
                     || item.method_31573(class_3489.field_40109)
                     || item.method_7976() == class_1839.field_8950
                     || !item.method_7923()
               )
               && item.method_7976() != class_1839.field_8953
               && item.method_7976() != class_1839.field_27079
               && this.hmiGetAttackDamage(item) == 0.0F
               && item.method_7976() != class_1839.field_8949
               && !item.method_31574(class_1802.field_23254)
               && !item.method_31574(class_1802.field_8184)
               && !item.method_31574(class_1802.field_8378)
               && !item.method_31574(class_1802.field_8868)) {
               if ((swingProgress = (float)(swingProgress * 1.2)) > 1.0F) {
                  swingProgress = 0.0F;
               }
            } else if (!item.method_31573(class_3489.field_42615) && (swingProgress = (float)(swingProgress * 1.5)) > 1.0F) {
               swingProgress = 0.0F;
            }

            if (player.method_18798().method_1033() >= 0.08) {
               this.hmi$crawlCount = (float)(this.hmi$crawlCount + 0.1 * player.method_18798().method_1033() * 2.0 * tt);
               this.hmi$directionalCrawlCount = (float)(this.hmi$directionalCrawlCount + 0.1 * dotProduct * 4.0 * tt);
               this.hmi$directionalCrawlCount = (float)(
                  this.hmi$directionalCrawlCount
                     + (dotProduct > 0.0 ? 0.1 * Math.abs(crossProduct) * 4.0 * tt : 0.1 * Math.abs(crossProduct) * -1.0 * 4.0 * tt)
               );
            }

            if (player.method_18798().method_10214() > 0.0) {
               this.hmi$climbCount = (float)(this.hmi$climbCount + 0.1 * tt);
            }

            if (player.method_18798().method_10214() < 0.0) {
               this.hmi$climbCount = (float)(this.hmi$climbCount - 0.1 * tt);
            }

            if ((
                  player.method_20448() && config.climbAndCrawl.isValue()
                     || player.method_6101()
                        && !player.method_24828()
                        && Math.abs(player.method_18798().method_10214()) > 0.0
                        && config.climbAndCrawl.isValue()
               )
               && !player.method_6115()
               && swingProgress == 0.0F) {
               this.hmi$clCount = (float)(this.hmi$clCount + 0.1 * tt);
               if (this.hmi$clCount > 1.0F) {
                  this.hmi$clCount = 1.0F;
               }

               if (!item.method_31574(class_1802.field_16539) && !item.method_31574(class_1802.field_22016)) {
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(-20.0F * this.hmi$clCount));
               }
            } else {
               this.hmi$clCount = (float)(this.hmi$clCount * Math.pow(0.88F, tt));
            }

            if (swingProgress == 0.0F) {
               matrices.method_46416(
                  bl2 ? player.method_36455() / 650.0F * this.hmi$clCount * -1.0F : player.method_36455() / 650.0F * this.hmi$clCount, 0.0F, 0.0F
               );
               matrices.method_22907(class_7833.field_40714.rotationDegrees(player.method_36455() * this.hmi$clCount));
            }

            if (!item.method_31574(class_1802.field_16539) && !item.method_31574(class_1802.field_22016)) {
               matrices.method_46416(0.0F, 0.0F, player.method_36455() / 120.0F * this.hmi$clCount);
            } else if (swingProgress == 0.0F) {
               matrices.method_46416(0.0F, 0.0F, player.method_36455() / 80.0F * this.hmi$clCount);
            }

            if (player.method_6101()
               && config.climbAndCrawl.isValue()
               && !player.method_24828()
               && !item.method_31574(class_1802.field_16539)
               && !item.method_31574(class_1802.field_22016)
               && !player.method_6115()) {
               matrices.method_22904(0.0, 0.1, -0.2);
            }

            if (player.method_52535() && !player.method_5681() && !player.method_5869()) {
               this.hmi$inWaterCounter = (float)(this.hmi$inWaterCounter + 0.1 * tt);
               if (this.hmi$inWaterCounter >= 1.0F) {
                  this.hmi$inWaterCounter = 1.0F;
               }
            } else {
               this.hmi$inWaterCounter = (float)(this.hmi$inWaterCounter * Math.pow(0.88F, tt));
            }

            this.hmi$freezeCounter = (float)(this.hmi$freezeCounter * Math.pow(0.88F, tt));
            matrices.method_22904(0.0, 0.02 * this.hmi$inWaterCounter, 0.0);
            matrices.method_22907(class_7833.field_40718.rotationDegrees(8.0F * sideFactor * this.hmi$inWaterCounter));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(0.3F * class_3532.method_15374(this.hmi$freezeCounter * 5.0F)));
            if (player.method_18798().method_10214() < -0.85 && item.method_31574(class_1802.field_49814) && player.method_6047() == item) {
               this.hmi$fallCounter = (float)(this.hmi$fallCounter + 0.1 * tt);
               if (this.hmi$fallCounter >= 1.0F) {
                  this.hmi$fallCounter = 1.0F;
               }
            } else {
               this.hmi$fallCounter = (float)(this.hmi$fallCounter * Math.pow(0.88F, tt));
            }

            if (bl2) {
               matrices.method_22907(class_7833.field_40714.rotationDegrees(45.0F * this.hmi$fallCounter));
               matrices.method_22904(0.0, -0.2 * this.hmi$fallCounter, 0.0);
            }

            this.hmi$vertAngleY = (float)(this.hmi$vertAngleY + player.method_18798().method_10214() * 0.015F * tt);
            this.hmi$vertAngleY = (float)(this.hmi$vertAngleY - 0.1F * this.hmi$vertAngleY * tt);
            this.hmi$vertAngleY = (float)(this.hmi$vertAngleY * Math.pow(0.88F, tt));
            this.hmi$vertVelocityYSlime = (float)(this.hmi$vertVelocityYSlime + player.method_18798().method_10214() * 0.015F * tt);
            this.hmi$vertVelocityYSlime = (float)(this.hmi$vertVelocityYSlime - 0.1F * this.hmi$vertAngleYSlime * tt);
            this.hmi$vertVelocityYSlime = (float)(this.hmi$vertVelocityYSlime * Math.pow(0.88F, tt));
            this.hmi$vertAngleYSlime = (float)(this.hmi$vertAngleYSlime + this.hmi$vertVelocityYSlime * tt);
            matrices.method_46416(0.0F, this.hmi$vertAngleY * -1.0F, 0.0F);
            matrices.method_22904(0.0, Math.sin(player.field_6012 * 0.1) * 0.007 * sideFactor, 0.0);
            matrices.method_22907(class_7833.field_40716.rotationDegrees(0.15F * class_3532.method_15374(player.field_6012 * 0.15F) * sideFactor));
            if (!item.method_7960() || player.method_20448() || player.method_6101() && !player.method_24828() || player.method_5681()) {
               if (player.method_6068() == class_1306.field_6182) {
                  bl2 = !bl2;
               }

               if (item.method_7976() == class_1839.field_8949) {
                  matrices.method_46416(0.0F, 0.0F, 0.0F);
               } else {
                  matrices.method_22904(0.0, -0.1, 0.1);
               }
            }

            if (item.method_31574(class_1802.field_16539) || item.method_31574(class_1802.field_22016) || item.method_31573(class_3489.field_40108)) {
               matrices.method_22904(0.0, 0.1, 0.0);
               if (player.method_5681()) {
                  matrices.method_22904(0.0, -0.1, 0.1);
               }
            }

            if (player.method_5681() && swingProgress == 0.0F && config.swimmingAnimation.isValue()) {
               double distance = this.hmi$crawlCount;
               double swingAmplitude = 1.5;
               double frequency = 2.0;
               double s = distance * frequency;
               double handRotation = Math.sin(s) * swingAmplitude;
               double smoothRotation = handRotation * 0.8 + this.hmi$previousRotation * 0.2;
               matrices.method_22907(class_7833.field_40716.rotationDegrees((float)(bl2 ? smoothRotation : -smoothRotation)));
               matrices.method_22904(0.0, 0.0, smoothRotation * 0.2F);
               double k = this.hmi$crawlCount * 2.0F;
               double a;
               double b = a = Math.cos(k);
               if (a <= 0.0) {
                  b = a * 0.5;
               }

               matrices.method_22907(class_7833.field_40715.rotationDegrees((float)(bl2 ? b * 30.0 : b * 30.0 * -1.0)));
               matrices.method_22904(0.0, 0.0, a * 0.2F);
               if (item.method_7960() && !bl2 && !player.method_5767()) {
                  matrices.method_22904(1.0F * sideFactor, 0.0 - equipProgress * 0.3, 0.3);
                  matrices.method_22907(class_7833.field_40716.rotationDegrees(45.0F * sideFactor));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(-40.0F * sideFactor));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
                  this.hmiAltSwing(matrices, arm, swingProgress, item);
                  float c = class_3532.method_15374(equipProgress * 3.14F);
                  matrices.method_22905(0.9F, 0.9F, 0.9F);
                  this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, 0.0F, arm);
               }

               this.hmi$previousRotation = smoothRotation;
            }

            if ((player.method_6101() && !player.method_24828() || player.method_20448() && swingProgress == 0.0F) && !player.method_6115()) {
               double s = this.hmi$climbCount;
               float v = (float)player.method_18798().method_10214();
               float a = class_3532.method_15362((float)s * 2.0F);
               if (player.method_6101()) {
                  if (!item.method_31574(class_1802.field_16539) && !item.method_31574(class_1802.field_22016)) {
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(20.0F * a * sideFactor));
                  } else {
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(1.0F * a * sideFactor));
                  }
               }

               if (player.method_20448() && !player.method_6115() && swingProgress == 0.0F) {
                  float crawlProgress = class_3532.method_15374(this.hmi$directionalCrawlCount * 4.0F * this.hmi$mouseHolding);
                  float upAndDown = class_3532.method_15362(this.hmi$directionalCrawlCount * 4.0F * this.hmi$mouseHolding);
                  if (item.method_31574(class_1802.field_16539) || item.method_31574(class_1802.field_22016)) {
                     crawlProgress *= 0.14F;
                     upAndDown *= 0.14F;
                  }

                  matrices.method_22904(0.2 * crawlProgress, 0.3 * crawlProgress * sideFactor, -0.2 * crawlProgress * sideFactor * al);
                  matrices.method_22907(class_7833.field_40716.rotationDegrees(25.0F * crawlProgress));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(class_3532.method_15363(20.0F * upAndDown * sideFactor, 0.0F, 20.0F)));
               }

               if (item.method_7960() && !bl2 && !player.method_5767() && (!player.method_24828() && player.method_6101() || player.method_20448())) {
                  matrices.method_22904(1.0F * sideFactor, 0.0 - equipProgress * 0.3, 0.3);
                  matrices.method_22907(class_7833.field_40716.rotationDegrees(45.0F * sideFactor));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(-40.0F * sideFactor));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
                  this.hmiAltSwing(matrices, arm, swingProgress, item);
                  matrices.method_22905(0.9F, 0.9F, 0.9F);
                  this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, 0.0F, arm);
               }
            }

            if (item.method_7960()) {
               if (bl2 && !player.method_5767()) {
                  if ((player.method_24828() || !player.method_6101()) && !player.method_5681() && !player.method_20448()) {
                     if (player.method_6068() == class_1306.field_6182) {
                        bl2 = !bl2;
                     }

                     matrices.method_22904(0.0, 0.2 * swing_rot, 0.15 * swing_rot);
                     matrices.method_22904(0.1 * sideFactor * swing, 0.15 * swing, -0.45 * swing);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(35.0F * swing * sideFactor));
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(-30.0F * swing));
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(-10.0F * swing_rot * sideFactor));
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(10.0F * swing_rot));
                     this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, 0.0F, arm);
                  } else {
                     matrices.method_22904(1.0F * sideFactor, 0.0 - equipProgress * 0.3, 0.3);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(45.0F * sideFactor));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(-40.0F * sideFactor));
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
                     this.hmiAltSwing(matrices, arm, swingProgress, item);
                     float c = class_3532.method_15374(equipProgress * 3.14F);
                     matrices.method_22905(0.9F, 0.9F, 0.9F);
                     this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, 0.0F, arm);
                  }
               }
            } else if (item.method_57826(class_9334.field_49646)) {
               if (bl2 && this.field_4047.method_7960()) {
                  matrices.method_22904(0.0, 0.1, 0.0);
                  this.method_3231(matrices, orderedRenderCommandQueue, light, pitch, equipProgress, swingProgress);
               } else {
                  matrices.method_22904(bl2 ? -0.1 : 0.1, 0.1, 0.0);
                  this.method_3222(matrices, orderedRenderCommandQueue, light, equipProgress, arm, swingProgress, item);
               }
            } else if (item.method_7976() == class_1839.field_8947) {
               matrices.method_22903();
               boolean bl22 = class_1764.method_7781(item);
               boolean bl32 = arm == class_1306.field_6183;
               int i = bl32 ? 1 : -1;
               if (player.method_6115() && player.method_6014() > 0 && player.method_6058() == hand) {
                  this.method_3224(matrices, arm, equipProgress);
                  matrices.method_46416(i * -0.4785682F, -0.24387F, 0.05731531F);
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(-11.935F));
                  matrices.method_22907(class_7833.field_40716.rotationDegrees(i * 65.3F));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(i * 9.785F));
                  this.f = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F);
                  float g = this.f / class_1764.method_7775(item, player);
                  if (g > 1.0F) {
                     g = 1.0F;
                  }

                  if (g > 0.1F) {
                     this.h = class_3532.method_15374((this.f - 0.1F) * 1.3F);
                     float j = g - 0.1F;
                     float k = this.h * j;
                     matrices.method_46416(k * 0.0F, k * 0.004F, k * 0.0F);
                  }

                  matrices.method_46416(g * 0.0F, g * 0.0F, g * 0.04F);
                  matrices.method_22905(1.0F, 1.0F, 1.0F);
                  matrices.method_22907(class_7833.field_40715.rotationDegrees(i * 45.0F));
               } else {
                  this.method_65816(swingProgress, matrices, i, arm);
                  if (bl22 && swingProgress < 0.001F && bl2) {
                     matrices.method_46416(i * -0.341864F, 0.0F, 0.0F);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(i * 10.0F));
                  }
               }

               matrices.method_46416(0.0F, 0.0F, -1.0F);
               matrices.method_22904(-0.45 * i, 0.45, 1.7);
               matrices.method_22904(1.0F * sideFactor, 0.0 - equipProgress * 0.3, 0.3);
               matrices.method_22907(class_7833.field_40716.rotationDegrees(45.0F * sideFactor));
               matrices.method_22907(class_7833.field_40718.rotationDegrees(-40.0F * sideFactor));
               matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
               this.hmiAltSwing(matrices, arm, swingProgress, item);
               float c = class_3532.method_15374(equipProgress * 3.14F);
               matrices.method_22905(0.9F, 0.9F, 0.9F);
               this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, 0.0F, arm);
               matrices.method_22904(-0.25 * i, 1.25, 0.05);
               matrices.method_22907(class_7833.field_40716.rotationDegrees(-90 * i));
               matrices.method_22907(class_7833.field_40714.rotationDegrees(77.0F));
               matrices.method_22907(class_7833.field_40718.rotationDegrees(85 * i));
               matrices.method_22905(1.2F, 1.2F, 1.2F);
               matrices.method_22907(class_7833.field_40714.rotationDegrees(-10.0F));
               matrices.method_22904(0.0, -0.15, 0.15);
               this.method_3233(player, item, bl32 ? class_811.field_4322 : class_811.field_4321, matrices, orderedRenderCommandQueue, light);
               matrices.method_22909();
               if (player.method_6115() && player.method_6014() > 0 && player.method_6058() == hand) {
                  float f = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F);
                  float g = f / class_1764.method_7775(item, player);
                  if (g > 1.0F) {
                     g = 1.0F;
                  }

                  if (g > 0.1F) {
                     float h = class_3532.method_15374((f - 0.1F) * 1.3F);
                     float j = g - 0.1F;
                     float k = h * j;
                     matrices.method_46416(k * 0.0F, k * 0.004F, k * 0.0F);
                  }

                  matrices.method_22907(class_7833.field_40715.rotationDegrees(g <= 0.2 ? 75.0F * g * 5.0F * i : 75 * i));
                  matrices.method_22907(class_7833.field_40713.rotationDegrees(10.0F * g * 1.5F));
                  matrices.method_22904(-0.37 * i, 0.0, 0.6);
                  matrices.method_22904(0.15 * g * i, 0.0, 0.0);
                  this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm.method_5928());
               }
            } else {
               boolean bl23 = arm == class_1306.field_6183;
               int l = bl23 ? 1 : -1;
               if (player.method_6115() && player.method_6014() > 0 && player.method_6058() == hand) {
                  switch (HeldItemRendererHmiMixin$1.$SwitchMap$net$minecraft$item$consume$UseAction[item.method_7976().ordinal()]) {
                     case 1:
                        this.method_3224(matrices, arm, equipProgress);
                        break;
                     case 2:
                     case 3:
                        float u = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F);
                        float y = u / 5.0F;
                        if (y > 1.0F) {
                           y = 1.0F;
                        }

                        float q = class_3532.method_15374(u / 2.0F * 3.14F);
                        matrices.method_22904(1 * l, 0.1, 0.3);
                        matrices.method_22904(0.2 * l * y, -0.7 * y, -0.2 * y);
                        float var98;
                        matrices.method_22904(0.0, -0.2 * (var98 = q / 10.0F), -0.2 * var98);
                        matrices.method_22904(0.0, 0.1 * this.hmiEaseInOutBack(class_3532.method_15374(y * 3.14F)), 0.0);
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(45 * l));
                        matrices.method_22907(class_7833.field_40718.rotationDegrees(-40 * l));
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
                        this.hmiAltSwing(matrices, arm, swingProgress, item);
                        float c = class_3532.method_15374(equipProgress * 3.14F);
                        matrices.method_22905(0.9F, 0.9F, 0.9F);
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(45.0F * y * l));
                        this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, swingProgress, arm);
                        break;
                     case 4:
                        float k = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F);
                        float s = k / 4.0F;
                        float s2 = k / 6.0F;
                        if (s > 1.0F) {
                           s = 1.0F;
                        }

                        if (s2 > 1.0F) {
                           s2 = 1.0F;
                        }

                        matrices.method_22904(0.0, -0.2, 0.0);
                        matrices.method_22904(1 * l, 0.0, 0.3);
                        matrices.method_22904(0.7 * s * l, 0.0, -1.3 * s);
                        matrices.method_22904(-0.2 * l * s2, 0.0, 0.0);
                        matrices.method_22907(class_7833.field_40714.rotationDegrees((float)(10.0 * Math.sin(s2 * 3.14))));
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(70.0F * s * l));
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(45 * l));
                        matrices.method_22907(class_7833.field_40718.rotationDegrees(-40 * l));
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(5 * l * s));
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(-10.0F * s));
                        matrices.method_22904(0.0, 0.0, -0.2 * s);
                        this.hmiAltSwing(matrices, arm, swingProgress, item);
                        matrices.method_22905(0.9F, 0.9F, 0.9F);
                        this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, swingProgress, arm);
                        matrices.method_22904(0.35 * l, -0.13, -0.12);
                        matrices.method_22907(class_7833.field_40718.rotationDegrees(10.0F * l));
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(10.0F * l));
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(0.0F));
                        matrices.method_22904(-0.2 * l, -0.04, 0.15);
                        matrices.method_22905(1.0F, 1.0F, 1.0F);
                        break;
                     case 5:
                        matrices.method_22903();
                        if (player.method_6068() == class_1306.field_6182) {
                           bl2 = !bl2;
                        }

                        float m1 = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F);
                        float f1 = m1 / 20.0F;
                        float f = (f1 * f1 + f1 * 2.0F) / 3.0F;
                        if (f1 > 1.0F) {
                           f1 = 1.0F;
                        }

                        if (f1 > 0.1F) {
                           float g1 = class_3532.method_15374((m1 - 0.1F) * 1.3F);
                           float j1 = g1 * f1;
                           matrices.method_46416(j1 * 0.0F, j1 * 0.004F, j1 * 0.0F);
                        }

                        matrices.method_22904(bl2 ? -0.1 : 0.1, 0.0, f1 * 0.15);
                        this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm);
                        matrices.method_22909();
                        matrices.method_22904(bl2 ? -0.5 : 0.5, -0.45, 0.1);
                        matrices.method_22907(class_7833.field_40714.rotation(0.3F));
                        if (bl2) {
                           matrices.method_22907(class_7833.field_40717.rotation(-0.3F));
                           matrices.method_22907(class_7833.field_40715.rotation(1.0F));
                        } else {
                           matrices.method_22907(class_7833.field_40718.rotation(-0.3F));
                           matrices.method_22907(class_7833.field_40716.rotation(1.0F));
                        }

                        this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm.method_5928());
                        if (bl2) {
                           matrices.method_22907(class_7833.field_40715.rotation(2.5F));
                        } else {
                           matrices.method_22907(class_7833.field_40716.rotation(2.5F));
                        }

                        matrices.method_22904(bl2 ? -0.65 : 0.65, -0.35, 0.27);
                        if (f1 > 1.0F) {
                           f1 = 1.0F;
                        }

                        matrices.method_22909();
                        if (config.mb3DCompat.isValue()) {
                           matrices.method_22907(class_7833.field_40716.rotationDegrees(10 * l));
                        }

                        matrices.method_22907(class_7833.field_40713.rotationDegrees(75.0F));
                        matrices.method_22907(class_7833.field_40717.rotationDegrees(-15 * l));
                        matrices.method_22904(0.8 * l, 0.0F - equipProgress * 0.3F, -0.1);
                        if (f > 0.1F) {
                           float g1 = class_3532.method_15374((m1 - 0.1F) * 1.3F);
                           float h1 = f1 - 0.1F;
                           float j1 = g1 * h1;
                           matrices.method_46416(j1 * 0.0F, j1 * 0.004F, j1 * 0.0F);
                        }

                        matrices.method_22903();
                        break;
                     case 6:
                        if (player.method_6079().method_7960() && !player.method_20448() && !player.method_5681() && !player.method_6101()) {
                           matrices.method_22903();
                           matrices.method_22907(class_7833.field_40716.rotationDegrees(-25 * l));
                           matrices.method_22904(-0.15 * l, 0.1, 0.1);
                           this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm.method_5928());
                           matrices.method_22909();
                        }

                        float m;
                        if ((this.f = (m = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F)) / 10.0F) > 1.0F) {
                           this.f = 1.0F;
                        }

                        if (this.f > 0.1F) {
                           float g = class_3532.method_15374((m - 0.1F) * 1.3F);
                           this.h = this.f - 0.1F;
                           float j = g * this.h;
                           matrices.method_46416(j * 0.0F, j * 0.004F, j * 0.0F);
                        }

                        matrices.method_22907(class_7833.field_40714.rotationDegrees(45.0F));
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(25 * l));
                        matrices.method_22904(0.2 * l, 0.0, 0.8);
                        this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm);
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(135.0F));
                        matrices.method_22907(class_7833.field_40718.rotationDegrees(-65 * l));
                        matrices.method_22904(0.65F * l, -1.0, -0.6);
                        break;
                     case 7:
                        float f5 = player.method_6014() % 10;
                        float g5 = f5 - tickDelta + 1.0F;
                        float h5 = 1.0F - g5 / 10.0F;
                        float n2 = -15.0F + 75.0F * class_3532.method_15362(h5 * 2.0F * (float) Math.PI);
                        float z = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F);
                        float x = z / 4.0F;
                        if (x > 1.0F) {
                           x = 1.0F;
                        }

                        matrices.method_22907(class_7833.field_40716.rotationDegrees(25 * l * x));
                        matrices.method_22904(0.3F * l * x, 0.3 * x, 0.1 * x);
                        if (x == 1.0F) {
                           matrices.method_22907(class_7833.field_40716.rotationDegrees(n2 / 20.0F));
                        }

                        this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm);
                        break;
                     case 8:
                        matrices.method_22904(1 * l, 0.0 - equipProgress * 0.3, 0.3);
                        matrices.method_22907(class_7833.field_40716.rotationDegrees(45 * l));
                        matrices.method_22907(class_7833.field_40718.rotationDegrees(-40 * l));
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
                        this.hmiAltSwing(matrices, arm, swingProgress, item);
                        matrices.method_22905(0.9F, 0.9F, 0.9F);
                        this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, 0.0F, arm);
                  }
               } else if (player.method_6123() && item.method_7976() == class_1839.field_8951) {
                  this.hmi$riptideCounter = (float)(this.hmi$riptideCounter + 0.15 * tt);
                  float m = item.method_7935(player) - (player.method_6014() - tickDelta + 1.0F);
                  this.f = m / 10.0F;
                  if (this.f > 1.0F) {
                     this.f = 1.0F;
                  }

                  if (this.f > 0.1F) {
                     float g = class_3532.method_15374((m - 0.1F) * 1.3F);
                     this.h = this.f - 0.1F;
                     float j = g * this.h;
                     matrices.method_46416(j * 0.0F, j * 0.004F, j * 0.0F);
                  }

                  matrices.method_22907(class_7833.field_40714.rotationDegrees(45.0F - this.hmi$riptideCounter * 2.0F));
                  matrices.method_22907(class_7833.field_40716.rotationDegrees(25 * l));
                  matrices.method_22904(0.2 * l, 0.0, 0.75);
                  matrices.method_22904(0.0, 0.0, 0.01 * class_3532.method_15374(this.hmi$riptideCounter * 6.28F));
                  this.method_3219(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm);
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(135.0F));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(-65 * l));
                  matrices.method_22904(0.65F * l, -1.0, -0.6);
               } else {
                  this.hmi$riptideCounter = 0.0F;
                  if (!item.method_31574(class_1802.field_16539) && !item.method_31574(class_1802.field_22016) && !item.method_31573(class_3489.field_40108)) {
                     if (item.method_7976() == class_1839.field_8949) {
                        matrices.method_22904(0.0, -0.2, 0.0);
                     }
                  } else {
                     matrices.method_22904(0.1 * l, 0.0, -0.1);
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(10.0F));
                  }

                  matrices.method_22904(1 * l, 0.0 - equipProgress * 0.3, 0.3);
                  matrices.method_22907(class_7833.field_40716.rotationDegrees(45 * l));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(-40 * l));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F));
                  this.hmiAltSwing(matrices, arm, swingProgress, item);
                  matrices.method_22905(0.9F, 0.9F, 0.9F);
                  this.method_3219(matrices, orderedRenderCommandQueue, light, 0.0F, 0.0F, arm);
               }

               matrices.method_22904(-0.3 * l, 0.65, -0.1);
               matrices.method_22907(class_7833.field_40716.rotationDegrees(-65 * l));
               matrices.method_22907(class_7833.field_40714.rotationDegrees(10.0F));
               if (item.method_31573(class_3489.field_15542)) {
                  matrices.method_22904(0.2 * l, -0.1, 0.0);
               }

               if (class_2248.method_9503(item.method_7909()) == class_2246.field_10124
                  || item.method_7976() == class_1839.field_8950
                  || item.method_31573(ConventionalItemTags.BUCKETS)) {
                  if ((
                        !item.method_31573(ConventionalItemTags.TOOLS)
                           || item.method_31573(class_3489.field_41890)
                           || item.method_31573(class_3489.field_40109)
                           || item.method_7976() == class_1839.field_8950
                           || !item.method_7923()
                     )
                     && item.method_7976() != class_1839.field_8953
                     && item.method_7976() != class_1839.field_27079
                     && this.hmiGetAttackDamage(item) == 0.0F
                     && item.method_7976() != class_1839.field_8949
                     && !item.method_31574(class_1802.field_23254)
                     && !item.method_31574(class_1802.field_8184)
                     && !item.method_31574(class_1802.field_8378)
                     && !item.method_31574(class_1802.field_8868)
                     && !item.method_31573(class_3489.field_42613)
                     && !config.mb3DCompat.isValue()) {
                     if (item.method_7976() == class_1839.field_42717) {
                        matrices.method_22907(class_7833.field_40713.rotationDegrees(25.0F));
                        matrices.method_22904(bl2 ? 0.0 : 0.35, bl2 ? 0.0 : 0.25, bl2 ? 0.0 : 0.37);
                        if (!bl2) {
                           matrices.method_22905(0.75F, 0.75F, 0.75F);
                        }

                        matrices.method_22907(class_7833.field_40717.rotationDegrees(-75 * l));
                        matrices.method_22907(class_7833.field_40713.rotationDegrees(35.0F));
                        matrices.method_22904(bl2 ? -0.05 : 0.85, bl2 ? 0.0 : 0.05, bl2 ? 0.08 : -0.2);
                     } else {
                        matrices.method_22907(class_7833.field_40715.rotationDegrees(5 * l));
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(15.0F));
                        matrices.method_22907(class_7833.field_40718.rotationDegrees(75 * l));
                        matrices.method_22904(0.0, -0.05, -0.1);
                        matrices.method_22905(0.7F, 0.7F, 0.7F);
                     }

                     if (item.method_31574(class_1802.field_8153) || item.method_31574(class_1802.field_8777) || item.method_31574(class_1802.field_8323)) {
                        this.hmi$vertVelocityYSlime = (float)(this.hmi$vertVelocityYSlime + swingProgress * 0.03 * (float)tt);
                        if ((
                              player.method_18798().method_1033() > 0.09 && player.method_24828()
                                 || player.method_5681()
                                 || player.method_20448()
                                 || player.method_6101() && !player.method_24828()
                           )
                           && (Boolean)this.field_4050.field_1690.method_42448().method_41753()) {
                           Random random = new Random();
                           boolean randomBoolean = random.nextBoolean();
                           this.hmi$vertVelocityYSlime = this.hmi$vertVelocityYSlime + (float)(-0.05 * player.method_18798().method_1033() * (float)tt);
                        }

                        matrices.method_22905(1.0F, 1.0F + this.hmi$vertAngleYSlime * -2.0F, 1.0F);
                     }
                  } else if (item.method_7976() == class_1839.field_8949 && item.method_7976() != class_1839.field_8951) {
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(160 * l));
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(-60 * l));
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(-70.0F));
                     matrices.method_22905(0.75F, 0.75F, 0.75F);
                     matrices.method_22904(0.15 * l, bl2 ? 0.35 : 0.45, bl2 ? -0.15 : -0.1);
                     matrices.method_22904(0.17 * l, 0.0, 0.3);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(-90 * l));
                  } else if (item.method_7976() == class_1839.field_8951) {
                     matrices.method_22907(class_7833.field_40715.rotationDegrees(75 * l));
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(90.0F));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(45 * l));
                     matrices.method_46416(-0.3F * l, 0.0F, 0.0F);
                  } else {
                     matrices.method_22907(class_7833.field_40715.rotationDegrees(75 * l));
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(70.0F));
                     matrices.method_22907(class_7833.field_40718.rotationDegrees(45 * l));
                  }

                  if (item.method_7976() != class_1839.field_8949) {
                     matrices.method_22905(1.2F, 1.2F, 1.2F);
                  }

                  if (item.method_7976() == class_1839.field_8953 && !player.method_6115()) {
                     matrices.method_22904(-0.1 * l, -0.2, 0.0);
                  }

                  if (item.method_31574(class_1802.field_49814)) {
                     if (config.mb3DCompat.isValue()) {
                        matrices.method_22904(-0.08, 0.17, 0.0);
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(40.0F));
                     }

                     matrices.method_22904(0.1 * l, 0.0, 0.0);
                     matrices.method_22905(0.9F, 0.9F, 0.9F);
                  }
               } else if (item.method_7964().toString().toLowerCase().contains("TORCH".toLowerCase())) {
                  matrices.method_22905(1.5F, 1.5F, 1.5F);
                  matrices.method_22907(class_7833.field_40715.rotationDegrees(25 * l));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(5.0F));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(75 * l));
                  matrices.method_22904(0.2 * l, 0.2, 0.05);
               } else if ((
                     item.method_31574(class_1802.field_8276)
                        || item.method_31574(class_1802.field_8725)
                        || item.method_31574(class_1802.field_8865)
                        || item.method_31574(class_1802.field_8366)
                        || class_2248.method_9503(item.method_7909()).method_9564().method_26164(ConventionalBlockTags.GLASS_PANES)
                        || class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15463)
                        || class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_22414)
                        || item.method_31573(class_3489.field_15553)
                  )
                  && !class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15503)
                  && !class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_43170)
                  && !class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15501)) {
                  matrices.method_22904(0.0, 0.0, -0.1);
                  matrices.method_22907(class_7833.field_40715.rotationDegrees(5 * l));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(15.0F));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(75 * l));
               } else if (!item.method_31574(class_1802.field_16539)
                  && !item.method_31574(class_1802.field_22016)
                  && !item.method_31573(class_3489.field_40108)) {
                  matrices.method_22907(class_7833.field_40715.rotationDegrees(25 * l));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(5.0F));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(75 * l));
                  matrices.method_22904(0.2 * l, 0.2, 0.05);
                  if (class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15501)) {
                     matrices.method_22904(-0.2 * l, 0.0, 0.0);
                     matrices.method_22905(1.1F, 1.1F, 1.1F);
                  }
               } else {
                  float yawDelta = player.method_36454() - player.method_5791();
                  float pitchDelta = player.method_36455() - player.method_36455();
                  this.hmi$swingVelocityY += yawDelta * 0.015F * (float)tt;
                  this.hmi$swingVelocityY += swingProgress * 2.0F * (float)tt;
                  this.hmi$swingVelocityX += pitchDelta * 0.015F * (float)tt;
                  this.hmi$swingVelocityY = this.hmi$swingVelocityY - 0.1F * this.hmi$swingAngleY * (float)tt;
                  this.hmi$swingVelocityX = this.hmi$swingVelocityX - 0.1F * this.hmi$swingAngleX * (float)tt;
                  this.hmi$swingVelocityY = (float)(this.hmi$swingVelocityY * Math.pow(0.88F, tt));
                  this.hmi$swingVelocityX = (float)(this.hmi$swingVelocityX * Math.pow(0.88F, tt));
                  this.hmi$swingAngleY = this.hmi$swingAngleY + this.hmi$swingVelocityY * (float)tt;
                  this.hmi$swingAngleX = this.hmi$swingAngleX + this.hmi$swingVelocityX * (float)tt;
                  double currentSpeed = player.method_18798().method_1033();
                  this.hmi$swingVelocityZ = (float)(
                     this.hmi$swingVelocityZ
                        + (
                           bl2
                              ? (currentSpeed * -1.0 * 15.0 - this.hmi$swingVelocityZ) * 0.1F * tt
                              : (currentSpeed * 15.0 - this.hmi$swingVelocityZ) * 0.1F * tt
                        )
                  );
                  if ((currentSpeed > 0.09 && player.method_24828() || player.method_5681() || player.method_6101() && !player.method_24828())
                     && (Boolean)this.field_4050.field_1690.method_42448().method_41753()) {
                     Random random = new Random();
                     boolean randomBoolean = random.nextBoolean();
                     this.hmi$swingVelocityY += (float)(randomBoolean ? -5.5 * currentSpeed * tt : 5.5 * currentSpeed * tt);
                  }

                  matrices.method_22904(0.0, 0.0, -0.1);
                  matrices.method_22907(class_7833.field_40715.rotationDegrees(35 * l + this.hmi$swingAngleY));
                  matrices.method_22907(class_7833.field_40714.rotationDegrees(15.0F + this.hmi$swingAngleX));
                  matrices.method_22907(class_7833.field_40718.rotationDegrees(75 * l + this.hmi$swingVelocityZ));
                  if (item.method_31573(class_3489.field_40108)) {
                     matrices.method_22904(0.0, -0.1, 0.0);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(-45 * l));
                  }

                  matrices.method_22904(0.3 * l, -0.35, 0.0);
                  matrices.method_22904(0.0, 0.0, 0.1);
                  matrices.method_22905(1.5F, 1.5F, 1.5F);
               }

               if (item.method_7909() instanceof class_1747
                  && (
                     !item.method_31573(ConventionalItemTags.BUCKETS)
                           && item.method_7976() != class_1839.field_8950
                           && !item.method_31573(class_3489.field_15556)
                           && !item.method_31574(class_1802.field_8276)
                           && !item.method_31574(class_1802.field_8725)
                           && !item.method_31574(class_1802.field_8865)
                           && !item.method_31574(class_1802.field_8366)
                           && !class_2248.method_9503(item.method_7909()).method_9564().method_26164(ConventionalBlockTags.GLASS_PANES)
                           && !class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15463)
                           && !class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_22414)
                           && !item.method_31573(class_3489.field_15553)
                        || class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15503)
                  )
                  && !class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_43170)) {
                  class_1747 blockItem = (class_1747)item.method_7909();
                  class_776 blockRenderManager = class_310.method_1551().method_1541();
                  blockRenderManager.method_3349(blockItem.method_7711().method_9564());
                  matrices.method_22903();
                  if (!bl23) {
                     matrices.method_46416(-0.4F, 0.0F, 0.0F);
                  }

                  matrices.method_22905(0.4F, 0.4F, 0.4F);
                  matrices.method_22904(-0.9 * l, -0.45, -0.5);
                  if (class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15493)) {
                     matrices.method_22904(0.2 * l, -0.15, -0.2);
                  }

                  if (class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_24076)) {
                     matrices.method_22904(0.0, 0.1, 0.0);
                  }

                  if (item.method_31574(class_1802.field_8828)
                     || item.method_31574(class_1802.field_21086)
                     || class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_20339)
                     || class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15503)
                     || class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_15462)
                     || class_2248.method_9503(item.method_7909()).method_9564().method_26164(class_3481.field_44469)) {
                     this.hmi$vertVelocityYSlime = (float)(this.hmi$vertVelocityYSlime + swingProgress * 0.03 * (float)tt);
                     if ((
                           player.method_18798().method_1033() > 0.09 && player.method_24828()
                              || player.method_5681()
                              || player.method_20448()
                              || player.method_6101() && !player.method_24828()
                        )
                        && (Boolean)this.field_4050.field_1690.method_42448().method_41753()) {
                        Random random = new Random();
                        boolean randomBoolean = random.nextBoolean();
                        this.hmi$vertVelocityYSlime = this.hmi$vertVelocityYSlime + (float)(-0.05 * player.method_18798().method_1033() * (float)tt);
                     }

                     matrices.method_22905(1.0F, 1.0F + this.hmi$vertAngleYSlime * -2.0F, 1.0F);
                  }

                  class_2680 blockState = blockItem.method_7711().method_9564();
                  if (player.field_6012 - this.hmi$prevAge >= 100.0F) {
                     this.hmi$repPower = !this.hmi$repPower;
                     this.hmi$prevAge = player.field_6012;
                  }

                  if (blockItem.method_7711() == class_2246.field_10450 && this.hmi$repPower) {
                     blockState = (class_2680)blockState.method_11657(class_2462.field_10911, true);
                  }

                  if (blockItem.method_7711() == class_2246.field_10377 && this.hmi$repPower) {
                     blockState = (class_2680)blockState.method_11657(class_2286.field_10911, true);
                  }

                  if (blockItem.method_7711() == class_2246.field_10523 && player.method_5869()) {
                     blockState = (class_2680)blockState.method_11657(class_2459.field_11446, false);
                  }

                  if ((blockItem.method_7711() == class_2246.field_17350 || blockItem.method_7711() == class_2246.field_23860) && player.method_5869()) {
                     blockState = (class_2680)blockState.method_11657(class_3922.field_17352, false);
                  }

                  if (item.method_31573(class_3489.field_16444)) {
                     if (bl2) {
                        matrices.method_22904(0.9, 0.0, 0.8);
                     }

                     matrices.method_22907(class_7833.field_40716.rotationDegrees(90 * l));
                  }

                  blockRenderManager.method_3353(blockState, matrices, class_310.method_1551().method_22940().method_23000(), light, class_4608.field_21444);
                  matrices.method_22909();
               } else {
                  if (item.method_31573(ConventionalItemTags.TOOLS)
                        && !item.method_31573(class_3489.field_41890)
                        && !item.method_31573(class_3489.field_40109)
                        && item.method_7976() != class_1839.field_8950
                        && item.method_7923()
                     || item.method_7976() == class_1839.field_8953
                     || item.method_7976() == class_1839.field_27079
                     || this.hmiGetAttackDamage(item) != 0.0F
                     || item.method_7976() == class_1839.field_8949
                     || item.method_31574(class_1802.field_23254)
                     || item.method_31574(class_1802.field_8184)
                     || item.method_31574(class_1802.field_8378)
                     || item.method_31574(class_1802.field_8868)) {
                     if (item.method_31573(class_3489.field_42611) && !sharpSword) {
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(-60.0F * swing));
                        matrices.method_22904(0.0, 0.1 * swing, -0.1 * swing);
                     }

                     if (item.method_31573(class_3489.field_42615)) {
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(-80.0F * swing_rot));
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(30.0F * swing));
                     } else if (item.method_7976() == class_1839.field_8951) {
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(-40.0F * swing_rot));
                        matrices.method_22904(0.0, 0.1 * swing_rot, -0.1 * swing_rot);
                     } else if (item.method_7976() != class_1839.field_8949) {
                        matrices.method_22907(class_7833.field_40714.rotationDegrees(-25.0F * swing));
                        matrices.method_22904(0.0, 0.05 * swing, -0.05 * swing);
                     }
                  }

                  if (!item.method_31574(class_1802.field_8137) && (!item.method_31574(class_1802.field_8301) || !config.mb3DCompat.isValue())) {
                     this.hmi$netherCounter = 0.0F;
                  } else {
                     this.hmi$netherCounter = (float)(this.hmi$netherCounter + 0.9 * tt);
                     matrices.method_22904(0.0, 0.25 + 0.02 * class_3532.method_15374(this.hmi$netherCounter * 0.1F), 0.0);
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(3.0F * class_3532.method_15374(this.hmi$netherCounter * 0.2F)));
                     matrices.method_22905(
                        1.0F + 0.01F * class_3532.method_15374(this.hmi$netherCounter),
                        1.0F + 0.01F * class_3532.method_15374(this.hmi$netherCounter),
                        1.0F + 0.01F * class_3532.method_15374(this.hmi$netherCounter)
                     );
                  }

                  if (config.mb3DCompat.isValue()) {
                     if (item.method_31573(class_3489.field_42611)) {
                        matrices.method_22904(0.0, 0.2, 0.0);
                     }

                     if (item.method_31574(class_1802.field_8153) || item.method_31574(class_1802.field_8777) || item.method_31574(class_1802.field_8323)) {
                        this.hmi$vertVelocityYSlime = (float)(this.hmi$vertVelocityYSlime + swingProgress * 0.03 * (float)tt);
                        if ((
                              player.method_18798().method_1033() > 0.09 && player.method_24828()
                                 || player.method_5681()
                                 || player.method_20448()
                                 || player.method_6101() && !player.method_24828()
                           )
                           && (Boolean)this.field_4050.field_1690.method_42448().method_41753()) {
                           Random random = new Random();
                           boolean randomBoolean = random.nextBoolean();
                           this.hmi$vertVelocityYSlime = this.hmi$vertVelocityYSlime + (float)(-0.05 * player.method_18798().method_1033() * (float)tt);
                        }

                        matrices.method_22905(1.0F, 1.0F + this.hmi$vertAngleYSlime * -2.0F, 1.0F);
                     }
                  }

                  if (item.method_31573(class_3489.field_42615)) {
                     matrices.method_22904(0.07 * l, 0.0, 0.05);
                     matrices.method_22907(class_7833.field_40716.rotationDegrees(90 * l));
                     matrices.method_22907(class_7833.field_40714.rotationDegrees(-15.0F));
                  }

                  if (item.method_31574(class_1802.field_8810)) {
                  }

                  this.method_3233(player, item, bl23 ? class_811.field_4322 : class_811.field_4321, matrices, orderedRenderCommandQueue, light);
               }
            }

            matrices.method_22909();
            matrices.method_22909();
            this.hmi$isAttacking = this.field_4050.field_1690.field_1886.method_1434();
         }
      }
   }

   @Shadow
   protected abstract void method_3228(
      class_742 var1, float var2, float var3, class_1268 var4, float var5, class_1799 var6, float var7, class_4587 var8, class_11659 var9, int var10
   );
}
