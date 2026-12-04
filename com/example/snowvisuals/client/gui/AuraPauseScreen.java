package com.example.snowvisuals.client.gui;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.client.gui.render.SnowOverlay;
import com.example.snowvisuals.client.gui.screen.PvPExitConfirmScreen;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.PvPSafe;
import com.example.snowvisuals.util.server.AutoReconnectTracker;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_429;
import net.minecraft.class_437;
import net.minecraft.class_447;
import net.minecraft.class_457;
import net.minecraft.class_638;

public class AuraPauseScreen extends class_437 {
   static final int RED = -1824962;
   final List<AuraPauseScreen$Btn> buttons = new ArrayList<>();

   public AuraPauseScreen() {
      super(class_2561.method_43470("Меню"));
   }

   protected void method_25426() {
      this.buttons.clear();
      int w = 220;
      int h = 24;
      int gap = 7;
      int half = (w - gap) / 2;
      int cx = this.field_22789 / 2;
      int left = cx - w / 2;
      int y = this.field_22790 / 2 - 56;
      this.add("Вернуться к игре", left, y, w, h, () -> this.field_22787.method_1507(null));
      int var8;
      this.add("Достижения", left, var8 = y + h + gap, half, h, () -> {
         if (this.field_22787.field_1724 != null) {
            this.field_22787.method_1507(new class_457(this.field_22787.field_1724.field_3944.method_2869(), this));
         }
      });
      this.add("Статистика", left + half + gap, var8, half, h, () -> {
         if (this.field_22787.field_1724 != null) {
            this.field_22787.method_1507(new class_447(this, this.field_22787.field_1724.method_3143()));
         }
      });
      this.add("Настройки", left, y = var8 + h + gap, half, h, () -> this.field_22787.method_1507(new class_429(this, this.field_22787.field_1690)));
      this.add("Кейбинд менеджер", left + half + gap, y, half, h, () -> this.field_22787.method_1507(new KeybindManagerScreen(this)));
      this.add("Сохранить и выйти", left, y + h + gap, w, h, () -> {
         PvPSafe pvpSafe = ModuleManager.INSTANCE.getModule(PvPSafe.class);
         if (pvpSafe != null && pvpSafe.isEnabled() && pvpSafe.isPvpActive() && !pvpSafe.isBypassing()) {
            this.field_22787.method_1507(new PvPExitConfirmScreen(class_638.field_61021, pvpSafe.getPvpStatusText()));
         } else {
            AutoReconnectTracker.markManualDisconnect();
            this.field_22787.method_73360(class_638.field_61021);
         }
      });
   }

   void add(String label, int x, int y, int w, int h, Runnable action) {
      AuraPauseScreen$Btn b = new AuraPauseScreen$Btn(label, action);
      b.x = x;
      b.y = y;
      b.w = w;
      b.h = h;
      this.buttons.add(b);
   }

   static int withAlpha(int color, int alpha) {
      return alpha << 24 | color & 16777215;
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      try {
         context.method_71278();
      } catch (Throwable var14) {
      }

      context.method_25294(0, 0, this.field_22789, this.field_22790, 1711276032);
      SnowOverlay.render(context, this.field_22789, this.field_22790, 0.55F);
      float ty = this.field_22790 / 2.0F - 94.0F;
      float tsc = 0.55F;
      float ttw = FontManager.getScaledTextWidth("Меню", tsc);
      FontManager.drawCustomTextScaled(context, "Меню", this.field_22789 / 2.0F - ttw / 2.0F, ty, -1, true, tsc);

      for (AuraPauseScreen$Btn b : this.buttons) {
         boolean hover = mouseX >= b.x && mouseX <= b.x + b.w && mouseY >= b.y && mouseY <= b.y + b.h;
         if (hover) {
            RoundedRenderer.drawVerticalGradientRoundedRect(context, b.x, b.y, b.w, b.h, 6.0F, -264628702, -535555040);
            RoundedRenderer.drawRoundedOutline(context, b.x, b.y, b.w, b.h, 6.0F, 1.0F, withAlpha(-1824962, 210));
         } else {
            RoundedRenderer.drawRoundedRect(context, b.x, b.y, b.w, b.h, 6.0F, -871230951);
         }

         float lsc = 0.26F;
         float ltw = FontManager.getScaledTextWidth(b.label, lsc);
         int textColor = hover ? -1 : -2565920;
         FontManager.drawCustomTextScaled(context, b.label, b.x + (b.w - ltw) / 2.0F, b.y + b.h / 2.0F - 4.0F, textColor, false, lsc);
      }
   }

   public boolean method_25402(class_11909 click, boolean doubled) {
      double mx = click.comp_4798();
      double my = click.comp_4799();
      if (click.method_74245() == 0) {
         for (AuraPauseScreen$Btn b : this.buttons) {
            if (mx >= b.x && mx <= b.x + b.w && my >= b.y && my <= b.y + b.h) {
               b.action.run();
               return true;
            }
         }
      }

      return super.method_25402(click, doubled);
   }

   public boolean method_25421() {
      return true;
   }
}
