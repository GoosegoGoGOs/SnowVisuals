package com.example.snowvisuals.module.player;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.MultiBooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1799;
import net.minecraft.class_1812;
import net.minecraft.class_1844;
import net.minecraft.class_1847;
import net.minecraft.class_2868;
import net.minecraft.class_9334;

public class AutoEat extends Module {
   private final MultiBooleanSetting modes = new MultiBooleanSetting("Режимы", "Еда", "Инвиз");
   private final NumberSetting hungerThreshold = new NumberSetting("Голод", 14.0, 0.0, 19.0, 1.0);
   private int lastSlot = -1;
   private boolean eating = false;
   private boolean drinking = false;

   public AutoEat() {
      super("AutoEat", "Автоматически ест", Category.PLAYER);
      this.hungerThreshold.setDependency(() -> this.modes.isEnabled("Еда"));
      this.addSettings(this.modes, this.hungerThreshold);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         if (this.modes.isEnabled("Еда") && !this.eating && !this.drinking) {
            this.handleFood();
         }

         if (this.modes.isEnabled("Инвиз") && !this.eating && !this.drinking) {
            this.handleInvis();
         }

         if ((this.eating || this.drinking) && !this.mc.field_1724.method_6115()) {
            this.stopUsage();
         }
      }
   }

   private void handleFood() {
      int slot;
      if (this.mc.field_1724.method_7344().method_7586() <= this.hungerThreshold.getValue() && (slot = this.findFoodSlot()) != -1) {
         this.startUsage(slot, true);
      }
   }

   private void handleInvis() {
      boolean hasInvis = this.mc.field_1724.method_6059(class_1294.field_5905);
      int duration = hasInvis ? this.mc.field_1724.method_6112(class_1294.field_5905).method_5584() : 0;
      int slot;
      if ((!hasInvis || duration <= 100) && (slot = this.findInvisPotionSlot()) != -1) {
         this.startUsage(slot, false);
      }
   }

   private void startUsage(int slot, boolean isFood) {
      this.lastSlot = this.mc.field_1724.method_31548().method_67532();
      if (slot != this.lastSlot) {
         this.mc.field_1724.method_31548().method_61496(slot);
         this.mc.field_1724.field_3944.method_52787(new class_2868(slot));
      }

      this.mc.field_1690.field_1904.method_23481(true);
      this.mc.field_1761.method_2919(this.mc.field_1724, class_1268.field_5808);
      if (isFood) {
         this.eating = true;
      } else {
         this.drinking = true;
      }
   }

   private void stopUsage() {
      this.mc.field_1690.field_1904.method_23481(false);
      if (this.lastSlot != -1 && this.lastSlot != this.mc.field_1724.method_31548().method_67532()) {
         this.mc.field_1724.method_31548().method_61496(this.lastSlot);
         this.mc.field_1724.field_3944.method_52787(new class_2868(this.lastSlot));
      }

      this.lastSlot = -1;
      this.eating = false;
      this.drinking = false;
   }

   private int findFoodSlot() {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         if (stack.method_57826(class_9334.field_50075)) {
            return i;
         }
      }

      return -1;
   }

   private int findInvisPotionSlot() {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         class_1844 contents;
         if (stack.method_7909() instanceof class_1812 && (contents = (class_1844)stack.method_58694(class_9334.field_49651)) != null) {
            if (contents.method_57401(class_1847.field_8997) || contents.method_57401(class_1847.field_9000)) {
               return i;
            }

            for (class_1293 effect : contents.method_57397()) {
               if (effect.method_5579() == class_1294.field_5905) {
                  return i;
               }
            }
         }
      }

      return -1;
   }
}
