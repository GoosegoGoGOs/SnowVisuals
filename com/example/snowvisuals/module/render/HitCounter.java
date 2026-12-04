package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.WorldOcclusion;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_327;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_8143;
import net.minecraft.class_327.class_6415;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;

public class HitCounter extends Module {
   public static final double RANGE_BLOCKS = 4.0;
   static final double RANGE_SQ = 16.0;
   public static final long RETAIN_MS = 480000L;
   static final float PANEL_Z = -0.02F;
   static final int CORNER_SEGMENTS = 8;
   static final double PLAYER_SEARCH_EXPAND = 192.0;
   static final long SWING_TO_HURT_WINDOW_MS = 720L;
   static final long SWING_COUNT_DEBOUNCE_MS = 500L;
   static final long HIT_PAIR_DEBOUNCE_MS = 500L;
   static final int COLOR_PREFIX_ORANGE = -30720;
   static final int COLOR_WHITE = -1;
   final NumberSetting labelScale = new NumberSetting("Размер", 0.8, 0.35, 1.3, 0.05);
   final NumberSetting labelAbove = new NumberSetting("Высота", 0.62, 0.15, 2.2, 0.05);
   final BooleanSetting hideMyHits = new BooleanSetting("Скрывать мои попадания", false);
   final BooleanSetting renderSelfFirstPerson = new BooleanSetting("Рендерить себя от 1 лица", false, () -> !this.hideMyHits.getValue());
   final BooleanSetting hideIfNoHits = new BooleanSetting("Скрывать если нету попаданий", false);
   public final BindSetting resetStatsBind = new BindSetting("Сбросить статистику: ", -1);
   final Map<UUID, HitCounter$Stats> data = new HashMap<>();
   final Map<UUID, Long> lastSwingAtMs = new HashMap<>();
   final Map<UUID, Long> lastSwingStatBumpMs = new HashMap<>();
   final Map<String, Long> recentHitPairMs = new HashMap<>();
   boolean resetStatsKeyWasPressed;

   public HitCounter() {
      super("HitCounter", "Счёт попаданий по игрокам", Category.VISUALS);
      this.addSettings(this.labelScale, this.labelAbove, this.hideMyHits, this.renderSelfFirstPerson, this.hideIfNoHits, this.resetStatsBind);
   }

   @Override
   public void onEnable() {
      this.resetAllStatistics();
      this.resetStatsKeyWasPressed = false;
   }

   @Override
   public void onDisable() {
      this.resetAllStatistics();
      this.resetStatsKeyWasPressed = false;
   }

   @Override
   public void onTick() {
      if (this.isEnabled() && this.mc.field_1724 != null && this.mc.field_1687 != null) {
         this.expireStale();
         this.pruneAuxMaps();
         this.tickResetStatsBind();
      }
   }

   public void resetAllStatistics() {
      this.data.clear();
      this.lastSwingAtMs.clear();
      this.lastSwingStatBumpMs.clear();
      this.recentHitPairMs.clear();
   }

   public void onLocalMeleeHitPlayer(class_1657 victim) {
      if (this.isEnabled()
         && this.mc.field_1724 != null
         && this.mc.field_1687 != null
         && victim != null
         && victim != this.mc.field_1724
         && victim.method_5805()
         && this.mc.field_1755 == null) {
         this.addHitForPair(victim.method_5667(), this.mc.field_1724.method_5667());
      }
   }

   void tickResetStatsBind() {
      int key = this.resetStatsBind.getValue();
      if (key <= 0) {
         this.resetStatsKeyWasPressed = false;
      } else {
         boolean down = BindSetting.isPressed(this.mc.method_22683().method_4490(), key);
         if (BindSetting.shouldBlockKeyInput()) {
            this.resetStatsKeyWasPressed = down;
         } else {
            if (down && !this.resetStatsKeyWasPressed) {
               this.resetAllStatistics();
            }

            this.resetStatsKeyWasPressed = down;
         }
      }
   }

   public void onEntityDamageS2C(class_8143 packet, class_1937 world) {
      if (this.isEnabled() && world != null && this.mc.field_1724 != null && world.method_8469(packet.comp_1267()) instanceof class_1657 victim) {
         class_1282 source = packet.method_49071(world);
         class_1297 attacker = source.method_5529();
         class_1657 ap;
         if (attacker instanceof class_1657 && (ap = (class_1657)attacker) != victim) {
            this.addHitForPair(victim.method_5667(), ap.method_5667());
         } else {
            class_1297 srcEntity = source.method_5526();
            class_1657 ap2;
            if (srcEntity instanceof class_1657 && (ap2 = (class_1657)srcEntity) != victim) {
               this.addHitForPair(victim.method_5667(), ap2.method_5667());
            } else {
               this.tryAttributeMeleeHit(victim);
            }
         }
      }
   }

