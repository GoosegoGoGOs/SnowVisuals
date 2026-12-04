package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.FriendInventoryScreen;
import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.client.gui.render.TextRender;
import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.ActionSetting;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.FriendRequestRowSetting;
import com.example.snowvisuals.setting.FriendRowSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.setting.StringSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.animation.AnimationUtil;
import com.example.snowvisuals.util.friendscreen.FriendScreenClient;
import com.example.snowvisuals.util.friendscreen.FriendScreenClient$Entry;
import com.example.snowvisuals.util.friendscreen.FriendScreenClient$PlayerInfo;
import com.example.snowvisuals.util.friendscreen.FriendScreenClient$State;
import com.example.snowvisuals.util.friendscreen.FriendScreenClient$StreamQuality;
import com.example.snowvisuals.util.friendscreen.FriendScreenClient$StreamView;
import com.example.snowvisuals.util.render.FramebufferBlitter;
import com.example.snowvisuals.util.render.RenderUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.plugins.jpeg.JPEGImageWriteParam;
import javax.imageio.stream.ImageOutputStream;
import net.minecraft.class_1011;
import net.minecraft.class_1068;
import net.minecraft.class_10799;
import net.minecraft.class_1304;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1836;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_318;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_6367;
import net.minecraft.class_7532;
import net.minecraft.class_7923;
import net.minecraft.class_1792.class_9635;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class FriendScreen extends Module {
   static final int MAX_FRIEND_ROWS = 12;
   static final int MAX_REQUEST_ROWS = 12;
   static final int HEADER_HEIGHT = 16;
   static final int INFO_HEIGHT = 20;
   static final int GPS_SECTION_WIDTH = 58;
   static final int POPUP_WIDTH = 160;
   static final int POPUP_HEIGHT = 152;
   static final class_2960 HOTBAR = class_2960.method_60656("hud/hotbar");
   static final class_2960 HOTBAR_SELECTION = class_2960.method_60656("hud/hotbar_selection");
   static final class_2960 GPS_ARROW = class_2960.method_60655("snowvisuals", "textures/strelka.png");
   static final ExecutorService ENCODER = Executors.newFixedThreadPool(2, runnable -> {
      Thread thread = new Thread(runnable, "Aura-FriendScreen-Encoder");
      thread.setDaemon(true);
      return thread;
   });
   final ModeSetting section = new ModeSetting("Раздел", "Друзья", "Друзья", "Заявки");
   final ActionSetting connectionStatus = new ActionSetting(
      "Статус: Подключение...", () -> this.hub().connect(), () -> this.hub().getState() != FriendScreenClient$State.CONNECTED
   );
   final StringSetting friendName = new StringSetting("Никнейм друга", "", () -> this.section.is("Друзья"));
   final ActionSetting sendRequest = new ActionSetting("Отправить заявку", this::sendFriendRequest, () -> this.section.is("Друзья"));
   final ActionSetting noFriendsInfo = new ActionSetting("Список друзей пуст", () -> {}, () -> this.section.is("Друзья") && this.hub().getFriends().isEmpty());
   final ActionSetting noRequestsInfo = new ActionSetting(
      "Входящих заявок нет", () -> {}, () -> this.section.is("Заявки") && this.hub().getRequests().isEmpty()
   );
   final FriendRowSetting[] friendRows = new FriendRowSetting[12];
   final FriendRequestRowSetting[] requestRows = new FriendRequestRowSetting[12];
   final NumberSetting panelX = new NumberSetting("friend_screen_x", -1.0, -1.0, 10000.0, 1.0, () -> false);
   final NumberSetting panelY = new NumberSetting("friend_screen_y", 8.0, 0.0, 10000.0, 1.0, () -> false);
   final NumberSetting panelWidth = new NumberSetting("friend_screen_width", 190.0, 140.0, 520.0, 5.0, () -> false);
   final NumberSetting compactScale = new NumberSetting("friend_screen_compact_scale", 1.0, 0.5, 2.0, 0.05, () -> false);
   final Set<String> hiddenScreens = new HashSet<>();
   final Set<String> compactScreens = new HashSet<>();
   final Map<String, FriendScreenClient$StreamQuality> screenQualities = new HashMap<>();
   final Map<String, Integer> friendBinds = new HashMap<>();
   final Map<String, Boolean> friendKeyStates = new HashMap<>();
   final Map<String, FriendScreen$WorldPanel> worldPanels = new HashMap<>();
   final AtomicInteger hudCapturePending = new AtomicInteger();
   final AtomicInteger worldCapturePending = new AtomicInteger();
   class_6367 hudStreamFramebuffer;
   class_6367 worldStreamFramebuffer;
   long lastHudFrameAt;
   long lastWorldFrameAt;
   long lastQualitySyncAt;
   long lastFriendScreenReconnectAt;
   long lastInventoryMetadataAt;
   JsonArray cachedInventoryMetadata = new JsonArray();
   JsonArray cachedEquipmentMetadata = new JsonArray();
   boolean chatMouseDown;
   boolean chatRightDown;
   boolean chatDragging;
   double chatGrabX;
   double chatGrabY;
   boolean popupOpen;
   String popupFriend;
   int popupY;
   float popupAnimation;
   float popupRenderX;
   float popupStartX;
   float popupTargetX;
   float qualityCapsuleX;
   float compactToggleAnim;
   String draggedWorldFriend;
   double draggedWorldDistance;
   double draggedLocalX;
   double draggedLocalY;
   long lastWorldRenderNanos;

   public FriendScreen() {
      super("FriendScreen", "Показывает экраны друзей в реальном времени", Category.VISUALS);

      for (int i = 0; i < this.friendRows.length; i++) {
         int index = i;
         this.friendRows[i] = new FriendRowSetting(index, () -> {
            List<FriendScreenClient$Entry> friends = this.hub().getFriends();
            return index < friends.size() ? friends.get(index) : null;
         }, () -> {
            List<FriendScreenClient$Entry> friends = this.hub().getFriends();
            return index >= friends.size() ? false : this.hiddenScreens.contains(friends.get(index).login.toLowerCase(Locale.ROOT));
         }, () -> this.toggleFriend(index), () -> {
            List<FriendScreenClient$Entry> friends = this.hub().getFriends();
            return index >= friends.size() ? 0 : this.friendBinds.getOrDefault(friends.get(index).login.toLowerCase(Locale.ROOT), 0);
         }, key -> {
            List<FriendScreenClient$Entry> friends = this.hub().getFriends();
            if (index < friends.size()) {
               this.friendBinds.put(friends.get(index).login.toLowerCase(Locale.ROOT), key);
            }
         }, () -> this.section.is("Друзья") && index < this.hub().getFriends().size());
      }

      for (int var3 = 0; var3 < this.requestRows.length; var3++) {
         int index = var3;
         this.requestRows[var3] = new FriendRequestRowSetting(index, () -> {
            List<FriendScreenClient$Entry> requests = this.hub().getRequests();
            return index < requests.size() ? requests.get(index) : null;
         }, () -> this.accept(index), () -> this.decline(index), () -> this.section.is("Заявки") && index < this.hub().getRequests().size());
      }

      this.addSettings(this.section, this.connectionStatus, this.friendName, this.sendRequest, this.noFriendsInfo);
      this.addSettings(this.friendRows);
      this.addSettings(this.noRequestsInfo);
      this.addSettings(this.requestRows);
      this.addSettings(this.panelX, this.panelY, this.panelWidth, this.compactScale);
      this.hub().setOnDataChanged(this::refreshRowNames);
      this.hub().connect();
   }

   FriendScreenClient hub() {
      return FriendScreenClient.INSTANCE;
   }

   @Override
   public void onEnable() {
      if (this.hub().getState() == FriendScreenClient$State.DISCONNECTED) {
         this.hub().connect();
      }

      this.refreshRowNames();
   }

   @Override
   public void onDisable() {
      this.hudCapturePending.set(0);
      this.worldCapturePending.set(0);
      this.draggedWorldFriend = null;
      this.lastWorldRenderNanos = 0L;
      this.worldPanels.clear();
      if (this.hudStreamFramebuffer != null) {
         this.hudStreamFramebuffer.method_1238();
      }

      if (this.worldStreamFramebuffer != null) {
         this.worldStreamFramebuffer.method_1238();
      }

      this.hudStreamFramebuffer = null;
      this.worldStreamFramebuffer = null;
   }

   @Override
   public void onTick() {
      this.hub().ensureConnectedIdentity();
      long now = System.currentTimeMillis();
      if (this.hub().getState() == FriendScreenClient$State.DISCONNECTED && now - this.lastFriendScreenReconnectAt >= 10000L) {
         this.lastFriendScreenReconnectAt = now;
         this.hub().connect();
      }

      this.refreshRowNames();
      this.syncQualityRequests();
      if (!BindSetting.shouldBlockKeyInput() && this.mc.method_22683() != null) {
         long handle = this.mc.method_22683().method_4490();

         for (Entry<String, Integer> entry : this.friendBinds.entrySet()) {
            String friendLogin = entry.getKey();
            int key = entry.getValue();
            if (key > 0) {
               boolean pressed = BindSetting.isPressed(handle, key);
               boolean wasPressed = this.friendKeyStates.getOrDefault(friendLogin, false);
               if (pressed && !wasPressed) {
                  this.toggleFriendByKey(friendLogin);
               }

               this.friendKeyStates.put(friendLogin, pressed);
            }
         }
      }
   }

   void syncQualityRequests() {
      long now = System.currentTimeMillis();
      if (now - this.lastQualitySyncAt >= 2000L && this.hub().getState() == FriendScreenClient$State.CONNECTED) {
         this.lastQualitySyncAt = now;

         for (FriendScreenClient$Entry friend : this.hub().getFriends()) {
            this.hub().requestQuality(friend.login, this.qualityFor(friend.login));
            this.hub().requestView(friend.login, this.viewFor(friend.login));
         }
      }
   }

   void refreshRowNames() {
      if (this.hub().getState() == FriendScreenClient$State.CONNECTED) {
         this.connectionStatus.setDisplayName("Статус: Подключено");
      } else if (this.hub().getState() == FriendScreenClient$State.CONNECTING) {
         this.connectionStatus.setDisplayName("Статус: Подключение...");
      } else if (this.hub().getState() == FriendScreenClient$State.DISCONNECTED) {
         this.connectionStatus.setDisplayName("Статус: Сервер недоступен (клик — повторить)");
      }
   }

   void sendFriendRequest() {
      String name = this.friendName.getValue() == null ? "" : this.friendName.getValue().trim();
      if (!name.isEmpty()) {
         this.hub().sendFriendRequest(name);
         this.friendName.setValue("");
         this.refreshRowNames();
      }
   }

   void toggleFriend(int index) {
      List<FriendScreenClient$Entry> friends = this.hub().getFriends();
      if (index < friends.size()) {
         String key = friends.get(index).login.toLowerCase(Locale.ROOT);
         if (!this.hiddenScreens.add(key)) {
            this.hiddenScreens.remove(key);
         }

         this.refreshRowNames();
      }
   }

   public void toggleFriendByKey(String login) {
      if (login != null) {
         String key = login.toLowerCase(Locale.ROOT);
         if (!this.hiddenScreens.add(key)) {
            this.hiddenScreens.remove(key);
         }

         this.refreshRowNames();
      }
   }

   void accept(int index) {
      List rows = this.hub().getRequests();
      if (index < rows.size()) {
         this.hub().accept(((FriendScreenClient$Entry)rows.get(index)).login);
         this.refreshRowNames();
      }
   }

   void decline(int index) {
      List rows = this.hub().getRequests();
      if (index < rows.size()) {
         this.hub().decline(((FriendScreenClient$Entry)rows.get(index)).login);
         this.refreshRowNames();
      }
   }

   @Override
   public void onHudRender(class_332 context) {
      this.hub().uploadPendingFrames();
      this.handleChatEditing(context);
   }

   public void renderAfterVanillaHud(class_332 context) {
      if (this.isEnabled()) {
         this.renderPanels(context, false);
         this.renderChatEditorHandle(context);
      }
   }

   public void captureWorldView() {
      if (this.isEnabled()) {
         this.requestFrame(FriendScreenClient$StreamView.WORLD);
      }
   }

   public void captureHudView() {
      if (this.isEnabled()) {
         this.requestFrame(FriendScreenClient$StreamView.HUD);
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1687 != null && !this.worldPanels.isEmpty()) {
         class_243 camera = context.camera().method_71156();
         this.updateWorldDrag(camera, context.camera().method_19330(), context.camera().method_19329());
         long now = System.nanoTime();
         double deltaSeconds = this.lastWorldRenderNanos == 0L
            ? 0.016666666666666666
            : class_3532.method_15350((now - this.lastWorldRenderNanos) / 1.0E9, 0.0, 0.05);
         this.lastWorldRenderNanos = now;
         double smoothing = 1.0 - Math.exp(-18.0 * deltaSeconds);
         class_4587 matrices = context.matrixStack();

         for (Entry<String, FriendScreen$WorldPanel> entry : new HashMap<>(this.worldPanels).entrySet()) {
            class_2960 texture = this.hub().getFrame(entry.getKey());
            if (texture != null) {
               FriendScreen$WorldPanel panel = entry.getValue();
               panel.smooth(smoothing);
               class_243 right = panel.right();
               float halfWidth = panel.width * 0.5F;
               float halfHeight = panel.height() * 0.5F;
               matrices.method_22903();

               try {
                  matrices.method_22904(
                     panel.center.field_1352 - camera.field_1352, panel.center.field_1351 - camera.field_1351, panel.center.field_1350 - camera.field_1350
                  );
                  Matrix4f matrix = matrices.method_23760().method_23761();
                  float border = class_3532.method_15363(panel.width * 0.014F, 0.025F, 0.08F);
                  class_287 frame = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
                  worldColorVertex(frame, matrix, right, panel.normal, -halfWidth - border, -halfHeight - border, -0.004F);
                  worldColorVertex(frame, matrix, right, panel.normal, halfWidth + border, -halfHeight - border, -0.004F);
                  worldColorVertex(frame, matrix, right, panel.normal, halfWidth + border, halfHeight + border, -0.004F);
                  worldColorVertex(frame, matrix, right, panel.normal, -halfWidth - border, halfHeight + border, -0.004F);
                  AuraRender.drawColor(frame, AuraRender.POS_COLOR_QUADS);
                  class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
                  worldVertex(buffer, matrix, right, -halfWidth, -halfHeight, 1.0F, 1.0F);
                  worldVertex(buffer, matrix, right, halfWidth, -halfHeight, 0.0F, 1.0F);
                  worldVertex(buffer, matrix, right, halfWidth, halfHeight, 0.0F, 0.0F);
                  worldVertex(buffer, matrix, right, -halfWidth, halfHeight, 1.0F, 0.0F);
                  AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS, texture);
               } finally {
                  matrices.method_22909();
               }
            }
         }
      }
   }

   static void worldVertex(class_287 buffer, Matrix4f matrix, class_243 right, float horizontal, float vertical, float u, float v) {
      buffer.method_22918(matrix, (float)right.field_1352 * horizontal, vertical, (float)right.field_1350 * horizontal)
         .method_22913(u, v)
         .method_1336(255, 255, 255, 255);
   }

   static void worldColorVertex(class_287 buffer, Matrix4f matrix, class_243 right, class_243 normal, float horizontal, float vertical, float depth) {
      buffer.method_22918(
            matrix,
            (float)(right.field_1352 * horizontal + normal.field_1352 * depth),
            vertical,
            (float)(right.field_1350 * horizontal + normal.field_1350 * depth)
         )
         .method_39415(-16448250);
   }

   public void renderPanels(class_332 context, boolean editorPreview) {
      int width = this.panelWidth.getIntValue();
      int height = Math.max(80, Math.round(width * 9.0F / 16.0F));
      int x = this.getPanelX(context.method_51421());
      int cursorY = this.panelY.getIntValue();
      int rendered = 0;

      for (FriendScreenClient$Entry friend : this.hub().getFriends()) {
         if (this.isHudVisible(friend)) {
            this.drawPanel(context, friend, x, cursorY, width, height);
            cursorY += this.panelAdvance(friend, height);
            rendered++;
         }
      }

      if (editorPreview && rendered == 0) {
         this.drawPanel(context, new FriendScreenClient$Entry("preview", "Предпросмотр друга", true), x, cursorY, width, height);
      }
   }

   int getInfoHeight(int width) {
      float hotbarScale = class_3532.method_15363((width - 80) / 182.0F, 0.4F, 0.78F);
      int hotbarHeight = Math.round(22.0F * hotbarScale);
      return Math.max(16, hotbarHeight + 4);
   }

   void drawPanel(class_332 context, FriendScreenClient$Entry friend, int x, int y, int width, int height) {
      if (this.isCompact(friend)) {
         this.drawCompactPanel(context, friend, x, y, width);
      } else {
         int infoHeight = this.getInfoHeight(width);
         int panelTop = y - 16;
         drawPanel(context, x - 2, panelTop, width + 4, 16 + height + infoHeight, 3.5F);
         FontManager.drawCustomText(context, friend.name + (friend.online ? "" : " • не в сети"), x + 5, panelTop + 2, friend.online ? -1 : -5592406);
         class_2960 frame = this.hub().getFrame(friend.login);
         int[] size = this.hub().getFrameSize(friend.login);
         if (frame != null && size != null) {
            RenderUtil.drawTexture(context, frame, x, y, width, height, 0.0F, 0.0F, size[0], size[1], size[0], size[1], true);
         } else {
            context.method_25294(x, y, x + width, y + height, -536278515);
            String status = friend.online ? "Ожидание трансляции..." : "Друг не в сети";
            FontManager.drawCustomText(
               context, status, x + (width - FontManager.getWidth(status)) / 2.0F, y + height / 2.0F - FontManager.getHeight() / 2.0F, -7301987
            );
         }

         this.drawPlayerInfo(context, friend, x, y + height, width);
      }
   }

   void drawPlayerInfo(class_332 context, FriendScreenClient$Entry friend, int x, int y, int width) {
      FriendScreenClient$PlayerInfo info = this.hub().getPlayerInfo(friend.login);
      int infoHeight = this.getInfoHeight(width);
      context.method_25294(x, y, x + width, y + 1, 822083583);
      String health = info == null ? "— хп" : formatHealth(info.health) + " хп";
      String distance = this.distanceText(info);
      int hpWidth = FontManager.getWidth(health);
      int gpsWidth = 19 + FontManager.getWidth(distance);
      float hotbarScale = class_3532.method_15363((width - hpWidth - gpsWidth - 22) / 182.0F, 0.35F, 0.78F);
      int hotbarWidth = Math.round(182.0F * hotbarScale);
      int hotbarHeight = Math.round(22.0F * hotbarScale);
      int contentWidth = hotbarWidth + hpWidth + gpsWidth + 16;
      int startX = x + Math.max(4, (width - contentWidth) / 2);
      int hotbarY = y + (infoHeight - hotbarHeight) / 2;
      this.drawVanillaHotbar(context, info, startX, hotbarY, hotbarScale);
      int hpX = startX + hotbarWidth + 7;
      float textY = y + (infoHeight - FontManager.getHeight()) / 2.0F - 1.0F;
      FontManager.drawCustomText(context, health, hpX, textY, -34953);
      this.drawGps(context, info, hpX + hpWidth + 7, y + infoHeight / 2, distance, Math.min(15, infoHeight - 2));
   }

   void drawVanillaHotbar(class_332 context, FriendScreenClient$PlayerInfo info, int x, int y, float scale) {
      context.method_51448().pushMatrix();

      try {
         context.method_51448().translate(x, y);
         context.method_51448().scale(scale, scale);
         context.method_52706(class_10799.field_56883, HOTBAR, 0, 0, 182, 22);
         if (info != null) {
            context.method_52706(class_10799.field_56883, HOTBAR_SELECTION, info.selectedSlot * 20 - 1, -1, 24, 23);
         }

         for (int i = 0; i < 9; i++) {
            class_1799 stack = info == null ? class_1799.field_8037 : stack(info.itemIds[i], info.itemCounts[i]);
            if (!stack.method_7960()) {
               context.method_51427(stack, 3 + i * 20, 3);
               context.method_51431(this.mc.field_1772, stack, 3 + i * 20, 3);
            }
         }
      } finally {
         context.method_51448().popMatrix();
      }
   }

   void drawCompactPanel(class_332 context, FriendScreenClient$Entry friend, int x, int y, int ignoredWidth) {
      FriendScreenClient$PlayerInfo info = this.hub().getPlayerInfo(friend.login);
      int top = y - 16;
      float scale = this.compactScale.getFloatValue();
      int[] size = this.compactBaseSize(friend);
      context.method_51448().pushMatrix();

      try {
         context.method_51448().translate(x, top);
         context.method_51448().scale(scale, scale);
         context.method_51448().translate(-x, -top);
         this.drawCompactStyle1(context, friend, info, x, top, size[0], size[1]);
      } finally {
         context.method_51448().popMatrix();
      }
   }

   void drawCompactStyle1(class_332 context, FriendScreenClient$Entry friend, FriendScreenClient$PlayerInfo info, int x, int y, int width, int height) {
      float radius = 3.5F;
      RenderUtil.drawRoundedRect(context, x, y, width, height, radius, -872415232);
      float headX = x + 10.0F;
      float headY = y + 10.0F;
      float headSize = 32.0F;
      RenderUtil.drawRoundedRect(context, headX, headY, headSize, headSize, 6.0F, 855638016);
      UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + friend.name).getBytes(StandardCharsets.UTF_8));
      class_7532.method_44443(context, class_1068.method_4648(uuid), (int)headX, (int)headY, (int)headSize, -1);
      float sep1X = x + 48.0F;
      context.method_25294((int)sep1X, (int)(y + 18.0F), (int)(sep1X + 1.0F), (int)(y + 34.0F), 587202559);
      float contentX = x + 58.0F;
      String name = compactName(friend);
      TextRender.draw(context, name, contentX, y + 23.595F, 14.241F, -11141291);
      List<class_1799> armor = this.compactArmor(info);
      float armorX = contentX;

      for (int i = 0; i < 4; i++) {
         class_1799 stack = i < armor.size() ? armor.get(i) : class_1799.field_8037;
         if (!stack.method_7960()) {
            this.drawScaledItem(context, stack, armorX, y + 29.0F, 13.0F);
         }

         armorX += 16.0F;
      }

      float armorW = 61.0F;
      float contentW = Math.max(TextRender.width(name, 14.241F), armorW);
      float sep2X = contentX + contentW + 12.0F;
      context.method_25294((int)sep2X, (int)(y + 18.0F), (int)(sep2X + 1.0F), (int)(y + 34.0F), 587202559);
      float barX = sep2X + 11.0F;
      float barY = y + 12.0F;
      float barW = 3.5F;
      float barH = 28.0F;
      RenderUtil.drawRoundedRect(context, barX, barY, barW, barH, 1.75F, 1090519039);
      float fillRatio = this.healthFill(info);
      if (fillRatio > 0.01F) {
         float fillH = barH * fillRatio;
         RenderUtil.drawRoundedRect(context, barX, barY + (barH - fillH), barW, fillH, 1.75F, -48060);
      }

      String health = String.valueOf(Math.round(info == null ? 0.0F : info.health));
      float textX = barX + barW + 10.0F;
      TextRender.draw(context, health, textX, y + 31.083F, 13.224F, -48060);
   }

   int[] compactBaseSize(FriendScreenClient$Entry friend) {
      FriendScreenClient$PlayerInfo info = this.hub().getPlayerInfo(friend.login);
      String name = compactName(friend);
      float armorW = 61.0F;
      float contentW = Math.max(TextRender.width(name, 14.241F), armorW);
      String health = String.valueOf(Math.round(info == null ? 0.0F : info.health));
      float totalWidth = 58.0F + contentW + 12.0F + 1.0F + 10.0F + 3.5F + 10.0F + TextRender.width(health, 13.224F) + 14.0F;
      return new int[]{Math.round(totalWidth), 52};
   }

   List<class_1799> compactArmor(FriendScreenClient$PlayerInfo info) {
      ArrayList<class_1799> result = new ArrayList<>();
      if (info == null) {
         return result;
      }

      for (int i = 0; i < 4; i++) {
         result.add(stack(info.equipmentIds[i], info.equipmentCounts[i]));
      }

      return result;
   }

   static String compactName(FriendScreenClient$Entry friend) {
      String name = friend != null && friend.name != null ? friend.name : "";
      return name.length() <= 12 ? name : name.substring(0, 9) + "...";
   }

   void drawRemoteFace(class_332 context, FriendScreenClient$Entry friend, int x, int y, int size) {
      RenderUtil.drawRoundedRect(context, x, y, size, size, 4.0F, this.targetPanelColor(1.0F));
      UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + friend.name).getBytes(StandardCharsets.UTF_8));
      class_7532.method_44443(context, class_1068.method_4648(uuid), x, y, size, -1);
   }

   void drawScaledItem(class_332 context, class_1799 stack, float x, float y, float size) {
      context.method_51448().pushMatrix();

      try {
         context.method_51448().translate(x, y);
         context.method_51448().scale(size / 16.0F, size / 16.0F);
         context.method_51427(stack, 0, 0);
      } finally {
         context.method_51448().popMatrix();
      }
   }

   void drawGps(class_332 context, FriendScreenClient$PlayerInfo info, int x, int centerY, String distance, int arrowSize) {
      float yawDiff = 0.0F;
      if (info != null && this.mc.field_1724 != null) {
         double dx = info.x + 0.5 - this.mc.field_1724.method_23317();
         double dz = info.z + 0.5 - this.mc.field_1724.method_23321();
         float targetYaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
         yawDiff = class_3532.method_15393(this.mc.field_1724.method_5705(this.mc.method_61966().method_60637(true)) - targetYaw);
      }

      context.method_51448().pushMatrix();

      try {
         context.method_51448().translate(x + arrowSize / 2.0F, centerY);
         context.method_51448().rotate((float)Math.toRadians(-yawDiff));
         RenderUtil.drawTexture(
            context, GPS_ARROW, -arrowSize / 2.0F, -arrowSize / 2.0F, arrowSize, arrowSize, 0.0F, 0.0F, 128.0F, 128.0F, 128.0F, 128.0F, true
         );
      } finally {
         context.method_51448().popMatrix();
      }

      FontManager.drawCustomText(context, distance, x + arrowSize + 2, centerY - FontManager.getHeight() / 2.0F, -2762788);
   }

   String distanceText(FriendScreenClient$PlayerInfo info) {
      if (info != null && this.mc.field_1724 != null) {
         double dx = info.x - this.mc.field_1724.method_23317();
         double dy = info.y - this.mc.field_1724.method_23318();
         double dz = info.z - this.mc.field_1724.method_23321();
         return Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + " м";
      } else {
         return "— м";
      }
   }

   static String formatHealth(float health) {
      float rounded = Math.round(health * 10.0F) / 10.0F;
      return rounded == Math.rint(rounded) ? Integer.toString(Math.round(rounded)) : String.format(Locale.ROOT, "%.1f", rounded);
   }

   static class_1799 stack(String value, int count) {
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

   static void drawPanel(class_332 context, int x, int y, int width, int height, float radius) {
      int base = ThemeManager.INSTANCE.getHudBackgroundColor();
      RenderUtil.drawRoundedRect(context, x, y, width, height, radius, -436207616 | base & 16777215);
   }

   static int lerpColor(int from, int to, float t) {
      int a1 = from >> 24 & 0xFF;
      int r1 = from >> 16 & 0xFF;
      int g1 = from >> 8 & 0xFF;
      int b1 = from & 0xFF;
      int a2 = to >> 24 & 0xFF;
      int r2 = to >> 16 & 0xFF;
      int g2 = to >> 8 & 0xFF;
      int b2 = to & 0xFF;
      int a = (int)(a1 + (a2 - a1) * t);
      int r = (int)(r1 + (r2 - r1) * t);
      int g = (int)(g1 + (g2 - g1) * t);
      int b = (int)(b1 + (b2 - b1) * t);
      return a << 24 | r << 16 | g << 8 | b;
   }

   void drawTargetPanel(class_332 context, int x, int y, int width, int height, float radius, float alpha) {
      RenderUtil.drawRoundedRect(context, x, y, width, height, radius, this.targetPanelColor(alpha));
   }

   void drawTargetHpBar(class_332 context, float x, float y, int width, float fill, int height, float radius) {
      int fillWidth = Math.max(0, Math.round(width * fill));
      RenderUtil.drawRoundedRect(context, x, y, width, height, radius, new Color(40, 40, 40, 150).getRGB());
      if (fillWidth > 0) {
         RenderUtil.drawRoundedRect(context, x, y, fillWidth, height, Math.min(radius, fillWidth / 2.0F), 0xFF000000 | Hud.accentColor.getValue() & 16777215);
      }
   }

   float healthFill(FriendScreenClient$PlayerInfo info) {
      return info != null && !(info.maxHealth <= 0.0F) ? class_3532.method_15363(info.health / info.maxHealth, 0.0F, 1.0F) : 0.0F;
   }

   int targetPanelColor(float alpha) {
      int base = ThemeManager.INSTANCE.getHudBackgroundColor();
      int a = 230;
      return applyAlpha(a << 24 | base & 16777215, alpha);
   }

   int targetTextColor() {
      return ThemeManager.INSTANCE.getHudTextColor();
   }

   int targetListTextColor() {
      return ThemeManager.INSTANCE.getHudListTextColor();
   }

   float targetRadius() {
      return 3.5F;
   }

   static int applyAlpha(int color, float alpha) {
      int base = color >>> 24 & 0xFF;
      if (base == 0) {
         base = 255;
      }

      int out = Math.max(0, Math.min(255, Math.round(base * class_3532.method_15363(alpha, 0.0F, 1.0F))));
      return out << 24 | color & 16777215;
   }

   static int modernShade(float brightness, float saturationFloor, int alpha) {
      int accent = Hud.accentColor.getValue();
      float[] hsb = Color.RGBtoHSB(accent >> 16 & 0xFF, accent >> 8 & 0xFF, accent & 0xFF, null);
      float saturation = hsb[1] < 0.08F ? Math.max(hsb[1], 0.08F) : Math.max(saturationFloor, hsb[1] * 0.94F);
      int rgb = Color.HSBtoRGB(hsb[0], class_3532.method_15363(saturation, 0.0F, 1.0F), class_3532.method_15363(brightness, 0.0F, 1.0F));
      return alpha << 24 | rgb & 16777215;
   }

   static int lighten(int color, float amount) {
      int a = color >>> 24 & 0xFF;
      if (a == 0) {
         a = 255;
      }

      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      r += Math.round((255 - r) * amount);
      g += Math.round((255 - g) * amount);
      b += Math.round((255 - b) * amount);
      return a << 24 | r << 16 | g << 8 | b;
   }

   void requestFrame(FriendScreenClient$StreamView view) {
      long now = System.currentTimeMillis();
      if (this.hub().needsCaptureView(view)) {
         FriendScreen$StreamProfile profile = FriendScreen$StreamProfile.forQuality(this.hub().getCaptureQuality());
         AtomicInteger pending = view == FriendScreenClient$StreamView.WORLD ? this.worldCapturePending : this.hudCapturePending;
         long lastFrameAt = view == FriendScreenClient$StreamView.WORLD ? this.lastWorldFrameAt : this.lastHudFrameAt;
         if (this.mc.field_1687 != null && this.hub().canSendFrame(view) && now - lastFrameAt >= profile.intervalMs && acquireCaptureSlot(pending)) {
            if (view == FriendScreenClient$StreamView.WORLD) {
               this.lastWorldFrameAt = now;
            } else {
               this.lastHudFrameAt = now;
            }

            try {
               class_276 source = this.mc.method_1522();
               JsonObject playerInfo = this.capturePlayerInfo();
               class_6367 target = this.ensureStreamFramebuffer(profile, view);
               FramebufferBlitter.blit(source.method_71639(), target.method_71639());
               class_318.method_1663(target, image -> this.encodeAndSend(image, playerInfo, profile, view, pending));
            } catch (Throwable ignored) {
               pending.decrementAndGet();
            }
         }
      }
   }

   static boolean acquireCaptureSlot(AtomicInteger pending) {
      int current;
      while ((current = pending.get()) < 2) {
         if (pending.compareAndSet(current, current + 1)) {
            return true;
         }
      }

      return false;
   }

   class_6367 ensureStreamFramebuffer(FriendScreen$StreamProfile profile, FriendScreenClient$StreamView view) {
      class_6367 framebuffer = view == FriendScreenClient$StreamView.WORLD ? this.worldStreamFramebuffer : this.hudStreamFramebuffer;
      if (framebuffer == null || framebuffer.field_1482 != profile.width || framebuffer.field_1481 != profile.height) {
         if (framebuffer != null) {
            framebuffer.method_1238();
         }

         framebuffer = new class_6367("snowvisuals-friend-screen-stream-" + view.name().toLowerCase(Locale.ROOT), profile.width, profile.height, false);
         if (view == FriendScreenClient$StreamView.WORLD) {
            this.worldStreamFramebuffer = framebuffer;
         } else {
            this.hudStreamFramebuffer = framebuffer;
         }
      }

      return framebuffer;
   }

   JsonObject capturePlayerInfo() {
      JsonObject player = new JsonObject();
      if (this.mc.field_1724 == null) {
         return player;
      }

      player.addProperty("x", this.mc.field_1724.method_23317());
      player.addProperty("y", this.mc.field_1724.method_23318());
      player.addProperty("z", this.mc.field_1724.method_23321());
      player.addProperty("health", this.mc.field_1724.method_6032());
      player.addProperty("max_health", this.mc.field_1724.method_6063());
      player.addProperty("selected", this.mc.field_1724.method_31548().method_67532());
      JsonArray hotbar = new JsonArray();

      for (int i = 0; i < 9; i++) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         JsonObject slot = new JsonObject();
         slot.addProperty("id", class_7923.field_41178.method_10221(stack.method_7909()).toString());
         slot.addProperty("count", stack.method_7960() ? 0 : stack.method_7947());
         hotbar.add(slot);
      }

      player.add("hotbar", hotbar);
      this.refreshInventoryMetadata();
      player.add("equipment", this.cachedEquipmentMetadata.deepCopy());
      player.add("inventory", this.cachedInventoryMetadata.deepCopy());
      return player;
   }

   void refreshInventoryMetadata() {
      long now = System.currentTimeMillis();
      if (now - this.lastInventoryMetadataAt >= 500L || this.cachedInventoryMetadata.size() != 36 || this.cachedEquipmentMetadata.size() != 6) {
         this.lastInventoryMetadataAt = now;
         JsonArray equipment = new JsonArray();

         for (class_1304 slot : new class_1304[]{
            class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166, class_1304.field_6173, class_1304.field_6171
         }) {
            equipment.add(this.serializeStack(this.mc.field_1724.method_6118(slot)));
         }

         JsonArray inventory = new JsonArray();

         for (int i = 0; i < 36; i++) {
            inventory.add(this.serializeStack(this.mc.field_1724.method_31548().method_5438(i)));
         }

         this.cachedEquipmentMetadata = equipment;
         this.cachedInventoryMetadata = inventory;
      }
   }

   JsonObject serializeStack(class_1799 stack) {
      JsonObject slot = new JsonObject();
      slot.addProperty("id", class_7923.field_41178.method_10221(stack.method_7909()).toString());
      slot.addProperty("count", stack.method_7960() ? 0 : stack.method_7947());
      if (!stack.method_7960()) {
         JsonArray tooltip = new JsonArray();
         class_9635 tooltipContext = this.mc.field_1687 == null ? class_9635.field_51353 : class_9635.method_59528(this.mc.field_1687);

         for (class_2561 line : stack.method_7950(tooltipContext, this.mc.field_1724, class_1836.field_41070)) {
            tooltip.add(line.getString());
            if (tooltip.size() >= 24) {
               break;
            }
         }

         slot.add("tooltip", tooltip);
      }

      return slot;
   }

   void encodeAndSend(class_1011 image, JsonObject playerInfo, FriendScreen$StreamProfile profile, FriendScreenClient$StreamView view, AtomicInteger pending) {
      ENCODER.execute(
         () -> {
            try {
               int width = image.method_4307();
               int height = image.method_4323();
               BufferedImage buffered = new BufferedImage(width, height, 1);

               try {
                  int[] pixels = ((DataBufferInt)buffered.getRaster().getDataBuffer()).getData();

                  for (int y = 0; y < height; y++) {
                     for (int x = 0; x < width; x++) {
                        pixels[y * width + x] = image.method_61940(x, y) & 16777215;
                     }
                  }
               } finally {
                  image.close();
               }

               float var231 = profile.jpegQuality;

               byte[] var241;
               for (var241 = encodeJpeg(buffered, var231, profile.initialBuffer);
                  var241.length > profile.maxFrameBytes && var231 > 0.52F;
                  var241 = encodeJpeg(buffered, var231, profile.initialBuffer)
               ) {
                  var231 = Math.max(0.52F, var231 - 0.08F);
               }

               this.hub().sendFrame(var241, width, height, playerInfo, view);
            } catch (Exception var21) {
            } finally {
               pending.decrementAndGet();
            }
         }
      );
   }

   static byte[] encodeJpeg(BufferedImage image, float quality, int initialBuffer) throws Exception {
      ByteArrayOutputStream output = new ByteArrayOutputStream(initialBuffer);
      Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
      if (!writers.hasNext()) {
         return new byte[0];
      }

      ImageWriter writer = writers.next();

      try (ImageOutputStream stream = ImageIO.createImageOutputStream(output)) {
         writer.setOutput(stream);
         ImageWriteParam params = writer.getDefaultWriteParam();
         params.setCompressionMode(2);
         params.setCompressionQuality(quality);
         if (params instanceof JPEGImageWriteParam jpegParams) {
            jpegParams.setOptimizeHuffmanTables(true);
         }

         writer.write(null, new IIOImage(image, null, null), params);
      } finally {
         writer.dispose();
      }

      return output.toByteArray();
   }

   void handleChatEditing(class_332 context) {
      if (!(this.mc.field_1755 instanceof class_408)) {
         this.chatMouseDown = false;
         this.chatRightDown = false;
         this.chatDragging = false;
         this.popupOpen = false;
      } else if (this.visiblePanelCount() != 0) {
         double mouseX = this.mc.field_1729.method_1603() * context.method_51421() / this.mc.method_22683().method_4480();
         double mouseY = this.mc.field_1729.method_1604() * context.method_51443() / this.mc.method_22683().method_4507();
         long window = this.mc.method_22683().method_4490();
         boolean down = GLFW.glfwGetMouseButton(window, 0) == 1;
         boolean rightDown = GLFW.glfwGetMouseButton(window, 1) == 1;
         FriendScreen$PanelHit hit = this.panelAt(mouseX, mouseY, context.method_51421());
         boolean inPopup = this.isInPopup(mouseX, mouseY);
         if (down && !this.chatMouseDown) {
            if (inPopup && this.popupFriend != null && this.popupOpen) {
               if (mouseY >= this.popupY + 34 && mouseY <= this.popupY + 55) {
                  String key = this.popupFriend.toLowerCase(Locale.ROOT);
                  if (!this.compactScreens.add(key)) {
                     this.compactScreens.remove(key);
                  }
               } else if (this.compactToggleAnim < 0.5F && mouseY >= this.popupY + 72 && mouseY <= this.popupY + 93) {
                  int option = (int)((mouseX - this.popupRenderX - 9.0) / 46.0);

                  FriendScreenClient$StreamQuality quality = switch (Math.max(0, Math.min(2, option))) {
                     case 1 -> FriendScreenClient$StreamQuality.MEDIUM;
                     case 2 -> FriendScreenClient$StreamQuality.HIGH;
                     default -> FriendScreenClient$StreamQuality.LOW;
                  };
                  this.setQuality(this.popupFriend, quality);
               } else {
                  float shift = 38.0F * this.compactToggleAnim;
                  if (mouseY >= this.popupY + 99 - shift && mouseY <= this.popupY + 120 - shift) {
                     this.spawnWorldPanel(this.popupFriend);
                     this.popupOpen = false;
                  } else if (mouseY >= this.popupY + 123 - shift && mouseY <= this.popupY + 144 - shift) {
                     this.openFriendInventory(this.popupFriend);
                  }
               }
            } else if (hit != null) {
               this.popupOpen = false;
               this.chatDragging = true;
               this.chatGrabX = mouseX - this.getPanelX(context.method_51421());
               this.chatGrabY = mouseY - this.panelY.getIntValue();
            } else {
               this.popupOpen = false;
            }
         }

         if (rightDown && !this.chatRightDown && hit != null) {
            this.popupFriend = hit.friend.login;
            this.popupOpen = true;
            this.popupY = Math.max(4, Math.min(context.method_51443() - 152 - 4, (int)mouseY - 18));
            int panelLeft = this.getPanelX(context.method_51421());
            this.popupTargetX = Math.max(4, panelLeft - 160 - 10);
            this.popupStartX = panelLeft - 6;
            if (this.popupAnimation <= 0.05F) {
               this.popupRenderX = this.popupStartX;
            }

            this.chatDragging = false;
         }

         if (down && this.chatDragging) {
            int nextX = (int)Math.round(mouseX - this.chatGrabX);
            int nextY = (int)Math.round(mouseY - this.chatGrabY);
            nextX = Math.max(0, Math.min(context.method_51421() - this.displayGroupWidth(), nextX));
            int groupHeight = this.groupHeight();
            nextY = Math.max(16, Math.min(context.method_51443() - groupHeight + 16, nextY));
            this.setPanelPosition(nextX, nextY);
         }

         if (!down) {
            this.chatDragging = false;
         }

         this.chatMouseDown = down;
         this.chatRightDown = rightDown;
      }
   }

   void renderChatEditorHandle(class_332 context) {
      if (!(this.mc.field_1755 instanceof class_408)) {
         this.popupOpen = false;
      }

      this.popupAnimation = AnimationUtil.animate(this.popupOpen ? 1.0F : 0.0F, this.popupAnimation, 0.18F);
      if (this.popupAnimation <= 0.005F) {
         if (!this.popupOpen) {
            this.popupFriend = null;
         }
      } else if (this.popupFriend != null) {
         this.drawSettingsPopup(context);
      }
   }

   void drawSettingsPopup(class_332 context) {
      float eased = class_3532.method_15363(this.popupAnimation, 0.0F, 1.0F);
      float progress = 1.0F - (1.0F - eased) * (1.0F - eased);
      this.popupRenderX = this.popupStartX + (this.popupTargetX - this.popupStartX) * progress;
      boolean enabled = this.compactScreens.contains(this.popupFriend.toLowerCase(Locale.ROOT));
      this.compactToggleAnim = AnimationUtil.animate(enabled ? 1.0F : 0.0F, this.compactToggleAnim, 0.2F);
      float currentHeight = 152.0F - 38.0F * this.compactToggleAnim;
      float centerX = this.popupRenderX + 80.0F;
      float centerY = this.popupY + currentHeight / 2.0F;
      context.method_51448().pushMatrix();
      context.method_51448().translate(centerX, centerY);
      float scale = 0.85F + 0.15F * progress;
      context.method_51448().scale(scale, scale);
      context.method_51448().translate(-centerX, -centerY);
      this.drawTargetPanel(context, Math.round(this.popupRenderX), this.popupY, 160, Math.round(currentHeight), this.targetRadius(), eased);
      FontManager.drawCustomText(
         context, "FriendScreen", this.popupRenderX + 10.0F, this.popupY + 9, applyAlpha(ThemeManager.INSTANCE.getHudTitleColor(), eased)
      );
      context.method_25294(
         Math.round(this.popupRenderX) + 9, this.popupY + 29, Math.round(this.popupRenderX) + 160 - 9, this.popupY + 30, applyAlpha(620756991, eased)
      );
      FontManager.drawCustomText(context, "Компактное", this.popupRenderX + 10.0F, this.popupY + 41, applyAlpha(-1, eased));
      int switchX = Math.round(this.popupRenderX) + 160 - 36;
      int switchY = this.popupY + 38;
      int switchColor = lerpColor(-12236720, -10296710, this.compactToggleAnim);
      RenderUtil.drawRoundedRect(context, switchX, switchY, 26.0F, 14.0F, 7.0F, applyAlpha(switchColor, eased));
      float knobX = switchX + 2.0F + 12.0F * this.compactToggleAnim;
      RenderUtil.drawRoundedRect(context, knobX, switchY + 2, 10.0F, 10.0F, 5.0F, applyAlpha(-1, eased));
      float qualityAlpha = class_3532.method_15363(1.0F - this.compactToggleAnim, 0.0F, 1.0F);
      if (qualityAlpha > 0.01F) {
         float qAlpha = eased * qualityAlpha;
         FontManager.drawCustomText(context, "Качество", this.popupRenderX + 10.0F, this.popupY + 61, applyAlpha(-2565408, qAlpha));
         FriendScreenClient$StreamQuality quality = this.qualityFor(this.popupFriend);
         float targetCapX = Math.round(this.popupRenderX) + 9 + quality.ordinal() * 46;
         this.qualityCapsuleX = this.qualityCapsuleX == 0.0F ? targetCapX : AnimationUtil.animate(targetCapX, this.qualityCapsuleX, 0.25F);
         String[] names = new String[]{"Low", "Medium", "High"};

         for (int i = 0; i < names.length; i++) {
            int bx = Math.round(this.popupRenderX) + 9 + i * 46;
            RenderUtil.drawRoundedRect(context, bx, this.popupY + 73, 42.0F, 19.0F, 5.0F, applyAlpha(1430340944, qAlpha));
         }

         RenderUtil.drawRoundedRect(context, this.qualityCapsuleX, this.popupY + 73, 42.0F, 19.0F, 5.0F, applyAlpha(-867014488, qAlpha));

         for (int var22 = 0; var22 < names.length; var22++) {
            int bx = Math.round(this.popupRenderX) + 9 + var22 * 46;
            FontManager.drawCustomText(context, names[var22], bx + (42 - FontManager.getWidth(names[var22])) / 2.0F, this.popupY + 76, applyAlpha(-1, qAlpha));
         }
      }

      float shift = 38.0F * this.compactToggleAnim;
      this.drawPopupButton(context, "Отобразить в мире", Math.round(this.popupY + 99 - shift), eased);
      this.drawPopupButton(context, "Открыть инвентарь", Math.round(this.popupY + 123 - shift), eased);
      context.method_51448().popMatrix();
   }

   void drawPopupButton(class_332 context, String text, int y, float alpha) {
      int x = Math.round(this.popupRenderX) + 9;
      RenderUtil.drawRoundedRect(context, x, y, 142.0F, 20.0F, 5.0F, applyAlpha(-2008988336, alpha));
      FontManager.drawCustomText(context, text, x + (142 - FontManager.getWidth(text)) / 2.0F, y + 5, applyAlpha(-1710100, alpha));
   }

   FriendScreenClient$StreamQuality qualityFor(String login) {
      return this.screenQualities.getOrDefault(login == null ? "" : login.toLowerCase(Locale.ROOT), FriendScreenClient$StreamQuality.MEDIUM);
   }

   void setQuality(String login, FriendScreenClient$StreamQuality quality) {
      if (login != null && !login.isBlank()) {
         this.screenQualities.put(login.toLowerCase(Locale.ROOT), quality);
         this.hub().requestQuality(login, quality);
      }
   }

   FriendScreenClient$StreamView viewFor(String login) {
      String key = login == null ? "" : login.toLowerCase(Locale.ROOT);
      return this.worldPanels.containsKey(key) ? FriendScreenClient$StreamView.HUD : FriendScreenClient$StreamView.WORLD;
   }

   void spawnWorldPanel(String login) {
      if (login != null && !login.isBlank() && this.mc.field_1724 != null) {
         class_243 camera = this.mc.field_1724.method_5836(1.0F);
         class_243 look = this.mc.field_1724.method_5828(1.0F).method_1029();
         class_243 center = camera.method_1019(look.method_1021(3.0));
         class_243 normal = horizontalNormal(center, camera, this.mc.field_1724.method_36454());
         this.worldPanels.put(login.toLowerCase(Locale.ROOT), new FriendScreen$WorldPanel(center, normal, 3.2F));
         this.hub().requestView(login, FriendScreenClient$StreamView.HUD);
      }
   }

   public boolean handleWorldMouseButton(int button, int action) {
      if (!this.isEnabled() || this.mc.field_1755 != null || this.mc.field_1724 == null || this.worldPanels.isEmpty()) {
         return false;
      }

      if (action != 0) {
         if (action != 1) {
            return false;
         }

         FriendScreen$WorldHit hit = this.hitWorldPanel();
         if (hit == null) {
            return false;
         }

         if (button == 2) {
            this.worldPanels.remove(hit.login);
            this.hub().requestView(hit.login, FriendScreenClient$StreamView.WORLD);
            if (hit.login.equals(this.draggedWorldFriend)) {
               this.draggedWorldFriend = null;
            }

            return true;
         } else {
            if (button != 0 && button != 1) {
               return false;
            }

            this.draggedWorldFriend = hit.login;
            this.draggedWorldDistance = hit.distance;
            this.draggedLocalX = hit.localX;
            this.draggedLocalY = hit.localY;
            return true;
         }
      } else if ((button == 0 || button == 1) && this.draggedWorldFriend != null) {
         this.draggedWorldFriend = null;
         return true;
      } else {
         return false;
      }
   }

   public boolean handleWorldScroll(double amount) {
      if (this.isEnabled() && amount != 0.0 && this.mc.field_1755 == null && !this.worldPanels.isEmpty()) {
         FriendScreen$WorldHit hit = this.hitWorldPanel();
         if (hit == null) {
            return false;
         }

         FriendScreen$WorldPanel panel = this.worldPanels.get(hit.login);
         if (panel == null) {
            return false;
         }

         panel.width = class_3532.method_15363(panel.width * (float)(1.0 + amount * 0.1), 0.8F, 10.0F);
         return true;
      } else {
         return false;
      }
   }

   void updateWorldDrag(class_243 camera, float yaw, float pitch) {
      if (this.draggedWorldFriend != null && this.mc.field_1724 != null && this.mc.field_1755 == null) {
         FriendScreen$WorldPanel panel = this.worldPanels.get(this.draggedWorldFriend);
         if (panel == null) {
            this.draggedWorldFriend = null;
         } else {
            long window = this.mc.method_22683().method_4490();
            boolean held = GLFW.glfwGetMouseButton(window, 0) == 1 || GLFW.glfwGetMouseButton(window, 1) == 1;
            if (!held) {
               this.draggedWorldFriend = null;
            } else {
               double yawRadians = Math.toRadians(yaw);
               double pitchRadians = Math.toRadians(pitch);
               double pitchCos = Math.cos(pitchRadians);
               class_243 look = new class_243(-Math.sin(yawRadians) * pitchCos, -Math.sin(pitchRadians), Math.cos(yawRadians) * pitchCos).method_1029();
               class_243 rayPoint = camera.method_1019(look.method_1021(class_3532.method_15350(this.draggedWorldDistance, 1.0, 12.0)));
               class_243 normal = horizontalNormal(rayPoint, camera, this.mc.field_1724.method_36454());
               class_243 right = new class_243(-normal.field_1350, 0.0, normal.field_1352);
               panel.targetNormal = normal;
               panel.targetCenter = rayPoint.method_1020(right.method_1021(this.draggedLocalX)).method_1023(0.0, this.draggedLocalY, 0.0);
            }
         }
      }
   }

   FriendScreen$WorldHit hitWorldPanel() {
      if (this.mc.field_1724 == null) {
         return null;
      }

      class_243 origin = this.mc.field_1724.method_5836(1.0F);
      class_243 direction = this.mc.field_1724.method_5828(1.0F).method_1029();
      FriendScreen$WorldHit closest = null;

      for (Entry<String, FriendScreen$WorldPanel> entry : this.worldPanels.entrySet()) {
         FriendScreen$WorldPanel panel = entry.getValue();
         double denominator = direction.method_1026(panel.normal);
         double distance;
         if (!(Math.abs(denominator) < 1.0E-5)
            && !((distance = panel.center.method_1020(origin).method_1026(panel.normal) / denominator) <= 0.05)
            && !(distance > 64.0)) {
            class_243 point = origin.method_1019(direction.method_1021(distance));
            class_243 delta = point.method_1020(panel.center);
            double localX = delta.method_1026(panel.right());
            double localY = delta.field_1351;
            if (!(Math.abs(localX) > panel.width * 0.5) && !(Math.abs(localY) > panel.height() * 0.5) && (closest == null || distance < closest.distance)) {
               closest = new FriendScreen$WorldHit(entry.getKey(), distance, localX, localY);
            }
         }
      }

      return closest;
   }

   static class_243 horizontalNormal(class_243 center, class_243 camera, float fallbackYaw) {
      class_243 normal = new class_243(camera.field_1352 - center.field_1352, 0.0, camera.field_1350 - center.field_1350);
      if (normal.method_1027() < 1.0E-6) {
         double yaw = Math.toRadians(fallbackYaw);
         normal = new class_243(Math.sin(yaw), 0.0, -Math.cos(yaw));
      }

      return normal.method_1029();
   }

   public boolean handleChatScroll(double mouseX, double mouseY, double amount) {
      if (this.mc.field_1755 instanceof class_408 && amount != 0.0 && this.isEnabled()) {
         FriendScreen$PanelHit hit = this.panelAt(mouseX, mouseY, this.mc.method_22683().method_4486());
         if (hit == null && !this.isInPopup(mouseX, mouseY)) {
            return false;
         }

         if (hit != null && this.isCompact(hit.friend)) {
            this.compactScale.setValue(this.compactScale.getValue() + amount * 0.05);
         } else {
            this.resizePanel(amount * 10.0);
         }

         return true;
      } else {
         return false;
      }
   }

   FriendScreen$PanelHit panelAt(double mouseX, double mouseY, int screenWidth) {
      int width = this.panelWidth.getIntValue();
      int videoHeight = Math.max(80, Math.round(width * 9.0F / 16.0F));
      int infoHeight = this.getInfoHeight(width);
      int x = this.getPanelX(screenWidth);
      int cursorY = this.panelY.getIntValue();

      for (FriendScreenClient$Entry friend : this.hub().getFriends()) {
         if (this.isHudVisible(friend)) {
            int hitWidth = this.isCompact(friend) ? this.compactWidth(friend) : width;
            int hitHeight = this.isCompact(friend) ? this.compactHeight(friend) : 16 + videoHeight + infoHeight;
            int top = cursorY - 16;
            if (mouseX >= x - 2 && mouseX <= x + hitWidth + 2 && mouseY >= top && mouseY <= top + hitHeight) {
               return new FriendScreen$PanelHit(friend);
            }

            cursorY += this.panelAdvance(friend, videoHeight);
         }
      }

      return null;
   }

   boolean isInPopup(double mouseX, double mouseY) {
      return this.popupOpen
         && this.popupFriend != null
         && this.popupAnimation > 0.25F
         && mouseX >= this.popupRenderX
         && mouseX <= this.popupRenderX + 160.0F
         && mouseY >= this.popupY
         && mouseY <= this.popupY + (152.0F - 38.0F * this.compactToggleAnim);
   }

   boolean isCompact(FriendScreenClient$Entry friend) {
      return this.compactScreens.contains(friend.login.toLowerCase(Locale.ROOT));
   }

   boolean isHudVisible(FriendScreenClient$Entry friend) {
      String key = friend.login.toLowerCase(Locale.ROOT);
      return !this.hiddenScreens.contains(key) && !this.worldPanels.containsKey(key);
   }

   int panelAdvance(FriendScreenClient$Entry friend, int videoHeight) {
      int infoHeight = this.getInfoHeight(this.panelWidth.getIntValue());
      return this.isCompact(friend) ? this.compactHeight(friend) + 8 : 16 + videoHeight + infoHeight + 8;
   }

   int displayGroupWidth() {
      int result = 0;
      boolean hasNormal = false;

      for (FriendScreenClient$Entry friend : this.hub().getFriends()) {
         if (this.isHudVisible(friend)) {
            if (this.isCompact(friend)) {
               result = Math.max(result, this.compactWidth(friend));
            } else {
               hasNormal = true;
            }
         }
      }

      if (hasNormal) {
         result = Math.max(result, this.panelWidth.getIntValue());
      }

      return result == 0 ? this.panelWidth.getIntValue() : result;
   }

   int groupHeight() {
      int width = this.panelWidth.getIntValue();
      int videoHeight = Math.max(80, Math.round(width * 9.0F / 16.0F));
      int result = 0;

      for (FriendScreenClient$Entry friend : this.hub().getFriends()) {
         if (this.isHudVisible(friend)) {
            result += this.panelAdvance(friend, videoHeight);
         }
      }

      return Math.max(0, result - 8);
   }

   int compactWidth(FriendScreenClient$Entry friend) {
      return Math.max(1, Math.round(this.compactBaseSize(friend)[0] * this.compactScale.getFloatValue()));
   }

   int compactHeight(FriendScreenClient$Entry friend) {
      return Math.max(1, Math.round(this.compactBaseSize(friend)[1] * this.compactScale.getFloatValue()));
   }

   void openFriendInventory(String login) {
      FriendScreenClient$Entry selected = null;

      for (FriendScreenClient$Entry friend : this.hub().getFriends()) {
         if (friend.login.equalsIgnoreCase(login)) {
            selected = friend;
            break;
         }
      }

      if (selected != null) {
         class_437 parent = this.mc.field_1755;
         this.mc.method_1507(new FriendInventoryScreen(parent, selected.login, selected.name));
      }
   }

   int visiblePanelCount() {
      int count = 0;

      for (FriendScreenClient$Entry friend : this.hub().getFriends()) {
         if (this.isHudVisible(friend)) {
            count++;
         }
      }

      return count;
   }

   public int getPanelX(int screenWidth) {
      return this.panelX.getIntValue() < 0 ? screenWidth - this.displayGroupWidth() - 8 : this.panelX.getIntValue();
   }

   public int getPanelY() {
      return this.panelY.getIntValue();
   }

   public int getPanelWidth() {
      return this.panelWidth.getIntValue();
   }

   public void setPanelPosition(int x, int y) {
      this.panelX.setValue((double)Math.max(0, x));
      this.panelY.setValue((double)Math.max(0, y));
   }

   public void resizePanel(double amount) {
      this.panelWidth.setValue(this.panelWidth.getValue() + amount);
   }
}
