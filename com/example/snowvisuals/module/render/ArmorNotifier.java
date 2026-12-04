package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.RenderUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_9334;
import net.minecraft.class_1304.class_1305;
import org.lwjgl.glfw.GLFW;

public class ArmorNotifier extends Module {
   private final NumberSetting threshold = new NumberSetting("Порог (%)", 50.0, 1.0, 100.0, 1.0);
   private final BooleanSetting showPercentage = new BooleanSetting("Показывать процент", true);
   private final NumberSetting scale = new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.05);
   private int posX = 20;
   private int posY = 20;
   private boolean dragging;
   private boolean wasMouseDown;
   private double dragOffsetX;
   private double dragOffsetY;

   public ArmorNotifier() {
      super("Armor Notifier", "Уведомление о низкой прочности брони", Category.VISUALS);
      this.addSettings(this.threshold, this.showPercentage);
   }

   @Override
   public void onHudRender(class_332 context) {
      if (this.mc.field_1724 != null) {
         ArrayList<String> lines = new ArrayList<>();

         for (class_1799 stack : List.of(
            this.mc.field_1724.method_6118(class_1304.field_6169),
            this.mc.field_1724.method_6118(class_1304.field_6174),
            this.mc.field_1724.method_6118(class_1304.field_6172),
            this.mc.field_1724.method_6118(class_1304.field_6166)
         )) {
            int n;
            int remaining;
            float percent;
            class_10192 equippable;
            if (!stack.method_7960()
               && (equippable = (class_10192)stack.method_58694(class_9334.field_54196)) != null
               && equippable.comp_3174().method_5925() == class_1305.field_6178
               && stack.method_7963()
               && !((percent = (float)(remaining = (n = stack.method_7936()) - stack.method_7919()) / n * 100.0F) > this.threshold.getValue())) {
               String text = stack.method_7909().method_63680().getString();
               text = text + (this.showPercentage.getValue() ? " " + String.format("%.0f%%", percent) : " " + remaining);
               lines.add(text);
            }
         }

         if (lines.isEmpty()) {
            this.dragging = false;
            this.wasMouseDown = false;
         } else {
            float drawScale = this.scale.getFloatValue();
            int maxWidth = 0;

            for (String string : lines) {
               maxWidth = Math.max(maxWidth, this.mc.field_1772.method_1727(string));
            }

            int lineHeight = 11;
            int n = maxWidth;
            int contentHeight = lines.size() * lineHeight;
            int boxWidth = (int)Math.ceil((n + 8) * drawScale);
            int boxHeight = (int)Math.ceil((contentHeight + 6) * drawScale);
            this.handleDragging(context, boxWidth, boxHeight);
            int bgColor = new Color(0, 0, 0, 110).getRGB();
            int outlineColor = new Color(255, 80, 80, this.mc.field_1755 instanceof class_408 ? 180 : 120).getRGB();
            context.method_51448().pushMatrix();

            try {
               context.method_51448().translate(this.posX, this.posY);
               context.method_51448().scale(drawScale, drawScale);
               context.method_51448().translate(-this.posX, -this.posY);
               context.method_25294(this.posX - 4, this.posY - 3, this.posX + n + 4, this.posY + contentHeight + 3, bgColor);
               if (this.mc.field_1755 instanceof class_408) {
                  RenderUtil.drawBorder(context, this.posX - 4, this.posY - 3, n + 8, contentHeight + 6, outlineColor);
               }

               int drawY = this.posY;

               for (String string : lines) {
                  context.method_51433(this.mc.field_1772, string, this.posX, drawY, Color.RED.getRGB(), true);
                  drawY += lineHeight;
               }
            } finally {
               context.method_51448().popMatrix();
            }
         }
      }
   }

   private void handleDragging(class_332 context, int width, int height) {
      if (this.mc.field_1755 instanceof class_408 && this.mc.method_22683() != null) {
         double mouseX = this.mc.field_1729.method_1603() * context.method_51421() / this.mc.method_22683().method_4480();
         double mouseY = this.mc.field_1729.method_1604() * context.method_51443() / this.mc.method_22683().method_4507();
         boolean mouseDown = GLFW.glfwGetMouseButton(this.mc.method_22683().method_4490(), 0) == 1;
         if (mouseDown && !this.wasMouseDown) {
            if (mouseX >= this.posX && mouseX <= this.posX + width && mouseY >= this.posY && mouseY <= this.posY + height) {
               this.dragging = true;
               this.dragOffsetX = mouseX - this.posX;
               this.dragOffsetY = mouseY - this.posY;
            }
         } else if (!mouseDown) {
            this.dragging = false;
         }

         if (this.dragging) {
            int maxX = Math.max(0, context.method_51421() - width);
            int maxY = Math.max(0, context.method_51443() - height);
            this.posX = (int)Math.max(0.0, Math.min(maxX, mouseX - this.dragOffsetX));
            this.posY = (int)Math.max(0.0, Math.min(maxY, mouseY - this.dragOffsetY));
         }

         this.wasMouseDown = mouseDown;
      } else {
         this.dragging = false;
         this.wasMouseDown = false;
      }
   }
}
