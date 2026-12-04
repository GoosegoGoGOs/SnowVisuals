package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.server.AutoReconnectTracker;
import net.minecraft.class_412;
import net.minecraft.class_419;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_639;
import net.minecraft.class_642;

public class AutoReconnect extends Module {
   private final NumberSetting reconnectDelay = new NumberSetting("Задержка перезахода", 2.0, 0.5, 10.0, 0.5);

   public AutoReconnect() {
      super("AutoReconnect", "Автоматически переподключается после кика", Category.MISC);
      this.addSettings(this.reconnectDelay);
   }

   @Override
   public void onTick() {
      if (this.mc.field_1755 instanceof class_419) {
         long delayMs = (long)(this.reconnectDelay.getValue() * 1000.0);
         if (AutoReconnectTracker.canAttemptReconnect(delayMs)) {
            class_642 lastServer = AutoReconnectTracker.getLastServer();
            if (lastServer != null) {
               AutoReconnectTracker.markReconnectAttempted();
               class_412.method_36877(new class_500(new class_442()), this.mc, class_639.method_2950(lastServer.field_3761), lastServer, false, null);
            }
         }
      }
   }
}
