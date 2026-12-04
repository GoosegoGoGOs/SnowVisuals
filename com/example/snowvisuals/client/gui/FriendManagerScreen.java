package com.example.snowvisuals.client.gui;

import com.example.snowvisuals.friend.FriendManager;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public class FriendManagerScreen extends class_437 {
   private class_342 nameField;

   public FriendManagerScreen() {
      super(class_2561.method_30163("Friend Manager"));
   }

   protected void method_25426() {
      int centerX = this.field_22789 / 2;
      int centerY = this.field_22790 / 2;
      this.nameField = new class_342(this.field_22793, centerX - 100, centerY - 150, 200, 20, class_2561.method_30163("Name"));
      this.nameField.method_1880(16);
      this.method_37063(this.nameField);
      this.method_37063(class_4185.method_46430(class_2561.method_30163("Add"), button -> {
         if (!this.nameField.method_1882().isEmpty()) {
            FriendManager.INSTANCE.addFriend(this.nameField.method_1882());
            this.nameField.method_1852("");
         }
      }).method_46434(centerX - 100, centerY - 120, 95, 20).method_46431());
      this.method_37063(class_4185.method_46430(class_2561.method_30163("Remove"), button -> {
         if (!this.nameField.method_1882().isEmpty()) {
            FriendManager.INSTANCE.removeFriend(this.nameField.method_1882());
            this.nameField.method_1852("");
         }
      }).method_46434(centerX + 5, centerY - 120, 95, 20).method_46431());
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      this.method_25420(context, mouseX, mouseY, deltaTicks);
      super.method_25394(context, mouseX, mouseY, deltaTicks);
      int centerX = this.field_22789 / 2;
      int centerY = this.field_22790 / 2;
      context.method_25300(this.field_22793, "Friends:", centerX, centerY - 90, 16777215);
      int y = centerY - 70;

      for (String friend : FriendManager.INSTANCE.getFriends()) {
         context.method_25300(this.field_22793, friend, centerX, y, 11184810);
         y += 12;
         if (y > this.field_22790 - 30) {
            break;
         }
      }
   }

   public boolean method_25421() {
      return false;
   }
}
