package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.util.ClientProfile;
import com.example.snowvisuals.util.friend.FriendHubClient;
import com.example.snowvisuals.util.friend.FriendHubClient$State;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1109;
import net.minecraft.class_1297;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_239.class_240;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;

public class PingMarker extends Module {
   static final int SHADOW_COLOR = -1342177280;
   static final float LIFE_TIME = 8.0F;
   static final double RANGE = 120.0;
   static final int MAX_PINGS = 8;
   static final class_2960 PING_MARKER_TEXTURE = class_2960.method_60655("snowvisuals", "textures/ping_marker.png");
   static final int[] PALETTE = new int[]{-1509377, -11017335, -14249, -38006, -12330497, -3703297, -28851, -7542374};
   final BindSetting pingBind = new BindSetting("Bind", BindSetting.encodeMouseButton(2));
   final ColorSetting ownColor = new ColorSetting("Color", new Color(232, 247, 255));
   final List<PingMarker$Ping> pings = new ArrayList<>();
   boolean wasPressed;
   boolean callbackInstalled;

   public PingMarker() {
      super("PingMarker", "Group middle-click ping marker", Category.MARKS);
      this.addSettings(this.pingBind, this.ownColor);
      this.setEnabledSilently(true);
   }

   @Override
   public void onDisable() {
      this.pings.clear();
      this.wasPressed = false;
   }

