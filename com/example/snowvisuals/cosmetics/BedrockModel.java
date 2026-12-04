package com.example.snowvisuals.cosmetics;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.Gui;
import com.example.snowvisuals.compat.Gui$Tex;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;

public class BedrockModel {
   public final float textureWidth;
   public final float textureHeight;
   public float minY = 0.0F;
   public float maxY = 24.0F;
   public float minX = 0.0F;
   public float maxX = 0.0F;
   public float minZ = 0.0F;
   public float maxZ = 0.0F;
   public final List<BedrockModel$Bone> bones = new ArrayList<>();

   public BedrockModel(float textureWidth, float textureHeight) {
      this.textureWidth = textureWidth > 0.0F ? textureWidth : 64.0F;
      this.textureHeight = textureHeight > 0.0F ? textureHeight : 64.0F;
   }

   public void render(class_4587 matrices, class_4588 consumer, int light, int overlay, float red, float green, float blue, float alpha) {
      this.render(matrices, consumer, light, overlay, red, green, blue, alpha, null, 0.0F);
   }

   public void render(
      class_4587 matrices,
      class_4588 consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      BedrockAnimation animation,
      float animTime
   ) {
      this.render(matrices.method_23760(), consumer, light, overlay, red, green, blue, alpha, animation, animTime);
   }

   public void render(
      class_4665 entry,
      class_4588 consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      BedrockAnimation animation,
      float animTime
   ) {
      for (BedrockModel$Bone bone : this.bones) {
         if (bone.parent == null || bone.parent.isEmpty()) {
            bone.render(entry, consumer, light, overlay, red, green, blue, alpha, animation, animTime);
         }
      }
   }

   public boolean renderGui(class_332 context, class_2960 texture, class_4587 matrices, BedrockAnimation animation, float animTime) {
      List<BedrockModel$GuiQuad> quads = new ArrayList<>();

      for (BedrockModel$Bone bone : this.bones) {
         if (bone.parent == null || bone.parent.isEmpty()) {
            bone.collectGuiQuads(matrices.method_23760(), quads, animation, animTime);
         }
      }

      if (quads.isEmpty()) {
         return false;
      }

      quads.sort(Comparator.comparingDouble(BedrockModel$GuiQuad::depth));
      Gui$Tex batch = Gui.texNearest(context, texture, AuraRender.POS_TEX_COLOR_QUADS_NODEPTH, quads.size() * 4);

      for (BedrockModel$GuiQuad quad : quads) {
         for (BedrockModel$GuiVertex vertex : quad.vertices) {
            batch.vertex(vertex.x, vertex.y, vertex.u, vertex.v, -1);
         }
      }

      batch.submit(context);
      return true;
   }

   public void recalculateBounds() {
      float[] bounds = new float[]{
         Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY
      };
      class_4665 identity = new class_4665();

      for (BedrockModel$Bone bone : this.bones) {
         if (bone.parent == null || bone.parent.isEmpty()) {
            bone.collectBounds(identity, bounds);
         }
      }

      if (Float.isFinite(bounds[0])) {
         this.minX = bounds[0];
         this.minY = bounds[1];
         this.minZ = bounds[2];
         this.maxX = bounds[3];
         this.maxY = bounds[4];
         this.maxZ = bounds[5];
      }
   }
}
