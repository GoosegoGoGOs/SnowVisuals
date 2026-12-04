package com.example.snowvisuals.module.render;

import net.minecraft.class_630.class_593;
import net.minecraft.class_630.class_618;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Split$TransformedQuad {
   final Vector3f[] vertices = new Vector3f[4];

   Split$TransformedQuad(class_593 source, Matrix4f transform) {
      for (int i = 0; i < 4; i++) {
         class_618 v = source.comp_3184()[i];
         float vx = v.comp_4804() / 16.0F;
         float vy = v.comp_4805() / 16.0F;
         float vz = v.comp_4806() / 16.0F;
         Vector3f pos = new Vector3f(vx, vy, vz);
         transform.transformPosition(pos);
         this.vertices[i] = pos;
      }
   }
}
