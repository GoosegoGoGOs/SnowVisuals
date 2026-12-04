package com.example.snowvisuals.cosmetics;

import java.util.Map;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_591;

public final class CosmeticFeatureRenderer extends class_3887<class_10055, class_591> {
   public CosmeticFeatureRenderer(class_3883<class_10055, class_591> context) {
      super(context);
   }

   public void render(class_4587 matrices, class_11659 queue, int light, class_10055 state, float relativeHeadYaw, float headPitch) {
      if (state != null && !state.field_53333) {
         class_310 client = class_310.method_1551();
         if (client.field_1687 != null) {
            class_1297 entity = client.field_1687.method_8469(state.field_53528);
            class_1657 player;
            if (entity instanceof class_1657 && (player = (class_1657)entity).method_5805()) {
               CosmeticsManager manager = CosmeticsManager.INSTANCE;
               Map equipped = manager.resolvePlayerCosmetics(player);
               if (!equipped.isEmpty()) {
                  float animationTime = state.field_53328 * 0.05F;
                  CosmeticItem hat = (CosmeticItem)equipped.get("hats");
                  if (hat != null) {
                     matrices.method_22903();
                     ((class_591)this.method_17165()).method_63512().method_22703(matrices);
                     ((class_591)this.method_17165()).field_3398.method_22703(matrices);
                     matrices.method_22905(-1.0F, -1.0F, 1.0F);
                     manager.renderFeatureItem(matrices, queue, hat, "hats", animationTime, light);
                     matrices.method_22909();
                  }

                  CosmeticItem wings = (CosmeticItem)equipped.get("wings");
                  CosmeticItem back = (CosmeticItem)equipped.get("back");
                  if (wings != null || back != null) {
                     matrices.method_22903();
                     ((class_591)this.method_17165()).method_63512().method_22703(matrices);
                     ((class_591)this.method_17165()).field_3391.method_22703(matrices);
                     matrices.method_22905(-1.0F, -1.0F, 1.0F);
                     if (wings != null) {
                        matrices.method_22903();
                        manager.renderFeatureItem(matrices, queue, wings, "wings", animationTime, light);
                        matrices.method_22909();
                     }

                     if (back != null) {
                        matrices.method_22903();
                        manager.renderFeatureItem(matrices, queue, back, "back", animationTime, light);
                        matrices.method_22909();
                     }

                     matrices.method_22909();
                  }
               }
            }
         }
      }
   }
}
