package com.example.snowvisuals.util.sound;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1109;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_7923;

public class CustomSoundUtil {
   private static final String[] SOUND_NAMES = new String[]{
      "enable", "enable1", "enable2", "disable", "disable1", "disable2", "kill2", "nya", "skeet", "uwu", "welcome", "bell"
   };
   private static final Map<String, class_3414> SOUND_EVENTS = new HashMap<>();

   public static void init() {
      for (String name : SOUND_NAMES) {
         class_2960 id = class_2960.method_60655("snowvisuals", name);
         class_3414 event = class_3414.method_47908(id);
         class_2378.method_10230(class_7923.field_41172, id, event);
         SOUND_EVENTS.put(name, event);
      }
   }

   public static void playSound(String soundName) {
      playSound(soundName, 1.0F);
   }

   public static void playSound(String soundName, float volume) {
      if (soundName != null && !soundName.equals("None")) {
         class_3414 soundEvent = SOUND_EVENTS.get(soundName);
         if (soundEvent != null) {
            class_310.method_1551().method_1483().method_4873(class_1109.method_4757(soundEvent, 1.0F, volume));
         }
      }
   }
}
