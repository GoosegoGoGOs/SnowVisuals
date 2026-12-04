package com.example.snowvisuals.mixin.accessor;

import net.minecraft.class_1306;
import net.minecraft.class_4587;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_759.class)
public interface HeldItemRendererAccessor {
   @Invoker("method_65816")
   void invokeSwingArm(float var1, class_4587 var2, int var3, class_1306 var4);
}
