package com.example.snowvisuals.mixin.world;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.CustomWorld;
import com.example.snowvisuals.module.render.NoFluids;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import java.awt.Color;
import net.minecraft.class_12206;
import net.minecraft.class_4184;
import net.minecraft.class_5636;
import net.minecraft.class_638;
import net.minecraft.class_758;
import net.minecraft.class_9779;
import net.minecraft.class_9848;
import net.minecraft.class_758.class_4596;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(class_758.class)
public class BackgroundRendererMixin {
   @Shadow
   private static boolean field_54018;
   @Unique
   private static boolean snowvisuals$fogWasForced;
   @Unique
   private static boolean snowvisuals$fogEnabledBeforeForce;

   @Inject(method = "method_71109", at = @At("HEAD"))
   private void snowvisuals$forceCustomFogBuffer(class_4596 fogType, CallbackInfoReturnable<GpuBufferSlice> cir) {
      try {
         if (CustomWorld.shouldOverrideFog(getCustomWorld())) {
            if (!snowvisuals$fogWasForced) {
               snowvisuals$fogEnabledBeforeForce = field_54018;
               snowvisuals$fogWasForced = true;
            }

            field_54018 = true;
         } else if (snowvisuals$fogWasForced) {
            field_54018 = snowvisuals$fogEnabledBeforeForce;
            snowvisuals$fogWasForced = false;
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(method = "method_62185", at = @At("RETURN"), cancellable = true)
   private void snowvisuals$overrideFogColor(
      class_4184 camera, float tickProgress, class_638 world, int viewDistance, float skyDarkness, CallbackInfoReturnable<Vector4f> cir
   ) {
      try {
         CustomWorld customWorld = getCustomWorld();
         if (shouldHideFluid(camera) && !CustomWorld.shouldOverrideFog(customWorld)) {
            int skyColor = (Integer)camera.method_75756().method_75689(class_12206.field_63746, tickProgress);
            cir.setReturnValue(
               new Vector4f(
                  class_9848.method_65101(skyColor), class_9848.method_65102(skyColor), class_9848.method_65103(skyColor), class_9848.method_65100(skyColor)
               )
            );
            return;
         }

         if (CustomWorld.shouldOverrideFog(customWorld)) {
            Color color = customWorld.getActiveFogColor();
            cir.setReturnValue(new Vector4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F));
         }
      } catch (Throwable var9) {
      }
   }

   @ModifyArgs(
      method = "method_3211(Lnet/minecraft/class_4184;ILnet/minecraft/class_9779;FLnet/minecraft/class_638;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_758;method_71110(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V")
   )
   private void snowvisuals$overrideFogDistances(
      Args args, class_4184 camera, int viewDistance, class_9779 renderTickCounter, float skyDarkness, class_638 world
   ) {
      try {
         if (shouldHideFluid(camera)) {
            float renderStart = (Float)args.get(5);
            float renderEnd = (Float)args.get(6);
            args.set(3, renderStart);
            args.set(4, renderEnd);
            args.set(7, renderEnd);
            args.set(8, renderEnd);
         }

         float renderEnd;
         if (CustomWorld.shouldOverrideFog(getCustomWorld()) && Float.isFinite(renderEnd = (Float)args.get(6)) && renderEnd > 0.01F) {
            float ratio = Math.min(0.95F, Math.max(0.0F, CustomWorld.fogStart.getValue().floatValue()));
            args.set(5, Math.min(renderEnd - 0.01F, renderEnd * ratio));
         }
      } catch (Throwable var9) {
      }
   }

   private static CustomWorld getCustomWorld() {
      return ModuleManager.INSTANCE == null ? null : ModuleManager.INSTANCE.getModule(CustomWorld.class);
   }

   private static boolean shouldHideFluid(class_4184 camera) {
      if (camera == null) {
         return false;
      }

      class_5636 type = camera.method_19334();
      return type == class_5636.field_27886 && NoFluids.isActive(NoFluids.water) || type == class_5636.field_27885 && NoFluids.isActive(NoFluids.lava);
   }
}
