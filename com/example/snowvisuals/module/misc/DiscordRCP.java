package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.util.integration.DiscordRPC;

public class DiscordRCP extends Module {
   public DiscordRCP() {
      super("DiscordRPC", "Показывает статус игры в Discord (версия, сервер, кнопки)", Category.MISC);
   }

   @Override
   public void onEnable() {
      DiscordRPC.start();
   }

   @Override
   public void onDisable() {
      DiscordRPC.shutdown();
   }
}
