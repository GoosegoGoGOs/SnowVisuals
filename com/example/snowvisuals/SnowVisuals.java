package com.example.snowvisuals;

import com.example.snowvisuals.util.ClientProfile;
import com.example.snowvisuals.util.chat.ChatHubClient;
import com.example.snowvisuals.util.sound.CustomSoundUtil;
import com.example.snowvisuals.util.sound.SoundUtil;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SnowVisuals implements ModInitializer {
   public static final String MOD_ID = "snowvisuals";
   public static final Logger LOGGER = LoggerFactory.getLogger("snowvisuals");

   public void onInitialize() {
      SoundUtil.init();
      CustomSoundUtil.init();
      LOGGER.info("snowvisuals initialized!");
      this.prefetchAvatar();
   }

   private void prefetchAvatar() {
      Thread thread = new Thread(() -> {
         for (int i = 0; i < 20; i++) {
            try {
               Thread.sleep(3000L);
            } catch (InterruptedException var2) {
               return;
            }

            String url = ClientProfile.getAvatarUrl();
            if (url != null && !url.isBlank()) {
               ChatHubClient.INSTANCE.loadAvatar(url);
               return;
            }
         }
      }, "aura-avatar-prefetch");
      thread.setDaemon(true);
      thread.start();
   }
}
