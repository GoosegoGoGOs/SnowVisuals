package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;

public class MainMenu extends Module {
   public MainMenu() {
      super("MainMenu", "Кастомное главное меню", Category.VISUALS);
      this.setEnabledSilently(true);
   }

   public static boolean shouldUseAuraMenu() {
      MainMenu module = ModuleManager.INSTANCE != null ? ModuleManager.INSTANCE.getModule(MainMenu.class) : null;
      return module == null || module.isEnabled();
   }
}
