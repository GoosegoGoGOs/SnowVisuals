package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.FriendLabelsScreen;
import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.client.gui.font.icon.TtfIconFonts;
import com.example.snowvisuals.client.gui.font.icon.TtfWorldIcon;
import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.ActionSetting;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.util.friendlabels.FriendLabelsClient;
import com.example.snowvisuals.util.friendlabels.FriendLabelsClient$LabelMessage;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_7833;
import net.minecraft.class_239.class_240;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;

public final class FriendLabels extends Module {
   static final long LIFE_MS = 8000L;
   static final long RATE_WINDOW_MS = 15000L;
   static final int RATE_LIMIT = 7;
   static final double RANGE = 70.0;
   static final class_2960 ICON = class_2960.method_60655("snowvisuals", "textures/metka.png");
   final ActionSetting openPanel = new ActionSetting("Открыть панель меток", this::openPanel);
   final BindSetting labelBind = new BindSetting("Поставить метку", BindSetting.encodeMouseButton(2), () -> false);
   final ColorSetting labelColor = new ColorSetting("Цвет метки", Color.WHITE, () -> false);
   final List<FriendLabels$Label> labels = new ArrayList<>();
   final ArrayDeque<Long> sentTimes = new ArrayDeque<>();
   boolean wasPressed;

   public FriendLabels() {
      super("FriendLabels", "Общие метки для друзей", Category.VISUALS);
      this.addSettings(this.openPanel, this.labelBind, this.labelColor);
   }

   public BindSetting getLabelBind() {
      return this.labelBind;
   }

   public ColorSetting getLabelColor() {
      return this.labelColor;
   }

   public FriendLabelsClient getClient() {
      return FriendLabelsClient.INSTANCE;
   }

   void openPanel() {
      this.mc.method_1507(new FriendLabelsScreen(this.mc.field_1755, this));
   }

   @Override
   public void onEnable() {
      FriendLabelsClient.INSTANCE.connect();
   }

   @Override
   public void onDisable() {
      FriendLabelsClient.INSTANCE.disconnect();
      this.labels.clear();
      this.sentTimes.clear();
      this.wasPressed = false;
   }

