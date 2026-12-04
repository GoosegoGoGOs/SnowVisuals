package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import java.awt.Color;
import java.util.WeakHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class FrameESP extends Module {
   public static final ModeSetting colorMode = new ModeSetting("Режим цвета", "Кастом", "Кастом", "Разноцветный", "Тема");
   public static final ColorSetting color = new ColorSetting("Цвет", new Color(220, 190, 255), () -> colorMode.is("Кастом"));
   public static final NumberSetting glowStrength = new NumberSetting("Сила свечения", 0.5, 0.2, 1.0, 0.05);
   public static final NumberSetting glowSize = new NumberSetting("Размер свечения", 5.0, 1.0, 10.0, 1.0);
   public static final NumberSetting range = new NumberSetting("Дистанция", 64.0, 16.0, 256.0, 8.0);
   private static final WeakHashMap<class_1297, long[]> VISIBILITY_CACHE = new WeakHashMap<>();

   public FrameESP() {
      super("FrameESP", "Свечение вокруг игроков", Category.VISUALS);
      this.addSettings(colorMode, color);
   }

   private static double getDefaultRenderDistance() {
      class_310 client = class_310.method_1551();
      return client != null && client.field_1690 != null && client.field_1690.method_42503() != null
         ? Math.max(16.0, ((Integer)client.field_1690.method_42503().method_41753()).intValue() * 16.0)
         : 192.0;
   }

   public static double getMaxDistance() {
      double maxDist = range.getValue();
      class_310 client = class_310.method_1551();
      if (client != null && client.field_1690 != null && client.field_1690.method_42503() != null) {
         double renderDistance = ((Integer)client.field_1690.method_42503().method_41753()).intValue() * 16.0;
         return Math.min(maxDist, renderDistance);
      } else {
         return maxDist;
      }
   }

   public static boolean manages(class_1297 entity) {
      if (!(entity instanceof class_1657 player)) {
         return false;
      } else {
         FrameESP module = ModuleManager.INSTANCE.getModule(FrameESP.class);
         if (module != null && module.isEnabled()) {
            class_310 client = class_310.method_1551();
            return client.field_1724 != null && player != client.field_1724;
         } else {
            return false;
         }
      }
   }

   public static boolean shouldOutline(class_1297 entity) {
      if (entity instanceof class_1657 player) {
         FrameESP module = ModuleManager.INSTANCE.getModule(FrameESP.class);
         if (module != null && module.isEnabled()) {
            class_310 client = class_310.method_1551();
            if (client.field_1724 == null || client.field_1687 == null || player == client.field_1724) {
               return false;
            } else if (player.method_5805() && !player.method_7325()) {
               double maxDistance = getMaxDistance();
               return player.method_5858(client.field_1724) > maxDistance * maxDistance ? false : isVisibleThroughBlocks(client, player);
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isVisibleThroughBlocks(class_310 client, class_1657 target) {
      if (client.field_1724 != null && client.field_1687 != null) {
         long now = client.field_1687.method_75260();
         long[] cached = VISIBILITY_CACHE.get(target);
         if (cached != null && cached[0] == now) {
            return cached[1] != 0L;
         }

         boolean visible = computeVisibility(client, target);
         VISIBILITY_CACHE.put(target, new long[]{now, visible ? 1L : 0L});
         return visible;
      } else {
         return true;
      }
   }

   private static boolean computeVisibility(class_310 client, class_1657 target) {
      class_243 eye = client.field_1724.method_5836(1.0F);
      double height = Math.max(0.1, target.method_17682());

      for (double f : new double[]{0.1, 0.5, 0.9}) {
         class_243 point = new class_243(target.method_23317(), target.method_23318() + height * f, target.method_23321());
         class_3959 context = new class_3959(eye, point, class_3960.field_17558, class_242.field_1348, client.field_1724);
         class_3965 hit = client.field_1687.method_17742(context);
         if (hit == null || hit.method_17783() == class_240.field_1333 || hit.method_17784().method_1025(point) < 0.75) {
            return true;
         }
      }

      return false;
   }

   public static boolean hasFullArmor(class_1657 player) {
      return player == null
         ? false
         : !player.method_6118(class_1304.field_6169).method_7960()
            && !player.method_6118(class_1304.field_6174).method_7960()
            && !player.method_6118(class_1304.field_6172).method_7960()
            && !player.method_6118(class_1304.field_6166).method_7960();
   }

   public static int outlineColor(class_1297 entity) {
      int rgb;
      if (colorMode.is("Разноцветный")) {
         float hue = (float)(System.currentTimeMillis() % 4000L) / 4000.0F;
         rgb = Color.HSBtoRGB(hue, 0.75F, 1.0F);
      } else {
         rgb = colorMode.is("Тема") ? ThemeManager.INSTANCE.getVisualModulesColor() : color.getValue();
      }

      return withStrength(rgb);
   }

   private static int withStrength(int rgb) {
      int alpha = class_3532.method_15340(Math.round(255.0F * glowStrength.getFloatValue()), 0, 255);
      return alpha << 24 | rgb & 16777215;
   }

   public static int outlineColor() {
      return outlineColor(null);
   }
}
