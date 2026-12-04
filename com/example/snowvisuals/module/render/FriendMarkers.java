package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.friend.FriendManager;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.friend.FriendHubClient;
import com.example.snowvisuals.util.friend.FriendHubClient$State;
import com.example.snowvisuals.util.render.WorldOcclusion;
import java.awt.Color;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_742;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;

public class FriendMarkers extends Module {
   private final BooleanSetting connectHub = new BooleanSetting("Auto connect", true);
   private final BooleanSetting showOfflineHubFriends = new BooleanSetting("Use local list", true);
   private final NumberSetting range = new NumberSetting("Range", 96.0, 16.0, 160.0, 4.0);
   private final NumberSetting scale = new NumberSetting("Scale", 1.0, 0.6, 1.8, 0.05);
   private final NumberSetting height = new NumberSetting("Height", 0.35, 0.0, 1.2, 0.05);
   private final ColorSetting color = new ColorSetting("Color", new Color(90, 255, 150));
   private long lastPresenceMs;

   public FriendMarkers() {
      super("FriendMarkers", "Shows marks above friends and group members", Category.MARKS);
      this.addSettings(this.connectHub, this.showOfflineHubFriends, this.range, this.scale, this.height, this.color);
      this.setEnabledSilently(true);
   }

   @Override
   public void onTick() {
      if (this.connectHub.getValue()) {
         FriendHubClient hub = FriendHubClient.INSTANCE;
         if (hub.getState() == FriendHubClient$State.DISCONNECTED) {
            hub.connect(FriendHubClient.DEFAULT_URL);
         } else {
            long now = System.currentTimeMillis();
            if (hub.getState() == FriendHubClient$State.CONNECTED && now - this.lastPresenceMs >= 5000L) {
               this.lastPresenceMs = now;
               hub.sendPresenceFromMc();
            }
         }
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         float tickDelta = context.tickCounter().method_60637(true);
         class_243 cameraPos = context.camera().method_71156();
         double maxDistanceSq = this.range.getValue() * this.range.getValue();

         for (class_742 player : this.mc.field_1687.method_18456()) {
            String name;
            if (player != this.mc.field_1724
               && player.method_5805()
               && !player.method_5767()
               && !(player.method_5858(this.mc.field_1724) > maxDistanceSq)
               && this.isFriend(name = player.method_5477().getString())
               && WorldOcclusion.isEntityVisible(player, cameraPos, tickDelta)) {
               this.renderFriendLabel(context, player, name, cameraPos, tickDelta);
            }
         }
      }
   }

   private boolean isFriend(String name) {
      if (name != null && !name.isBlank()) {
         return FriendHubClient.INSTANCE.isFriend(name)
            ? true
            : this.showOfflineHubFriends.getValue() && FriendManager.INSTANCE.getFriends().stream().anyMatch(friend -> friend.equalsIgnoreCase(name));
      } else {
         return false;
      }
   }

   private void renderFriendLabel(WorldRenderContext context, class_742 player, String name, class_243 cameraPos, float tickDelta) {
      class_243 pos = player.method_30950(tickDelta).method_1031(0.0, player.method_17682() + this.height.getValue(), 0.0);
      double x = pos.field_1352 - cameraPos.field_1352;
      double y = pos.field_1351 - cameraPos.field_1351;
      double z = pos.field_1350 - cameraPos.field_1350;
      class_4587 matrices = context.matrixStack();
      matrices.method_22903();

      try {
         matrices.method_22904(x, y, z);
         matrices.method_22907(context.camera().method_23767());
         float distance = (float)this.mc.field_1724.method_73189().method_1022(player.method_30950(tickDelta));
         float textScale = 0.016F * this.scale.getFloatValue() * Math.max(0.85F, distance / 7.0F);
         matrices.method_22905(-textScale, -textScale, textScale);
         String label = "[F] " + name;
         int labelColor = withAlpha(this.color.getValue(), 255);
         this.drawCentered(matrices, context.consumers(), label, labelColor);
      } finally {
         matrices.method_22909();
      }
   }

   private void drawCentered(class_4587 matrices, class_4597 consumers, String text, int textColor) {
      int shadow = -1342177280;
      if (FontManager.customFontRenderer != null) {
         float width = FontManager.getWidth(text);
         FontManager.customFontRenderer.drawString(matrices, text, -width / 2.0F + 1.0F, 1.0F, shadow, false);
         FontManager.customFontRenderer.drawString(matrices, text, -width / 2.0F, 0.0F, textColor, false);
      } else if (consumers != null && this.mc.field_1772 != null) {
         class_327 renderer = this.mc.field_1772;
         class_2561 label = class_2561.method_30163(text);
         Matrix4f matrix = matrices.method_23760().method_23761();
         float x = -renderer.method_27525(label) / 2.0F;
         renderer.method_27522(label, x + 1.0F, 1.0F, shadow, false, matrix, consumers, class_6415.field_33993, 0, 15728880);
         renderer.method_27522(label, x, 0.0F, textColor, false, matrix, consumers, class_6415.field_33993, 0, 15728880);
      }
   }

   private static int withAlpha(int color, int alpha) {
      return class_3532.method_15340(alpha, 0, 255) << 24 | color & 16777215;
   }
}
