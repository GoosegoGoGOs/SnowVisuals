package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.WorldOcclusion;
import java.util.Comparator;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;

public class ArmorDurabilityTag extends Module {
   private static final class_1304[] ARMOR_ORDER = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
   private static final int TEXT_COLOR = -1;
   private static final int SHADOW_COLOR = -1342177280;
   private final NumberSetting scale = new NumberSetting("Scale", 1.0, 0.6, 1.8, 0.05);
   private final NumberSetting height = new NumberSetting("Height", 0.55, 0.2, 1.4, 0.05);
   private final NumberSetting range = new NumberSetting("Range", 8.0, 3.0, 16.0, 0.5);
   private class_1657 lockedTarget;

   public ArmorDurabilityTag() {
      super("ArmorDurability", "Shows armor durability above the current target", Category.VISUALS);
      this.addSettings(this.scale, this.height, this.range);
   }

   @Override
   public void onDisable() {
      this.lockedTarget = null;
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1772 != null) {
         float tickDelta = context.tickCounter().method_60637(true);
         class_1657 target = this.resolveTarget();
         if (target != null && target.method_5805()) {
            String[] values = this.armorDurability(target);
            if (values != null) {
               class_243 cameraPos = context.camera().method_71156();
               if (WorldOcclusion.isEntityVisible(target, cameraPos, tickDelta)) {
                  class_243 targetPos = target.method_30950(tickDelta);
                  class_243 renderPos = targetPos.method_1031(0.0, target.method_17682() + this.height.getValue(), 0.0);
                  double x = renderPos.field_1352 - cameraPos.field_1352;
                  double y = renderPos.field_1351 - cameraPos.field_1351;
                  double z = renderPos.field_1350 - cameraPos.field_1350;
                  class_4587 matrices = context.matrixStack();
                  matrices.method_22903();

                  try {
                     matrices.method_22904(x, y, z);
                     matrices.method_22907(context.camera().method_23767());
                     float distance = (float)this.mc.field_1724.method_73189().method_1022(targetPos);
                     float textScale = 0.018F * this.scale.getFloatValue() * Math.max(0.75F, distance / 6.0F);
                     matrices.method_22905(-textScale, -textScale, textScale);
                     this.drawDurabilityRow(matrices, context.consumers(), values);
                  } finally {
                     matrices.method_22909();
                  }
               }
            }
         }
      }
   }

   private class_1657 resolveTarget() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_1297 class_12972 = this.mc.field_1692;
         class_1657 pointed;
         if (class_12972 instanceof class_1657 && this.isValidTarget(pointed = (class_1657)class_12972)) {
            this.lockedTarget = pointed;
            return pointed;
         }

         class_1297 var4 = this.mc.field_1724.method_6052();
         class_1657 attacked;
         if (var4 instanceof class_1657 && this.isValidTarget(attacked = (class_1657)var4)) {
            this.lockedTarget = attacked;
            return attacked;
         }

         if (this.lockedTarget != null && this.isValidTarget(this.lockedTarget)) {
            return this.lockedTarget;
         }

         this.lockedTarget = this.mc
            .field_1687
            .method_8390(class_1657.class, this.mc.field_1724.method_5829().method_1014(this.range.getValue()), this::isValidTarget)
            .stream()
            .min(Comparator.comparingDouble(player -> player.method_5858(this.mc.field_1724)))
            .orElse(null);
         return this.lockedTarget;
      } else {
         return null;
      }
   }

   private boolean isValidTarget(class_1657 player) {
      if (player != null && player != this.mc.field_1724 && player.method_5805() && !player.method_5767()) {
         return this.mc.field_1724 == null ? false : player.method_5858(this.mc.field_1724) <= this.range.getValue() * this.range.getValue();
      } else {
         return false;
      }
   }

   private String[] armorDurability(class_1657 player) {
      String[] values = new String[ARMOR_ORDER.length];
      boolean hasArmor = false;

      for (int i = 0; i < ARMOR_ORDER.length; i++) {
         class_1799 stack = player.method_6118(ARMOR_ORDER[i]);
         if (stack != null && !stack.method_7960() && stack.method_7963()) {
            hasArmor = true;
            values[i] = Integer.toString(Math.max(0, stack.method_7936() - stack.method_7919()));
         } else {
            values[i] = "0";
         }
      }

      return hasArmor ? values : null;
   }

   private void drawDurabilityRow(class_4587 matrices, class_4597 consumers, String[] values) {
      if (FontManager.customFontRenderer != null) {
         this.drawCustomFontRow(matrices, values);
      } else if (consumers != null) {
         class_327 renderer = this.mc.field_1772;
         Matrix4f matrix = matrices.method_23760().method_23761();
         int gap = 10;
         int totalWidth = -gap;

         for (String value : values) {
            totalWidth += renderer.method_1727(value) + gap;
         }

         float x = -totalWidth / 2.0F;

         for (String value : values) {
            renderer.method_27521(value, x + 1.0F, 1.0F, -1342177280, false, matrix, consumers, class_6415.field_33993, 0, 15728880);
            renderer.method_27521(value, x, 0.0F, -1, false, matrix, consumers, class_6415.field_33993, 0, 15728880);
            x += renderer.method_1727(value) + gap;
         }
      }
   }

   private void drawCustomFontRow(class_4587 matrices, String[] values) {
      int gap = 10;
      int totalWidth = -gap;

      for (String value : values) {
         totalWidth += FontManager.getWidth(value) + gap;
      }

      float x = -totalWidth / 2.0F;

      for (String value : values) {
         FontManager.customFontRenderer.drawString(matrices, value, x + 1.0F, 1.0F, -1342177280, false);
         FontManager.customFontRenderer.drawString(matrices, value, x, 0.0F, -1, false);
         x += FontManager.getWidth(value) + gap;
      }
   }
}
