package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.NumberSetting;
import net.minecraft.class_5498;

public class Freelook extends Module {
   public static boolean isActive = false;
   private float cameraYaw = 0.0F;
   private float cameraPitch = 0.0F;
   private class_5498 previousPerspective;
   public static final BindSetting activateKey = new BindSetting("Кнопка активации", 342);
   public static final NumberSetting speed = new NumberSetting("Скорость", 1.0, 0.1, 2.0, 0.1);

   public Freelook() {
      super("Freelook", "Свободная камера при удержании клавиши", Category.MISC);
      this.addSettings(activateKey, speed);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null) {
         boolean isKeyDown = BindSetting.isPressed(this.mc.method_22683().method_4490(), activateKey.getValue()) && !BindSetting.shouldBlockKeyInput();
         if (isKeyDown) {
            if (!isActive) {
               isActive = true;
               this.previousPerspective = this.mc.field_1690.method_31044();
               this.mc.field_1690.method_31043(class_5498.field_26665);
               this.cameraYaw = this.mc.field_1724.method_36454();
               this.cameraPitch = this.mc.field_1724.method_36455();
            }

            float var2 = this.mc.field_1724.method_36454() - this.mc.field_1724.field_5982;
         } else if (isActive) {
            isActive = false;
            if (this.previousPerspective != null) {
               this.mc.field_1690.method_31043(this.previousPerspective);
            }
         }
      }
   }

   public float getCameraYaw() {
      return this.cameraYaw;
   }

   public float getCameraPitch() {
      return this.cameraPitch;
   }

   public void setCameraYaw(float yaw) {
      this.cameraYaw = yaw;
   }

   public void setCameraPitch(float pitch) {
      this.cameraPitch = pitch;
   }
}
