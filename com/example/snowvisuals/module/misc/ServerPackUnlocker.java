package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import net.minecraft.class_310;

public class ServerPackUnlocker extends Module {
   public ServerPackUnlocker() {
      super("ServerPackUnlocker", "Allows local resource packs to stay above server packs", Category.MISC);
   }

   @Override
   public void onEnable() {
      clearServerPacks();
   }

   public static boolean shouldBlockServerPacks() {
      ServerPackUnlocker module = ModuleManager.INSTANCE.getModule(ServerPackUnlocker.class);
      return module != null && module.isEnabled();
   }

   public static void clearServerPacks() {
      try {
         class_310 client = class_310.method_1551();
         if (client != null && client.method_1516() != null) {
            client.method_1516().method_55537();
         }
      } catch (Throwable var1) {
      }
   }
}
