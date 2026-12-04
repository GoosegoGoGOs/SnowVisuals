package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ItemHighlightSetting;
import com.example.snowvisuals.setting.ItemScaleSetting;
import com.example.snowvisuals.setting.LabelSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.MultiBooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1792;
import net.minecraft.class_1802;

public class ItemHelper extends Module {
   public final MultiBooleanSetting mode;
   final NumberSetting transparency;
   final BooleanSetting pulsing;
   final ModeSetting bgShape;
   final List<ItemHighlightSetting> itemSettings = new ArrayList<>();
   final List<ItemHelper$ScaleEntry> scaleEntries = new ArrayList<>();

   public ItemHelper() {
      super("ItemHelper", "Подсветка и увеличение предметов", Category.VISUALS);
      this.mode = new MultiBooleanSetting("Режим", "Подсветка слотов", "Увеличение предметов");
      this.mode.set("Увеличение предметов", false);
      this.addSettings(this.mode);
      this.transparency = new NumberSetting("Прозрачность", 100.0, 0.0, 255.0, 1.0, () -> this.mode.isEnabled("Подсветка слотов"));
      this.pulsing = new BooleanSetting("Пульсация", false, () -> this.mode.isEnabled("Подсветка слотов"));
      this.bgShape = new ModeSetting("Фон", "Круг", () -> this.mode.isEnabled("Подсветка слотов"), "Круг", "Квадрат");
      this.addSettings(this.transparency, this.pulsing, this.bgShape);
      LabelSetting highlightLabel = new LabelSetting("Подсветка в инвентаре").centered();
      highlightLabel.setDependency(() -> this.mode.isEnabled("Подсветка слотов"));
      this.addSettings(highlightLabel);
      this.addHighlightItem("Чарка", class_1802.field_8367, new Color(255, 100, 255).getRGB());
      this.addHighlightItem("Золотое яблоко", class_1802.field_8463, new Color(255, 215, 0).getRGB());
      this.addHighlightItem("Эндер-жемчуг", class_1802.field_8634, new Color(0, 255, 200).getRGB());
      this.addHighlightItem("Плод хоруса", class_1802.field_8233, new Color(200, 100, 200).getRGB());
      this.addHighlightItem("Тотем", class_1802.field_8288, new Color(255, 255, 100).getRGB());
      this.addHighlightItem("Трапка", class_1802.field_22021, new Color(100, 80, 80).getRGB());
      this.addHighlightItem("Пласт", class_1802.field_8551, new Color(50, 150, 50).getRGB());
      this.addHighlightItem("Снежок", class_1802.field_8543, new Color(255, 255, 255).getRGB());
      this.addHighlightItem("Пузырек опыта", class_1802.field_8287, new Color(100, 255, 100).getRGB());
      LabelSetting scaleLabel = new LabelSetting("Увеличение предметов").centered();
      scaleLabel.setDependency(() -> this.mode.isEnabled("Увеличение предметов"));
      this.addSettings(scaleLabel);
      this.addScaleItem("Чарка", class_1802.field_8367);
      this.addScaleItem("Золотое яблоко", class_1802.field_8463);
      this.addScaleItem("Эндер-жемчуг", class_1802.field_8634);
      this.addScaleItem("Плод хоруса", class_1802.field_8233);
      this.addScaleItem("Тотем", class_1802.field_8288);
      this.addScaleItem("Трапка", class_1802.field_22021);
      this.addScaleItem("Пласт", class_1802.field_8551);
      this.addScaleItem("Снежок", class_1802.field_8543);
      this.addScaleItem("Пузырек опыта", class_1802.field_8287);
      this.addScaleItem("Незеритовая броня", class_1802.field_22027);
      this.addScaleItem("Алмазная броня", class_1802.field_8805);
   }

   void addHighlightItem(String name, class_1792 item, int color) {
      ItemHighlightSetting setting = new ItemHighlightSetting(name, item, color);
      setting.setDependency(() -> this.mode.isEnabled("Подсветка слотов"));
      this.itemSettings.add(setting);
      this.addSettings(setting);
   }

   void addScaleItem(String name, class_1792 item) {
      String scaleName = name + " (размер)";
      String sliderName = scaleName + " слайдер";
      ItemScaleSetting enabled = new ItemScaleSetting(scaleName, item, () -> this.mode.isEnabled("Увеличение предметов"));
      enabled.setDisplayName(name);
      NumberSetting scale = new NumberSetting(sliderName, 1.5, 0.5, 2.5, 0.1, () -> this.mode.isEnabled("Увеличение предметов") && enabled.getValue());
      scale.setDisplayName("Размер");
      this.scaleEntries.add(new ItemHelper$ScaleEntry(item, enabled, scale));
      this.addSettings(enabled, scale);
   }

   public float getScale(class_1792 item) {
      if (!this.mode.isEnabled("Увеличение предметов")) {
         return 1.0F;
      }

      for (ItemHelper$ScaleEntry entry : this.scaleEntries) {
         if (entry.enabled.getValue() && itemMatchesScaleRepresentative(entry.item, item)) {
            return entry.scale.getValue().floatValue();
         }
      }

      return 1.0F;
   }

   static boolean itemMatchesScaleRepresentative(class_1792 representative, class_1792 stackItem) {
      if (representative == stackItem) {
         return true;
      } else if (representative == class_1802.field_22027) {
         return stackItem == class_1802.field_22028 || stackItem == class_1802.field_22029 || stackItem == class_1802.field_22030;
      } else {
         return representative != class_1802.field_8805
            ? false
            : stackItem == class_1802.field_8058 || stackItem == class_1802.field_8348 || stackItem == class_1802.field_8285;
      }
   }

   public int getColor(class_1792 item) {
      if (!this.mode.isEnabled("Подсветка слотов")) {
         return -1;
      }

      for (ItemHighlightSetting setting : this.itemSettings) {
         if (setting.getItem() == item && setting.getValue()) {
            int color = setting.getColor();
            int alpha = this.transparency.getValue().intValue();
            if (this.pulsing.getValue()) {
               long time = System.currentTimeMillis();
               float pulse = (float)(Math.sin(time / 200.0) + 1.0) / 2.0F;
               alpha = (int)(alpha * (0.3F + 0.7F * pulse));
            }

            return color & 16777215 | alpha << 24;
         }
      }

      return -1;
   }

   public boolean isHighlightMode() {
      return this.mode.isEnabled("Подсветка слотов");
   }

   public boolean isCircleShape() {
      return this.bgShape.is("Круг");
   }
}
