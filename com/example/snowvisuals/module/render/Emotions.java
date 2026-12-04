package com.example.snowvisuals.module.render;

import com.example.snowvisuals.emotions.EmotionWheelManager;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import net.minecraft.class_332;

public class Emotions extends Module {
   public static Emotions INSTANCE;
   public final BindSetting wheelBind = new BindSetting("Колесо эмоций", 86);

   public Emotions() {
      super("Emotions", "Эмоции", Category.VISUALS);
      INSTANCE = this;
      this.addSettings(this.wheelBind);
      this.setEnabledSilently(true);
   }

   @Override
   public void onDisable() {
      EmotionWheelManager.INSTANCE.closeWheel(true);
   }

   @Override
   public void onTick() {
      EmotionWheelManager.INSTANCE.tick(this);
   }

   @Override
   public void onHudRender(class_332 context) {
      EmotionWheelManager.INSTANCE.render(context);
   }
}
