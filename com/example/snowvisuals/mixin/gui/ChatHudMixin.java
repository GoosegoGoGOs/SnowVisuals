package com.example.snowvisuals.mixin.gui;

import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.ChatHelper;
import com.example.snowvisuals.module.misc.Globals;
import com.example.snowvisuals.module.misc.StreamerMode;
import com.example.snowvisuals.module.render.Animations;
import com.example.snowvisuals.module.render.SpeechBubbles;
import com.example.snowvisuals.util.registry.GlobalsIconText;
import com.example.snowvisuals.util.registry.GlobalsRegistry;
import com.example.snowvisuals.util.render.RenderUtil;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_303;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_338;
import net.minecraft.class_3532;
import net.minecraft.class_5250;
import net.minecraft.class_5481;
import net.minecraft.class_7469;
import net.minecraft.class_7591;
import net.minecraft.class_303.class_7590;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(class_338.class)
public abstract class ChatHudMixin {
   @Shadow
   private List<class_7590> field_2064;
   @Shadow
   private List<class_303> field_2061;
   @Unique
   private String lastMessageString = null;
   @Unique
   private int spamCount = 1;
   @Unique
   private final Map<Integer, Long> snowvisuals$chatAnimationStarts = new HashMap<>();
   @Unique
   private final IdentityHashMap<class_5481, Integer> snowvisuals$visibleLineTimes = new IdentityHashMap<>();
   @Unique
   private long snowvisuals$chatAnimationNow = 0L;
   @Unique
   private boolean snowvisuals$chatAnimationMatrixPushed = false;
   @Unique
   private static final class_2960 GLOBALS_LOGO = class_2960.method_60655("snowvisuals", "textures/logoaura_globals.png");
   @Unique
   private static final int CHAT_TEX_SIZE = 128;
   @Unique
   private static final int CHAT_DISP = 12;
   @Unique
   private static final int CHAT_GAP = 2;
   @Unique
   private int snowvisuals$chatIconX = Integer.MIN_VALUE;
   @Unique
   private int snowvisuals$chatIconY = Integer.MIN_VALUE;

   @ModifyVariable(method = "method_1812(Lnet/minecraft/class_2561;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private class_2561 modifyMessage(class_2561 message) {
      return this.snowvisuals$gradientPrefix(StreamerMode.replaceInChatText(message));
   }

   @Inject(method = "method_1808", at = @At("HEAD"), cancellable = true, require = 0)
   private void onClear(boolean clearHistory, CallbackInfo ci) {
      ChatHelper module = ModuleManager.INSTANCE.getModule(ChatHelper.class);
      if (module != null && module.isEnabled() && ChatHelper.keepHistory.getValue()) {
         ci.cancel();
      }
   }

   @ModifyVariable(
      method = "method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private class_2561 onAddMessageModify(class_2561 message) {
      message = this.snowvisuals$gradientPrefix(message);
      message = this.snowvisuals$globalsPrefix(message);
      ChatHelper module = ModuleManager.INSTANCE.getModule(ChatHelper.class);
      if (module != null && module.isEnabled() && ChatHelper.antiSpam.getValue()) {
         String currentString = message.getString();
         if (this.lastMessageString != null && currentString.equals(this.lastMessageString)) {
            this.spamCount++;
            return message.method_27661().method_10852(class_2561.method_43470(" (x" + this.spamCount + ")").method_27692(class_124.field_1063));
         }

         this.lastMessageString = currentString;
         this.spamCount = 1;
      }

      return message;
   }

   @Unique
   private class_2561 snowvisuals$globalsPrefix(class_2561 message) {
      if (message != null && Globals.shouldShowIcon()) {
         String content = message.getString().toLowerCase(Locale.ROOT);

         for (String player : GlobalsRegistry.getPlayers()) {
            if (!player.isEmpty() && content.contains(player)) {
               return GlobalsIconText.prefix(message);
            }
         }

         return message;
      } else {
         return message;
      }
   }

