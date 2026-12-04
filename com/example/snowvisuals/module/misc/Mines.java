package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.client.gui.FunTimeEventsScreen;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import net.minecraft.class_310;

public class Mines extends Module {
   public Mines() {
      super("Mines", "Шахты FunTime", Category.MINES);
   }

   @Override
   public void onEnable() {
      class_310 mc = class_310.method_1551();
      if (mc != null) {
         mc.execute(() -> mc.method_1507(new FunTimeEventsScreen(mc.field_1755)));
      }

      this.setEnabledSilently(false);
   }
}
