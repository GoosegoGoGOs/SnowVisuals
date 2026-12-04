package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.client.gui.FunTimeEventsScreen;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import net.minecraft.class_310;

public class Events extends Module {
   public final BindSetting openPanelBind = new BindSetting("Панель ивентов", -1);
   private boolean openPanelBindWasPressed;

   public Events() {
      super("Events", "Ивенты и шахты FunTime", Category.MISC);
      this.addSettings(this.openPanelBind);
   }

   @Override
   public void onTick() {
      if (this.isEnabled()) {
         class_310 mc = class_310.method_1551();
         if (mc != null && mc.field_1724 != null) {
            Integer code = this.openPanelBind.getValue();
            if (code != null && code != -1) {
               boolean pressed = BindSetting.isPressed(mc.method_22683().method_4490(), code);
               if (pressed && !this.openPanelBindWasPressed && !BindSetting.shouldBlockKeyInput()) {
                  mc.execute(() -> mc.method_1507(new FunTimeEventsScreen(mc.field_1755)));
               }

               this.openPanelBindWasPressed = pressed;
            }
         }
      }
   }
}
