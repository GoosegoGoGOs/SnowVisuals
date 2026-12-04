package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.MultiBooleanSetting;
import net.minecraft.class_490;
import net.minecraft.class_5498;

public class Animations extends Module {
   public static Animations INSTANCE;
   public static final String MODE_TAB = "Таб";
   public static final String MODE_PERSPECTIVE = "Смена перспективы";
   public static final String MODE_INVENTORY = "Открытие инвентаря";
   public static final String MODE_SLOT = "Смена слотов";
   public static final String MODE_CHAT = "Анимация чата";
   public static final MultiBooleanSetting modes = new MultiBooleanSetting(
      "Режимы", "Таб", "Смена перспективы", "Открытие инвентаря", "Смена слотов", "Анимация чата"
   );
   private float tabProgress = 0.0F;
   private float invProgress = 0.0F;
   private float slotProgress = 0.0F;
   private float perspectiveDistance = 0.0F;
   private long lastTime = 0L;
   public boolean forceTabRender = false;

   public Animations() {
      super("Animations", "Плавные анимации", Category.VISUALS);
      this.addSettings(modes);
      INSTANCE = this;
   }

   public boolean isModeEnabled(String key) {
      return modes.isEnabled(key);
   }

   public void updateAnimations() {
      long now = System.currentTimeMillis();
      if (this.lastTime == 0L) {
         this.lastTime = now;
      }

      float dt = (float)(now - this.lastTime) / 1000.0F;
      this.lastTime = now;
      if (dt > 0.1F) {
         dt = 0.1F;
      }

      if (this.mc.field_1724 != null && this.mc.field_1690 != null) {
         int targetSlot = this.mc.field_1724.method_31548().method_67532();
         this.slotProgress = this.animateExp(this.slotProgress, targetSlot, 38.0F, dt);
         if (Math.abs(this.slotProgress - targetSlot) < 0.05F) {
            this.slotProgress = targetSlot;
         }

         boolean isTabPressed;
         this.tabProgress = this.animateExp(this.tabProgress, (isTabPressed = this.mc.field_1690.field_1907.method_1434()) ? 1.0F : 0.0F, 25.0F, dt);
         this.forceTabRender = this.isModeEnabled("Таб") && (isTabPressed || this.tabProgress > 0.01F);
         boolean isInvOpen = this.mc.field_1755 instanceof class_490;
         this.invProgress = this.animateExp(this.invProgress, isInvOpen ? 1.0F : 0.0F, 30.0F, dt);
         class_5498 currentPerspective = this.mc.field_1690.method_31044();
         boolean isThirdPerson = !currentPerspective.method_31034();
         this.perspectiveDistance = this.animateExp(this.perspectiveDistance, isThirdPerson ? 4.0F : 0.0F, 15.0F, dt);
      }
   }

   public float getSmoothedSlot() {
      return this.isModeEnabled("Смена слотов") ? this.slotProgress : (this.mc.field_1724 != null ? this.mc.field_1724.method_31548().method_67532() : 0);
   }

   public float getTabProgress() {
      return this.isModeEnabled("Таб") ? this.tabProgress : 1.0F;
   }

   public float getInventoryProgress() {
      return this.isModeEnabled("Открытие инвентаря") ? this.invProgress : 1.0F;
   }

   public float getPerspectiveDistance() {
      return this.isModeEnabled("Смена перспективы") ? this.perspectiveDistance : 4.0F;
   }

   @Override
   public void onEnable() {
      this.lastTime = System.currentTimeMillis();
      if (this.mc.field_1724 != null) {
         this.slotProgress = this.mc.field_1724.method_31548().method_67532();
      }

      this.tabProgress = 0.0F;
      this.invProgress = 0.0F;
      this.perspectiveDistance = this.mc.field_1690 != null && !this.mc.field_1690.method_31044().method_31034() ? 4.0F : 0.0F;
   }

   private float animateExp(float current, float target, float speed, float dt) {
      float factor = 1.0F - (float)Math.exp(-speed * dt);
      return current + (target - current) * factor;
   }
}
