package com.example.snowvisuals.client.gui;

import com.example.snowvisuals.module.render.FriendScreen;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class FriendScreenEditorScreen extends class_437 {
   private final class_437 parent;
   private final FriendScreen module;
   private boolean dragging;
   private double grabX;
   private double grabY;

   public FriendScreenEditorScreen(class_437 parent, FriendScreen module) {
      super(class_2561.method_30163("FriendScreen — редактор"));
      this.parent = parent;
      this.module = module;
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      context.method_25294(0, 0, this.field_22789, this.field_22790, 1426063360);
      this.module.renderPanels(context, true);
      String hint = "Перетащите панель мышью • Колесо — размер • Esc — готово";
      context.method_25300(this.field_22793, hint, this.field_22789 / 2, this.field_22790 - 18, -1);
      super.method_25394(context, mouseX, mouseY, deltaTicks);
   }

   public boolean method_25402(class_11909 click, boolean doubled) {
      int x = this.module.getPanelX(this.field_22789);
      int y = this.module.getPanelY() - 14;
      int w = this.module.getPanelWidth();
      int h = Math.max(80, Math.round(w * 9.0F / 16.0F)) + 16;
      if (click.method_74245() == 0 && click.comp_4798() >= x && click.comp_4798() <= x + w && click.comp_4799() >= y && click.comp_4799() <= y + h) {
         this.dragging = true;
         this.grabX = click.comp_4798() - x;
         this.grabY = click.comp_4799() - this.module.getPanelY();
         return true;
      } else {
         return super.method_25402(click, doubled);
      }
   }

   public boolean method_25403(class_11909 click, double offsetX, double offsetY) {
      if (this.dragging) {
         this.module.setPanelPosition((int)(click.comp_4798() - this.grabX), (int)(click.comp_4799() - this.grabY));
         return true;
      } else {
         return super.method_25403(click, offsetX, offsetY);
      }
   }

   public boolean method_25406(class_11909 click) {
      this.dragging = false;
      return super.method_25406(click);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      this.module.resizePanel(verticalAmount * 10.0);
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

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float deltaTicks) {
   }

   public void method_25419() {
      this.field_22787.method_1507(this.parent);
   }
}
