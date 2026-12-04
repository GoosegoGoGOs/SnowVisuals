package com.example.snowvisuals.compat;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2fc;

public class Gui$Tex$1 implements class_11244 {
   final int val$count;
   final Matrix3x2fc val$m;
   final float[] val$fxy;
   final float[] val$fuv;
   final int[] val$fc;
   final RenderPipeline val$pl;
   final class_11231 val$ts;
   final class_8030 val$scissor;
   final class_8030 val$bnds;

   Gui$Tex$1(
      Gui$Tex this$0,
      int param2,
      Matrix3x2fc nullx,
      float[] nullxx,
      float[] nullxxx,
      int[] nullxxxx,
      RenderPipeline nullxxxxx,
      class_11231 nullxxxxxx,
      class_8030 nullxxxxxxx,
      class_8030 nullxxxxxxxx
   ) {
      this.val$count = param2;
      this.val$m = nullx;
      this.val$fxy = nullxx;
      this.val$fuv = nullxxx;
      this.val$fc = nullxxxx;
      this.val$pl = nullxxxxx;
      this.val$ts = nullxxxxxx;
      this.val$scissor = nullxxxxxxx;
      this.val$bnds = nullxxxxxxxx;
   }

   public void method_70917(class_4588 vertices) {
      for (int i = 0; i < this.val$count; i++) {
         vertices.method_70815(this.val$m, this.val$fxy[i * 2], this.val$fxy[i * 2 + 1])
            .method_22913(this.val$fuv[i * 2], this.val$fuv[i * 2 + 1])
            .method_39415(this.val$fc[i]);
      }
   }

   public RenderPipeline comp_4055() {
      return this.val$pl;
   }

   public class_11231 comp_4056() {
      return this.val$ts;
   }

   public class_8030 comp_4069() {
      return this.val$scissor;
   }

   public class_8030 comp_4274() {
      return this.val$bnds;
   }
}
