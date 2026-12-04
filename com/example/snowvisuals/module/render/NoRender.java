package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2398;

public class NoRender extends Module {
   public static final BooleanSetting fire = new BooleanSetting("Огонь", true);
   public static final BooleanSetting pumpkin = new BooleanSetting("Тыква", true);
   public static final BooleanSetting glow = new BooleanSetting("Свечение", false);
   public static final BooleanSetting scoreboard = new BooleanSetting("Таблица", false);
   public static final BooleanSetting nameTags = new BooleanSetting("Ники", false);
   public static final BooleanSetting hurtCam = new BooleanSetting("Тряска", true);
   public static final BooleanSetting totemAnimation = new BooleanSetting("Тотем", true);
   public static final BooleanSetting eatParticles = new BooleanSetting("Еда", true);
   public static final BooleanSetting explosions = new BooleanSetting("Взрывы", true);

   public NoRender() {
      super("NoRender", "Отключает рендер определенных элементов", Category.VISUALS);
      this.addSettings(fire, pumpkin, glow, scoreboard, nameTags, hurtCam, totemAnimation, eatParticles, explosions);
   }

   public static boolean isActive(BooleanSetting setting) {
      NoRender mod = ModuleManager.INSTANCE != null ? ModuleManager.INSTANCE.getModule(NoRender.class) : null;
      return mod != null && mod.isEnabled() && setting.getValue();
   }

   public static boolean shouldBlockParticle(class_2394 parameters) {
      if (parameters == null) {
         return false;
      }

      class_2396 type = parameters.method_10295();
      return isActive(eatParticles) && type == class_2398.field_11218
         ? true
         : isActive(explosions) && (type == class_2398.field_11236 || type == class_2398.field_11221 || type == class_2398.field_11203);
   }
}
