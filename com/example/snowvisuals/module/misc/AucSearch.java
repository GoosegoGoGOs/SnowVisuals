package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_310;

public class AucSearch extends Module {
   private final BindSetting searchBind = new BindSetting("Кнопка поиска", -1);
   private boolean searchBindPressed;

   public AucSearch() {
      super("AucSearch", "Поиск предмета на аукционе", Category.MISC);
      this.addSettings(this.searchBind);
   }

   @Override
   public void onDisable() {
      this.searchBindPressed = false;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.method_1562() != null) {
         int key = this.searchBind.getValue();
         if (key != -1 && this.mc.field_1755 == null) {
            boolean pressed = BindSetting.isPressed(this.mc.method_22683().method_4490(), key);
            if (pressed && !this.searchBindPressed) {
               this.searchHeldItem();
            }

            this.searchBindPressed = pressed;
         } else {
            this.searchBindPressed = false;
         }
      } else {
         this.searchBindPressed = false;
      }
   }

   private void searchHeldItem() {
      class_1799 stack = this.mc.field_1724.method_6047();
      if (!stack.method_7960()) {
         String query = sanitizeQuery(stack.method_7964().getString());
         if (!query.isEmpty()) {
            this.mc.field_1724.field_3944.method_45730("ah search " + query);
         }
      }
   }

   public static boolean searchStack(class_310 client, class_1799 stack) {
      if (client != null && client.field_1724 != null && client.field_1724.field_3944 != null && stack != null && !stack.method_7960()) {
         String query = sanitizeQuery(stack.method_7964().getString());
         if (query.isEmpty()) {
            return false;
         }

         client.field_1724.field_3944.method_45730("ah search " + query);
         return true;
      } else {
         return false;
      }
   }

   public static String sanitizeQuery(String raw) {
      String stripped = class_124.method_539(raw);
      if (stripped == null) {
         stripped = raw;
      }

      StringBuilder builder = new StringBuilder(stripped.length());
      boolean pendingSpace = false;
      int i = 0;

      while (i < stripped.length()) {
         int codePoint = stripped.codePointAt(i);
         i += Character.charCount(codePoint);
         if (Character.isLetterOrDigit(codePoint)) {
            if (pendingSpace && !builder.isEmpty()) {
               builder.append(' ');
            }

            builder.appendCodePoint(codePoint);
            pendingSpace = false;
         } else if (Character.isWhitespace(codePoint)) {
            pendingSpace = builder.length() > 0;
         }
      }

      return builder.toString().trim();
   }
}
