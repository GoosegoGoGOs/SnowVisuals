package com.example.snowvisuals.util.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_10799;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_12247.class_4750;

public final class HitColorRenderLayers {
   private static final RenderPipeline TINT_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56854})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/hit_color_tint"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/hit_color_entity"))
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withShaderDefine("PER_FACE_LIGHTING")
      .withSampler("Sampler1")
      .withCull(false)
      .build();
   private static final RenderPipeline FULL_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56854})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/hit_color_full"))
      .withFragmentShader(class_2960.method_60655("snowvisuals", "core/hit_color_entity"))
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withShaderDefine("PER_FACE_LIGHTING")
      .withShaderDefine("FULL_COLOR")
      .withSampler("Sampler1")
      .withCull(false)
      .build();
   private static final Map<class_2960, class_1921> TINT_LAYERS = new ConcurrentHashMap<>();
   private static final Map<class_2960, class_1921> FULL_LAYERS = new ConcurrentHashMap<>();

   private static class_1921 createLayer(String name, class_12247 setup) {
      return class_1921.method_75940(name, setup);
   }

   private HitColorRenderLayers() {
   }

   public static class_1921 tint(class_2960 texture) {
      return TINT_LAYERS.computeIfAbsent(texture, id -> create("snowvisuals_hit_color_tint", TINT_PIPELINE, id));
   }

   public static class_1921 full(class_2960 texture) {
      return FULL_LAYERS.computeIfAbsent(texture, id -> create("snowvisuals_hit_color_full", FULL_PIPELINE, id));
   }

   private static class_1921 create(String name, RenderPipeline pipeline, class_2960 texture) {
      class_12247 setup = class_12247.method_75927(pipeline)
         .method_75934("Sampler0", texture)
         .method_75928()
         .method_75935()
         .method_75936()
         .method_75932(class_4750.field_21855)
         .method_75938();
      return createLayer(name, setup);
   }
}
