package com.example.snowvisuals.module.render;

import net.minecraft.class_2960;

public class CustomModels$ModelDefinition {
   public String name;
   public class_2960 modelId;
   public class_2960 textureId;
   public float scale;
   public float height;
   public float width;

   public String name() {
      return this.name;
   }

   public class_2960 modelId() {
      return this.modelId;
   }

   public class_2960 textureId() {
      return this.textureId;
   }

   public float scale() {
      return this.scale;
   }

   public float height() {
      return this.height;
   }

   public float width() {
      return this.width;
   }

   public CustomModels$ModelDefinition(String name, class_2960 modelId, class_2960 textureId, float scale, float height, float width) {
      this.name = name;
      this.modelId = modelId;
      this.textureId = textureId;
      this.scale = scale;
      this.height = height;
      this.width = width;
   }
}
