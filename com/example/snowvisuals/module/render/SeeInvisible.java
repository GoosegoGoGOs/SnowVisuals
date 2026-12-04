package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.util.policy.HolyServerPolicy;
import net.minecraft.class_1294;
import net.minecraft.class_1657;

public final class SeeInvisible extends Module {
   public static final String MODULE_NAME = "SeeInvisible";

   public SeeInvisible() {
      super("SeeInvisible", "Показывает невидимых игроков полупрозрачными", Category.VISUALS);
   }

   public static boolean shouldReveal(class_1657 player) {
      if (player != null && player.method_6059(class_1294.field_5905)) {
         SeeInvisible module = ModuleManager.INSTANCE.getModule(SeeInvisible.class);
         return module != null && module.isEnabled() && HolyServerPolicy.isAllowedOnCurrentServer("SeeInvisible");
      } else {
         return false;
      }
   }
}
