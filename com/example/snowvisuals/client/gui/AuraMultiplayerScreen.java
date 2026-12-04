package com.example.snowvisuals.client.gui;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_412;
import net.minecraft.class_420;
import net.minecraft.class_422;
import net.minecraft.class_437;
import net.minecraft.class_639;
import net.minecraft.class_641;
import net.minecraft.class_642;
import net.minecraft.class_642.class_8678;

public class AuraMultiplayerScreen extends class_437 {
   private static final int RED = -1824962;
   private final class_437 parent;
   private class_641 serverList;
   private float scroll = 0.0F;
   private float listX;
   private float listY;
   private float listW;
   private float listH;
   private static final float ROW_H = 30.0F;
   private static final float ROW_GAP = 6.0F;

   public AuraMultiplayerScreen(class_437 parent) {
      super(class_2561.method_43470("Сервера"));
      this.parent = parent;
   }

   protected void method_25426() {
      this.serverList = new class_641(this.field_22787);

      try {
         this.serverList.method_2981();
      } catch (Throwable var2) {
      }

      this.listW = 320.0F;
      this.listX = this.field_22789 / 2.0F - this.listW / 2.0F;
      this.listY = 56.0F;
      this.listH = this.field_22790 - 56 - 40;
   }

   private static int withAlpha(int color, int alpha) {
      return alpha << 24 | color & 16777215;
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      try {
         context.method_71278();
      } catch (Throwable var13) {
      }

      context.method_25294(0, 0, this.field_22789, this.field_22790, -2013265920);
      float tsc = 0.5F;
      float tw = FontManager.getScaledTextWidth("Сервера", tsc);
      FontManager.drawCustomTextScaled(context, "Сервера", this.field_22789 / 2.0F - tw / 2.0F, 18.0F, -1, true, tsc);
      boolean backHover = mouseX >= 12 && mouseX <= 84 && mouseY >= 12 && mouseY <= 30;
      FontManager.drawCustomTextScaled(context, "← Назад", 14.0F, 16.0F, backHover ? -1 : -4605498, true, 0.3F);
      this.drawBtn(context, "Прямое подключение", this.field_22789 / 2.0F - 162.0F, this.field_22790 - 32, 158.0F, 24.0F, mouseX, mouseY);
      this.drawBtn(context, "Добавить сервер", this.field_22789 / 2.0F + 4.0F, this.field_22790 - 32, 158.0F, 24.0F, mouseX, mouseY);
      context.method_44379((int)this.listX, (int)this.listY, (int)(this.listX + this.listW), (int)(this.listY + this.listH));
      float ry = this.listY - this.scroll;
      int count = this.serverList == null ? 0 : this.serverList.method_2984();

      for (int i = 0; i < count; i++) {
         class_642 info = this.serverList.method_2982(i);
         boolean hover = mouseX >= this.listX
            && mouseX <= this.listX + this.listW
            && mouseY >= ry
            && mouseY <= ry + 30.0F
            && mouseY >= this.listY
            && mouseY <= this.listY + this.listH;
         if (hover) {
            RoundedRenderer.drawVerticalGradientRoundedRect(context, this.listX, ry, this.listW, 30.0F, 6.0F, -264628702, -535555040);
            RoundedRenderer.drawRoundedOutline(context, this.listX, ry, this.listW, 30.0F, 6.0F, 1.0F, withAlpha(-1824962, 200));
         } else {
            RoundedRenderer.drawRoundedRect(context, this.listX, ry, this.listW, 30.0F, 6.0F, -871230951);
         }

         FontManager.drawCustomTextScaled(context, info.field_3752, this.listX + 10.0F, ry + 5.0F, -1, false, 0.27F);
         FontManager.drawCustomTextScaled(context, info.field_3761, this.listX + 10.0F, ry + 17.0F, -6645082, false, 0.2F);
         ry += 36.0F;
      }

      context.method_44380();
   }

   private void drawBtn(class_332 context, String label, float x, float y, float w, float h, int mouseX, int mouseY) {
      boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
      if (hover) {
         RoundedRenderer.drawVerticalGradientRoundedRect(context, x, y, w, h, 6.0F, -264628702, -535555040);
         RoundedRenderer.drawRoundedOutline(context, x, y, w, h, 6.0F, 1.0F, withAlpha(-1824962, 210));
      } else {
         RoundedRenderer.drawRoundedRect(context, x, y, w, h, 6.0F, -871230951);
      }

      float lsc = 0.24F;
      float ltw = FontManager.getScaledTextWidth(label, lsc);
      FontManager.drawCustomTextScaled(context, label, x + (w - ltw) / 2.0F, y + h / 2.0F - 4.0F, hover ? -1 : -2565920, false, lsc);
   }

   private void connect(class_642 info) {
      class_412.method_36877(this, this.field_22787, class_639.method_2950(info.field_3761), info, false, null);
   }

   public boolean method_25402(class_11909 click, boolean doubled) {
      double mx = click.comp_4798();
      double my = click.comp_4799();
      if (click.method_74245() != 0) {
         return super.method_25402(click, doubled);
      }

      if (mx >= 12.0 && mx <= 84.0 && my >= 12.0 && my <= 30.0) {
         this.field_22787.method_1507(this.parent);
         return true;
      }

      if (my >= this.field_22790 - 32 && my <= this.field_22790 - 8) {
         if (mx >= this.field_22789 / 2.0F - 162.0F && mx <= this.field_22789 / 2.0F - 4.0F) {
            this.field_22787.method_1507(new class_420(this, connected -> {
               if (!connected) {
                  this.field_22787.method_1507(this);
               }
            }, new class_642("", "", class_8678.field_45611)));
            return true;
         }

         if (mx >= this.field_22789 / 2.0F + 4.0F && mx <= this.field_22789 / 2.0F + 162.0F) {
            class_642 fresh = new class_642(class_2561.method_43471("selectServer.defaultName").getString(), "", class_8678.field_45611);
            this.field_22787.method_1507(new class_422(this, class_2561.method_43471("addServer.title"), added -> {
               if (added) {
                  this.serverList.method_2988(fresh, false);
                  this.serverList.method_2987();
               }

               this.field_22787.method_1507(this);
            }, fresh));
            return true;
         }
      }

      if (mx >= this.listX && mx <= this.listX + this.listW && my >= this.listY && my <= this.listY + this.listH) {
         float ry = this.listY - this.scroll;
         int count = this.serverList == null ? 0 : this.serverList.method_2984();

         for (int i = 0; i < count; i++) {
            if (my >= ry && my <= ry + 30.0F) {
               this.connect(this.serverList.method_2982(i));
               return true;
            }

            ry += 36.0F;
         }
      }

      return super.method_25402(click, doubled);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      int count = this.serverList == null ? 0 : this.serverList.method_2984();
      float max = Math.max(0.0F, count * 36.0F - this.listH);
      this.scroll = (float)Math.max(0.0, Math.min(max, this.scroll - verticalAmount * 24.0));
      return true;
   }
}
