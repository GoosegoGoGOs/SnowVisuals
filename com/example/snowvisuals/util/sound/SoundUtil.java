package com.example.snowvisuals.util.sound;

import net.minecraft.class_1109;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_7923;

public class SoundUtil {
   public static final class_2960 OPEN_SOUND_ID = class_2960.method_60655("snowvisuals", "gui_open");
   public static final class_2960 CLOSE_SOUND_ID = class_2960.method_60655("snowvisuals", "gui_close");
   public static final class_2960 SIXSEVEN_SOUND_ID = class_2960.method_60655("snowvisuals", "sixseven");
   public static final class_2960 IOS_TYPE_SOUND_ID = class_2960.method_60655("snowvisuals", "ios_type");
   public static final class_3414 GUI_OPEN = class_3414.method_47908(OPEN_SOUND_ID);
   public static final class_3414 GUI_CLOSE = class_3414.method_47908(CLOSE_SOUND_ID);
   public static final class_3414 SIXSEVEN = class_3414.method_47908(SIXSEVEN_SOUND_ID);
   public static final class_3414 IOS_TYPE = class_3414.method_47908(IOS_TYPE_SOUND_ID);

   public static void init() {
      class_2378.method_10230(class_7923.field_41172, OPEN_SOUND_ID, GUI_OPEN);
      class_2378.method_10230(class_7923.field_41172, CLOSE_SOUND_ID, GUI_CLOSE);
      class_2378.method_10230(class_7923.field_41172, SIXSEVEN_SOUND_ID, SIXSEVEN);
      class_2378.method_10230(class_7923.field_41172, IOS_TYPE_SOUND_ID, IOS_TYPE);
   }

   public static void playOpen() {
      class_310.method_1551().method_1483().method_4873(class_1109.method_4758(GUI_OPEN, 1.0F));
   }

   public static void playClose() {
      class_310.method_1551().method_1483().method_4873(class_1109.method_4758(GUI_CLOSE, 1.0F));
   }

   public static void playSixseven() {
      class_310.method_1551().method_1483().method_4873(class_1109.method_4758(SIXSEVEN, 1.0F));
   }

   public static void playIosType() {
      class_310.method_1551().method_1483().method_4873(class_1109.method_4758(IOS_TYPE, 1.0F));
   }
}