   public void onLocalAttackSwing() {
      if (this.isEnabled() && this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1755 == null) {
         class_243 p = this.mc.field_1724.method_73189();
         boolean otherNear = false;

         for (class_1657 o : this.mc.field_1687.method_18456()) {
            if (o != this.mc.field_1724 && o.method_5707(p) <= 16.0) {
               otherNear = true;
               break;
            }
         }

         if (otherNear) {
            long now = System.currentTimeMillis();
            this.lastSwingAtMs.put(this.mc.field_1724.method_5667(), now);
            UUID uuid = this.mc.field_1724.method_5667();
            Long lb = this.lastSwingStatBumpMs.get(uuid);
            if (lb == null || now - lb >= 500L) {
               this.lastSwingStatBumpMs.put(uuid, now);
               HitCounter$Stats s = this.data.computeIfAbsent(uuid, u -> new HitCounter$Stats());
               s.totalNearSwings++;
               s.lastActivityMs = now;
            }
         }
      }
   }

   public void onNetworkArmSwing(class_1657 swinger) {
      if (this.isEnabled() && this.mc.field_1687 != null && swinger != null) {
         long now = System.currentTimeMillis();
         this.lastSwingAtMs.put(swinger.method_5667(), now);
         if (swinger != this.mc.field_1724 && this.hasOtherPlayerInRange(swinger)) {
            UUID su = swinger.method_5667();
            Long lb = this.lastSwingStatBumpMs.get(su);
            if (lb == null || now - lb >= 500L) {
               this.lastSwingStatBumpMs.put(su, now);
               HitCounter$Stats s = this.data.computeIfAbsent(su, u -> new HitCounter$Stats());
               s.totalNearSwings++;
               s.lastActivityMs = now;
            }
         }
      }
   }

   boolean hasOtherPlayerInRange(class_1657 center) {
      if (this.mc.field_1687 == null) {
         return false;
      }

      class_243 p = center.method_73189();

      for (class_1657 o : this.mc.field_1687.method_18456()) {
         if (o != center && o.method_5707(p) <= 16.0) {
            return true;
         }
      }

      return false;
   }

   void pruneAuxMaps() {
      HashSet<UUID> alive = new HashSet<>();

      for (class_1657 p : this.mc.field_1687.method_18456()) {
         alive.add(p.method_5667());
      }

      for (UUID uuid : new ArrayList<>(this.lastSwingAtMs.keySet())) {
         if (!alive.contains(uuid)) {
            this.lastSwingAtMs.remove(uuid);
         }
      }

      for (UUID uuid : new ArrayList<>(this.lastSwingStatBumpMs.keySet())) {
         if (!alive.contains(uuid)) {
            this.lastSwingStatBumpMs.remove(uuid);
         }
      }

      long t = System.currentTimeMillis();

      for (String key : new ArrayList<>(this.recentHitPairMs.keySet())) {
         Long last = this.recentHitPairMs.get(key);
         if (last == null || t - last > 60000L) {
            this.recentHitPairMs.remove(key);
         }
      }
   }

   void tryAttributeMeleeHit(class_1657 victim) {
      long now = System.currentTimeMillis();
      class_1657 best = null;
      double bestDist = Double.MAX_VALUE;

      for (class_1657 attacker : this.mc.field_1687.method_18456()) {
         double d;
         Long swingT;
         if (attacker != victim
            && (swingT = this.lastSwingAtMs.get(attacker.method_5667())) != null
            && now - swingT <= 720L
            && !(attacker.method_5858(victim) > 16.0)
            && (d = attacker.method_5858(victim)) < bestDist) {
            bestDist = d;
            best = attacker;
         }
      }

      if (best != null) {
         this.addHitForPair(victim.method_5667(), best.method_5667());
      }
   }

   void addHitForPair(UUID victimUuid, UUID attackerUuid) {
      if (attackerUuid != null && victimUuid != null) {
         long now = System.currentTimeMillis();
         String k = victimUuid + ":" + attackerUuid;
         Long last = this.recentHitPairMs.get(k);
         if (last == null || now - last >= 500L) {
            this.recentHitPairMs.put(k, now);
            HitCounter$Stats s = this.data.computeIfAbsent(attackerUuid, u -> new HitCounter$Stats());
            s.hits++;
            s.lastActivityMs = now;
         }
      }
   }

   void expireStale() {
      long now = System.currentTimeMillis();
      this.data.entrySet().removeIf(e -> now - e.getValue().lastActivityMs > 480000L);
   }

   static int colorForPercent(int pct) {
      if (pct <= 30) {
         return -11145643;
      } else if (pct <= 60) {
         return -171;
      } else {
         return pct <= 84 ? -21965 : -48060;
      }
   }

