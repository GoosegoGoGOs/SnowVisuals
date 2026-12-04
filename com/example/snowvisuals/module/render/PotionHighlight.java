package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.RenderUtil;
import java.awt.Color;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1812;
import net.minecraft.class_1833;
import net.minecraft.class_1842;
import net.minecraft.class_1844;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4081;
import net.minecraft.class_6880;
import net.minecraft.class_9334;

public class PotionHighlight extends Module {
   public static final ModeSetting mode = new ModeSetting("Режим цвета", "Бафф / Дебафф", "Бафф / Дебафф", "Цвет эффекта");
   public static final ColorSetting buffColor = new ColorSetting("Цвет баффов", new Color(1146486664, true));
   public static final ColorSetting debuffColor = new ColorSetting("Цвет дебаффов", new Color(1442788181, true));
   public static final NumberSetting alpha = new NumberSetting("Прозрачность", 110.0, 0.0, 255.0, 5.0);
   public static final ModeSetting shape = new ModeSetting("Форма", "Квадрат", "Квадрат", "Круг");
   public static final BooleanSetting outline = new BooleanSetting("Обводка", true);
   public static final BooleanSetting tippedArrows = new BooleanSetting("Стрелы с эффектами", true);

   public PotionHighlight() {
      super("PotionHighlight", "Подсвечивает баффы и дебаффы зелий в инвентаре", Category.VISUALS);
      this.addSettings(mode, buffColor, debuffColor, alpha, shape, outline, tippedArrows);
      this.setEnabledSilently(true);
   }

   public static int getHighlightColor(class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         boolean isPotion = stack.method_7909() instanceof class_1812;
         boolean isTippedArrow = stack.method_7909() instanceof class_1833 || stack.method_31574(class_1802.field_8087);
         if (isPotion || isTippedArrow && tippedArrows.getValue()) {
            class_1844 contents = (class_1844)stack.method_58694(class_9334.field_49651);
            if (contents == null) {
               return 0;
            }

            int a = class_3532.method_15340(alpha.getValue().intValue(), 0, 255);
            if (mode.is("Цвет эффекта")) {
               int rawRgb = contents.method_8064();
               return a << 24 | rawRgb & 16777215;
            }

            boolean hasBeneficial = false;
            boolean hasHarmful = false;

            for (class_1293 effect : contents.method_57397()) {
               class_4081 cat = ((class_1291)effect.method_5579().comp_349()).method_18792();
               if (cat == class_4081.field_18272) {
                  hasHarmful = true;
               } else if (cat == class_4081.field_18271) {
                  hasBeneficial = true;
               }
            }

            if (!hasBeneficial && !hasHarmful && contents.comp_2378().isPresent()) {
               for (class_1293 effect : ((class_1842)((class_6880)contents.comp_2378().get()).comp_349()).method_8049()) {
                  class_4081 cat = ((class_1291)effect.method_5579().comp_349()).method_18792();
                  if (cat == class_4081.field_18272) {
                     hasHarmful = true;
                  } else if (cat == class_4081.field_18271) {
                     hasBeneficial = true;
                  }
               }
            }

            int targetRgb = hasHarmful ? debuffColor.getValue() : (hasBeneficial ? buffColor.getValue() : contents.method_8064());
            return a << 24 | targetRgb & 16777215;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public static void renderSlotHighlight(class_332 context, class_1735 slot) {
      PotionHighlight module = ModuleManager.INSTANCE.getModule(PotionHighlight.class);
      if (module != null && module.isEnabled()) {
         class_1799 stack = slot.method_7677();
         int color = getHighlightColor(stack);
         if (color != 0) {
            float radius = shape.is("Круг") ? 8.0F : 2.0F;
            RenderUtil.drawRoundedRect(context, slot.field_7873, slot.field_7872, 16.0F, 16.0F, radius, color);
            if (outline.getValue()) {
               int outlineColor = Math.min(255, (color >>> 24) + 60) << 24 | color & 16777215;
               RenderUtil.drawRoundedOutline(context, slot.field_7873, slot.field_7872, 16.0F, 16.0F, radius, 1.0F, outlineColor);
            }
         }
      }
   }
}
