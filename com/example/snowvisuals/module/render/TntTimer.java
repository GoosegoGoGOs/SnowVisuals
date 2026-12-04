package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.util.render.RenderUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1541;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3532;

public final class TntTimer extends Module {
   static final double DETECTION_RADIUS = 10.0;
   static final double DETECTION_RADIUS_SQUARED = 100.0;
   static final int PANEL_HEIGHT = 36;
   static final int PANEL_GAP = 6;
   static final int MIN_PANEL_WIDTH = 132;
   static final class_1799 TNT_ICON = new class_1799(class_1802.field_8626);
   final Map<UUID, TntTimer$TimerEntry> entries = new HashMap<>();
   long nextOrder;
   long lastFrameNanos;

   public TntTimer() {
      super("TNT Timer", "Показывает время до взрыва динамита", Category.VISUALS);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         for (TntTimer$TimerEntry entry : this.entries.values()) {
            class_1297 entity = this.mc.field_1687.method_8469(entry.entityId);
            class_1541 tnt2;
            if (entity instanceof class_1541 && !(tnt2 = (class_1541)entity).method_31481() && tnt2.method_6969() > 0) {
               updateEntry(entry, tnt2);
            } else {
               entry.leaving = true;
            }
         }

         for (class_1541 tnt3 : this.mc
            .field_1687
            .method_8390(
               class_1541.class,
               this.mc.field_1724.method_5829().method_1014(10.0),
               tnt -> !tnt.method_31481() && tnt.method_6969() > 0 && tnt.method_5858(this.mc.field_1724) <= 100.0
            )) {
            TntTimer$TimerEntry entry = this.entries.get(tnt3.method_5667());
            if (entry == null) {
               entry = new TntTimer$TimerEntry(tnt3.method_5667(), tnt3.method_5628(), ++this.nextOrder, displayName(tnt3));
               this.entries.put(tnt3.method_5667(), entry);
            }

            updateEntry(entry, tnt3);
         }
      } else {
         this.clearEntries();
      }
   }

   @Override
   public void onHudRender(class_332 context) {
      if (!this.entries.isEmpty() && this.mc.field_1724 != null && this.mc.field_1687 != null && !this.mc.field_1690.field_1842) {
         long now = System.nanoTime();
         float deltaSeconds = this.lastFrameNanos == 0L ? 0.016666668F : class_3532.method_15363((float)(now - this.lastFrameNanos) / 1.0E9F, 0.0F, 0.05F);
         this.lastFrameNanos = now;
         int baseY = Math.max(42, context.method_51443() / 7);
         ArrayList<TntTimer$TimerEntry> ordered = new ArrayList<>(this.entries.values());
         ordered.sort(Comparator.<TntTimer$TimerEntry>comparingLong(entry -> entry.order).reversed());
         int activeIndex = 0;

         for (TntTimer$TimerEntry entry2 : ordered) {
            float targetY;
            if (entry2.leaving) {
               targetY = Float.isNaN(entry2.currentY) ? baseY : entry2.currentY;
            } else {
               targetY = baseY + activeIndex * 42;
               activeIndex++;
            }

            if (Float.isNaN(entry2.currentY)) {
               entry2.currentY = targetY - 10.0F;
            }

            entry2.currentY = smooth(entry2.currentY, targetY, 13.0F, deltaSeconds);
            entry2.alpha = smooth(entry2.alpha, entry2.leaving ? 0.0F : 1.0F, 11.0F, deltaSeconds);
            this.renderEntry(context, entry2);
         }

         this.entries.values().removeIf(entry -> entry.leaving && entry.alpha < 0.025F);
      }
   }

   @Override
   public void onDisable() {
      this.clearEntries();
   }

   void renderEntry(class_332 context, TntTimer$TimerEntry entry) {
      float tickDelta = this.mc.method_61966().method_60637(true);
      float remainingSeconds = Math.max(0.0F, (entry.fuseTicks - tickDelta) / 20.0F);
      String timerText = String.format(Locale.US, "%.1f сек", remainingSeconds);
      int panelWidth = Math.max(132, FontManager.getWidth(entry.name) + 50);
      float panelX = (context.method_51421() - panelWidth) * 0.5F;
      float panelY = entry.currentY;
      float animationScale = 0.92F + 0.08F * entry.alpha;
      float centerX = panelX + panelWidth * 0.5F;
      float centerY = panelY + 18.0F;
      context.method_51448().pushMatrix();

      try {
         context.method_51448().translate(centerX, centerY);
         context.method_51448().scale(animationScale, animationScale);
         context.method_51448().translate(-centerX, -centerY);
         int background = withAlpha(1052950, Math.round(166.0F * entry.alpha));
         int border = withAlpha(16777215, Math.round(22.0F * entry.alpha));
         RenderUtil.drawRoundedRect(context, panelX - 0.7F, panelY - 0.7F, panelWidth + 1.4F, 37.4F, 8.7F, border);
         RenderUtil.drawRoundedRect(context, panelX, panelY, panelWidth, 36.0F, 8.0F, background);
         float iconX = panelX + 9.0F;
         float iconY = panelY + 8.0F;
         context.method_51448().pushMatrix();

         try {
            context.method_51448().translate(iconX, iconY);
            context.method_51448().scale(1.25F, 1.25F);
            context.method_51427(TNT_ICON, 0, 0);
         } finally {
            context.method_51448().popMatrix();
         }

         float textX = panelX + 38.0F;
         FontManager.drawCustomText(context, entry.name, textX, panelY + 6.0F, withAlpha(16777215, Math.round(255.0F * entry.alpha)));
         FontManager.drawCustomText(context, timerText, textX, panelY + 20.0F, withAlpha(timerColor(remainingSeconds), Math.round(235.0F * entry.alpha)));
      } finally {
         context.method_51448().popMatrix();
      }
   }

   static void updateEntry(TntTimer$TimerEntry entry, class_1541 tnt) {
      entry.entityId = tnt.method_5628();
      entry.fuseTicks = tnt.method_6969();
      entry.name = displayName(tnt);
      entry.leaving = false;
   }

   static String displayName(class_1541 tnt) {
      class_2561 customName = tnt.method_5797();
      return customName != null && !customName.getString().isBlank() ? customName.getString() : "Динамит";
   }

   static float smooth(float current, float target, float speed, float deltaSeconds) {
      float factor = 1.0F - (float)Math.exp(-speed * deltaSeconds);
      return current + (target - current) * factor;
   }

   static int timerColor(float seconds) {
      if (seconds <= 1.0F) {
         return 16737380;
      } else {
         return seconds <= 2.0F ? 16757854 : 15198702;
      }
   }

   static int withAlpha(int rgb, int alpha) {
      return class_3532.method_15340(alpha, 0, 255) << 24 | rgb & 16777215;
   }

   void clearEntries() {
      this.entries.clear();
      this.lastFrameNanos = 0L;
   }
}
