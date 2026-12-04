package com.example.snowvisuals.compat;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class AuraRender {
   static final String NS = "snowvisuals";
   public static final RenderPipeline POS_COLOR_QUADS = colorPipeline("pos_color_quads", class_5596.field_27382, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_TRIS = colorPipeline("pos_color_tris", class_5596.field_27379, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_TRI_STRIP = colorPipeline("pos_color_tri_strip", class_5596.field_27380, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_TRI_FAN = colorPipeline("pos_color_tri_fan", class_5596.field_27381, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_LINES = colorPipeline("pos_color_lines", class_5596.field_29344, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_LINE_STRIP = colorPipeline("pos_color_line_strip", class_5596.field_29345, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_QUADS_ADD = colorPipeline("pos_color_quads_add", class_5596.field_27382, BlendFunction.LIGHTNING);
   public static final RenderPipeline POS_COLOR_TRIS_ADD = colorPipeline("pos_color_tris_add", class_5596.field_27379, BlendFunction.LIGHTNING);
   public static final RenderPipeline POS_COLOR_LINES_ADD = colorPipeline("pos_color_lines_add", class_5596.field_29344, BlendFunction.LIGHTNING);
   public static final RenderPipeline POS_COLOR_LINE_STRIP_ADD = colorPipeline("pos_color_line_strip_add", class_5596.field_29345, BlendFunction.LIGHTNING);
   public static final RenderPipeline POS_COLOR_QUADS_NODEPTH = colorPipelineNoDepth("pos_color_quads_nd", class_5596.field_27382, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_TRIS_NODEPTH = colorPipelineNoDepth("pos_color_tris_nd", class_5596.field_27379, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_TRI_FAN_NODEPTH = colorPipelineNoDepth(
      "pos_color_tri_fan_nd", class_5596.field_27381, BlendFunction.TRANSLUCENT
   );
   public static final RenderPipeline POS_COLOR_LINES_NODEPTH = colorPipelineNoDepth("pos_color_lines_nd", class_5596.field_29344, BlendFunction.TRANSLUCENT);
   public static final RenderPipeline POS_COLOR_LINE_STRIP_NODEPTH = colorPipelineNoDepth(
      "pos_color_line_strip_nd", class_5596.field_29345, BlendFunction.TRANSLUCENT
   );
   public static final RenderPipeline POS_COLOR_QUADS_INVERT = colorPipeline(
      "pos_color_quads_invert", class_5596.field_27382, BlendFunction.INVERT, DepthTestFunction.NO_DEPTH_TEST
   );
   public static final RenderPipeline POS_TEX_COLOR_QUADS = texPipeline("pos_tex_color_quads", class_5596.field_27382, BlendFunction.TRANSLUCENT, true);
   public static final RenderPipeline POS_TEX_COLOR_TRIS = texPipeline("pos_tex_color_tris", class_5596.field_27379, BlendFunction.TRANSLUCENT, true);
   public static final RenderPipeline POS_TEX_COLOR_QUADS_ADD = texPipeline("pos_tex_color_quads_add", class_5596.field_27382, BlendFunction.LIGHTNING, true);
   public static final RenderPipeline POS_TEX_COLOR_TRIS_ADD = texPipeline("pos_tex_color_tris_add", class_5596.field_27379, BlendFunction.LIGHTNING, true);
   public static final RenderPipeline POS_TEX_COLOR_QUADS_NODEPTH = texPipeline(
      "pos_tex_color_quads_nodepth", class_5596.field_27382, BlendFunction.TRANSLUCENT, false
   );
   public static final RenderPipeline POS_TEX_COLOR_TRIS_NODEPTH = texPipeline(
      "pos_tex_color_tris_nodepth", class_5596.field_27379, BlendFunction.TRANSLUCENT, false
   );
   public static final RenderPipeline POS_TEX_COLOR_QUADS_ADD_NODEPTH = texPipeline(
      "pos_tex_color_quads_add_nodepth", class_5596.field_27382, BlendFunction.LIGHTNING, false
   );
   public static final RenderPipeline POS_TEX_COLOR_TRIS_ADD_NODEPTH = texPipeline(
      "pos_tex_color_tris_add_nodepth", class_5596.field_27379, BlendFunction.LIGHTNING, false
   );
   public static final RenderPipeline POS_COLOR_TRIS_ADD_NODEPTH = colorPipeline(
      "pos_color_tris_add_nodepth", class_5596.field_27379, BlendFunction.LIGHTNING, DepthTestFunction.NO_DEPTH_TEST
   );
   public static final RenderPipeline POS_TEX_COLOR_TRIS_SOLID = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/pos_tex_color_tris_solid"))
      .withVertexFormat(class_290.field_1575, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthWrite(true)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .build();
   public static final RenderPipeline POS_COLOR_TRIS_SOLID = RenderPipeline.builder(new Snippet[]{class_10799.field_56860})
      .withLocation(class_2960.method_60655("snowvisuals", "pipeline/pos_color_tris_solid"))
      .withVertexFormat(class_290.field_1576, class_5596.field_27379)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthWrite(true)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .build();
   static final Map<AuraRender$PipeKey, RenderPipeline> FLEX = new HashMap<>();
   static final Map<RenderPipeline, class_1921> COLOR_LAYERS = new HashMap<>();
   static final Map<AuraRender$TexKey, class_1921> TEX_LAYERS = new HashMap<>();

   AuraRender() {
   }

   public static class_4587 guiStack(class_332 context) {
      class_4587 ms = new class_4587();
      ms.method_34425(new Matrix4f().mul(context.method_51448()));
      return ms;
   }

   static RenderPipeline colorPipeline(String name, class_5596 mode, BlendFunction blend) {
      return colorPipeline(name, mode, blend, DepthTestFunction.LEQUAL_DEPTH_TEST);
   }

   static RenderPipeline colorPipelineNoDepth(String name, class_5596 mode, BlendFunction blend) {
      return colorPipeline(name, mode, blend, DepthTestFunction.NO_DEPTH_TEST);
   }

   static RenderPipeline colorPipeline(String name, class_5596 mode, BlendFunction blend, DepthTestFunction depth) {
      return RenderPipeline.builder(new Snippet[]{class_10799.field_56860})
         .withLocation(class_2960.method_60655("snowvisuals", "pipeline/" + name))
         .withVertexFormat(class_290.field_1576, mode)
         .withBlend(blend)
         .withCull(false)
         .withDepthWrite(false)
         .withDepthTestFunction(depth)
         .build();
   }

   static RenderPipeline texPipeline(String name, class_5596 mode, BlendFunction blend, boolean depthTest) {
      return RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
         .withLocation(class_2960.method_60655("snowvisuals", "pipeline/" + name))
         .withVertexFormat(class_290.field_1575, mode)
         .withBlend(blend)
         .withCull(false)
         .withDepthWrite(false)
         .withDepthTestFunction(depthTest ? DepthTestFunction.LEQUAL_DEPTH_TEST : DepthTestFunction.NO_DEPTH_TEST)
         .build();
   }

   public static RenderPipeline color(class_5596 mode, boolean additive, boolean depthTest) {
      return flex(false, mode, additive, depthTest, false);
   }

   public static RenderPipeline tex(class_5596 mode, boolean additive, boolean depthTest) {
      return flex(true, mode, additive, depthTest, false);
   }

   static RenderPipeline flex(boolean textured, class_5596 mode, boolean additive, boolean depthTest, boolean depthWrite) {
      return FLEX.computeIfAbsent(
         new AuraRender$PipeKey(textured, mode, additive, depthTest, depthWrite),
         k -> {
            BlendFunction blend = k.additive() ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT;
            String name = (k.textured() ? "flex_tex_" : "flex_col_")
               + k.mode().name().toLowerCase()
               + (k.additive() ? "_add" : "")
               + (k.depthTest() ? "_dt" : "_nd")
               + (k.depthWrite() ? "_dw" : "");
            Builder b = RenderPipeline.builder(new Snippet[]{k.textured() ? class_10799.field_56864 : class_10799.field_56860})
               .withLocation(class_2960.method_60655("snowvisuals", "pipeline/" + name))
               .withVertexFormat(k.textured() ? class_290.field_1575 : class_290.field_1576, k.mode())
               .withBlend(blend)
               .withCull(false)
               .withDepthWrite(k.depthWrite())
               .withDepthTestFunction(k.depthTest() ? DepthTestFunction.LEQUAL_DEPTH_TEST : DepthTestFunction.NO_DEPTH_TEST);
            return b.build();
         }
      );
   }

   static class_1921 colorLayer(RenderPipeline pipeline) {
      return COLOR_LAYERS.computeIfAbsent(
         pipeline, p -> class_1921.method_75940("aura_" + p.getLocation().method_12832(), class_12247.method_75927(p).method_75938())
      );
   }

   static class_1921 texLayer(RenderPipeline pipeline, class_2960 texture) {
      return TEX_LAYERS.computeIfAbsent(
         new AuraRender$TexKey(pipeline, texture),
         k -> class_1921.method_75940(
            "aura_" + k.pipeline().getLocation().method_12832() + "_" + k.texture().method_12832(),
            class_12247.method_75927(k.pipeline()).method_75934("Sampler0", k.texture()).method_75938()
         )
      );
   }

   public static void drawColor(class_287 buffer, RenderPipeline pipeline) {
      if (buffer != null) {
         class_9801 built = buffer.method_60794();
         if (built != null) {
            colorLayer(pipeline).method_60895(built);
         }
      }
   }

   public static void drawColorAuto(class_287 buffer, boolean additive, boolean depthTest, float lineWidth) {
      if (buffer != null) {
         class_9801 built = buffer.method_60794();
         if (built != null) {
            class_5596 mode = built.method_60822().comp_752();
            boolean lines = mode == class_5596.field_29344 || mode == class_5596.field_29345 || mode == class_5596.field_27377;
            float previousWidth = lines ? GL11.glGetFloat(2849) : 1.0F;
            if (lines) {
               GL11.glLineWidth(1.0F);
            }

            colorLayer(color(mode, additive, depthTest)).method_60895(built);
            if (lines) {
               GL11.glLineWidth(previousWidth);
            }
         }
      }
   }

   public static void drawColorAuto(class_287 buffer, boolean additive, boolean depthTest) {
      drawColorAuto(buffer, additive, depthTest, 1.0F);
   }

   public static void drawTexAuto(class_287 buffer, class_2960 texture, boolean additive, boolean depthTest) {
      if (buffer != null) {
         class_9801 built = buffer.method_60794();
         if (built != null) {
            texLayer(tex(built.method_60822().comp_752(), additive, depthTest), texture).method_60895(built);
         }
      }
   }

   public static void drawColorLines(class_287 buffer, RenderPipeline pipeline, float lineWidth) {
      if (buffer != null) {
         class_9801 built = buffer.method_60794();
         if (built != null) {
            float previousWidth = GL11.glGetFloat(2849);
            GL11.glLineWidth(1.0F);
            colorLayer(pipeline).method_60895(built);
            GL11.glLineWidth(previousWidth);
         }
      }
   }

   public static void drawTextured(class_287 buffer, RenderPipeline pipeline, class_2960 texture) {
      if (buffer != null) {
         class_9801 built = buffer.method_60794();
         if (built != null) {
            texLayer(pipeline, texture).method_60895(built);
         }
      }
   }
}
