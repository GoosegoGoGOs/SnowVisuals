package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.client.chat.ClientDotSuggestions;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_342;
import net.minecraft.class_4717;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4717.class)
public abstract class ChatInputSuggestorMixin {
   @Shadow
   @Final
   private class_342 field_21599;
   @Shadow
   private CompletableFuture<Suggestions> field_21611;

   @Invoker("method_23937")
   protected abstract void snowvisuals$showCommandSuggestions();

   @Inject(method = "method_23934", at = @At("TAIL"), require = 0)
   private void snowvisuals$clientDotSuggestions(CallbackInfo ci) {
      String s = this.field_21599.method_1882();
      if (s.startsWith(".") && !s.startsWith("../")) {
         int cursor = this.field_21599.method_1881();
         CompletableFuture fut = ClientDotSuggestions.buildFuture(s, cursor);
         fut.thenRun(() -> {
            if (fut.isDone()) {
               Suggestions sugs = (Suggestions)fut.join();
               if (!sugs.getList().isEmpty()) {
                  this.field_21611 = fut;
                  this.snowvisuals$showCommandSuggestions();
               }
            }
         });
      }
   }
}
