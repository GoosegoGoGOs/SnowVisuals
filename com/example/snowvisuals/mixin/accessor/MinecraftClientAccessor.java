package com.example.snowvisuals.mixin.accessor;

import net.minecraft.class_310;
import net.minecraft.class_320;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_310.class)
public interface MinecraftClientAccessor {
   @Accessor("field_1752")
   void setItemUseCooldown(int var1);

   @Accessor("field_1752")
   int getItemUseCooldown();

   @Invoker("method_1536")
   boolean invokeDoAttack();

   @Invoker("method_1583")
   void invokeDoItemUse();

   @Mutable
   @Accessor("field_1726")
   void setSession(class_320 var1);
}
