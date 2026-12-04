package com.example.snowvisuals.util.color;

import net.minecraft.class_4588;
import net.minecraft.class_777;
import net.minecraft.class_4587.class_4665;

public class ColorChamsHelper$ColorConsumer implements class_4588 {
   final class_4588 delegate;
   final int r;
   final int g;
   final int b;
   final int a;
   final boolean isItem;

   ColorChamsHelper$ColorConsumer(class_4588 delegate, int r, int g, int b, int a, boolean isItem) {
      this.delegate = delegate;
      this.r = r;
      this.g = g;
      this.b = b;
      this.a = a;
      this.isItem = isItem;
   }

   public class_4588 method_22912(float x, float y, float z) {
      this.delegate.method_22912(x, y, z);
      return this;
   }

   public void method_23919(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
      if (!this.isItem) {
         this.delegate.method_23919(x, y, z, color, u, v, overlay, light, normalX, normalY, normalZ);
      } else {
         int out = ColorChamsHelper.multiplyPackedArgb(color, this.r, this.g, this.b, this.a);
         this.delegate.method_23919(x, y, z, out, u, v, overlay, light, normalX, normalY, normalZ);
      }
   }

   public class_4588 method_1336(int red, int green, int blue, int alpha) {
      this.delegate.method_1336(red * this.r / 255, green * this.g / 255, blue * this.b / 255, alpha * this.a / 255);
      return this;
   }

   public class_4588 method_22915(float red, float green, float blue, float alpha) {
      this.delegate.method_22915(red * this.r / 255.0F, green * this.g / 255.0F, blue * this.b / 255.0F, alpha * this.a / 255.0F);
      return this;
   }

   public class_4588 method_39415(int argb) {
      if (!this.isItem) {
         return this.method_1336(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >> 24 & 0xFF);
      }

      this.delegate.method_39415(ColorChamsHelper.multiplyPackedArgb(argb, this.r, this.g, this.b, this.a));
      return this;
   }

   public class_4588 method_75298(float width) {
      this.delegate.method_75298(width);
      return this;
   }

   public void method_22919(class_4665 matrixEntry, class_777 quad, float red, float green, float blue, float alpha, int light, int overlay) {
      if (!this.isItem) {
         this.delegate.method_22919(matrixEntry, quad, red, green, blue, alpha, light, overlay);
      } else {
         this.delegate
            .method_22919(matrixEntry, quad, red * this.r / 255.0F, green * this.g / 255.0F, blue * this.b / 255.0F, alpha * this.a / 255.0F, light, overlay);
      }
   }

   public void method_22920(
      class_4665 matrixEntry, class_777 quad, float[] brightnesses, float red, float green, float blue, float alpha, int[] lights, int overlay
   ) {
      if (!this.isItem) {
         this.delegate.method_22920(matrixEntry, quad, brightnesses, red, green, blue, alpha, lights, overlay);
      } else {
         this.delegate
            .method_22920(
               matrixEntry,
               quad,
               brightnesses,
               red * this.r / 255.0F,
               green * this.g / 255.0F,
               blue * this.b / 255.0F,
               alpha * this.a / 255.0F,
               lights,
               overlay
            );
      }
   }

   public class_4588 method_22913(float u, float v) {
      this.delegate.method_22913(u, v);
      return this;
   }

   public class_4588 method_60796(int u, int v) {
      this.delegate.method_60796(u, v);
      return this;
   }

   public class_4588 method_22921(int u, int v) {
      this.delegate.method_60803(15728880);
      return this;
   }

   public class_4588 method_22914(float x, float y, float z) {
      this.delegate.method_22914(x, y, z);
      return this;
   }
}
