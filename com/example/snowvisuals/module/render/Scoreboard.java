package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.misc.StreamerMode;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.RenderUtil;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_8646;
import net.minecraft.class_9011;
import org.lwjgl.glfw.GLFW;

public class Scoreboard extends Module {
   public static final NumberSetting x = new NumberSetting("Поз X", -1.0, -1.0, 3000.0, 1.0, () -> false);
   public static final NumberSetting y = new NumberSetting("Поз Y", -1.0, -1.0, 2000.0, 1.0, () -> false);
   public static final NumberSetting size = new NumberSetting("Размер", 1.0, 0.5, 2.0, 0.05);
   private boolean wasMouseDown = false;
   private boolean dragging = false;
   private double dragOffsetX = 0.0;
   private double dragOffsetY = 0.0;
   private int lastWidth = 0;
   private int lastHeight = 0;

   public Scoreboard() {
      super("Scoreboard", "Кастомный скорборд", Category.VISUALS);
      this.addSettings(x, y, size);
   }

   @Override
   public void onHudRender(class_332 context) {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         class_269 scoreboard = this.mc.field_1687.method_8428();
         class_266 objective = scoreboard.method_1189(class_8646.field_45157);
         if (objective != null || this.mc.field_1755 instanceof class_408 && this.mc.method_1558() != null) {
            float scale = size.getFloatValue();
            int currentW = this.lastWidth > 0 ? this.lastWidth : 100;
            int currentH = this.lastHeight > 0 ? this.lastHeight : 50;
            int scaledW = Math.round(currentW * scale);
            int scaledH = Math.round(currentH * scale);
            int posX = x.getValue().intValue();
            int posY = y.getValue().intValue();
            if (posX == -1) {
               posX = context.method_51421() - scaledW - 5;
            }

            if (posY == -1) {
               posY = context.method_51443() / 2 - scaledH / 2;
            }

            if (this.mc.field_1755 instanceof class_408 && this.mc.method_1558() != null) {
               double mouseX = this.mc.field_1729.method_1603() * this.mc.method_22683().method_4486() / this.mc.method_22683().method_4480();
               double mouseY = this.mc.field_1729.method_1604() * this.mc.method_22683().method_4502() / this.mc.method_22683().method_4507();
               boolean isMouseDown = GLFW.glfwGetMouseButton(this.mc.method_22683().method_4490(), 0) == 1;
               if (isMouseDown && !this.wasMouseDown) {
                  if (mouseX >= posX && mouseX <= posX + scaledW && mouseY >= posY && mouseY <= posY + scaledH) {
                     this.dragging = true;
                     this.dragOffsetX = mouseX - posX;
                     this.dragOffsetY = mouseY - posY;
                  }
               } else if (!isMouseDown) {
                  this.dragging = false;
               }

               if (this.dragging) {
                  x.setValue(mouseX - this.dragOffsetX);
                  y.setValue(mouseY - this.dragOffsetY);
                  posX = x.getValue().intValue();
                  posY = y.getValue().intValue();
               }

               this.wasMouseDown = isMouseDown;
               if (objective != null) {
                  RenderUtil.drawBorder(context, posX, posY, scaledW, scaledH, -1);
               }

               if (objective == null) {
                  return;
               }
            } else {
               this.dragging = false;
               this.wasMouseDown = false;
            }

            if (objective != null) {
               context.method_51448().pushMatrix();

               try {
                  context.method_51448().translate(posX, posY);
                  context.method_51448().scale(scale, scale);
                  this.renderScoreboard(context, objective, 0, 0);
               } finally {
                  context.method_51448().popMatrix();
               }
            }
         }
      }
   }

   private int getBackgroundColor() {
      int color = this.mc.field_1690.method_19344(0);
      float opacity = this.mc.field_1690.method_19343(0.3F);
      return (int)(opacity * 255.0F) << 24 | color & 16777215;
   }

   private void renderScoreboard(class_332 context, class_266 objective, int x, int y) {
      class_269 scoreboard = objective.method_1117();
      class_2561 title = StreamerMode.replaceInText(objective.method_1114());
      List<class_9011> scores = scoreboard.method_1184(objective)
         .stream()
         .filter(score -> !score.comp_2127().startsWith("#"))
         .sorted(Comparator.comparingInt(class_9011::comp_2128).reversed().thenComparing(class_9011::comp_2127, String.CASE_INSENSITIVE_ORDER))
         .limit(15L)
         .collect(Collectors.toList());
      int titleWidth;
      int maxWidth = titleWidth = this.mc.field_1772.method_27525(title);

      for (class_9011 entry : scores) {
         class_268 team = scoreboard.method_1164(entry.comp_2127());
         class_2561 name = StreamerMode.replaceInText(class_268.method_1142(team, class_2561.method_43470(entry.comp_2127())));
         int nameW = this.mc.field_1772.method_27525(name);
         if (nameW > maxWidth) {
            maxWidth = nameW;
         }
      }

      int finalWidth = maxWidth + 4;
      int currentY = y;
      int bgColor = this.getBackgroundColor();
      int titleX = x + (finalWidth - titleWidth) / 2;
      context.method_25294(x, currentY, x + finalWidth, currentY + 9, bgColor);
      context.method_51439(this.mc.field_1772, title, titleX, currentY + 1, -1, false);
      currentY += 9;

      for (class_9011 entry : scores) {
         class_268 team = scoreboard.method_1164(entry.comp_2127());
         class_2561 name = StreamerMode.replaceInText(class_268.method_1142(team, class_2561.method_43470(entry.comp_2127())));
         context.method_25294(x, currentY, x + finalWidth, currentY + 9, bgColor);
         context.method_51439(this.mc.field_1772, name, x + 2, currentY + 1, -1, false);
         currentY += 9;
      }

      this.lastWidth = finalWidth;
      this.lastHeight = currentY - y;
   }
}
