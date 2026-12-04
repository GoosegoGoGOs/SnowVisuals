package com.example.snowvisuals.cosmetics;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_4588;
import net.minecraft.class_7833;
import net.minecraft.class_4587.class_4665;
import org.joml.Vector3f;

public class BedrockModel$Bone {
   public String name;
   public String parent;
   public float[] pivot = new float[]{0.0F, 0.0F, 0.0F};
   public float[] rotation = new float[]{0.0F, 0.0F, 0.0F};
   public final List<BedrockModel$Cube> cubes = new ArrayList<>();
   public final List<BedrockModel$Bone> children = new ArrayList<>();

   public void render(
      class_4665 parentEntry,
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
      class_4665 entry = parentEntry.method_56822();
      entry.method_67796(this.pivot[0] / 16.0F, this.pivot[1] / 16.0F, this.pivot[2] / 16.0F);
      Vector3f animRot = null;
      Vector3f animPos = null;
      if (animation != null && this.name != null) {
         animRot = new Vector3f();
         animPos = new Vector3f();
         animation.apply(this.name, animTime, animRot, animPos);
      }

      if (animPos != null && (animPos.x != 0.0F || animPos.y != 0.0F || animPos.z != 0.0F)) {
         entry.method_67796(animPos.x / 16.0F, animPos.y / 16.0F, animPos.z / 16.0F);
      }

      float rotZ = this.rotation[2] + (animRot != null ? animRot.z : 0.0F);
      float rotY = this.rotation[1] + (animRot != null ? animRot.y : 0.0F);
      float rotX = this.rotation[0] + (animRot != null ? animRot.x : 0.0F);
      if (rotZ != 0.0F) {
         entry.method_67798(class_7833.field_40718.rotationDegrees(rotZ));
      }

      if (rotY != 0.0F) {
         entry.method_67798(class_7833.field_40716.rotationDegrees(rotY));
      }

      if (rotX != 0.0F) {
         entry.method_67798(class_7833.field_40714.rotationDegrees(rotX));
      }

      entry.method_67796(-this.pivot[0] / 16.0F, -this.pivot[1] / 16.0F, -this.pivot[2] / 16.0F);

      for (BedrockModel$Cube cube : this.cubes) {
         cube.render(entry, consumer, light, overlay, red, green, blue, alpha);
      }

      for (BedrockModel$Bone child : this.children) {
         child.render(entry, consumer, light, overlay, red, green, blue, alpha, animation, animTime);
      }
   }

   void collectGuiQuads(class_4665 parentEntry, List<BedrockModel$GuiQuad> output, BedrockAnimation animation, float animTime) {
      class_4665 entry = parentEntry.method_56822();
      entry.method_67796(this.pivot[0] / 16.0F, this.pivot[1] / 16.0F, this.pivot[2] / 16.0F);
      Vector3f animRot = null;
      Vector3f animPos = null;
      if (animation != null && this.name != null) {
         animRot = new Vector3f();
         animPos = new Vector3f();
         animation.apply(this.name, animTime, animRot, animPos);
      }

      if (animPos != null && (animPos.x != 0.0F || animPos.y != 0.0F || animPos.z != 0.0F)) {
         entry.method_67796(animPos.x / 16.0F, animPos.y / 16.0F, animPos.z / 16.0F);
      }

      float rotZ = this.rotation[2] + (animRot != null ? animRot.z : 0.0F);
      float rotY = this.rotation[1] + (animRot != null ? animRot.y : 0.0F);
      float rotX = this.rotation[0] + (animRot != null ? animRot.x : 0.0F);
      if (rotZ != 0.0F) {
         entry.method_67798(class_7833.field_40718.rotationDegrees(rotZ));
      }

      if (rotY != 0.0F) {
         entry.method_67798(class_7833.field_40716.rotationDegrees(rotY));
      }

      if (rotX != 0.0F) {
         entry.method_67798(class_7833.field_40714.rotationDegrees(rotX));
      }

      entry.method_67796(-this.pivot[0] / 16.0F, -this.pivot[1] / 16.0F, -this.pivot[2] / 16.0F);

      for (BedrockModel$Cube cube : this.cubes) {
         cube.collectGuiQuads(entry, output);
      }

      for (BedrockModel$Bone child : this.children) {
         child.collectGuiQuads(entry, output, animation, animTime);
      }
   }

   void collectBounds(class_4665 parentEntry, float[] bounds) {
      class_4665 entry = parentEntry.method_56822();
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

      for (BedrockModel$Cube cube : this.cubes) {
         cube.collectBounds(entry, bounds);
      }

      for (BedrockModel$Bone child : this.children) {
         child.collectBounds(entry, bounds);
      }
   }
}
