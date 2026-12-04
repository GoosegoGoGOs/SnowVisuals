package com.example.snowvisuals.client.gui;

import com.example.snowvisuals.util.friendscreen.FriendScreenClient;
import com.example.snowvisuals.util.friendscreen.FriendScreenClient$PlayerInfo;
import com.example.snowvisuals.util.render.RenderUtil;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_490;
import net.minecraft.class_745;
import net.minecraft.class_7923;

public final class FriendInventoryScreen extends class_437 {
   private static final class_2960 INVENTORY = class_2960.method_60656("textures/gui/container/inventory.png");
   private static final int BACKGROUND_WIDTH = 176;
   private static final int BACKGROUND_HEIGHT = 166;
   private final class_437 parent;
   private final String login;
   private final String displayName;
   private float animation;
   private class_745 previewPlayer;
   private List<class_2561> hoveredTooltip;

   public FriendInventoryScreen(class_437 parent, String login, String displayName) {
      super(class_2561.method_43470("Инвентарь друга"));
      this.parent = parent;
      this.login = login;
      this.displayName = displayName;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      this.animation = this.animation + (1.0F - this.animation) * class_3532.method_15363(deltaTicks * 0.18F, 0.0F, 1.0F);
      context.method_25294(0, 0, this.field_22789, this.field_22790, 1912602624);
      int x = (this.field_22789 - 176) / 2;
      int y = (this.field_22790 - 166) / 2;
      float ease = 1.0F - (float)Math.pow(1.0F - this.animation, 3.0);
      this.hoveredTooltip = null;
      context.method_51448().pushMatrix();

      try {
         context.method_51448().translate(this.field_22789 / 2.0F, this.field_22790 / 2.0F);
         context.method_51448().scale(0.86F + ease * 0.14F, 0.86F + ease * 0.14F);
         context.method_51448().translate(-this.field_22789 / 2.0F, -this.field_22790 / 2.0F);
         RenderUtil.drawTexture(context, INVENTORY, x, y, 176.0F, 166.0F, 0.0F, 0.0F, 176.0F, 166.0F, 256.0F, 256.0F, false);
         context.method_25303(this.field_22793, this.displayName, x + 8, y - 12, -11141291);
         FriendScreenClient$PlayerInfo info = FriendScreenClient.INSTANCE.getPlayerInfo(this.login);
         this.drawPlayerModel(context, info, x, y, mouseX, mouseY);
         this.drawInventory(context, info, x, y, mouseX, mouseY);
      } finally {
         context.method_51448().popMatrix();
      }

      if (this.hoveredTooltip != null && !this.hoveredTooltip.isEmpty()) {
         context.method_51434(this.field_22793, this.hoveredTooltip, mouseX, mouseY);
      }
   }

   private void drawInventory(class_332 context, FriendScreenClient$PlayerInfo info, int x, int y, int mouseX, int mouseY) {
      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            int slot = 9 + row * 9 + column;
            this.drawStack(
               context,
               info == null ? class_1799.field_8037 : stack(info.inventoryIds[slot], info.inventoryCounts[slot]),
               info == null ? null : info.inventoryTooltips[slot],
               x + 8 + column * 18,
               y + 84 + row * 18,
               mouseX,
               mouseY
            );
         }
      }

      for (int column = 0; column < 9; column++) {
         this.drawStack(
            context,
            info == null ? class_1799.field_8037 : stack(info.inventoryIds[column], info.inventoryCounts[column]),
            info == null ? null : info.inventoryTooltips[column],
            x + 8 + column * 18,
            y + 142,
            mouseX,
            mouseY
         );
      }

      for (int armor = 0; armor < 4; armor++) {
         this.drawStack(
            context,
            info == null ? class_1799.field_8037 : stack(info.equipmentIds[armor], info.equipmentCounts[armor]),
            info == null ? null : info.equipmentTooltips[armor],
            x + 8,
            y + 8 + armor * 18,
            mouseX,
            mouseY
         );
      }

      this.drawStack(
         context,
         info == null ? class_1799.field_8037 : stack(info.equipmentIds[5], info.equipmentCounts[5]),
         info == null ? null : info.equipmentTooltips[5],
         x + 77,
         y + 62,
         mouseX,
         mouseY
      );
   }

   private void drawStack(class_332 context, class_1799 stack, String[] tooltip, int x, int y, int mouseX, int mouseY) {
      if (!stack.method_7960()) {
         context.method_51427(stack, x, y);
         context.method_51431(this.field_22793, stack, x, y);
         if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
            this.hoveredTooltip = this.tooltipText(tooltip, stack);
         }
      }
   }

   private List<class_2561> tooltipText(String[] lines, class_1799 fallback) {
      List<class_2561> result = new ArrayList<>();
      if (lines != null) {
         for (int i = 0; i < lines.length; i++) {
            if (lines[i] != null && !lines[i].isBlank()) {
               result.add(i == 0 ? class_2561.method_43470(lines[i]) : class_2561.method_43470(lines[i]).method_27692(class_124.field_1080));
            }
         }
      }

      if (result.isEmpty()) {
         result.add(fallback.method_7964());
      }

      return result;
   }

   private void drawPlayerModel(class_332 context, FriendScreenClient$PlayerInfo info, int x, int y, int mouseX, int mouseY) {
      if (this.field_22787 != null && this.field_22787.field_1687 != null) {
         if (this.previewPlayer == null) {
            UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + this.displayName).getBytes(StandardCharsets.UTF_8));
            this.previewPlayer = new class_745(this.field_22787.field_1687, new GameProfile(uuid, this.displayName));
         }

         if (info != null) {
            this.previewPlayer.method_5673(class_1304.field_6169, stack(info.equipmentIds[0], info.equipmentCounts[0]));
            this.previewPlayer.method_5673(class_1304.field_6174, stack(info.equipmentIds[1], info.equipmentCounts[1]));
            this.previewPlayer.method_5673(class_1304.field_6172, stack(info.equipmentIds[2], info.equipmentCounts[2]));
            this.previewPlayer.method_5673(class_1304.field_6166, stack(info.equipmentIds[3], info.equipmentCounts[3]));
            this.previewPlayer.method_5673(class_1304.field_6173, stack(info.equipmentIds[4], info.equipmentCounts[4]));
            this.previewPlayer.method_5673(class_1304.field_6171, stack(info.equipmentIds[5], info.equipmentCounts[5]));
         }

         class_1309 model = this.previewPlayer;

         for (class_1657 player : this.field_22787.field_1687.method_18456()) {
            if (player.method_5477().getString().equalsIgnoreCase(this.displayName)) {
               model = player;
               break;
            }
         }

         class_490.method_2486(context, x + 26, y + 8, x + 75, y + 78, 30, 0.0625F, x + 51 - mouseX, y + 38 - mouseY, model);
      }
   }

   private static class_1799 stack(String value, int count) {
      if (value != null && !value.isBlank() && count > 0) {
         class_2960 id = class_2960.method_12829(value);
         if (id == null) {
            return class_1799.field_8037;
         }

         class_1792 item = (class_1792)class_7923.field_41178.method_63535(id);
         return item == null ? class_1799.field_8037 : new class_1799(item, count);
      } else {
         return class_1799.field_8037;
      }
   }

   public void method_25419() {
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }
}
