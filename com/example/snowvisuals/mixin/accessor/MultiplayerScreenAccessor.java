package com.example.snowvisuals.mixin.accessor;

import net.minecraft.class_4267;
import net.minecraft.class_500;
import net.minecraft.class_641;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_500.class)
public interface MultiplayerScreenAccessor {
   @Accessor("field_3040")
   class_641 getServerList();

   @Accessor("field_3043")
   class_4267 getServerListWidget();
}