   @Unique
   private class_2561 snowvisuals$gradientPrefix(class_2561 message) {
      if (message == null) {
         return message;
      }

      String raw = message.getString();
      String prefix = "[SnowVisuals]";
      int index = raw.indexOf("[SnowVisuals]");
      if (index < 0) {
         return message;
      }

      class_5250 result = class_2561.method_43473();
      if (index > 0) {
         result.method_10852(class_2561.method_43470(raw.substring(0, index)));
      }

      int[] colors = new int[]{16726832, 16730678, 16734780, 16740420, 16747085, 16754268, 16742504, 16732754, 15021108, 12918568, 11015199, 8326679};

      for (int i = 0; i < prefix.length(); i++) {
         int color = colors[Math.min(colors.length - 1, i)];
         result.method_10852(class_2561.method_43470(String.valueOf(prefix.charAt(i))).method_27694(style -> style.method_36139(color).method_10982(true)));
      }

      int restStart = index + prefix.length();
      if (restStart < raw.length()) {
         this.snowvisuals$appendAuraRest(result, raw.substring(restStart));
      }

      return result;
   }

   @Unique
   private void snowvisuals$appendAuraRest(class_5250 result, String rest) {
      String stripped = class_124.method_539(rest);
      if (stripped == null) {
         stripped = rest;
      }

      int firstText = 0;

      while (firstText < stripped.length() && Character.isWhitespace(stripped.charAt(firstText))) {
         firstText++;
      }

      if (firstText > 0) {
         result.method_10852(class_2561.method_43470(stripped.substring(0, firstText)).method_27692(class_124.field_1080));
      }

      String body;
      int separator;
      if ((separator = (body = stripped.substring(firstText)).indexOf(" - ")) > 0 && body.indexOf(32) == separator) {
         result.method_10852(class_2561.method_43470(body.substring(0, separator)).method_27694(style -> style.method_36139(16726832)));
         result.method_10852(class_2561.method_43470(body.substring(separator)).method_27692(class_124.field_1080));
      } else {
         result.method_10852(class_2561.method_43470(body).method_27692(class_124.field_1080));
      }
   }

   @Inject(method = "method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V", at = @At("HEAD"))
   private void onAddMessage(class_2561 message, class_7469 signature, class_7591 indicator, CallbackInfo ci) {
      if (message != null) {
         SpeechBubbles.ingest(message.getString());
      }

      ChatHelper module;
      if ((module = ModuleManager.INSTANCE.getModule(ChatHelper.class)) != null && module.isEnabled() && ChatHelper.antiSpam.getValue() && this.spamCount > 1) {
         if (!this.field_2061.isEmpty()) {
            this.field_2061.remove(0);
         }

         if (!this.field_2064.isEmpty()) {
            int addedTime = this.field_2064.get(0).comp_895();
            this.field_2064.removeIf(line -> line.comp_895() == addedTime);
         }
      }
   }

