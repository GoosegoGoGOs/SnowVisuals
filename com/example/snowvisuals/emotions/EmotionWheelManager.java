package com.example.snowvisuals.emotions;

import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.compat.Gui;
import com.example.snowvisuals.cosmetics.CosmeticsNetworkClient;
import com.example.snowvisuals.module.render.Emotions;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.util.render.MirageGlassPipeline;
import com.example.snowvisuals.util.render.RenderUtil;
import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_490;
import net.minecraft.class_630;
import net.minecraft.class_638;
import net.minecraft.class_745;
import org.lwjgl.glfw.GLFW;

public final class EmotionWheelManager {
   static final int PREVIEW_ENTITY_ID = -784231;
   static final float FADE_IN_MS = 280.0F;
   static final float FADE_OUT_MS = 320.0F;
   static final EmotionType[] EMOTIONS = EmotionType.values();
   public static final EmotionWheelManager INSTANCE = new EmotionWheelManager();
   final class_310 mc = class_310.method_1551();
   final Map<UUID, EmotionWheelManager$ActiveEmotion> active = new ConcurrentHashMap<>();
   final Map<String, EmotionWheelManager$ActiveEmotion> activeByName = new ConcurrentHashMap<>();
   final float[] slotHover = new float[EMOTIONS.length];
   boolean wheelOpen;
   boolean closingVisual;
   float closeProgress;
   boolean keyWasDown;
   float wheelAnim;
   long lastAnimMs;
   double cursorX;
   double cursorY;
   int stickySlot = -1;
   EmotionType hovered;
   EmotionType previewEmotion = EmotionType.HELLO;
   long previewStartedAtMs;
   class_745 stevePreview;
   class_638 stevePreviewWorld;
   EmotionType stevePreviewEmotion = EmotionType.HELLO;

   EmotionWheelManager() {
   }

   public void tick(Emotions module) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         boolean down = BindSetting.isPressed(this.mc.method_22683().method_4490(), module.wheelBind.getValue());
         if (down && !this.keyWasDown && this.mc.field_1755 == null) {
            this.openWheel();
         }

         if (!down && this.keyWasDown && this.wheelOpen) {
            EmotionType pick = this.hovered;
            this.closeWheel(false);
            if (pick != null) {
               this.play(this.mc.field_1724, pick, true);
               CosmeticsNetworkClient.INSTANCE.sendEmotion(pick.name());
            }
         }

         this.keyWasDown = down;
         if (this.wheelOpen) {
            this.readCursor();
            this.updateHover();
         }

         Iterator<Entry<UUID, EmotionWheelManager$ActiveEmotion>> it = this.active.entrySet().iterator();

         while (it.hasNext()) {
            Entry<UUID, EmotionWheelManager$ActiveEmotion> entry = it.next();
            if (entry.getValue().expired()) {
               it.remove();
            }
         }

         Iterator<Entry<String, EmotionWheelManager$ActiveEmotion>> itName = this.activeByName.entrySet().iterator();

