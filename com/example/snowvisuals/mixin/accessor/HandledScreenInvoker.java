package com.example.snowvisuals.mixin.accessor;

import net.minecraft.class_1735;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_465.class)
public interface HandledScreenInvoker {
   @Invoker("method_64240")
   class_1735 snowvisuals$getSlotAt(double var1, double var3);
}
