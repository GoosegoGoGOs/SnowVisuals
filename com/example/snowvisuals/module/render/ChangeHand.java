package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;

public class ChangeHand extends Module {
   private final BindSetting swapBind = new BindSetting("Кнопка смены рук", -1);
   private boolean swapPressed;
   private boolean visuallySwapped;

   public ChangeHand() {
      super("ChangeHand", "Визуально меняет руки местами", Category.VISUALS);
      this.addSettings(this.swapBind);
   }

   @Override
   public void onDisable() {
      this.swapPressed = false;
      this.visuallySwapped = false;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 == null) {
         this.swapPressed = false;
      } else {
         int key = this.swapBind.getValue();
         if (key != -1 && this.mc.field_1755 == null) {
            boolean pressed = BindSetting.isPressed(this.mc.method_22683().method_4490(), key);
            if (pressed && !this.swapPressed) {
               this.visuallySwapped = !this.visuallySwapped;
            }

            this.swapPressed = pressed;
         } else {
            this.swapPressed = false;
         }
      }
   }

   public boolean isVisuallySwapped() {
      return this.isEnabled() && this.visuallySwapped;
   }
}