   @Inject(method = "method_75804", at = @At("HEAD"), require = 0)
   private void snowvisuals$prepareChatAnimation(
      class_332 context, class_327 textRenderer, int currentTick, int mouseX, int mouseY, boolean focused, boolean bl, CallbackInfo ci
   ) {
      this.snowvisuals$chatAnimationMatrixPushed = false;
      this.snowvisuals$visibleLineTimes.clear();
      this.snowvisuals$chatAnimationNow = System.currentTimeMillis();
      if (!this.snowvisuals$isChatAnimationEnabled()) {
         this.snowvisuals$chatAnimationStarts.clear();
      } else {
         for (class_7590 line : this.field_2064) {
            this.snowvisuals$visibleLineTimes.put(line.comp_896(), line.comp_895());
            int ageTicks = currentTick - line.comp_895();
            if (ageTicks >= 0 && ageTicks <= 2 && !this.snowvisuals$chatAnimationStarts.containsKey(line.comp_895())) {
               this.snowvisuals$chatAnimationStarts.put(line.comp_895(), this.snowvisuals$chatAnimationNow);
            }
         }

         Iterator<Entry<Integer, Long>> iterator = this.snowvisuals$chatAnimationStarts.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<Integer, Long> entry = iterator.next();
            if (this.snowvisuals$chatAnimationNow - entry.getValue() > 260L) {
               iterator.remove();
            }
         }

         long newestStart = 0L;

         for (long started : this.snowvisuals$chatAnimationStarts.values()) {
            newestStart = Math.max(newestStart, started);
         }

         float progress;
         if (newestStart > 0L && (progress = class_3532.method_15363((float)(this.snowvisuals$chatAnimationNow - newestStart) / 170.0F, 0.0F, 1.0F)) < 1.0F) {
            float eased = 1.0F - (float)Math.pow(1.0F - progress, 3.0);
            context.method_51448().pushMatrix();
            context.method_51448().translate(-Math.round((1.0F - eased) * 34.0F), 0.0F);
            this.snowvisuals$chatAnimationMatrixPushed = true;
         }
      }
   }

   @Inject(method = "method_75804", at = @At("RETURN"), require = 0)
   private void snowvisuals$finishChatAnimation(
      class_332 context, class_327 textRenderer, int currentTick, int mouseX, int mouseY, boolean focused, boolean bl, CallbackInfo ci
   ) {
      if (this.snowvisuals$chatAnimationMatrixPushed) {
         context.method_51448().popMatrix();
         this.snowvisuals$chatAnimationMatrixPushed = false;
      }
   }

   @Unique
   private boolean snowvisuals$isChatAnimationEnabled() {
      Animations animations = Animations.INSTANCE;
      return animations != null && animations.isEnabled() && animations.isModeEnabled("Анимация чата");
   }

   @ModifyArgs(
      method = "method_75804",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;drawTextWithShadow(Lnet/minecraft/class_327;Lnet/minecraft/class_5481;III)I", ordinal = 0),
      require = 0
   )
   private void shiftGlobalsChatText(Args args) {
      this.snowvisuals$chatIconX = Integer.MIN_VALUE;
      if (Globals.shouldShowIcon()) {
         Set<String> globalsPlayers = GlobalsRegistry.getPlayers();
         if (!globalsPlayers.isEmpty()) {
            class_5481 orderedText = (class_5481)args.get(1);
            if (orderedText != null) {
               StringBuilder sb = new StringBuilder(80);
               orderedText.accept((index, style, codePoint) -> {
                  sb.appendCodePoint(codePoint);
                  return sb.length() < 80;
               });
               String content = sb.toString();
               if (content.indexOf(57344) < 0) {
                  String contentLower = content.toLowerCase(Locale.ROOT);
                  boolean found = false;
                  int lt = content.indexOf(60);
                  int gt = lt >= 0 ? content.indexOf(62, lt) : -1;
                  Object senderName;
                  if (lt >= 0
                     && gt > lt
                     && !((String)(senderName = content.substring(lt + 1, gt).trim())).isEmpty()
                     && GlobalsRegistry.isGlobalsPlayer((String)senderName)) {
                     found = true;
                  }

                  if (!found) {
                     for (String name : globalsPlayers) {
                        if (contentLower.contains(name)) {
                           found = true;
                           break;
                        }
                     }
                  }

                  if (found) {
                     int x = (Integer)args.get(2);
                     int y = (Integer)args.get(3);
                     this.snowvisuals$chatIconX = x;
                     this.snowvisuals$chatIconY = y + -1 + 2;
                     args.set(2, x + 12 + 2);
                  }
               }
            }
         }
      }
   }

   @Inject(
      method = "method_75804",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_332;drawTextWithShadow(Lnet/minecraft/class_327;Lnet/minecraft/class_5481;III)I",
         ordinal = 0,
         shift = Shift.AFTER
      ),
      require = 0
   )
   private void drawGlobalsChatIcon(
      class_332 context, class_327 textRenderer, int currentTick, int mouseX, int mouseY, boolean focused, boolean bl, CallbackInfo ci
   ) {
      if (this.snowvisuals$chatIconX != Integer.MIN_VALUE) {
         context.method_51448().pushMatrix();
         context.method_51448().translate(this.snowvisuals$chatIconX, this.snowvisuals$chatIconY);
         RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.drawTexture(context, GLOBALS_LOGO, 0.0F, 0.0F, 12.0F, 12.0F, 0.0F, 0.0F, 128.0F, 128.0F, 128.0F, 128.0F, true);
         RenderUtil.shaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         context.method_51448().popMatrix();
         this.snowvisuals$chatIconX = Integer.MIN_VALUE;
      }
   }
}