         while (itName.hasNext()) {
            Entry<String, EmotionWheelManager$ActiveEmotion> entry = itName.next();
            if (entry.getValue().expired()) {
               itName.remove();
            }
         }
      } else {
         this.closeWheel(true);
         this.active.clear();
      }
   }

   public void playRemoteEmotion(String playerName, String emotionName) {
      if (playerName != null && emotionName != null) {
         String cleanEmotion = emotionName.trim();
         EmotionType type = null;

         for (EmotionType t : EmotionType.values()) {
            if (t.name().equalsIgnoreCase(cleanEmotion)
               || t.title().equalsIgnoreCase(cleanEmotion)
               || t.name().replace("_", "").equalsIgnoreCase(cleanEmotion.replace("_", ""))) {
               type = t;
               break;
            }
         }

         if (type != null) {
            EmotionWheelManager$ActiveEmotion emo = new EmotionWheelManager$ActiveEmotion(type, System.currentTimeMillis(), false);
            this.activeByName.put(playerName.trim().toLowerCase(Locale.ROOT), emo);
            if (this.mc.field_1687 != null) {
               for (class_1657 player : this.mc.field_1687.method_18456()) {
                  String pName = player.method_5477() != null ? player.method_5477().getString() : "";
                  String gName = player.method_7334() != null && player.method_7334().name() != null ? player.method_7334().name() : "";
                  if (pName.equalsIgnoreCase(playerName) || gName.equalsIgnoreCase(playerName)) {
                     if (this.mc.field_1724 != null && player.method_5667().equals(this.mc.field_1724.method_5667())) {
                        return;
                     }

                     this.active.put(player.method_5667(), emo);
                     return;
                  }
               }
            }
         }
      }
   }

   public void render(class_332 context) {
      long now = System.currentTimeMillis();
      float dt = this.lastAnimMs == 0L ? 0.016F : class_3532.method_15363((float)(now - this.lastAnimMs) / 1000.0F, 0.001F, 0.05F);
      this.lastAnimMs = now;
      this.wheelAnim = approach(this.wheelAnim, this.wheelOpen ? 1.0F : 0.0F, dt, 10.0F);
      if (this.closingVisual) {
         this.closeProgress = Math.min(1.0F, this.closeProgress + dt / 0.5F);
         if (this.closeProgress >= 1.0F) {
            this.closingVisual = false;
            this.wheelAnim = 0.0F;
            return;
         }
      }

      if (this.wheelAnim <= 0.001F && !this.wheelOpen && !this.closingVisual) {
         this.closingVisual = false;
      } else {
         float anim = easeOutCubic(class_3532.method_15363(this.wheelAnim, 0.0F, 1.0F));
         float closeFade = this.closingVisual ? 1.0F - smoothStep(class_3532.method_15363(this.closeProgress / 0.72F, 0.0F, 1.0F)) : 1.0F;
         float visualAlpha = this.closingVisual ? closeFade : anim;
         int w = context.method_51421();
         int h = context.method_51443();
         int cx = w / 2;
         int cy = h / 2;
         if (this.wheelOpen) {
            this.readCursor();
            this.updateHover();
         }

         context.method_25294(0, 0, w, h, alpha(0, (int)(86.0F * visualAlpha)));
         float scale = this.closingVisual ? 1.0F : 0.76F + 0.24F * anim;
         float outer = 142.0F * scale;
         float inner = 48.0F * scale;
         float iconRing = 96.0F * scale;
         float fly = this.closingVisual ? smoothStep(this.closeProgress) * 42.0F : 0.0F;
         MirageGlassPipeline.captureFrame();
         MirageGlassPipeline.drawBlurAt(context, cx - outer, cy - outer, outer * 2.0F, outer * 2.0F, outer, 22.0F, visualAlpha * 0.92F);

         for (int i = 0; i < EMOTIONS.length; i++) {
            float target = this.stickySlot == i ? 1.0F : 0.0F;
            this.slotHover[i] = approach(this.slotHover[i], target, dt, 14.0F);
            double a = Math.toRadians(-90.0 + i * 60.0);
            float offsetX = (float)Math.cos(a) * fly;
            float offsetY = (float)Math.sin(a) * fly;
            float sectorCx = cx + offsetX;
            float sectorCy = cy + offsetY;
            float start = -120.0F + i * 60.0F;
            int sector = lerp(592397, 1908516, this.slotHover[i]);
            RoundedRenderer.drawArc(
               context, sectorCx, sectorCy, inner, outer, start, 60.0F, alpha(sector, (int)((228.0F + 15.0F * this.slotHover[i]) * visualAlpha))
            );
            double edgeAngle = Math.toRadians(start);
            drawLine(
               context,
               sectorCx + (float)Math.cos(edgeAngle) * (inner + 1.0F),
               sectorCy + (float)Math.sin(edgeAngle) * (inner + 1.0F),
               sectorCx + (float)Math.cos(edgeAngle) * (outer - 1.0F),
               sectorCy + (float)Math.sin(edgeAngle) * (outer - 1.0F),
               0.72F,
               alpha(6909043, (int)(72.0F * visualAlpha))
            );
            int sx = Math.round(sectorCx + (float)Math.cos(a) * iconRing);
            int sy = Math.round(sectorCy + (float)Math.sin(a) * iconRing);
            int icon = Math.max(2, Math.round((39.0F + 4.0F * this.slotHover[i]) * scale));
            int iconAlpha = class_3532.method_15340(Math.round(255.0F * visualAlpha), 0, 255);
            boolean livePreview = this.wheelOpen && this.stickySlot == i && this.slotHover[i] > 0.28F && this.mc.field_1724 != null;
            int textureAlpha = livePreview ? class_3532.method_15340(Math.round(iconAlpha * (1.0F - this.slotHover[i])), 0, 255) : iconAlpha;
            if (textureAlpha > 2) {
               Gui.texQuad(
                  context,
                  EMOTIONS[i].texture(),
                  sx - icon / 2.0F,
                  sy - icon / 2.0F,
                  sx + icon / 2.0F,
                  sy + icon / 2.0F,
                  0.0F,
                  0.0F,
                  1.0F,
                  1.0F,
                  textureAlpha << 24 | 16777215
               );
            }

            if (livePreview) {
               this.renderEmotionPreview(context, sx, sy, EMOTIONS[i]);
            }
         }

         float centerCloseScale = this.closingVisual ? 1.0F - 0.5F * smoothStep(class_3532.method_15363(this.closeProgress / 0.72F, 0.0F, 1.0F)) : 1.0F;
         float centerRadius = (inner - 1.2F) * centerCloseScale;
         if (centerRadius > 0.25F) {
            RenderUtil.drawCircle(context, cx, cy, centerRadius, alpha(395018, (int)(247.0F * visualAlpha)));
            RoundedRenderer.drawArc(
               context, cx, cy, Math.max(0.0F, centerRadius - 0.65F), centerRadius + 0.65F, 0.0F, 360.0F, alpha(6448752, (int)(92.0F * visualAlpha))
            );
         }

         int cross = alpha(this.hovered == null ? 14211550 : 7830147, (int)(215.0F * visualAlpha));
         float crossHalf = 6.5F * scale * centerCloseScale;
         if (crossHalf > 0.25F) {
            drawLine(context, cx - crossHalf, cy - crossHalf, cx + crossHalf, cy + crossHalf, 1.45F, cross);
            drawLine(context, cx + crossHalf, cy - crossHalf, cx - crossHalf, cy + crossHalf, 1.45F, cross);
         }
      }
   }

   public void applyToModel(
      class_10055 state, class_630 head, class_630 hat, class_630 body, class_630 rightArm, class_630 leftArm, class_630 rightLeg, class_630 leftLeg
   ) {
      if (this.mc.field_1687 != null) {
         boolean isStevePreview = state.field_53528 == -784231 && this.stevePreview != null;
         class_1297 entity = (class_1297)(isStevePreview ? this.stevePreview : this.mc.field_1687.method_8469(state.field_53528));
         EmotionWheelManager$ActiveEmotion activeEmotion = null;
         class_1657 pe;
         class_1657 player = entity instanceof class_1657 ? (pe = (class_1657)entity) : null;
         if (player != null) {
            activeEmotion = this.active.get(player.method_5667());
            if (activeEmotion == null && player.method_5477() != null) {
               activeEmotion = this.activeByName.get(player.method_5477().getString().trim().toLowerCase(Locale.ROOT));
            }

            if (activeEmotion == null && player.method_7334() != null && player.method_7334().name() != null) {
               activeEmotion = this.activeByName.get(player.method_7334().name().trim().toLowerCase(Locale.ROOT));
            }
         }

         if (activeEmotion == null && state.field_53525 != null) {
            activeEmotion = this.activeByName.get(state.field_53525.getString().trim().toLowerCase(Locale.ROOT));
         }

         if (activeEmotion == null && state.field_53337 != null) {
            activeEmotion = this.activeByName.get(state.field_53337.getString().trim().toLowerCase(Locale.ROOT));
         }

         EmotionType type = null;
         float blend = 0.0F;
         long started = 0L;
         if (isStevePreview) {
            type = this.stevePreviewEmotion;
            started = this.previewStartedAtMs;
            float previewIn = class_3532.method_15363((float)(System.currentTimeMillis() - started) / 520.0F, 0.0F, 1.0F);
            blend = smoothStep(previewIn);
         } else if (activeEmotion != null) {
            type = activeEmotion.type;
            blend = activeEmotion.blend();
            started = activeEmotion.startedAt;
         }

         if (type != null && !(blend <= 0.001F)) {
            long elapsed = Math.max(0L, System.currentTimeMillis() - started);
            boolean hands = isStevePreview || player != null && player != this.mc.field_1724 || !this.mc.field_1690.method_31044().method_31034();
            switch (EmotionWheelManager$2.$SwitchMap$com$example$snowvisuals$emotions$EmotionType[type.ordinal()]) {
               case 1:
                  this.poseDeb(blend, hands, head, rightArm, leftArm);
                  break;
               case 2:
                  this.poseFloss(blend, elapsed, hands, body, rightArm, leftArm, rightLeg, leftLeg);
                  break;
               case 3:
                  this.poseMasturbate(blend, elapsed, hands, player, body, rightArm, leftArm, rightLeg, leftLeg);
                  break;
               case 4:
                  this.poseHello(blend, elapsed, hands, rightArm);
                  break;
               case 5:
                  this.poseGriddy(blend, elapsed, hands, head, body, rightArm, leftArm, rightLeg, leftLeg);
                  break;
               case 6:
                  this.poseHappy(blend, hands, rightArm, leftArm);
            }

            if (isStevePreview) {
               head.field_3654 = 0.0F;
               head.field_3675 = 0.0F;
               head.field_3674 = 0.0F;
            }

            hat.field_3654 = head.field_3654;
            hat.field_3675 = head.field_3675;
            hat.field_3674 = head.field_3674;
         }
      }
   }

   public void closeWheel(boolean force) {
      boolean wasOpen = this.wheelOpen;
      this.wheelOpen = false;
      if (wasOpen && !force) {
         this.closingVisual = true;
         this.closeProgress = 0.0F;
      }

      if (force) {
         this.hovered = null;
         this.stickySlot = -1;
      }

      if (wasOpen && this.mc.field_1755 == null && this.mc.method_22683() != null) {
         this.mc.field_1729.method_1612();
      }
   }

   public boolean isWheelOpen() {
      return this.wheelOpen;
   }

   void openWheel() {
      this.wheelOpen = true;
      this.closingVisual = false;
      this.closeProgress = 0.0F;
      this.cursorY = 0.0;
      this.cursorX = 0.0;
      this.hovered = null;
      this.stickySlot = -1;
      this.previewEmotion = EmotionType.HELLO;
      this.previewStartedAtMs = System.currentTimeMillis();
      this.mc.field_1729.method_1610();
      GLFW.glfwSetCursorPos(this.mc.method_22683().method_4490(), this.mc.method_22683().method_4480() * 0.5, this.mc.method_22683().method_4507() * 0.5);
   }

   public void play(class_1657 player, EmotionType type, boolean local) {
      EmotionWheelManager$ActiveEmotion emo = new EmotionWheelManager$ActiveEmotion(type, System.currentTimeMillis(), local);
      this.active.put(player.method_5667(), emo);
      if (player.method_5477() != null) {
         this.activeByName.put(player.method_5477().getString().trim().toLowerCase(Locale.ROOT), emo);
      }

      if (player.method_7334() != null && player.method_7334().name() != null) {
         this.activeByName.put(player.method_7334().name().trim().toLowerCase(Locale.ROOT), emo);
      }

      if (local) {
         CosmeticsNetworkClient.INSTANCE.sendEmotion(type.name());
      }
   }

   void updateHover() {
      float visualScale = 0.76F + 0.24F * easeOutCubic(class_3532.method_15363(this.wheelAnim, 0.0F, 1.0F));
      double len = Math.hypot(this.cursorX, this.cursorY);
      if (len < 48.0 * visualScale) {
         this.hovered = null;
         this.stickySlot = -1;
      } else {
         double angle = Math.toDegrees(Math.atan2(this.cursorY, this.cursorX));
         double shifted = (angle + 120.0) % 360.0;
         if (shifted < 0.0) {
            shifted += 360.0;
         }

         this.stickySlot = class_3532.method_15340((int)Math.floor(shifted / 60.0), 0, EMOTIONS.length - 1);
         this.hovered = EMOTIONS[this.stickySlot];
         if (this.previewEmotion != this.hovered) {
            this.previewEmotion = this.hovered;
            this.previewStartedAtMs = System.currentTimeMillis();
         }
      }
   }

   void readCursor() {
      double mx = this.mc.field_1729.method_1603() / this.mc.method_22683().method_4495();
      double my = this.mc.field_1729.method_1604() / this.mc.method_22683().method_4495();
      this.cursorX = mx - this.mc.method_22683().method_4486() * 0.5;
      this.cursorY = my - this.mc.method_22683().method_4502() * 0.5;
   }

   void renderEmotionPreview(class_332 context, int centerX, int centerY, EmotionType type) {
      if (this.mc.field_1687 != null) {
         if (this.stevePreview == null || this.stevePreviewWorld != this.mc.field_1687) {
            this.stevePreviewWorld = this.mc.field_1687;
            this.stevePreview = new EmotionWheelManager$1(this, this.mc.field_1687, new GameProfile(new UUID(0L, 0L), "Steve"));
            this.stevePreview.method_5838(-784231);
         }

         this.stevePreviewEmotion = type;

         try {
            class_490.method_2486(context, centerX - 25, centerY - 28, centerX + 25, centerY + 29, 23, 0.0625F, 6.0F, 0.0F, this.stevePreview);
         } catch (Throwable var6) {
         }
      }
   }

   static void drawLine(class_332 context, float x1, float y1, float x2, float y2, float thickness, int color) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float length = Math.max(0.001F, (float)Math.sqrt(dx * dx + dy * dy));
      float nx = -dy / length * thickness * 0.5F;
      float ny = dx / length * thickness * 0.5F;
      Gui.color(context).quad(x1 + nx, y1 + ny, x2 + nx, y2 + ny, x2 - nx, y2 - ny, x1 - nx, y1 - ny, color).submit(context);
   }

   void poseDeb(float b, boolean hands, class_630 head, class_630 rightArm, class_630 leftArm) {
      if (hands) {
         armXZ(rightArm, b, -0.7F, -2.0F);
         armXZ(leftArm, b, -0.7F, -2.0F);
      }

      head.field_3654 = class_3532.method_16439(b, head.field_3654, 0.7F);
      head.field_3675 = class_3532.method_16439(b, head.field_3675, 0.5F);
      head.field_3674 = class_3532.method_16439(b, head.field_3674, 0.0F);
   }

   void poseFloss(float b, long t, boolean hands, class_630 body, class_630 rightArm, class_630 leftArm, class_630 rightLeg, class_630 leftLeg) {
      float action = tri(t, 250L);
      if (hands) {
         armXZ(rightArm, b, 0.5F - tri(t, 500L), 1.0F - 2.0F * action);
         armXZ(leftArm, b, 0.5F - tri(t + 250L, 500L), 1.5F - 2.0F * action);
      }

      body.field_3674 = class_3532.method_16439(b, body.field_3674, 0.3F * action - 0.15F);
      rightLeg.field_3657 = class_3532.method_16439(b, rightLeg.field_3657, -0.5F - 3.0F * action);
      leftLeg.field_3657 = class_3532.method_16439(b, leftLeg.field_3657, 3.0F - 2.5F * action);
   }

   void poseHello(float b, long t, boolean hands, class_630 rightArm) {
      if (hands) {
         armXZ(rightArm, b, -0.2F, 2.75F - 0.25F * tri(t, 250L));
      }
   }

   void poseHappy(float b, boolean hands, class_630 rightArm, class_630 leftArm) {
      if (hands) {
         armXZ(rightArm, b, 0.0F, 2.75F);
         armXZ(leftArm, b, 0.0F, -2.75F);
      }
   }

   void poseMasturbate(
      float b, long t, boolean hands, class_1657 player, class_630 body, class_630 rightArm, class_630 leftArm, class_630 rightLeg, class_630 leftLeg
   ) {
      float action = tri(t, 100L);
      if (player != null && player.method_5715()) {
         if (hands) {
            armXZ(rightArm, b, 0.7F - 0.7F * action, -0.55F);
         }
      } else {
         if (hands) {
            armXZ(rightArm, b, -0.3F - 0.7F * action, -0.55F);
            armXZ(leftArm, b, 0.3F, 1.0F);
         }

         body.field_3654 = class_3532.method_16439(b, body.field_3654, -0.1F);
         rightLeg.field_3655 = class_3532.method_16439(b, rightLeg.field_3655, -1.0F);
         leftLeg.field_3655 = class_3532.method_16439(b, leftLeg.field_3655, -1.0F);
      }
   }

   void poseGriddy(float b, long t, boolean hands, class_630 head, class_630 body, class_630 rightArm, class_630 leftArm, class_630 rightLeg, class_630 leftLeg) {
      float action = tri(t, 350L);
      float eye = griddyEye(t);
      if (hands) {
         float armX = 1.0F - 1.5F * action - 3.5F * eye;
         armXZ(rightArm, b, armX, 0.5F - 0.75F * action);
         armXZ(leftArm, b, armX, -0.5F + 0.75F * action);
      }

      body.field_3654 = class_3532.method_16439(b, body.field_3654, 0.2F - 0.05F * action);
      rightLeg.field_3655 = class_3532.method_16439(b, rightLeg.field_3655, 2.0F - 0.5F * action);
      leftLeg.field_3655 = class_3532.method_16439(b, leftLeg.field_3655, 2.0F - 0.5F * action);
      rightLeg.field_3654 = class_3532.method_16439(b, rightLeg.field_3654, 0.3F * tri(t, 300L) - 0.3F);
      leftLeg.field_3654 = class_3532.method_16439(b, leftLeg.field_3654, -0.3F * tri(t, 300L) - 0.1F);
      head.field_3675 = class_3532.method_16439(b, head.field_3675, -0.4F + 0.4F * eye);
      head.field_3654 = class_3532.method_16439(b, head.field_3654, -0.3F * eye);
   }

   static void armXZ(class_630 arm, float blend, float pitch, float roll) {
      arm.field_3654 = class_3532.method_16439(blend, arm.field_3654, pitch);
      arm.field_3674 = class_3532.method_16439(blend, arm.field_3674, roll);
   }

   static float tri(long elapsed, long halfMs) {
      long cycle = halfMs * 2L;
      long m = elapsed % cycle;
      return m < halfMs ? (float)m / (float)halfMs : 2.0F - (float)m / (float)halfMs;
   }

   static float griddyEye(long elapsed) {
      long cycle = elapsed % 3100L;
      return cycle < 2100L ? 0.0F : tri(cycle - 2100L, 500L);
   }

   static float approach(float current, float target, float dt, float speed) {
      float t = 1.0F - (float)Math.exp(-speed * dt);
      return current + (target - current) * t;
   }

   static float easeOutCubic(float x) {
      float inv = 1.0F - x;
      return 1.0F - inv * inv * inv;
   }

   static float smoothStep(float x) {
      float t = class_3532.method_15363(x, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   static int alpha(int rgb, int a) {
      return class_3532.method_15340(a, 0, 255) << 24 | rgb & 16777215;
   }

   static int lerp(int a, int b, float t) {
      int ar = a >> 16 & 0xFF;
      int ag = a >> 8 & 0xFF;
      int ab = a & 0xFF;
      int br = b >> 16 & 0xFF;
      int bg = b >> 8 & 0xFF;
      int bb = b & 0xFF;
      int r = (int)(ar + (br - ar) * t);
      int g = (int)(ag + (bg - ag) * t);
      int bl = (int)(ab + (bb - ab) * t);
      return r << 16 | g << 8 | bl;
   }
}