   static boolean useCustomFont() {
      return true;
   }

   int stringWidth(String s) {
      if (s.isEmpty()) {
         return 0;
      } else {
         return useCustomFont() ? FontManager.getWidth(s) : this.mc.field_1772.method_27525(class_2561.method_43470(s));
      }
   }

   int labelFontHeight() {
      return useCustomFont() ? FontManager.getHeight() : 9;
   }

   List<class_1657> collectPlayersToLabel(class_243 cam) {
      LinkedHashSet<UUID> seen = new LinkedHashSet<>();
      ArrayList<class_1657> out = new ArrayList<>();
      class_238 search = new class_238(cam, cam).method_1014(192.0);

      for (class_1657 p : this.mc.field_1687.method_8390(class_1657.class, search, pe -> true)) {
         if (seen.add(p.method_5667())) {
            out.add(p);
         }
      }

      class_746 self = this.mc.field_1724;
      if (self != null && seen.add(self.method_5667())) {
         out.add(self);
      }

      return out;
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.isEnabled() && this.mc.field_1724 != null && this.mc.field_1687 != null) {
         this.expireStale();
         class_243 cam = context.camera().method_71156();
         float tickDelta = context.tickCounter().method_60637(true);
         class_4598 immediate = this.mc.method_22940().method_23000();
         float scale = this.labelScale.getFloatValue();
         float base = 0.025F * scale;
         boolean frame = false;

         for (class_1657 player : this.collectPlayersToLabel(cam)) {
            if ((player == this.mc.field_1724 || !player.method_5756(this.mc.field_1724))
               && (!this.hideMyHits.getValue() || player != this.mc.field_1724)
               && (player != this.mc.field_1724 || !this.mc.field_1690.method_31044().method_31034() || this.renderSelfFirstPerson.getValue())
               && (player == this.mc.field_1724 || WorldOcclusion.isEntityVisible(player, cam, tickDelta))) {
               HitCounter$Stats st = this.data.get(player.method_5667());
               int hits = st != null ? st.hits : 0;
               int total = st != null ? st.totalNearSwings : 0;
               if (!this.hideIfNoHits.getValue() || hits != 0) {
                  int pct;
                  if (total > 0) {
                     pct = (int)Math.round(100.0 * hits / total);
                     pct = Math.min(100, Math.max(0, pct));
                  } else {
                     pct = hits > 0 ? 100 : 0;
                  }

                  int pctColor = colorForPercent(pct);
                  String sPrefix = "Попадания: ";
                  String sHits = String.valueOf(hits);
                  String sSlash = "/";
                  String sTotal = String.valueOf(total);
                  String sOpen = " (";
                  String sPct = pct + "%)";
                  int fullW = this.stringWidth(sPrefix)
                     + this.stringWidth(sHits)
                     + this.stringWidth(sSlash)
                     + this.stringWidth(sTotal)
                     + this.stringWidth(sOpen)
                     + this.stringWidth(sPct);
                  double px = class_3532.method_16436(tickDelta, player.field_6038, player.method_23317());
                  double py = class_3532.method_16436(tickDelta, player.field_5971, player.method_23318());
                  double pz = class_3532.method_16436(tickDelta, player.field_5989, player.method_23321());
                  double ax = px;
                  double ay = py + player.method_17682() + this.labelAbove.getValue();
                  double az = pz;
                  class_243 anchor = new class_243(ax, ay, az);
                  class_243 toCam = cam.method_1020(anchor);
                  if (toCam.method_1027() > 1.0E-6) {
                     class_243 nudge = toCam.method_1029().method_1021(0.12);
                     ax += nudge.field_1352;
                     ay += nudge.field_1351;
                     az += nudge.field_1350;
                  }

                  double dx = ax - cam.field_1352;
                  double dy = ay - cam.field_1351;
                  double dz = az - cam.field_1350;
                  class_4587 matrices = context.matrixStack();
                  matrices.method_22903();

                  try {
                     matrices.method_22904(dx, dy, dz);
                     matrices.method_22907(context.camera().method_23767());
                     matrices.method_22905(-base, -base, base);
                     matrices.method_22905(-1.0F, 1.0F, 1.0F);
                     this.renderHologramLabel(matrices, immediate, frame, fullW, sPrefix, sHits, sSlash, sTotal, sOpen, sPct, pctColor);
                  } finally {
                     matrices.method_22909();
                  }
               }
            }
         }
      }
   }

   void renderHologramLabel(
      class_4587 matrices,
      class_4598 immediate,
      boolean drawFrame,
      int fullW,
      String sPrefix,
      String sHits,
      String sSlash,
      String sTotal,
      String sOpen,
      String sPct,
      int pctColor
   ) {
      float padX = 3.0F;
      float padY = 2.0F;
      float fh = this.labelFontHeight();
      float boxHalfH = (fh + 4.0F) * 0.5F;
      float top = -boxHalfH;
      float bottom = boxHalfH;
      float midY = (top + bottom) * 0.5F;
      float textY = midY - fh * 0.4F;
      float x = -fullW / 2.0F;
      float left = x - 3.0F;
      float right = x + fullW + 3.0F;
      float width = right - left;
      float height = bottom - top;
      float radius = Math.min(4.0F, Math.min(width, height) * 0.35F);
      float pulse = 0.88F + 0.12F * class_3532.method_15374((float)System.currentTimeMillis() * 0.004F);
      Matrix4f mat = matrices.method_23760().method_23761();
      if (drawFrame) {
         class_289 tess = class_289.method_1348();
         int glowLayers = 3;

         for (int i = 3; i >= 1; i--) {
            float off = 0.26F * i;
            double t = (double)i / (glowLayers + 1);
            int ai = Math.max(0, (int)(38.0 * (1.0 - t) * (1.0 - t * 0.5)));
            float ga = ai / 255.0F * 0.38F * pulse;
            drawRoundedRectFan(
               tess, mat, left - off, top - off, width + 2.0F * off, height + 2.0F * off, radius + off * 0.45F, -0.02F - i * 4.0E-4F, 0.25F, 0.85F, 1.0F, ga
            );
         }

         drawRoundedRectFan(tess, mat, left, top, width, height, radius, -0.02F, 0.1F, 0.42F, 0.55F, 0.42F);
      }

      float cx = x;
      cx = this.drawLabelText(matrices, immediate, cx, textY, sPrefix, -30720);
      cx = this.drawLabelText(matrices, immediate, cx, textY, sHits, -1);
      cx = this.drawLabelText(matrices, immediate, cx, textY, sSlash, -1);
      cx = this.drawLabelText(matrices, immediate, cx, textY, sTotal, -1);
      cx = this.drawLabelText(matrices, immediate, cx, textY, sOpen, -1);
      this.drawLabelText(matrices, immediate, cx, textY, sPct, pctColor);
      if (!useCustomFont()) {
         immediate.method_22993();
      }
   }

   static void drawRoundedRectFan(
      class_289 tess, Matrix4f mat, float x, float y, float w, float h, float radius, float z, float cr, float cg, float cb, float ca
   ) {
      float r = Math.min(radius, Math.min(w, h) / 2.0F);
      float cx = x + w / 2.0F;
      float cy = y + h / 2.0F;
      class_287 buffer = tess.method_60827(class_5596.field_27381, class_290.field_1576);
      buffer.method_22918(mat, cx, cy, z).method_22915(cr, cg, cb, ca);
      appendCornerFan(buffer, mat, x + w - r, y + r, r, 0, z, cr, cg, cb, ca);
      appendCornerFan(buffer, mat, x + r, y + r, r, -1, z, cr, cg, cb, ca);
      appendCornerFan(buffer, mat, x + r, y + h - r, r, -2, z, cr, cg, cb, ca);
      appendCornerFan(buffer, mat, x + w - r, y + h - r, r, -3, z, cr, cg, cb, ca);
      buffer.method_22918(mat, x + w, y + r, z).method_22915(cr, cg, cb, ca);
      AuraRender.drawColor(buffer, AuraRender.POS_COLOR_TRI_FAN);
   }

   static void appendCornerFan(
      class_287 buffer, Matrix4f matrix, float cxi, float cyi, float rad, int quadrant, float z, float cr, float cg, float cb, float ca
   ) {
      for (int i = 0; i <= 8; i++) {
         double angle = quadrant * Math.PI / 2.0 - (Math.PI / 2) * i / 8.0;
         float px = cxi + (float)Math.cos(angle) * rad;
         float py = cyi + (float)Math.sin(angle) * rad;
         buffer.method_22918(matrix, px, py, z).method_22915(cr, cg, cb, ca);
      }
   }

   float drawLabelText(class_4587 matrices, class_4598 immediate, float x, float y, String s, int argb) {
      if (s.isEmpty()) {
         return x;
      } else if (useCustomFont()) {
         FontManager.customFontRenderer.drawString(matrices, s, x, y, argb, true);
         return x + FontManager.getWidth(s);
      } else {
         class_327 tr = this.mc.field_1772;
         Matrix4f m = matrices.method_23760().method_23761();
         tr.method_27522(class_2561.method_43470(s), x, y, argb, true, m, immediate, class_6415.field_33993, 0, 15728880);
         return x + tr.method_27525(class_2561.method_43470(s));
      }
   }
}
