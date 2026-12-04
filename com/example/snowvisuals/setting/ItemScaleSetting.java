package com.example.snowvisuals.setting;

import java.util.function.Supplier;
import net.minecraft.class_1792;

public class ItemScaleSetting extends Setting<Boolean> {
   private final class_1792 item;

   public ItemScaleSetting(String name, class_1792 item) {
      super(name, false);
      this.item = item;
   }

   public ItemScaleSetting(String name, class_1792 item, Supplier<Boolean> visibility) {
      super(name, false, visibility);
      this.item = item;
   }

   public class_1792 getItem() {
      return this.item;
   }

   public void toggle() {
      this.setValue(!this.getValue());
   }
}
