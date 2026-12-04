package com.example.snowvisuals.mixin.accessor;

import net.minecraft.class_744;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_746.class)
public interface ClientPlayerEntityAccessor {
   @Accessor("field_3913")
   class_744 snowvisuals$getInput();
}
