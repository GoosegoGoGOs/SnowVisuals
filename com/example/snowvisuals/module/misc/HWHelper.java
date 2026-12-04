package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.util.Locale;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import org.joml.Matrix4f;

public final class HWHelper extends Module {
   static final class_2960 ETERNITY_MODEL = class_2960.method_60655("talismanvisuals", "eternity");
   static final class_2960 STINGER_MODEL = class_2960.method_60655("talismanvisuals", "stinger");
   static final class_2960 INFINITY_MODEL = class_2960.method_60655("talismanvisuals", "infinity");
   public static HWHelper INSTANCE;
   public final BooleanSetting drawRadius = new BooleanSetting("Рисовать радиус", false);
   public final BooleanSetting highlightTalismans = new BooleanSetting("Подсвечивать талисманы", true);

   public HWHelper() {
      super("HW Helper", "Помощник для сервера HolyWorld", Category.MISC);
      INSTANCE = this;
      this.addSettings(this.highlightTalismans, this.drawRadius);
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.drawRadius.getValue() && this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_1792 mainItem = this.mc.field_1724.method_6047().method_7909();
         class_1792 offItem = this.mc.field_1724.method_6079().method_7909();
         Object activeItem = this.radiusFor(mainItem) != null ? mainItem : (this.radiusFor(offItem) != null ? offItem : null);
         HWHelper$RadiusBox radius = this.radiusFor((class_1792)activeItem);
         if (radius != null) {
            this.drawRadiusBox(context, radius);
         }
      }
   }

   HWHelper$RadiusBox radiusFor(class_1792 item) {
      if (item == class_1802.field_8137) {
         return new HWHelper$RadiusBox(-30.0F, 30.0F, -2.0F, 30.0F, -30.0F, 30.0F);
      } else if (item == class_1802.field_8662) {
         return new HWHelper$RadiusBox(-4.0F, 4.0F, -2.0F, 3.0F, -4.0F, 4.0F);
      } else {
         return item == class_1802.field_8882 ? new HWHelper$RadiusBox(-2.0F, 3.0F, 0.0F, 4.0F, -2.0F, 3.0F) : null;
      }
   }

   void drawRadiusBox(WorldRenderContext context, HWHelper$RadiusBox radius) {
      class_4587 matrices = context.matrixStack();
      class_243 cameraPos = context.camera().method_71156();
      int blockX = class_3532.method_15357(this.mc.field_1724.method_23317());
      int blockZ;
      int blockY;
      boolean danger = this.isPlayerInside(
         blockX,
         blockY = class_3532.method_15357(this.mc.field_1724.method_23318()),
         blockZ = class_3532.method_15357(this.mc.field_1724.method_23321()),
         radius
      );
      float red = danger ? 0.0F : 1.0F;
      float green = danger ? 0.8F : 0.0F;
      float blue = 0.0F;
      float fillAlpha = 0.11764707F;
      matrices.method_22903();

      try {
         matrices.method_22904(blockX - cameraPos.field_1352, blockY - cameraPos.field_1351, blockZ - cameraPos.field_1350);
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_289 tessellator = class_289.method_1348();
         class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
         addFace(
            buffer,
            matrix,
            radius.minX,
            radius.minY,
            radius.minZ,
            radius.minX,
            radius.minY,
            radius.maxZ,
            radius.maxX,
            radius.minY,
            radius.maxZ,
            radius.maxX,
            radius.minY,
            radius.minZ,
            red,
            green,
            blue,
            fillAlpha
         );
         addFace(
            buffer,
            matrix,
            radius.minX,
            radius.maxY,
            radius.minZ,
            radius.maxX,
            radius.maxY,
            radius.minZ,
            radius.maxX,
            radius.maxY,
            radius.maxZ,
            radius.minX,
            radius.maxY,
            radius.maxZ,
            red,
            green,
            blue,
            fillAlpha
         );
         addFace(
            buffer,
            matrix,
            radius.minX,
            radius.minY,
            radius.minZ,
            radius.minX,
            radius.maxY,
            radius.minZ,
            radius.minX,
            radius.maxY,
            radius.maxZ,
            radius.minX,
            radius.minY,
            radius.maxZ,
            red,
            green,
            blue,
            fillAlpha
         );
         addFace(
            buffer,
            matrix,
            radius.maxX,
            radius.minY,
            radius.minZ,
            radius.maxX,
            radius.minY,
            radius.maxZ,
            radius.maxX,
            radius.maxY,
            radius.maxZ,
            radius.maxX,
            radius.maxY,
            radius.minZ,
            red,
            green,
            blue,
            fillAlpha
         );
         addFace(
            buffer,
            matrix,
            radius.minX,
            radius.minY,
            radius.minZ,
            radius.maxX,
            radius.minY,
            radius.minZ,
            radius.maxX,
            radius.maxY,
            radius.minZ,
            radius.minX,
            radius.maxY,
            radius.minZ,
            red,
            green,
            blue,
            fillAlpha
         );
         addFace(
            buffer,
            matrix,
            radius.minX,
            radius.minY,
            radius.maxZ,
            radius.minX,
            radius.maxY,
            radius.maxZ,
            radius.maxX,
            radius.maxY,
            radius.maxZ,
            radius.maxX,
            radius.minY,
            radius.maxZ,
            red,
            green,
            blue,
            fillAlpha
         );
         AuraRender.drawColor(buffer, AuraRender.POS_COLOR_QUADS_NODEPTH);
         buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
         addBoxEdges(buffer, matrix, radius, red, green, blue);
         AuraRender.drawColorLines(buffer, AuraRender.POS_COLOR_LINES_NODEPTH, 2.0F);
      } finally {
         matrices.method_22909();
      }
   }

   boolean isPlayerInside(int blockX, int blockY, int blockZ, HWHelper$RadiusBox radius) {
      for (class_1657 player : this.mc.field_1687.method_18456()) {
         if (player != this.mc.field_1724) {
            double x = player.method_23317() - blockX;
            double y = player.method_23318() - blockY;
            double z = player.method_23321() - blockZ;
            if (x >= radius.minX && x <= radius.maxX && y >= radius.minY && y <= radius.maxY && z >= radius.minZ && z <= radius.maxZ) {
               return true;
            }
         }
      }

      return false;
   }

   static void addFace(
      class_287 buffer,
      Matrix4f matrix,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      vertex(buffer, matrix, x1, y1, z1, red, green, blue, alpha);
      vertex(buffer, matrix, x2, y2, z2, red, green, blue, alpha);
      vertex(buffer, matrix, x3, y3, z3, red, green, blue, alpha);
      vertex(buffer, matrix, x4, y4, z4, red, green, blue, alpha);
   }

   static void addBoxEdges(class_287 buffer, Matrix4f matrix, HWHelper$RadiusBox box, float red, float green, float blue) {
      edge(buffer, matrix, box.minX, box.minY, box.minZ, box.maxX, box.minY, box.minZ, red, green, blue);
      edge(buffer, matrix, box.maxX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ, red, green, blue);
      edge(buffer, matrix, box.maxX, box.minY, box.maxZ, box.minX, box.minY, box.maxZ, red, green, blue);
      edge(buffer, matrix, box.minX, box.minY, box.maxZ, box.minX, box.minY, box.minZ, red, green, blue);
      edge(buffer, matrix, box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.minZ, red, green, blue);
      edge(buffer, matrix, box.maxX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ, red, green, blue);
      edge(buffer, matrix, box.maxX, box.maxY, box.maxZ, box.minX, box.maxY, box.maxZ, red, green, blue);
      edge(buffer, matrix, box.minX, box.maxY, box.maxZ, box.minX, box.maxY, box.minZ, red, green, blue);
      edge(buffer, matrix, box.minX, box.minY, box.minZ, box.minX, box.maxY, box.minZ, red, green, blue);
      edge(buffer, matrix, box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ, red, green, blue);
      edge(buffer, matrix, box.maxX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ, red, green, blue);
      edge(buffer, matrix, box.minX, box.minY, box.maxZ, box.minX, box.maxY, box.maxZ, red, green, blue);
   }

   static void edge(class_287 buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float red, float green, float blue) {
      vertex(buffer, matrix, x1, y1, z1, red, green, blue, 1.0F);
      vertex(buffer, matrix, x2, y2, z2, red, green, blue, 1.0F);
   }

   static void vertex(class_287 buffer, Matrix4f matrix, float x, float y, float z, float red, float green, float blue, float alpha) {
      buffer.method_22918(matrix, x, y, z).method_22915(red, green, blue, alpha);
   }

   public class_1799 applyTalismanVisual(class_1799 stack) {
      if (this.isEnabled() && this.highlightTalismans.getValue() && stack != null && stack.method_31574(class_1802.field_8288)) {
         class_2960 currentModel = (class_2960)stack.method_58694(class_9334.field_54199);
         if (isTalismanModel(currentModel)) {
            return stack;
         }

         class_9279 customData = (class_9279)stack.method_58694(class_9334.field_49628);
         if (customData == null) {
            return stack;
         }

         class_2487 nbt = customData.method_57461();
         class_2487 sphereEffect = nbt.method_68568("sphereEffect");
         String name = sphereEffect.method_68564("name", "");
         String rank = sphereEffect.method_68564("rank", "");
         class_2960 model = detectModel(rank, name, nbt.method_68568("itemServiceId").method_68564("name", ""), nbt.toString());
         if (model == null) {
            return stack;
         }

         class_1799 visual = stack.method_7972();
         visual.method_57379(class_9334.field_54199, model);
         return visual;
      } else {
         return stack;
      }
   }

   static boolean isTalismanModel(class_2960 model) {
      return ETERNITY_MODEL.equals(model) || STINGER_MODEL.equals(model) || INFINITY_MODEL.equals(model);
   }

   static class_2960 detectModel(String rank, String name, String serviceId, String rawData) {
      if (equalsIgnoreCase(name, "Infinity") || endsWithIgnoreCase(serviceId, "_infinity")) {
         return INFINITY_MODEL;
      } else if (equalsIgnoreCase(name, "Stinger") || endsWithIgnoreCase(serviceId, "_stinger")) {
         return STINGER_MODEL;
      } else if (equalsIgnoreCase(name, "Eternity") || endsWithIgnoreCase(serviceId, "_eternity")) {
         return ETERNITY_MODEL;
      } else if (equalsIgnoreCase(rank, "STINGER")) {
         return STINGER_MODEL;
      } else if (equalsIgnoreCase(rank, "ETERNITY") && !equalsIgnoreCase(name, "Infinity") && !endsWithIgnoreCase(serviceId, "_infinity")) {
         return ETERNITY_MODEL;
      } else {
         String searchable = rawData == null ? "" : rawData.toLowerCase(Locale.ROOT);
         if (searchable.contains("infinity")) {
            return INFINITY_MODEL;
         } else if (searchable.contains("stinger")) {
            return STINGER_MODEL;
         } else {
            return searchable.contains("eternity") ? ETERNITY_MODEL : null;
         }
      }
   }

   static boolean equalsIgnoreCase(String value, String expected) {
      return value != null && expected.equalsIgnoreCase(value);
   }

   static boolean endsWithIgnoreCase(String value, String suffix) {
      return value != null && value.toLowerCase(Locale.ROOT).endsWith(suffix);
   }
}
