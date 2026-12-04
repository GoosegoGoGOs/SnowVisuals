package com.example.snowvisuals.setting;

import net.minecraft.class_1792;

public class ItemHighlightSetting extends Setting<Boolean> {
   private final class_1792 item;
   private int color;

   public ItemHighlightSetting(String name, class_1792 item, int color) {
      super(name, true);
      this.item = item;
      this.color = color;
   }

   public class_1792 getItem() {
      return this.item;
   }

   public int getColor() {
      return this.color;
   }

   public void setColor(int color) {
      this.color = color;
   }

   public void toggle() {
      this.setValue(!this.getValue());
   }
}
