package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.server.FunTimeUtil;

public class AutoEvent extends Module {
   public final BooleanSetting autoPoint = new BooleanSetting("Авто точка", false);
   private final BooleanSetting timerMode = new BooleanSetting("Прописывать по таймеру", false);
   private final NumberSetting timerSeconds = new NumberSetting("Таймер", 60.0, 20.0, 600.0, 1.0, () -> this.timerMode.getValue());
   private long autoEventStart = 0L;
   private boolean autoEventPending = false;
   private boolean autoEventSent = false;
   private long lastTimerCommand = 0L;
   private boolean wasInWorld = false;
   private int lastWorldId = -1;
   private String lastWorldKey = "";

   public AutoEvent() {
      super("AutoEvent", "Автоматический /event delay", Category.MISC);
      this.addSettings(this.autoPoint, this.timerMode, this.timerSeconds);
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   @Override
   public void onTick() {
      boolean inWorld = this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.method_1562() != null;
      if (!inWorld) {
         this.resetState();
      } else {
         int worldId = System.identityHashCode(this.mc.field_1687);
         String worldKey = this.mc.field_1687.method_27983().method_29177().toString();
         boolean worldChanged = worldId != this.lastWorldId || !worldKey.equals(this.lastWorldKey);
         if (!this.wasInWorld || worldChanged) {
            this.autoEventPending = false;
            this.autoEventSent = false;
            this.lastTimerCommand = 0L;
         }

         this.wasInWorld = true;
         this.lastWorldId = worldId;
         this.lastWorldKey = worldKey;
         boolean funTime = FunTimeUtil.isFunTimeServer(this.mc);
         if (!this.timerMode.getValue()) {
            if (!this.autoEventSent && !this.autoEventPending && funTime) {
               this.autoEventStart = System.currentTimeMillis();
               this.autoEventPending = true;
            }

            if (this.autoEventPending && System.currentTimeMillis() - this.autoEventStart >= 500L) {
               this.sendEventCommands();
               this.autoEventPending = false;
               this.autoEventSent = true;
            }
         } else {
            long delay = Math.max(20L, Math.min(600L, this.timerSeconds.getIntValue())) * 1000L;
            if (funTime && (this.lastTimerCommand == 0L || System.currentTimeMillis() - this.lastTimerCommand >= delay)) {
               this.sendEventCommands();
               this.lastTimerCommand = System.currentTimeMillis();
            }
         }
      }
   }

   private void sendEventCommands() {
      if (this.mc.field_1724 != null && this.mc.field_1724.field_3944 != null) {
         this.mc.field_1724.field_3944.method_45730("event delay");
         if (this.autoPoint.getValue()) {
            this.mc.field_1724.field_3944.method_45730("point");
         }
      }
   }

   private void resetState() {
      this.wasInWorld = false;
      this.autoEventPending = false;
      this.autoEventSent = false;
      this.autoEventStart = 0L;
      this.lastTimerCommand = 0L;
      this.lastWorldId = -1;
      this.lastWorldKey = "";
   }
}
