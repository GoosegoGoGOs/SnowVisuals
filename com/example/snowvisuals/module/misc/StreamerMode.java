package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.StringSetting;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_310;
import net.minecraft.class_5250;
import net.minecraft.class_5251;
import net.minecraft.class_8646;

public class StreamerMode extends Module {
   public static final int MAX_NAME_LENGTH = 12;
   public static final StringSetting customName = new StringSetting("Новое имя", "SnowVisuals");
   public static final StringSetting anarchyName = new StringSetting("Анархия", "777");
   private class_2561 originalHeader = null;
   private final Map<String, class_2561> originalTeamPrefixes = new HashMap<>();
   private final Map<String, class_2561> originalTeamSuffixes = new HashMap<>();
   private static volatile String cachedUsername = null;
   private static volatile String cachedCustomName = null;
   private static final ThreadLocal<Boolean> isReplacing = ThreadLocal.withInitial(() -> false);

   public StreamerMode() {
      super("StreamerMode", "Скрывает никнейм игрока", Category.MISC);
      this.addSettings(customName, anarchyName);
   }

   public static String limitStreamerValue(String value) {
      if (value == null) {
         return "";
      } else {
         return value.length() > 12 ? value.substring(0, 12) : value;
      }
   }

   public static String getReplacedName(String original) {
      if (original == null) {
         return null;
      }

      if (isReplacing.get()) {
         return original;
      }

      if (ModuleManager.INSTANCE == null) {
         return original;
      }

      try {
         isReplacing.set(true);
         StreamerMode module;
         if (cachedUsername != null && (module = ModuleManager.INSTANCE.getModule(StreamerMode.class)) != null && module.isEnabled()) {
            if (!cachedUsername.isEmpty() && original.contains(cachedUsername)) {
               return original.replace(cachedUsername, customName.getValue());
            }

            return original;
         }

         module = ModuleManager.INSTANCE.getModule(StreamerMode.class);
         if (module == null || !module.isEnabled()) {
            return original;
         }

         class_310 client = class_310.method_1551();
         if (client == null || client.method_1548() == null) {
            return original;
         }

         String username = client.method_1548().method_1676();
         if (username != null && !username.isEmpty() && original.contains(username)) {
            return original.replace(username, customName.getValue());
         }
      } catch (Exception e) {
         return original;
      } finally {
         isReplacing.set(false);
      }

      return original;
   }

   public static class_2561 replaceInText(class_2561 original) {
      if (original == null) {
         return null;
      }

      if (ModuleManager.INSTANCE == null) {
         return original;
      }

      StreamerMode module = ModuleManager.INSTANCE.getModule(StreamerMode.class);
      if (module != null && module.isEnabled()) {
         class_310 client = class_310.method_1551();
         if (client != null && client.method_1548() != null) {
            String username = client.method_1548().method_1676();
            if (username != null && !username.isEmpty()) {
               String fullText = original.getString();
               return (class_2561)(!fullText.contains(username) ? original : deepReplace(original, username, customName.getValue()));
            } else {
               return original;
            }
         } else {
            return original;
         }
      } else {
         return original;
      }
   }

   public static class_2561 replaceInChatText(class_2561 original) {
      if (original != null && ModuleManager.INSTANCE != null) {
         StreamerMode module = ModuleManager.INSTANCE.getModule(StreamerMode.class);
         if (module != null && module.isEnabled()) {
            class_310 client = class_310.method_1551();
            if (client != null && client.method_1548() != null) {
               String username = client.method_1548().method_1676();
               String replacement = customName.getValue();
               if (username != null && !username.isEmpty() && replacement != null) {
                  String fullText = original.getString();
                  if (fullText.contains(username)) {
                     return deepReplaceChat(original, username, replacement);
                  } else {
                     return (class_2561)(!replacement.isEmpty() && fullText.contains(replacement)
                        ? deepReplaceChat(original, replacement, replacement)
                        : original);
                  }
               } else {
                  return original;
               }
            } else {
               return original;
            }
         } else {
            return original;
         }
      } else {
         return original;
      }
   }

   private static class_5250 deepReplace(class_2561 text, String target, String replacement) {
      String content = text.method_27662().getString();
      class_5250 result = !content.isEmpty() && content.contains(target)
         ? class_2561.method_43470(content.replace(target, replacement)).method_10862(text.method_10866())
         : text.method_27662().method_10862(text.method_10866());

      for (class_2561 sibling : text.method_10855()) {
         result.method_10852(deepReplace(sibling, target, replacement));
      }

      return result;
   }

