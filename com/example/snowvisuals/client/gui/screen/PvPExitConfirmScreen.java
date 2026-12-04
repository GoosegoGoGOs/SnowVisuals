package com.example.snowvisuals.client.gui.screen;

import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.client.gui.render.SnowOverlay;
import com.example.snowvisuals.client.gui.render.TextRender;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.PvPSafe;
import com.example.snowvisuals.util.server.AutoReconnectTracker;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class PvPExitConfirmScreen extends class_437 {
   private static final float PANEL_WIDTH = 446.0F;
   private static final float PANEL_HEIGHT = 266.0F;
   private static final long CONFIRM_WINDOW_MS = 5000L;
   private final class_437 target;
   private final class_2561 reason;
   private final String statusText;
   private boolean armed;
   private long armedAt;
   private float stayHover;
   private float exitHover;

   public PvPExitConfirmScreen(class_437 target, String statusText) {
      this(target, null, statusText);
   }

   public PvPExitConfirmScreen(class_2561 reason, String statusText) {
      this(null, reason, statusText);
   }

   private PvPExitConfirmScreen(class_437 target, class_2561 reason, String statusText) {
      super(class_2561.method_43470("PvP защита"));
      this.target = target;
      this.reason = reason;
      this.statusText = statusText == null ? "" : statusText;
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      context.method_25294(0, 0, this.field_22789, this.field_22790, -939128302);
      SnowOverlay.render(context, this.field_22789, this.field_22790, 0.9F);
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      this.method_25420(context, mouseX, mouseY, deltaTicks);
      float x = (this.field_22789 - 446.0F) / 2.0F;
      float y = (this.field_22790 - 266.0F) / 2.0F;
      long now = System.currentTimeMillis();
      if (this.armed && now - this.armedAt > 5000L) {
         this.armed = false;
      }

      RoundedRenderer.drawRoundedRect(context, x - 1.0F, y - 1.0F, 448.0F, 268.0F, 17.0F, -6301441);
      RoundedRenderer.drawRoundedRect(context, x, y, 446.0F, 266.0F, 16.0F, -234221800);
      RoundedRenderer.drawRoundedRect(context, x + 18.0F, y + 18.0F, 410.0F, 58.0F, 10.0F, -871359960);
      TextRender.drawRainbowCentered(context, "PVP ЗАЩИТА", x + 223.0F, y + 44.0F, 20.0F, now, 0.11F, 0.0F);
      String status = this.statusText.isBlank() ? "PvP активно" : this.statusText;
      TextRender.draw(context, status, x + (446.0F - TextRender.width(status, 11.0F)) / 2.0F, y + 62.0F, 11.0F, -6301441);
      String line1 = "Вы находитесь в PvP-бою.";
      String line2 = "Выход заблокирован, чтобы вы не потеряли";
      String line3 = "прогресс и не умерли на сервере.";
      TextRender.draw(context, line1, x + (446.0F - TextRender.width(line1, 13.0F)) / 2.0F, y + 102.0F, 13.0F, -1);
      TextRender.draw(context, line2, x + (446.0F - TextRender.width(line2, 11.0F)) / 2.0F, y + 122.0F, 11.0F, -4668204);
      TextRender.draw(context, line3, x + (446.0F - TextRender.width(line3, 11.0F)) / 2.0F, y + 138.0F, 11.0F, -4668204);
      float buttonY = y + 266.0F - 62.0F;
      float buttonW = 190.0F;
      float gap = 14.0F;
      float stayX = x + (446.0F - buttonW * 2.0F - gap) / 2.0F;
      float exitX = stayX + buttonW + gap;
      boolean stayHovered = inside(mouseX, mouseY, stayX, buttonY, buttonW, 40.0F);
      boolean exitHovered = inside(mouseX, mouseY, exitX, buttonY, buttonW, 40.0F);
      this.stayHover = approach(this.stayHover, stayHovered ? 1.0F : 0.0F, 0.2F);
      this.exitHover = approach(this.exitHover, exitHovered ? 1.0F : 0.0F, 0.2F);
      RoundedRenderer.drawRoundedRect(context, stayX, buttonY, buttonW, 40.0F, 9.0F, blend(-15392208, -14005658, this.stayHover));
      String stayLabel = "Остаться в игре";
      TextRender.draw(context, stayLabel, stayX + (buttonW - TextRender.width(stayLabel, 12.0F)) / 2.0F, buttonY + 25.0F, 12.0F, -1);
      int exitBase = this.armed ? -4181956 : -10871254;
      int exitHoverColor = this.armed ? -2079664 : -7721924;
      RoundedRenderer.drawRoundedRect(context, exitX, buttonY, buttonW, 40.0F, 9.0F, blend(exitBase, exitHoverColor, this.exitHover));
      String exitLabel = this.armed ? "Нажмите ещё раз" : "Я хочу выйти";
      TextRender.draw(context, exitLabel, exitX + (buttonW - TextRender.width(exitLabel, 12.0F)) / 2.0F, buttonY + 25.0F, 12.0F, -1);
      if (this.armed) {
         float remaining = 1.0F - (float)(now - this.armedAt) / 5000.0F;
         String hint = "Подтверждение действует " + Math.max(0, Math.round(remaining * 5.0F)) + " сек.";
         TextRender.draw(context, hint, x + (446.0F - TextRender.width(hint, 9.5F)) / 2.0F, buttonY + 52.0F, 9.5F, -24408);
      } else {
         String hint = "Двойное подтверждение защищает от случайного выхода";
         TextRender.draw(context, hint, x + (446.0F - TextRender.width(hint, 9.5F)) / 2.0F, buttonY + 52.0F, 9.5F, -8877926);
      }
   }

   public boolean method_25402(class_11909 click, boolean doubled) {
      if (click.method_74245() != 0) {
         return super.method_25402(click, doubled);
      }

      float x = (this.field_22789 - 446.0F) / 2.0F;
      float y = (this.field_22790 - 266.0F) / 2.0F;
      float buttonY = y + 266.0F - 62.0F;
      float buttonW = 190.0F;
      float gap = 14.0F;
      float stayX = x + (446.0F - buttonW * 2.0F - gap) / 2.0F;
      float exitX = stayX + buttonW + gap;
      double mouseX = click.comp_4798();
      double mouseY = click.comp_4799();
      if (inside(mouseX, mouseY, stayX, buttonY, buttonW, 40.0F)) {
         this.method_25419();
         return true;
      }

      if (!inside(mouseX, mouseY, exitX, buttonY, buttonW, 40.0F)) {
         return super.method_25402(click, doubled);
      }

      long now = System.currentTimeMillis();
      if (this.armed && now - this.armedAt <= 5000L) {
         this.confirmExit();
      } else {
         this.armed = true;
         this.armedAt = now;
      }

      return true;
   }

   public boolean method_25404(class_11908 input) {
      if (input.comp_4795() == 256) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(input);
      }
   }

   public void method_25419() {
      if (this.field_22787 != null) {
         this.field_22787.method_1507(null);
      }
   }

   private void confirmExit() {
      PvPSafe pvpSafe = ModuleManager.INSTANCE.getModule(PvPSafe.class);
      if (pvpSafe != null) {
         pvpSafe.setBypass(true);
      }

      try {
         if (this.field_22787 != null) {
            AutoReconnectTracker.markManualDisconnect();
            if (this.reason != null) {
               this.field_22787.method_73360(this.reason);
            } else {
               this.field_22787.method_76795(this.target, false);
            }
         }
      } finally {
         if (pvpSafe != null) {
            pvpSafe.setBypass(false);
         }
      }
   }

   private static boolean inside(double mouseX, double mouseY, float x, float y, float width, float height) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   private static float approach(float value, float target, float speed) {
      return value + (target - value) * speed;
   }

   private static int blend(int from, int to, float amount) {
      int a = Math.round((from >>> 24 & 0xFF) + ((to >>> 24 & 0xFF) - (from >>> 24 & 0xFF)) * amount);
      int r = Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * amount);
      int g = Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * amount);
      int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * amount);
      return a << 24 | r << 16 | g << 8 | b;
   }
}