   @Override
   public void onTick() {
      this.installCallback();
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.method_22683() != null) {
         long now = System.currentTimeMillis();
         this.pings.removeIf(ping -> (float)(now - ping.createdAt) > 8000.0F);
         FriendHubClient hub = FriendHubClient.INSTANCE;
         if (hub.getState() == FriendHubClient$State.DISCONNECTED) {
            hub.connect(FriendHubClient.DEFAULT_URL);
         }

         boolean mouseBind = BindSetting.isMouseButtonCode(this.pingBind.getValue());
         boolean pressed = BindSetting.isPressed(this.mc.method_22683().method_4490(), this.pingBind.getValue());
         if (!mouseBind && pressed && !this.wasPressed && !BindSetting.shouldBlockKeyInput()) {
            this.placeLocalPing();
         }

         this.wasPressed = pressed;
      }
   }

   public boolean handleMouseButton(int button, int action) {
      if (!this.isEnabled() || this.mc.field_1724 == null || this.mc.field_1687 == null || action != 1) {
         return false;
      }

      if (BindSetting.shouldBlockKeyInput()) {
         return false;
      }

      if (!BindSetting.isMouseButtonCode(this.pingBind.getValue())) {
         return false;
      }

      if (BindSetting.decodeMouseButton(this.pingBind.getValue()) != button) {
         return false;
      }

      this.wasPressed = true;
      this.placeLocalPing();
      return true;
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && !this.pings.isEmpty()) {
         long now = System.currentTimeMillis();
         class_243 cameraPos = context.camera().method_71156();
         class_4587 matrices = context.matrixStack();
         Iterator<PingMarker$Ping> iterator = this.pings.iterator();

         while (iterator.hasNext()) {
            PingMarker$Ping ping = iterator.next();
            float age = (float)(now - ping.createdAt) / 1000.0F;
            if (age > 8.0F) {
               iterator.remove();
            } else {
               float alpha = fade(age, 8.0F);
               if (!(alpha <= 0.01F)) {
                  this.renderGroundRing(matrices, ping, cameraPos, alpha);
                  this.renderBillboard(context, matrices, ping, cameraPos, alpha);
               }
            }
         }
      }
   }

   void installCallback() {
      if (!this.callbackInstalled) {
         this.callbackInstalled = true;
         FriendHubClient.INSTANCE.setOnGroupPingIncoming(ping -> {
            if (this.isEnabled() && this.mc != null) {
               this.mc.execute(() -> {
                  class_243 pos = new class_243(ping.x, ping.y, ping.z);
                  String sender = ping.senderName != null && !ping.senderName.isBlank() ? ping.senderName : ping.from;
                  this.addPing(pos, pos.method_1023(0.0, 1.15, 0.0), ping.label, sender, true);
               });
            }
         });
      }
   }

   void placeLocalPing() {
      class_239 hit = this.mc.field_1765;
      if (hit == null || hit.method_17783() == class_240.field_1333 || hit.method_17784().method_1025(this.mc.field_1724.method_33571()) > 14400.0) {
         hit = this.mc.field_1724.method_5745(120.0, 1.0F, false);
      }

      if (hit != null && hit.method_17783() != class_240.field_1333) {
         class_243 labelPos = hit.method_17784();
         class_243 groundPos = hit.method_17784();
         String label = "PingMarker$Ping";
         if (hit instanceof class_3966 entityHit) {
            class_1297 entity = entityHit.method_17782();
            if (entity != null) {
               label = entity.method_5477().getString();
               groundPos = entity.method_73189();
               labelPos = groundPos.method_1031(0.0, entity.method_17682() + 0.72, 0.0);
            }
         } else {
            labelPos = groundPos.method_1031(0.0, 1.15, 0.0);
         }

         this.placePingAt(labelPos, groundPos, label);
      } else {
         class_243 look = this.mc.field_1724.method_5828(1.0F);
         class_243 pos = this.mc.field_1724.method_33571().method_1019(look.method_1021(18.0));
         this.placePingAt(pos, pos, "PingMarker$Ping");
      }
   }

   void placePingAt(class_243 labelPos, class_243 groundPos, String label) {
      String sender = this.localServerName();
      this.addPing(labelPos, groundPos, label, sender, true);
      FriendHubClient hub = FriendHubClient.INSTANCE;
      if (hub.getState() == FriendHubClient$State.CONNECTED) {
         hub.sendGroupPing(label, sender, labelPos.field_1352, labelPos.field_1351, labelPos.field_1350);
      }
   }

   void addPing(class_243 labelPos, class_243 groundPos, String label, String sender, boolean sound) {
      if (labelPos != null) {
         String safeSender = sender != null && !sender.isBlank() ? sender.trim() : "Unknown";
         String safeLabel = label != null && !label.isBlank() ? label.trim() : "PingMarker$Ping";
         class_243 safeGround = groundPos != null ? groundPos : labelPos.method_1023(0.0, 1.15, 0.0);
         this.pings.add(new PingMarker$Ping(labelPos, safeGround, safeLabel, safeSender, System.currentTimeMillis()));

         while (this.pings.size() > 8) {
            this.pings.remove(0);
         }

         if (sound) {
            this.playPingSound();
         }
      }
   }

   void renderGroundRing(class_4587 matrices, PingMarker$Ping ping, class_243 cameraPos, float alpha) {
      class_243 ground = ping.groundPos;
      int baseColor = this.senderColor(ping.sender);
      float pulse = 0.5F + 0.5F * class_3532.method_15374((float)(System.currentTimeMillis() - ping.createdAt) / 260.0F);
      float outerRadius = 1.55F + pulse * 0.06F;
      float innerRadius = 0.58F + pulse * 0.025F;
      matrices.method_22903();

      try {
         matrices.method_22904(
            ground.field_1352 - cameraPos.field_1352, ground.field_1351 - cameraPos.field_1351 + 0.035, ground.field_1350 - cameraPos.field_1350
         );
         this.drawNewJumpCircleBase(matrices, baseColor, outerRadius, innerRadius, alpha, (float)(System.currentTimeMillis() - ping.createdAt) / 1000.0F);
      } finally {
         matrices.method_22909();
      }
   }

   void renderBillboard(WorldRenderContext context, class_4587 matrices, PingMarker$Ping ping, class_243 cameraPos, float alpha) {
      class_243 pos = ping.labelPos;
      double dx = pos.field_1352 - cameraPos.field_1352;
      double dy = pos.field_1351 - cameraPos.field_1351;
      double dz = pos.field_1350 - cameraPos.field_1350;
      float distance = (float)this.mc.field_1724.method_73189().method_1022(pos);
      float textScale = 0.0155F * Math.max(0.85F, distance / 7.0F);
      matrices.method_22903();

      try {
         matrices.method_22904(dx, dy, dz);
         matrices.method_22907(context.camera().method_23767());
         matrices.method_22905(-textScale, -textScale, textScale);
         int markerColor = applyAlpha(this.senderColor(ping.sender), alpha);
         String distanceText = ping.sender.equalsIgnoreCase(this.localServerName())
            ? Math.round(distance) + "m"
            : ping.sender + " | " + Math.round(distance) + "m";
         this.renderMarkerTexture(matrices, markerColor);
         this.drawCentered(matrices, context.consumers(), ping.label, 9.0F, -1, 1.0F);
         this.drawCentered(matrices, context.consumers(), distanceText, 20.0F, applyAlpha(-4603692, alpha), 0.85F);
      } finally {
         matrices.method_22909();
      }
   }

   void drawNewJumpCircleBase(class_4587 matrices, int color, float outerRadius, float innerRadius, float alpha, float time) {
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      Matrix4f matrix = matrices.method_23760().method_23761();
      Color base = new Color(color, true);
      this.addNewDisc(buffer, matrix, outerRadius * 0.82F, base, this.alphaByte(alpha * 0.08F));
      float outerBand = 0.18F;
      this.addNewRingBand(buffer, matrix, outerRadius - outerBand, outerRadius, 0.0F, alpha * 0.9F, time, base, true);
      this.addNewRingBand(buffer, matrix, outerRadius, outerRadius + outerBand, alpha * 0.9F, 0.0F, time, base, true);
      float innerBand = 0.075F;
      this.addNewRingBand(buffer, matrix, innerRadius - innerBand, innerRadius, 0.0F, alpha * 0.62F, time + 0.21F, base, true);
      this.addNewRingBand(buffer, matrix, innerRadius, innerRadius + innerBand, alpha * 0.62F, 0.0F, time + 0.21F, base, true);

      for (int i = 1; i <= 2; i++) {
         float rippleRadius = outerRadius - i * outerBand * 0.55F;
         if (!(rippleRadius <= innerRadius + 0.1F)) {
            float rippleWidth = 0.018F;
            this.addNewRingBand(buffer, matrix, rippleRadius - rippleWidth, rippleRadius + rippleWidth, 0.0F, alpha * (0.14F / i), time + i * 0.17F, base, true);
         }
      }

      AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRIS_ADD);
   }

   void addNewRingBand(
      class_287 buffer, Matrix4f matrix, float innerRadius, float outerRadius, float innerAlpha, float outerAlpha, float time, Color base, boolean crest
   ) {
      if (!(outerRadius <= innerRadius) && !(outerRadius <= 0.0F)) {
         int segments = 64;

         for (int i = 0; i < segments; i++) {
            float a0 = (float)((Math.PI * 2) * i / segments);
            float a1 = (float)((Math.PI * 2) * (i + 1) / segments);
            Color c0 = this.newWaveColor(base, a0, time, crest);
            Color c1 = this.newWaveColor(base, a1, time, crest);
            float cos0 = class_3532.method_15362(a0);
            float sin0 = class_3532.method_15374(a0);
            float cos1 = class_3532.method_15362(a1);
            float sin1 = class_3532.method_15374(a1);
            this.addNewVertex(buffer, matrix, cos0 * innerRadius, 0.0F, sin0 * innerRadius, c0, this.alphaByte(innerAlpha));
            this.addNewVertex(buffer, matrix, cos0 * outerRadius, 0.0F, sin0 * outerRadius, c0, this.alphaByte(outerAlpha));
            this.addNewVertex(buffer, matrix, cos1 * outerRadius, 0.0F, sin1 * outerRadius, c1, this.alphaByte(outerAlpha));
            this.addNewVertex(buffer, matrix, cos0 * innerRadius, 0.0F, sin0 * innerRadius, c0, this.alphaByte(innerAlpha));
            this.addNewVertex(buffer, matrix, cos1 * outerRadius, 0.0F, sin1 * outerRadius, c1, this.alphaByte(outerAlpha));
            this.addNewVertex(buffer, matrix, cos1 * innerRadius, 0.0F, sin1 * innerRadius, c1, this.alphaByte(innerAlpha));
         }
      }
   }

   void addNewDisc(class_287 buffer, Matrix4f matrix, float radius, Color base, int alpha) {
      if (!(radius <= 0.0F) && alpha > 0) {
         int segments = 64;
         int centerAlpha = Math.round(alpha * 0.36F);

         for (int i = 0; i < segments; i++) {
            float a0 = (float)((Math.PI * 2) * i / segments);
            float a1 = (float)((Math.PI * 2) * (i + 1) / segments);
            this.addNewVertex(buffer, matrix, 0.0F, -0.001F, 0.0F, base, centerAlpha);
            this.addNewVertex(buffer, matrix, class_3532.method_15362(a0) * radius, -0.001F, class_3532.method_15374(a0) * radius, base, alpha);
            this.addNewVertex(buffer, matrix, class_3532.method_15362(a1) * radius, -0.001F, class_3532.method_15374(a1) * radius, base, alpha);
         }
      }
   }

   void addNewVertex(class_287 buffer, Matrix4f matrix, float x, float y, float z, Color color, int alpha) {
      buffer.method_22918(matrix, x, y, z).method_1336(color.getRed(), color.getGreen(), color.getBlue(), alpha);
   }

   Color newWaveColor(Color base, float angle, float time, boolean crest) {
      float shimmer = 0.5F + 0.5F * class_3532.method_15374(angle * 3.0F + time * 2.6F);
      float whiteMix = crest ? 0.48F + shimmer * 0.12F : shimmer * 0.08F;
      return this.blend(base, Color.WHITE, whiteMix);
   }

   Color blend(Color a, Color b, float t) {
      float clamped = class_3532.method_15363(t, 0.0F, 1.0F);
      int r = Math.round(class_3532.method_48781(clamped, a.getRed(), b.getRed()));
      int g = Math.round(class_3532.method_48781(clamped, a.getGreen(), b.getGreen()));
      int bl = Math.round(class_3532.method_48781(clamped, a.getBlue(), b.getBlue()));
      int al = Math.round(class_3532.method_48781(clamped, a.getAlpha(), b.getAlpha()));
      return new Color(r, g, bl, al);
   }

   void renderMarkerTexture(class_4587 matrices, int color) {
      Matrix4f matrix = matrices.method_23760().method_23761();
      float size = 22.0F;
      float y = -22.0F;
      int tint = mix(color, -1, 0.55F);
      class_287 glow = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      this.markerQuad(glow, matrix, size * 1.24F, y, applyAlpha(tint, 0.34F));
      AuraRender.drawTextured(glow, AuraRender.POS_TEX_COLOR_QUADS_ADD, PING_MARKER_TEXTURE);
      class_287 body = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      this.markerQuad(body, matrix, size, y, applyAlpha(tint, 0.96F));
      AuraRender.drawTextured(body, AuraRender.POS_TEX_COLOR_QUADS_NODEPTH, PING_MARKER_TEXTURE);
   }

   void markerQuad(class_287 buffer, Matrix4f matrix, float size, float centerY, int color) {
      float half = size * 0.5F;
      buffer.method_22918(matrix, -half, centerY + half, 0.0F).method_22913(0.0F, 1.0F).method_39415(color);
      buffer.method_22918(matrix, half, centerY + half, 0.0F).method_22913(1.0F, 1.0F).method_39415(color);
      buffer.method_22918(matrix, half, centerY - half, 0.0F).method_22913(1.0F, 0.0F).method_39415(color);
      buffer.method_22918(matrix, -half, centerY - half, 0.0F).method_22913(0.0F, 0.0F).method_39415(color);
   }

   void playPingSound() {
      try {
         if (this.mc != null && this.mc.method_1483() != null) {
            this.mc.method_1483().method_4873(class_1109.method_4757((class_3414)class_3417.field_14622.comp_349(), 1.0F, 0.85F));
         }
      } catch (Throwable var2) {
      }
   }

   int senderColor(String sender) {
      if (sender != null && sender.equalsIgnoreCase(this.localServerName())) {
         return this.ownColor.getValue() | 0xFF000000;
      }

      String key = sender == null ? "" : sender.toLowerCase(Locale.ROOT);
      int hash = key.hashCode();
      return PALETTE[Math.floorMod(hash, PALETTE.length)];
   }

   String localServerName() {
      return ClientProfile.getUsername();
   }

   static int mix(int a, int b, float t) {
      float clamped = class_3532.method_15363(t, 0.0F, 1.0F);
      int ar = a >> 16 & 0xFF;
      int ag = a >> 8 & 0xFF;
      int ab = a & 0xFF;
      int br = b >> 16 & 0xFF;
      int bg = b >> 8 & 0xFF;
      int bb = b & 0xFF;
      int r = Math.round(class_3532.method_48781(clamped, ar, br));
      int g = Math.round(class_3532.method_48781(clamped, ag, bg));
      int bl = Math.round(class_3532.method_48781(clamped, ab, bb));
      return 0xFF000000 | r << 16 | g << 8 | bl;
   }

   int alphaByte(float alpha) {
      return Math.max(0, Math.min(255, Math.round(class_3532.method_15363(alpha, 0.0F, 1.0F) * 255.0F)));
   }

   void drawCentered(class_4587 matrices, class_4597 consumers, String text, float y, int color, float textScale) {
      int finalShadow = applyAlpha(-1342177280, (color >>> 24 & 0xFF) / 255.0F);
      matrices.method_22903();

      try {
         matrices.method_22905(textScale, textScale, 1.0F);
         float scaledY = y / textScale;
         if (FontManager.customFontRenderer != null) {
            float width = FontManager.getWidth(text);
            FontManager.customFontRenderer.drawString(matrices, text, -width / 2.0F + 1.0F, scaledY + 1.0F, finalShadow, false);
            FontManager.customFontRenderer.drawString(matrices, text, -width / 2.0F, scaledY, color, false);
            return;
         }

         if (consumers == null || this.mc.field_1772 == null) {
            return;
         }

         class_327 renderer = this.mc.field_1772;
         class_2561 mcText = class_2561.method_30163(text);
         Matrix4f matrix = matrices.method_23760().method_23761();
         float x = -renderer.method_27525(mcText) / 2.0F;
         renderer.method_27522(mcText, x + 1.0F, scaledY + 1.0F, finalShadow, false, matrix, consumers, class_6415.field_33994, 0, 15728880);
         renderer.method_27522(mcText, x, scaledY, color, false, matrix, consumers, class_6415.field_33994, 0, 15728880);
      } finally {
         matrices.method_22909();
      }
   }

   static float fade(float age, float life) {
      float in = class_3532.method_15363(age / 0.16F, 0.0F, 1.0F);
      float out = class_3532.method_15363((life - age) / 0.45F, 0.0F, 1.0F);
      return smooth(in) * smooth(out);
   }

   static float smooth(float value) {
      float t = class_3532.method_15363(value, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   static int applyAlpha(int color, float alpha) {
      int baseAlpha = color >>> 24 & 0xFF;
      if (baseAlpha == 0) {
         baseAlpha = 255;
      }

      int outAlpha = class_3532.method_15340(Math.round(baseAlpha * class_3532.method_15363(alpha, 0.0F, 1.0F)), 0, 255);
      return outAlpha << 24 | color & 16777215;
   }
}
