package com.example.snowvisuals.client.gui.render;

import net.minecraft.class_332;

public final class SnowOverlay {
   private static final int FLAKE_COUNT = 110;

   private SnowOverlay() {
   }

   public static void render(class_332 context, float width, float height, float opacity) {
      if (!(width <= 0.0F) && !(height <= 0.0F) && !(opacity <= 0.01F)) {
         long now = System.currentTimeMillis();
         float time = (float)now * 0.001F;

         for (int i = 0; i < 110; i++) {
            float randomX = hash(i * 37 + 11);
            float randomSpeed = 0.35F + hash(i * 53 + 7) * 1.15F;
            float randomSize = 1.0F + hash(i * 17 + 3) * 2.1F;
            float phase = hash(i * 29 + 5) * (float) (Math.PI * 2);
            float fallSpeed = 14.0F + randomSpeed * 32.0F;
            float drift = 6.0F + randomSpeed * 22.0F;
            float y = (randomX * height + time * fallSpeed) % (height + 24.0F) - 12.0F;
            float x = randomX * width + (float)Math.sin(time * 0.42F + phase) * drift;
            x = (x % width + width) % width;
            float size = randomSize * (0.75F + opacity * 0.35F);
            int alpha = Math.round(opacity * (55.0F + hash(i * 43 + 13) * 150.0F));
            if (alpha > 2) {
               int color = alpha << 24 | 16777215;
               context.method_25294(Math.round(x), Math.round(y), Math.round(x + size), Math.round(y + size), color);
               if (size > 2.35F) {
                  context.method_25294(
                     Math.round(x + size * 0.35F),
                     Math.round(y - size * 0.55F),
                     Math.round(x + size * 0.65F),
                     Math.round(y + size * 0.35F),
                     alpha / 2 << 24 | 16777215
                  );
                  context.method_25294(
                     Math.round(x - size * 0.55F),
                     Math.round(y + size * 0.35F),
                     Math.round(x + size * 0.35F),
                     Math.round(y + size * 0.65F),
                     alpha / 2 << 24 | 16777215
                  );
               }
            }
         }
      }
   }

   private static float hash(int value) {
      int x = value * 668265261;
      x ^= x >>> 15;
      x *= -2048144789;
      x ^= x >>> 13;
      x *= -1028477387;
      x ^= x >>> 16;
      return (x & 2147483647) / 2.1474836E9F;
   }
}