   private static class_5250 deepReplaceChat(class_2561 text, String target, String replacement) {
      String content = text.method_27662().getString();
      class_5250 result;
      if (!content.isEmpty() && content.contains(target)) {
         class_2583 originalStyle = text.method_10866();
         class_2583 ordinaryChatStyle = originalStyle.method_27703((class_5251)null);
         result = class_2561.method_43473().method_10862(ordinaryChatStyle);
         int from = 0;

         int match;
         while ((match = content.indexOf(target, from)) >= 0) {
            if (match > from) {
               result.method_10852(class_2561.method_43470(content.substring(from, match)).method_10862(originalStyle));
            }

            result.method_10852(class_2561.method_43470(replacement).method_10862(ordinaryChatStyle));
            from = match + target.length();
         }

         if (from < content.length()) {
            result.method_10852(class_2561.method_43470(content.substring(from)).method_10862(originalStyle));
         }
      } else {
         result = text.method_27662().method_10862(text.method_10866());
      }

      for (class_2561 sibling : text.method_10855()) {
         result.method_10852(deepReplaceChat(sibling, target, replacement));
      }

      return result;
   }

   @Override
   public void onTick() {
      String limitedCustom = limitStreamerValue(customName.getValue());
      if (!limitedCustom.equals(customName.getValue())) {
         customName.setValue(limitedCustom);
      }

      String limitedAnarchy;
      if (!(limitedAnarchy = limitStreamerValue(anarchyName.getValue())).equals(anarchyName.getValue())) {
         anarchyName.setValue(limitedAnarchy);
      }

      if (this.mc.field_1724 != null && this.mc.method_1548() != null) {
         cachedUsername = this.mc.method_1548().method_1676();
         cachedCustomName = customName.getValue();
      }

      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         class_269 scoreboard = this.mc.field_1687.method_8428();
         if (scoreboard != null) {
            class_266 objective = scoreboard.method_1189(class_8646.field_45157);
            if (objective != null) {
               class_2561 header = this.originalHeader != null ? this.originalHeader : objective.method_1114();
               String headerString = header.getString();
               if (headerString.contains("Анархия")) {
                  if (this.originalHeader == null) {
                     this.originalHeader = header;
                  }

                  String numberPart = anarchyName.getValue();
                  class_5250 lightning = class_2561.method_43470("⚡ ")
                     .method_10862(class_2583.field_24360.method_10977(class_124.field_1065).method_10982(true));
                  class_5250 anarchyText = class_2561.method_43470("Анархия-" + numberPart)
                     .method_10862(class_2583.field_24360.method_10977(class_124.field_1079).method_10982(true));
                  class_5250 styled = class_2561.method_43473().method_10852(lightning).method_10852(anarchyText);
                  objective.method_1121(styled);
               }

               String username = cachedUsername;
               String replacement = customName.getValue();
               if (username != null && !username.isEmpty() && replacement != null) {
                  for (class_268 team : scoreboard.method_1159()) {
                     String teamName = team.method_1197();
                     class_2561 prefix = this.originalTeamPrefixes.getOrDefault(teamName, team.method_1144());
                     class_2561 suffix = this.originalTeamSuffixes.getOrDefault(teamName, team.method_1136());
                     if (prefix.getString().contains(username)) {
                        this.originalTeamPrefixes.putIfAbsent(teamName, prefix);
                        team.method_1138(deepReplace(prefix, username, replacement));
                     }

                     if (suffix.getString().contains(username)) {
                        this.originalTeamSuffixes.putIfAbsent(teamName, suffix);
                        team.method_1139(deepReplace(suffix, username, replacement));
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      class_269 scoreboard;
      if (this.mc.field_1687 != null && this.mc.field_1724 != null && (scoreboard = this.mc.field_1687.method_8428()) != null) {
         class_266 objective = scoreboard.method_1189(class_8646.field_45157);
         if (objective != null && this.originalHeader != null) {
            objective.method_1121(this.originalHeader);
         }

         for (class_268 team : scoreboard.method_1159()) {
            String teamName = team.method_1197();
            class_2561 prefix = this.originalTeamPrefixes.get(teamName);
            class_2561 suffix = this.originalTeamSuffixes.get(teamName);
            if (prefix != null) {
               team.method_1138(prefix);
            }

            if (suffix != null) {
               team.method_1139(suffix);
            }
         }
      }

      this.originalHeader = null;
      this.originalTeamPrefixes.clear();
      this.originalTeamSuffixes.clear();
      cachedCustomName = null;
   }
}
