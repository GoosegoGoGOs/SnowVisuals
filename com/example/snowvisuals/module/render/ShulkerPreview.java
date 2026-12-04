package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import net.minecraft.class_10799;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2371;
import net.minecraft.class_2480;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_9288;
import net.minecraft.class_9334;

public class ShulkerPreview extends Module {
   public static final BindSetting peekKey = new BindSetting("Кнопка просмотра", 340);
   private static final class_2960 TEXTURE = class_2960.method_60655("minecraft", "textures/gui/container/shulker_box.png");

   public ShulkerPreview() {
      super("ShulkerPreview", "Предпросмотр шалкеров", Category.VISUALS);
      this.addSettings(peekKey);
   }

   public boolean shouldPreview() {
      return peekKey.getValue() == 0 ? true : BindSetting.isPressed(this.mc.method_22683().method_4490(), peekKey.getValue());
   }

   public static boolean isPreviewableShulker(class_1799 stack) {
      return stack.method_7909() instanceof class_1747 && ((class_1747)stack.method_7909()).method_7711() instanceof class_2480
         ? stack.method_58694(class_9334.field_49622) != null
         : false;
   }

   public static boolean renderPreview(class_332 context, class_1799 stack, int x, int y) {
      if (!isPreviewableShulker(stack)) {
         return false;
      }

      class_9288 container = (class_9288)stack.method_58694(class_9334.field_49622);
      if (container == null) {
         return false;
      }

      class_2371<class_1799> items = class_2371.method_10213(27, class_1799.field_8037);
      container.method_57492(items);
      int width = 176;
      int height = 76;
      int startX = x + 10;
      int startY = y - height - 10;
      if (startY < 0) {
         startY = y + 10;
      }

      context.method_51448().pushMatrix();

      try {
         context.method_51448().translate(0.0F, 0.0F);
         context.method_25290(class_10799.field_56883, TEXTURE, startX, startY, 0.0F, 0.0F, 176, 71, 256, 256);
         context.method_25290(class_10799.field_56883, TEXTURE, startX, startY + 71, 0.0F, 160.0F, 176, 6, 256, 256);
         context.method_51439(class_310.method_1551().field_1772, stack.method_7964(), startX + 8, startY + 6, 4210752, false);
         int i = 0;

         for (class_1799 item : items) {
            int row = i / 9;
            int col = i % 9;
            int itemX = startX + 8 + col * 18;
            int itemY = startY + 18 + row * 18;
            context.method_51427(item, itemX, itemY);
            context.method_51431(class_310.method_1551().field_1772, item, itemX, itemY);
            i++;
         }
      } finally {
         context.method_51448().popMatrix();
      }

      return true;
   }
}
