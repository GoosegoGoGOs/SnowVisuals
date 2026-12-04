package com.example.snowvisuals.module.player;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.StringSetting;
import net.minecraft.class_2799;
import net.minecraft.class_418;
import net.minecraft.class_2799.class_2800;

public class QuickRespawn extends Module {
   private final BooleanSetting sendRespawnMessage = new BooleanSetting("Сообщение после респавна", true);
   private final StringSetting respawnMessage = new StringSetting("Текст сообщения", "/back", () -> this.sendRespawnMessage.getValue());
   private boolean wasDead;
   private boolean pendingRespawnMessage;

   public QuickRespawn() {
      super("QuickRespawn", "Автоматический респавн после смерти", Category.PLAYER);
      this.addSettings(this.sendRespawnMessage, this.respawnMessage);
   }

   @Override
   public void onDisable() {
      this.wasDead = false;
      this.pendingRespawnMessage = false;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.method_1562() != null) {
         boolean deadNow = this.mc.field_1724.method_29504() || this.mc.field_1755 instanceof class_418;
         if (deadNow && !this.wasDead) {
            this.mc.field_1724.field_3944.method_52787(new class_2799(class_2800.field_12774));
            this.pendingRespawnMessage = this.sendRespawnMessage.getValue();
         }

         if (this.mc.field_1755 instanceof class_418) {
            this.mc.method_1507(null);
         }

         if (!deadNow && this.wasDead && this.pendingRespawnMessage) {
            this.sendConfiguredRespawnMessage();
            this.pendingRespawnMessage = false;
         }

         this.wasDead = deadNow;
      } else {
         this.wasDead = false;
         this.pendingRespawnMessage = false;
      }
   }

   private void sendConfiguredRespawnMessage() {
      String message = this.respawnMessage.getValue();
      if (message != null) {
         String trimmed = message.trim();
         if (!trimmed.isEmpty()) {
            if (trimmed.startsWith("/")) {
               String command = trimmed.substring(1).trim();
               if (!command.isEmpty()) {
                  this.mc.method_1562().method_45730(command);
               }
            } else {
               this.mc.method_1562().method_45729(trimmed);
            }
         }
      }
   }
}
