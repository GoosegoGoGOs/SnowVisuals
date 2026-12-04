package com.example.snowvisuals.module.render;

import com.example.snowvisuals.setting.ItemScaleSetting;
import com.example.snowvisuals.setting.NumberSetting;
import net.minecraft.class_1792;

public class ItemHelper$ScaleEntry {
   public final class_1792 item;
   public final ItemScaleSetting enabled;
   public final NumberSetting scale;

   public ItemHelper$ScaleEntry(class_1792 item, ItemScaleSetting enabled, NumberSetting scale) {
      this.item = item;
      this.enabled = enabled;
      this.scale = scale;
   }
}