   @Override
   public void onTick() {
      FriendLabelsClient hub = FriendLabelsClient.INSTANCE;
      hub.ensureConnectedIdentity();

      FriendLabelsClient$LabelMessage incoming;
      while ((incoming = hub.pollLabel()) != null) {
         this.receive(incoming);
      }

      long now = System.currentTimeMillis();
      this.labels.removeIf(label -> now - label.createdAt > 8000L);
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.method_22683() != null) {
         boolean pressed = BindSetting.isPressed(this.mc.method_22683().method_4490(), this.labelBind.getValue());
         if (pressed && !this.wasPressed && !BindSetting.shouldBlockKeyInput()) {
            this.placeLabel();
         }

         this.wasPressed = pressed;
      }
   }

   void receive(FriendLabelsClient$LabelMessage data) {
      if (this.mc.field_1687 != null && (data.dimension().isBlank() || data.dimension().equals(this.dimension()))) {
         this.addLabel(
            new FriendLabels$Label(
               data.sender(), new class_243(data.x(), data.y(), data.z()), data.color(), data.targetUuid(), data.targetName(), System.currentTimeMillis()
            )
         );

         while (this.labels.size() > 64) {
            this.labels.remove(0);
         }
      }
   }

   void placeLabel() {
      long now = System.currentTimeMillis();

      while (!this.sentTimes.isEmpty() && now - this.sentTimes.peekFirst() > 15000L) {
         this.sentTimes.removeFirst();
      }

      if (this.sentTimes.size() < 7 && this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_239 hit = this.mc.field_1765;
         if (hit == null || hit.method_17783() == class_240.field_1333 || hit.method_17784().method_1025(this.mc.field_1724.method_33571()) > 4900.0) {
            hit = this.mc.field_1724.method_5745(70.0, 1.0F, false);
         }

         if (hit != null && hit.method_17783() != class_240.field_1333) {
            String uuid = "";
            String targetName = "";
            class_243 pos = hit.method_17784();
            class_3966 entityHit;
            class_1297 class_12972;
            if (hit instanceof class_3966 && (class_12972 = (entityHit = (class_3966)hit).method_17782()) instanceof class_1657) {
               class_1657 player = (class_1657)class_12972;
               uuid = player.method_5845();
               targetName = player.method_5477().getString();
               pos = player.method_73189();
            }

            String sender = this.mc.field_1724.method_5477().getString();
            int color = this.labelColor.getValue() | 0xFF000000;
            this.addLabel(new FriendLabels$Label(sender, pos, color, uuid, targetName, now));
            this.sentTimes.addLast(now);
            FriendLabelsClient.INSTANCE.sendLabel(pos.field_1352, pos.field_1351, pos.field_1350, color, this.dimension(), uuid, targetName);
         }
      }
   }

   void addLabel(FriendLabels$Label label) {
      if (label != null) {
         if (!label.targetUuid.isBlank()) {
            this.labels.removeIf(previous -> !previous.targetUuid.isBlank() && previous.targetUuid.equalsIgnoreCase(label.targetUuid));
         } else if (!label.targetName.isBlank()) {
            this.labels
               .removeIf(previous -> previous.targetUuid.isBlank() && !previous.targetName.isBlank() && previous.targetName.equalsIgnoreCase(label.targetName));
         }

         this.labels.add(label);
      }
   }

   String dimension() {
      return this.mc.field_1687 == null ? "" : this.mc.field_1687.method_27983().method_29177().toString();
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         long now = System.currentTimeMillis();
         Iterator<FriendLabels$Label> iterator = this.labels.iterator();

         while (iterator.hasNext()) {
            FriendLabels$Label label = iterator.next();
            float age = (float)(now - label.createdAt) / 1000.0F;
            if (age >= 8.0F) {
               iterator.remove();
            } else {
               float alpha = fade(age);
               class_1297 target = this.findTarget(label);
               class_243 anchor = target == null ? label.position : target.method_73189();
               if (target != null || label.targetUuid.isBlank()) {
                  if (target == null) {
                     this.renderCircle(context.matrixStack(), context.camera().method_71156(), anchor, label.color, alpha);
                  } else {
                     this.renderSkeleton(context.matrixStack(), context.camera().method_71156(), target, label.color, alpha);
                  }

                  double top = target == null ? 1.18 : target.method_17682() + 0.72;
                  this.renderBillboard(context, anchor.method_1031(0.0, top, 0.0), label, label.color, alpha);
               }
            }
         }
      }
   }

   class_1297 findTarget(FriendLabels$Label label) {
      if (!label.targetUuid.isBlank() && this.mc.field_1687 != null) {
         try {
            UUID wanted = UUID.fromString(label.targetUuid);

            for (class_1657 player : this.mc.field_1687.method_18456()) {
               if (player.method_5667().equals(wanted)) {
                  return player;
               }
            }
         } catch (Exception var5) {
         }

         for (class_1657 player : this.mc.field_1687.method_18456()) {
            if (player.method_5477().getString().equalsIgnoreCase(label.targetName)) {
               return player;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   void renderCircle(class_4587 matrices, class_243 camera, class_243 pos, int color, float alpha) {
      Color base = new Color(color, true);
      matrices.method_22903();
      matrices.method_22904(pos.field_1352 - camera.field_1352, pos.field_1351 - camera.field_1351 + 0.035, pos.field_1350 - camera.field_1350);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      innerGlow(buffer, matrix, 0.62F, base, alpha * 0.18F);
      ring(buffer, matrix, 0.62F, 0.79F, base, alpha * 0.95F);
      AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRIS_ADD);
      matrices.method_22909();
   }

   static void innerGlow(class_287 buffer, Matrix4f matrix, float radius, Color color, float alpha) {
      int centerAlpha = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
      int edgeAlpha = Math.round(centerAlpha * 0.12F);

      for (int i = 0; i < 64; i++) {
         float p0 = (float) (Math.PI * 2) * i / 64.0F;
         float p1 = (float) (Math.PI * 2) * (i + 1) / 64.0F;
         vertex(buffer, matrix, 0.0F, 0.0F, color, centerAlpha);
         vertex(buffer, matrix, class_3532.method_15362(p0) * radius, class_3532.method_15374(p0) * radius, color, edgeAlpha);
         vertex(buffer, matrix, class_3532.method_15362(p1) * radius, class_3532.method_15374(p1) * radius, color, edgeAlpha);
      }
   }

   static void ring(class_287 buffer, Matrix4f matrix, float inner, float outer, Color color, float alpha) {
      int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));

      for (int i = 0; i < 64; i++) {
         float p0 = (float) (Math.PI * 2) * i / 64.0F;
         float p1 = (float) (Math.PI * 2) * (i + 1) / 64.0F;
         float c0 = class_3532.method_15362(p0);
         float s0 = class_3532.method_15374(p0);
         float c1 = class_3532.method_15362(p1);
         float s1 = class_3532.method_15374(p1);
         vertex(buffer, matrix, c0 * inner, s0 * inner, color, a / 4);
         vertex(buffer, matrix, c0 * outer, s0 * outer, color, a);
         vertex(buffer, matrix, c1 * outer, s1 * outer, color, a);
         vertex(buffer, matrix, c0 * inner, s0 * inner, color, a / 4);
         vertex(buffer, matrix, c1 * outer, s1 * outer, color, a);
         vertex(buffer, matrix, c1 * inner, s1 * inner, color, a / 4);
      }
   }

   static void vertex(class_287 b, Matrix4f m, float x, float z, Color c, int a) {
      b.method_22918(m, x, 0.0F, z).method_1336(c.getRed(), c.getGreen(), c.getBlue(), a);
   }

   void renderSkeleton(class_4587 matrices, class_243 camera, class_1297 entity, int color, float alpha) {
      class_243 p = entity.method_73189().method_1020(camera);
      matrices.method_22903();
      matrices.method_22904(p.field_1352, p.field_1351, p.field_1350);
      matrices.method_22907(class_7833.field_40716.rotationDegrees(-entity.method_36454()));
      Matrix4f m = matrices.method_23760().method_23761();
      Color c = new Color(color, true);
      int a = Math.round(230.0F * alpha);
      class_287 b = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
      line(b, m, 0.0F, 0.72F, 0.0F, 0.0F, 1.55F, 0.0F, c, a);
      line(b, m, -0.42F, 1.42F, 0.0F, 0.42F, 1.42F, 0.0F, c, a);
      line(b, m, -0.42F, 1.42F, 0.0F, -0.48F, 0.92F, 0.0F, c, a);
      line(b, m, 0.42F, 1.42F, 0.0F, 0.48F, 0.92F, 0.0F, c, a);
      line(b, m, 0.0F, 0.72F, 0.0F, -0.28F, 0.05F, 0.0F, c, a);
      line(b, m, 0.0F, 0.72F, 0.0F, 0.28F, 0.05F, 0.0F, c, a);
      line(b, m, -0.18F, 1.55F, 0.0F, 0.18F, 1.55F, 0.0F, c, a);
      line(b, m, 0.18F, 1.55F, 0.0F, 0.18F, 1.88F, 0.0F, c, a);
      line(b, m, 0.18F, 1.88F, 0.0F, -0.18F, 1.88F, 0.0F, c, a);
      line(b, m, -0.18F, 1.88F, 0.0F, -0.18F, 1.55F, 0.0F, c, a);
      AuraRender.drawColorLines(b, AuraRender.POS_COLOR_LINES_NODEPTH, 2.2F);
      matrices.method_22909();
   }

   static void line(class_287 b, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, Color c, int a) {
      b.method_22918(m, x1, y1, z1).method_1336(c.getRed(), c.getGreen(), c.getBlue(), a);
      b.method_22918(m, x2, y2, z2).method_1336(c.getRed(), c.getGreen(), c.getBlue(), a);
   }

   void renderBillboard(WorldRenderContext context, class_243 pos, FriendLabels$Label label, int color, float alpha) {
      class_243 camera = context.camera().method_71156();
      float distance = (float)this.mc.field_1724.method_73189().method_1022(pos);
      float cameraDistance = (float)Math.max(0.35, camera.method_1022(pos));
      float scale = cameraDistance * 0.00305F;
      class_4587 matrices = context.matrixStack();
      matrices.method_22903();
      matrices.method_22904(pos.field_1352 - camera.field_1352, pos.field_1351 - camera.field_1351, pos.field_1350 - camera.field_1350);
      matrices.method_22907(context.camera().method_23767());
      matrices.method_22905(-scale, -scale, scale);
      int tinted = applyAlpha(color, alpha);
      if (TtfIconFonts.hasIcons()) {
         matrices.method_22903();
         matrices.method_46416(0.0F, 3.0F, 0.0F);
         TtfWorldIcon.drawIconChar(matrices, 'q', color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, tinted >>> 24 & 0xFF, 32.0F);
         matrices.method_22909();
      } else {
         drawIconTexture(matrices, tinted);
      }

      this.drawCentered(matrices, context.consumers(), label.sender, 22.0F, tinted, 1.16F);
      this.drawCentered(matrices, context.consumers(), Math.round(distance) + " м", 35.0F, tinted, 1.16F);
      matrices.method_22909();
   }

   static void drawIconTexture(class_4587 matrices, int color) {
      Matrix4f m = matrices.method_23760().method_23761();
      class_287 b = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      float s = 16.0F;
      float y = -9.0F;
      b.method_22918(m, -s, y + s, 0.0F).method_22913(0.0F, 1.0F).method_39415(color);
      b.method_22918(m, s, y + s, 0.0F).method_22913(1.0F, 1.0F).method_39415(color);
      b.method_22918(m, s, y - s, 0.0F).method_22913(1.0F, 0.0F).method_39415(color);
      b.method_22918(m, -s, y - s, 0.0F).method_22913(0.0F, 0.0F).method_39415(color);
      AuraRender.drawTexAuto(b, ICON, false, false);
   }

   void drawCentered(class_4587 matrices, class_4597 consumers, String value, float y, int color, float textScale) {
      matrices.method_22903();
      matrices.method_22905(-textScale, textScale, textScale);
      float x = -FontManager.getWidth(value) / 2.0F;
      float scaledY = y / textScale;
      if (FontManager.customFontRenderer != null) {
         FontManager.customFontRenderer.drawString(matrices, value, x, scaledY, color, false);
      } else {
         this.mc
            .field_1772
            .method_27522(
               class_2561.method_43470(value), x, scaledY, color, false, matrices.method_23760().method_23761(), consumers, class_6415.field_33994, 0, 15728880
            );
      }

      matrices.method_22909();
   }

   static float fade(float age) {
      if (age < 0.25F) {
         return age / 0.25F;
      } else {
         return age > 7.5F ? Math.max(0.0F, (8.0F - age) / 0.5F) : 1.0F;
      }
   }

   static int applyAlpha(int color, float alpha) {
      return Math.round(255.0F * class_3532.method_15363(alpha, 0.0F, 1.0F)) << 24 | color & 16777215;
   }
}
