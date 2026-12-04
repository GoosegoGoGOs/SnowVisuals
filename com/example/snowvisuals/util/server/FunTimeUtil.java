package com.example.snowvisuals.util.server;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_310;
import net.minecraft.class_8646;
import net.minecraft.class_9011;

public final class FunTimeUtil {
   private static final Pattern BALANCE_PATTERN = Pattern.compile(
      "(?:Balance|Баланс|Money|Деньги|Coins|Монет[а-я]*|Purse|Кошелек|\\$)\\D*(\\d[\\d\\s,.]*[kKmM]?)", 2
   );

   private FunTimeUtil() {
   }

   public static boolean isFunTimeServer(class_310 mc) {
      if (mc != null && mc.method_1558() != null) {
         String address = mc.method_1558().field_3761;
         return address != null && address.toLowerCase().contains("funtime");
      } else {
         return false;
      }
   }

   public static double getPlayerBalance(class_310 mc) {
      if (mc != null && mc.field_1687 != null) {
         class_269 scoreboard = mc.field_1687.method_8428();
         class_266 objective = scoreboard.method_1189(class_8646.field_45157);
         if (objective == null) {
            return -1.0;
         }

         for (class_9011 entry : scoreboard.method_1184(objective)) {
            class_268 team = scoreboard.method_1164(entry.comp_2127());
            class_2561 name = class_268.method_1142(team, class_2561.method_43470(entry.comp_2127()));
            String text = class_124.method_539(name.getString());
            if (text != null) {
               Matcher matcher = BALANCE_PATTERN.matcher(text);
               if (matcher.find()) {
                  return parseBalanceString(matcher.group(1));
               }
            }
         }

         return -1.0;
      } else {
         return -1.0;
      }
   }

   public static long parseSuffixedValue(String input) {
      if (input != null && !input.isEmpty()) {
         String clean = input.trim().toLowerCase().replaceAll("[,\\s]", "");
         long multiplier = 1L;
         if (clean.endsWith("кк") || clean.endsWith("kk") || clean.endsWith("m") || clean.endsWith("м")) {
            multiplier = 1000000L;
            clean = !clean.endsWith("кк") && !clean.endsWith("kk") ? clean.substring(0, clean.length() - 1) : clean.substring(0, clean.length() - 2);
         } else if (clean.endsWith("к") || clean.endsWith("k")) {
            multiplier = 1000L;
            clean = clean.substring(0, clean.length() - 1);
         }

         try {
            return (long)(Double.parseDouble(clean) * multiplier);
         } catch (NumberFormatException var5) {
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   private static double parseBalanceString(String text) {
      String clean = text.replaceAll("[,\\s]", "");
      double multiplier = 1.0;
      String lower = clean.toLowerCase();
      if (lower.endsWith("k")) {
         multiplier = 1000.0;
         clean = clean.substring(0, clean.length() - 1);
      } else if (lower.endsWith("m")) {
         multiplier = 1000000.0;
         clean = clean.substring(0, clean.length() - 1);
      }

      try {
         return Double.parseDouble(clean) * multiplier;
      } catch (NumberFormatException var6) {
         return -1.0;
      }
   }
}
