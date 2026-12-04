package com.example.snowvisuals.mixin.accessor;

import net.minecraft.class_7172;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_7172.class)
public interface SimpleOptionAccessor {
   @Accessor("field_37868")
   Object getRawValue();

   @Accessor("field_37868")
   void setRawValue(Object var1);
}
