package com.example.snowvisuals.compat;

import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.Objects;

public final class AuraRender$PipeKey {
   boolean textured;
   class_5596 mode;
   boolean additive;
   boolean depthTest;
   boolean depthWrite;

   public AuraRender$PipeKey(boolean textured, class_5596 mode, boolean additive, boolean depthTest, boolean depthWrite) {
      this.textured = textured;
      this.mode = mode;
      this.additive = additive;
      this.depthTest = depthTest;
      this.depthWrite = depthWrite;
   }

   public boolean textured() {
      return this.textured;
   }

   public class_5596 mode() {
      return this.mode;
   }

   public boolean additive() {
      return this.additive;
   }

   public boolean depthTest() {
      return this.depthTest;
   }

   public boolean depthWrite() {
      return this.depthWrite;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o instanceof AuraRender$PipeKey other
            ? Objects.equals(this.textured, other.textured)
               && Objects.equals(this.mode, other.mode)
               && Objects.equals(this.additive, other.additive)
               && Objects.equals(this.depthTest, other.depthTest)
               && Objects.equals(this.depthWrite, other.depthWrite)
            : false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.textured, this.mode, this.additive, this.depthTest, this.depthWrite);
   }

   @Override
   public String toString() {
      return "AuraRender$PipeKey[textured="
         + this.textured
         + ", mode="
         + this.mode
         + ", additive="
         + this.additive
         + ", depthTest="
         + this.depthTest
         + ", depthWrite="
         + this.depthWrite
         + "]";
   }
}
