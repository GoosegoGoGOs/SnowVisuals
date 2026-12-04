package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.compat.ProjectionHolder;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.MirageGlassPipeline;
import com.example.snowvisuals.util.render.WorldOcclusion;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_124;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class SpeechBubbles extends Module {
   static final Map<UUID, SpeechBubbles$Bubble> BUBBLES = new ConcurrentHashMap<>();
   public final NumberSetting duration = new NumberSetting("Длительность (с)", 5.0, 2.0, 15.0, 0.5);
   public final NumberSetting size = new NumberSetting("Размер", 1.0, 0.5, 2.5, 0.05);
   public final NumberSetting maxWidth = new NumberSetting("Ширина строки", 120.0, 60.0, 220.0, 10.0);
   public final NumberSetting heightOffset = new NumberSetting("Смещение вверх", 0.55, 0.0, 2.0, 0.05);
   public final NumberSetting visibilityDistance = new NumberSetting("Дистанция видимости", 25.0, 4.0, 48.0, 1.0);
   public final BooleanSetting showOwn = new BooleanSetting("Своё сообщение", true);
   public final BooleanSetting background = new BooleanSetting("Фон", true);
   public final ColorSetting glassColor = new SpeechBubbles$1(this, "Цвет стекла", new Color(120, 160, 255, 90), this.background::getValue);
   public final ColorSetting textColor = new ColorSetting("Цвет текста", new Color(255, 255, 255));

   public SpeechBubbles() {
      super("SpeechBubbles", "Сообщения из чата облачком над головой", Category.VISUALS);
      this.addSettings(this.duration, this.size, this.maxWidth, this.heightOffset, this.showOwn, this.background, this.glassColor, this.textColor);
   }

   public static void ingest(String raw) {
      SpeechBubbles module = ModuleManager.INSTANCE == null ? null : ModuleManager.INSTANCE.getModule(SpeechBubbles.class);
      if (module != null && module.isEnabled()) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1687 != null && raw != null) {
            String stripped = class_124.method_539(raw);
            if (stripped != null && !stripped.isEmpty()) {
               String lower = stripped.toLowerCase(Locale.ROOT);
               class_1657 best = null;
               int bestIndex = Integer.MAX_VALUE;
               int bestNameEnd = 0;

               for (class_1657 player : mc.field_1687.method_18456()) {
                  String name = player.method_5477().getString();
                  int index2;
                  if (name != null && name.length() >= 2 && (index2 = lower.indexOf(name.toLowerCase(Locale.ROOT))) >= 0 && index2 < 40 && index2 < bestIndex) {
                     bestIndex = index2;
                     best = player;
                     bestNameEnd = index2 + name.length();
                  }
               }

               if (best != null) {
                  String body = stripped.substring(bestNameEnd);
                  int index = 0;

                  while (index < body.length() && (Character.isWhitespace(body.charAt(index)) || ">:»|-›".indexOf(body.charAt(index)) >= 0)) {
                     index++;
                  }

                  if (!(body = body.substring(index).trim()).isEmpty() && body.length() <= 128 && (best != mc.field_1724 || module.showOwn.getValue())) {
                     BUBBLES.put(best.method_5667(), new SpeechBubbles$Bubble(body, System.currentTimeMillis()));
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      BUBBLES.clear();
   }

   @Override
   public void onHudRender(class_332 context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1772 != null && !BUBBLES.isEmpty()) {
         class_4184 camera = this.mc.field_1773.method_19418();
         if (camera != null && ProjectionHolder.lastProjectionMatrix != null) {
            long now = System.currentTimeMillis();
            long lifeMs = Math.round(this.duration.getValue() * 1000.0);
            float tickDelta = this.mc.method_61966().method_60637(true);
            class_243 cameraPos = camera.method_71156();
            double maxDistanceSq = this.visibilityDistance.getValue() * this.visibilityDistance.getValue();
            BUBBLES.entrySet().removeIf(entry -> now - entry.getValue().createdMs > lifeMs);

            for (class_1657 player : this.mc.field_1687.method_18456()) {
               SpeechBubbles$Bubble bubble = BUBBLES.get(player.method_5667());
               float age;
               float alpha;
               if (bubble != null
                  && player.method_5805()
                  && (
                     player == this.mc.field_1724
                        || !(player.method_30950(tickDelta).method_1031(0.0, player.method_17682() * 0.5, 0.0).method_1025(cameraPos) > maxDistanceSq)
                           && WorldOcclusion.isEntityVisible(player, cameraPos, tickDelta)
                  )
                  && (
                        alpha = class_3532.method_15363(
                           Math.min((age = (float)(now - bubble.createdMs) / (float)lifeMs) * 8.0F, (1.0F - age) * 6.0F), 0.0F, 1.0F
                        )
                     )
                     > 0.01F) {
                  this.renderBubble(context, camera, player, bubble, alpha, tickDelta);
               }
            }
         }
      }
   }

   void renderBubble(class_332 context, class_4184 camera, class_1657 player, SpeechBubbles$Bubble bubble, float alpha, float tickDelta) {
      class_243 anchor = player.method_30950(tickDelta).method_1031(0.0, player.method_17682() + this.heightOffset.getValue(), 0.0);
      float[] screen = this.project(camera, anchor);
      if (screen != null) {
         class_327 text = this.mc.field_1772;
         int wrapWidth = Math.round(this.maxWidth.getFloatValue());
         List<String> lines = wrap(text, bubble.text, wrapWidth);
         int lineHeight = 10;
         int contentWidth = 0;

         for (String line : lines) {
            contentWidth = Math.max(contentWidth, text.method_1727(line));
         }

         float padding = 5.0F;
         float bubbleWidth = contentWidth + padding * 2.0F;
         float bubbleHeight = lines.size() * lineHeight + padding * 2.0F - 1.0F;
         float tail = 5.0F;
         float radius = Math.min(bubbleHeight * 0.5F, 9.0F);
         float renderScale = this.size.getFloatValue();
         int alphaByte = Math.round(alpha * 255.0F);
         context.method_51448().pushMatrix();
         context.method_51448().translate(screen[0], screen[1]);
         context.method_51448().scale(renderScale, renderScale);
         context.method_51448().translate(-bubbleWidth / 2.0F, -bubbleHeight - tail);
         if (this.background.getValue()) {
            float centerX = bubbleWidth / 2.0F;
            Color tint = this.glassColor.getColor();
            drawTail(context, centerX, bubbleHeight, tail, Math.round(alpha * 150.0F) << 24 | tint.getRGB() & 16777215);
            MirageGlassPipeline.drawLiquidAt(context, 0.0F, 0.0F, bubbleWidth, bubbleHeight, radius, 6.0F, 3.0F, 0.55F, alpha, tint);
            RoundedRenderer.drawRoundedOutline(context, 0.0F, 0.0F, bubbleWidth, bubbleHeight, radius, 1.0F, Math.round(alpha * 110.0F) << 24 | 16777215);
         }

         int color = alphaByte << 24 | this.textColor.getValue() & 16777215;
         float y = padding;

         for (String line : lines) {
            int x = Math.round((bubbleWidth - text.method_1727(line)) / 2.0F);
            context.method_51433(text, line, x, Math.round(y), color, this.background.getValue());
            y += lineHeight;
         }

         context.method_51448().popMatrix();
      }
   }

   static void drawTail(class_332 context, float centerX, float bottomY, float tail, int color) {
      float size = tail * 1.35F;
      context.method_51448().pushMatrix();
      context.method_51448().translate(centerX, bottomY);
      context.method_51448().rotate((float) (Math.PI / 4));
      RoundedRenderer.drawRoundedRect(context, -size / 2.0F, -size / 2.0F, size, size, 1.5F, color);
      context.method_51448().popMatrix();
   }

   static List<String> wrap(class_327 text, String message, int maxWidth) {
      ArrayList<String> lines = new ArrayList<>();
      String[] words = message.split(" ");
      StringBuilder current = new StringBuilder();

      for (String word : words) {
         String candidate = current.isEmpty() ? word : current + " " + word;
         if (text.method_1727(candidate) > maxWidth && !current.isEmpty()) {
            lines.add(current.toString());
            current = new StringBuilder(word);
         } else {
            current = new StringBuilder(candidate);
         }

         if (lines.size() >= 4) {
            break;
         }
      }

      if (!current.isEmpty() && lines.size() < 5) {
         lines.add(current.toString());
      }

      if (lines.isEmpty()) {
         lines.add(message);
      }

      return lines;
   }

   float[] project(class_4184 camera, class_243 worldPosition) {
      class_243 cameraPosition = camera.method_71156();
      Quaternionf rotation = new Quaternionf(camera.method_23767());
      Vector3f right = rotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
      Vector3f up = rotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));
      Vector3f forward = rotation.transform(new Vector3f(0.0F, 0.0F, -1.0F));
      class_243 relative = worldPosition.method_1020(cameraPosition);
      float viewX = (float)(relative.field_1352 * right.x + relative.field_1351 * right.y + relative.field_1350 * right.z);
      float viewY = (float)(relative.field_1352 * up.x + relative.field_1351 * up.y + relative.field_1350 * up.z);
      float depth = (float)(relative.field_1352 * forward.x + relative.field_1351 * forward.y + relative.field_1350 * forward.z);
      if (depth <= 0.05F) {
         return null;
      } else {
         Matrix4f projection = ProjectionHolder.lastProjectionMatrix;
         Vector4f clip = projection.transform(new Vector4f(viewX, viewY, -depth, 1.0F));
         if (clip.w <= 1.0E-4F) {
            return null;
         } else {
            float normalizedX = clip.x / clip.w;
            float normalizedY = clip.y / clip.w;
            if (!(normalizedX < -1.4F) && !(normalizedX > 1.4F) && !(normalizedY < -1.4F) && !(normalizedY > 1.4F)) {
               float screenWidth = this.mc.method_22683().method_4486();
               float screenHeight = this.mc.method_22683().method_4502();
               return new float[]{(normalizedX * 0.5F + 0.5F) * screenWidth, (0.5F - normalizedY * 0.5F) * screenHeight, depth};
            } else {
               return null;
            }
         }
      }
   }
}
