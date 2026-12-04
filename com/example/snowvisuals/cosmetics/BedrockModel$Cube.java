package com.example.snowvisuals.cosmetics;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_4588;
import net.minecraft.class_7833;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class BedrockModel$Cube {
   public float[] origin = new float[3];
   public float[] size = new float[3];
   public float[] rotation = new float[]{0.0F, 0.0F, 0.0F};
   public float[] pivot = new float[]{0.0F, 0.0F, 0.0F};
   public float inflate = 0.0F;
   public boolean mirror = false;
   public final List<BedrockModel$Quad> quads = new ArrayList<>();

   public void render(class_4665 parentEntry, class_4588 consumer, int light, int overlay, float red, float green, float blue, float alpha) {
      class_4665 entry = parentEntry.method_56822();
      if (this.rotation[0] != 0.0F || this.rotation[1] != 0.0F || this.rotation[2] != 0.0F) {
         entry.method_67796(this.pivot[0] / 16.0F, this.pivot[1] / 16.0F, this.pivot[2] / 16.0F);
         if (this.rotation[2] != 0.0F) {
            entry.method_67798(class_7833.field_40718.rotationDegrees(this.rotation[2]));
         }

         if (this.rotation[1] != 0.0F) {
            entry.method_67798(class_7833.field_40716.rotationDegrees(this.rotation[1]));
         }

         if (this.rotation[0] != 0.0F) {
            entry.method_67798(class_7833.field_40714.rotationDegrees(this.rotation[0]));
         }

         entry.method_67796(-this.pivot[0] / 16.0F, -this.pivot[1] / 16.0F, -this.pivot[2] / 16.0F);
      }

      Matrix4f posMatrix = entry.method_23761();

      for (BedrockModel$Quad quad : this.quads) {
         for (BedrockModel$Vertex v : quad.vertices) {
            consumer.method_22918(posMatrix, v.pos.x, v.pos.y, v.pos.z)
               .method_22915(red, green, blue, alpha)
               .method_22913(v.u, v.v)
               .method_22922(overlay)
               .method_60803(light)
               .method_60831(entry, quad.normal.x, quad.normal.y, quad.normal.z);
         }
      }
   }

   void collectGuiQuads(class_4665 parentEntry, List<BedrockModel$GuiQuad> output) {
      class_4665 entry = parentEntry.method_56822();
      if (this.rotation[0] != 0.0F || this.rotation[1] != 0.0F || this.rotation[2] != 0.0F) {
         entry.method_67796(this.pivot[0] / 16.0F, this.pivot[1] / 16.0F, this.pivot[2] / 16.0F);
         if (this.rotation[2] != 0.0F) {
            entry.method_67798(class_7833.field_40718.rotationDegrees(this.rotation[2]));
         }

         if (this.rotation[1] != 0.0F) {
            entry.method_67798(class_7833.field_40716.rotationDegrees(this.rotation[1]));
         }

         if (this.rotation[0] != 0.0F) {
            entry.method_67798(class_7833.field_40714.rotationDegrees(this.rotation[0]));
         }

         entry.method_67796(-this.pivot[0] / 16.0F, -this.pivot[1] / 16.0F, -this.pivot[2] / 16.0F);
      }

      Matrix4f matrix = entry.method_23761();

      for (BedrockModel$Quad quad : this.quads) {
         BedrockModel$GuiVertex[] vertices = new BedrockModel$GuiVertex[4];
         float depth = 0.0F;

         for (int index = 0; index < quad.vertices.length; index++) {
            BedrockModel$Vertex source = quad.vertices[index];
            Vector3f position = matrix.transformPosition(new Vector3f(source.pos));
            vertices[index] = new BedrockModel$GuiVertex(position.x, position.y, position.z, source.u, source.v);
            depth += position.z;
         }

         output.add(new BedrockModel$GuiQuad(vertices, depth * 0.25F));
      }
   }

   void collectBounds(class_4665 parentEntry, float[] bounds) {
      class_4665 entry = parentEntry.method_56822();
      if (this.rotation[0] != 0.0F || this.rotation[1] != 0.0F || this.rotation[2] != 0.0F) {
         entry.method_67796(this.pivot[0] / 16.0F, this.pivot[1] / 16.0F, this.pivot[2] / 16.0F);
         if (this.rotation[2] != 0.0F) {
            entry.method_67798(class_7833.field_40718.rotationDegrees(this.rotation[2]));
         }

         if (this.rotation[1] != 0.0F) {
            entry.method_67798(class_7833.field_40716.rotationDegrees(this.rotation[1]));
         }

         if (this.rotation[0] != 0.0F) {
            entry.method_67798(class_7833.field_40714.rotationDegrees(this.rotation[0]));
         }

         entry.method_67796(-this.pivot[0] / 16.0F, -this.pivot[1] / 16.0F, -this.pivot[2] / 16.0F);
      }

      Matrix4f matrix = entry.method_23761();
      Vector3f transformed = new Vector3f();

      for (BedrockModel$Quad quad : this.quads) {
         for (BedrockModel$Vertex vertex : quad.vertices) {
            matrix.transformPosition(vertex.pos, transformed);
            bounds[0] = Math.min(bounds[0], transformed.x);
            bounds[1] = Math.min(bounds[1], transformed.y);
            bounds[2] = Math.min(bounds[2], transformed.z);
            bounds[3] = Math.max(bounds[3], transformed.x);
            bounds[4] = Math.max(bounds[4], transformed.y);
            bounds[5] = Math.max(bounds[5], transformed.z);
         }
      }
   }
}
