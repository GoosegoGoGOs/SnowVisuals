package com.example.snowvisuals.util.optimization;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public final class OcclusionCuller {
   static final int[] BUDGET = new int[]{16, 24, 32};
   static final long[] HIDDEN_TTL = new long[]{150L, 120L, 90L};
   static final long[] VISIBLE_TTL = new long[]{450L, 350L, 250L};
   static final double MIN_DIST_SQ = 64.0;
   static final double MAX_ENTITY_SIZE = 6.0;
   static final int MAX_RAY_STEPS = 172;
   static final Map<Integer, OcclusionCuller$Entry> CACHE = new HashMap<>();
   static final class_2339 POS = new class_2339();
   static class_638 lastLevel;
   static int checksThisFrame;
   static long lastSweep;
   static long frameTimeMs;

   OcclusionCuller() {
   }

   public static boolean isVisible(class_1297 entity, double d, double d2, double d3, int n) {
      class_310 minecraftClient = class_310.method_1551();
      class_638 clientWorld = minecraftClient.field_1687;
      if (clientWorld != null && entity != minecraftClient.field_1724 && !entity.method_5851()) {
         double d62 = entity.method_23317() - d;
         double d52 = entity.method_23318() - d2;
         double d4 = entity.method_23321() - d3;
         if (d62 * d62 + d52 * d52 + d4 * d4 < 64.0) {
            return true;
         }

         class_238 box = entity.method_5829();
         if (!(box.method_17939() > 6.0) && !(box.method_17940() > 6.0) && !(box.method_17941() > 6.0)) {
            int n2 = class_3532.method_15340(n, 0, 2);
            long l = frameTimeMs != 0L ? frameTimeMs : System.currentTimeMillis();
            OcclusionCuller$Entry entry = CACHE.get(entity.method_5628());
            if (entry != null && l < entry.next) {
               return entry.visible;
            }

            if (checksThisFrame < BUDGET[n2]) {
               checksThisFrame++;
               boolean bl = raycastVisible(clientWorld, d, d2, d3, box.method_1014(0.1));
               if (entry == null) {
                  entry = new OcclusionCuller$Entry();
                  CACHE.put(entity.method_5628(), entry);
               }

               entry.visible = bl;
               entry.next = l + (bl ? VISIBLE_TTL[n2] : HIDDEN_TTL[n2]) + (entity.method_5628() * 31 & 63);
               return bl;
            } else {
               return entry == null || entry.visible;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static void beginFrame() {
      checksThisFrame = 0;
      class_310 minecraftClient = class_310.method_1551();
      if (minecraftClient.field_1687 != lastLevel) {
         CACHE.clear();
         lastLevel = minecraftClient.field_1687;
      }

      long l;
      if ((l = frameTimeMs = System.currentTimeMillis()) - lastSweep > 5000L) {
         lastSweep = l;
         Iterator<OcclusionCuller$Entry> iterator = CACHE.values().iterator();

         while (iterator.hasNext()) {
            if (l - iterator.next().next > 5000L) {
               iterator.remove();
            }
         }
      }
   }

   static boolean sightBlocked(class_638 clientWorld, double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = Double.MAX_VALUE;
      double d8 = Double.MAX_VALUE;
      double d10 = d4 - d;
      double d11 = d5 - d2;
      double d12 = d6 - d3;
      int n3 = class_3532.method_15357(d);
      int n4 = class_3532.method_15357(d2);
      int n5 = class_3532.method_15357(d3);
      int n6 = class_3532.method_15357(d4);
      int n7 = class_3532.method_15357(d5);
      int n8 = class_3532.method_15357(d6);
      int n2;
      if (d10 > 0.0) {
         n2 = 1;
      } else {
         n2 = d10 < 0.0 ? -1 : 0;
      }

      int n;
      if (d11 > 0.0) {
         n = 1;
      } else {
         n = d11 < 0.0 ? -1 : 0;
      }

      int n11 = d12 > 0.0 ? 1 : (d12 < 0.0 ? -1 : 0);
      double d13 = n2 == 0 ? Double.MAX_VALUE : Math.abs(1.0 / d10);
      double d14 = n == 0 ? Double.MAX_VALUE : Math.abs(1.0 / d11);
      double d9 = n11 == 0 ? Double.MAX_VALUE : Math.abs(1.0 / d12);
      if (n2 == 0) {
         double d18 = Double.MAX_VALUE;
      } else {
         d8 = (n2 > 0 ? Math.floor(d) + 1.0 - d : d - Math.floor(d)) * d13;
      }

      if (n == 0) {
         double var42 = Double.MAX_VALUE;
      } else {
         d7 = (n > 0 ? Math.floor(d2) + 1.0 - d2 : d2 - Math.floor(d2)) * d14;
      }

      double d18 = n11 == 0 ? Double.MAX_VALUE : (n11 > 0 ? Math.floor(d3) + 1.0 - d3 : d3 - Math.floor(d3)) * d9;

      for (int i = 0; i < 172; i++) {
         if (Math.min(d8, Math.min(d7, d18)) >= 1.0) {
            return false;
         }

         if (d8 <= d7 && d8 <= d18) {
            n3 += n2;
            d8 += d13;
         } else if (d7 <= d18) {
            n4 += n;
            d7 += d14;
         } else {
            n5 += n11;
            d18 += d9;
         }

         if (n3 == n6 && n4 == n7 && n5 == n8) {
            return false;
         }

         class_2680 blockState = clientWorld.method_8320(POS.method_10103(n3, n4, n5));
         if (!blockState.method_26215() && blockState.method_26225()) {
            return true;
         }
      }

      return false;
   }

   static boolean raycastVisible(class_638 clientWorld, double d, double d2, double d3, class_238 box) {
      if (!sightBlocked(
         clientWorld, d, d2, d3, (box.field_1323 + box.field_1320) * 0.5, (box.field_1322 + box.field_1325) * 0.5, (box.field_1321 + box.field_1324) * 0.5
      )) {
         return true;
      }

      for (int i = 0; i < 8; i++) {
         double d5 = (i & 1) == 0 ? box.field_1323 : box.field_1320;
         double d6 = (i & 2) == 0 ? box.field_1322 : box.field_1325;
         double d4 = (i & 4) == 0 ? box.field_1321 : box.field_1324;
         if (!sightBlocked(clientWorld, d, d2, d3, d5, d6, d4)) {
            return true;
         }
      }

      return false;
   }
}
