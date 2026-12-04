package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.ModeSetting;
import net.minecraft.class_1713;
import net.minecraft.class_465;

public class AutoResell extends Module {
   private final ModeSetting mode = new ModeSetting("Режим", "Обычный игрок", "Обычный игрок", "Князь");
   private long resellLastExitTime = 0L;
   private boolean resellIsWorking = false;
   private int resellStage = 0;
   private long resellDelayTimer = 0L;
   private long closeContainerUntil = 0L;
   private long lastCloseContainerAttempt = 0L;

   public AutoResell() {
      super("AutoResell", "Автоматически перевыставляет вещи на аукционе", Category.MISC);
      this.addSettings(this.mode);
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.method_1562() != null) {
         this.closePendingContainer();
         if (this.mode.is("Князь")) {
            if (System.currentTimeMillis() - this.resellLastExitTime >= 61000L) {
               this.mc.method_1562().method_45730("ah resell");
               this.resellLastExitTime = System.currentTimeMillis();
            }
         } else if (!this.resellIsWorking) {
            if (System.currentTimeMillis() - this.resellLastExitTime >= 61000L) {
               this.mc.method_1562().method_45730("ah");
               this.resellIsWorking = true;
               this.resellStage = 1;
               this.resellDelayTimer = System.currentTimeMillis();
            }
         } else if (this.mc.field_1755 instanceof class_465 screen) {
            if (this.mc.field_1761 == null) {
               return;
            }

            String title = screen.method_25440().getString().toLowerCase();
            if (this.resellStage == 1 && title.contains("аукцион")) {
               if (System.currentTimeMillis() - this.resellDelayTimer > 300L) {
                  this.mc.field_1761.method_2906(screen.method_17577().field_7763, 46, 0, class_1713.field_7790, this.mc.field_1724);
                  this.resellStage = 2;
                  this.resellDelayTimer = System.currentTimeMillis();
               }
            } else if (this.resellStage == 2 && title.contains("хран") && System.currentTimeMillis() - this.resellDelayTimer > 300L) {
               this.mc.field_1761.method_2906(screen.method_17577().field_7763, 52, 0, class_1713.field_7790, this.mc.field_1724);
               this.scheduleContainerClose();
               this.resellIsWorking = false;
               this.resellStage = 0;
               this.resellLastExitTime = System.currentTimeMillis();
            }
         } else if (this.mc.field_1755 == null && this.resellStage > 0 && System.currentTimeMillis() - this.resellDelayTimer > 2000L) {
            this.resellIsWorking = false;
            this.resellStage = 0;
            this.resellLastExitTime = System.currentTimeMillis();
         }
      } else {
         this.resetState();
      }
   }

   private void scheduleContainerClose() {
      this.closeContainerUntil = System.currentTimeMillis() + 1500L;
      this.lastCloseContainerAttempt = 0L;
      this.closePendingContainer();
   }

   private void closePendingContainer() {
      if (this.closeContainerUntil > 0L) {
         long now = System.currentTimeMillis();
         if (now > this.closeContainerUntil) {
            this.closeContainerUntil = 0L;
         } else if (this.mc.field_1755 instanceof class_465 && now - this.lastCloseContainerAttempt >= 100L) {
            this.lastCloseContainerAttempt = now;
            if (this.mc.field_1724 != null) {
               this.mc.field_1724.method_7346();
            }

            this.mc.method_1507(null);
         }
      }
   }

   private void resetState() {
      this.resellIsWorking = false;
      this.resellStage = 0;
      this.resellDelayTimer = 0L;
      this.resellLastExitTime = 0L;
      this.closeContainerUntil = 0L;
      this.lastCloseContainerAttempt = 0L;
   }
}
