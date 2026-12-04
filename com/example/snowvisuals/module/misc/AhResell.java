package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.ModeSetting;
import net.minecraft.class_1713;
import net.minecraft.class_465;

public class AhResell extends Module {
   public final ModeSetting mode = new ModeSetting("Режим", "Князь", "Князь", "Обычный игрок");
   private long lastExitTime = 0L;
   private boolean isWorking = false;
   private int stage = 0;
   private long delayTimer = 0L;

   public AhResell() {
      super("AhResell", "Автоматическая перепродажа на аукционе", Category.MISC);
      this.addSettings(this.mode);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.lastExitTime = System.currentTimeMillis();
      this.isWorking = false;
      this.stage = 0;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         if (this.mode.is("Князь")) {
            if (System.currentTimeMillis() - this.lastExitTime >= 61000L) {
               if (this.mc.method_1562() != null) {
                  this.mc.method_1562().method_45730("ah resell");
               }

               this.lastExitTime = System.currentTimeMillis();
            }
         } else if (this.mode.is("Обычный игрок")) {
            if (!this.isWorking) {
               if (System.currentTimeMillis() - this.lastExitTime >= 61000L) {
                  if (this.mc.method_1562() != null) {
                     this.mc.method_1562().method_45730("ah");
                  }

                  this.isWorking = true;
                  this.stage = 1;
                  this.delayTimer = System.currentTimeMillis();
               }
            } else if (this.mc.field_1755 instanceof class_465 screen) {
               String title = screen.method_25440().getString().toLowerCase();
               if (this.stage == 1 && title.contains("аукцион")) {
                  if (System.currentTimeMillis() - this.delayTimer > 300L) {
                     this.mc.field_1761.method_2906(screen.method_17577().field_7763, 46, 0, class_1713.field_7790, this.mc.field_1724);
                     this.stage = 2;
                     this.delayTimer = System.currentTimeMillis();
                  }
               } else if (this.stage == 2 && title.contains("хран") && System.currentTimeMillis() - this.delayTimer > 300L) {
                  this.mc.field_1761.method_2906(screen.method_17577().field_7763, 52, 0, class_1713.field_7790, this.mc.field_1724);
                  this.mc.field_1724.method_7346();
                  this.mc.method_1507(null);
                  this.isWorking = false;
                  this.stage = 0;
                  this.lastExitTime = System.currentTimeMillis();
               }
            } else if (this.mc.field_1755 == null && this.stage > 0 && System.currentTimeMillis() - this.delayTimer > 2000L) {
               this.isWorking = false;
               this.stage = 0;
               this.lastExitTime = System.currentTimeMillis();
            }
         }
      }
   }
}
