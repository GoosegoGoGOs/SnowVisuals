package com.example.snowvisuals.module.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1657;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_630.class_593;

public class Split$Ghost {
   double x;
   double y;
   double z;
   float bodyYaw;
   float pitch;
   boolean swimming;
   boolean sneaking;
   long creationTime;
   List<Split$TransformedQuad> quads = new ArrayList<>();

   Split$Ghost(Split split, class_1657 player, class_591 model) {
      this.x = player.method_23317();
      this.y = player.method_23318();
      this.z = player.method_23321();
      this.bodyYaw = player.field_6283;
      this.pitch = player.method_36455();
      this.swimming = player.method_20232();
      this.sneaking = player.method_5715();
      this.creationTime = System.currentTimeMillis();
      this.setupModelAngles(model, player);
      class_4587 stack = new class_4587();
      this.collect(model.field_3398, stack);
      this.collect(model.field_3391, stack);
      this.collect(model.field_3401, stack);
      this.collect(model.field_27433, stack);
      this.collect(model.field_3392, stack);
      this.collect(model.field_3397, stack);
   }

   public void setupModelAngles(class_591 model, class_1657 player) {
      model.field_3398.method_41923();
      model.field_3391.method_41923();
      model.field_3401.method_41923();
      model.field_27433.method_41923();
      model.field_3392.method_41923();
      model.field_3397.method_41923();
      float limbSwing = player.field_42108.method_48569();
      float limbSwingAmount = player.field_42108.method_48566();
      model.field_3401.field_3654 = class_3532.method_15362(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
      model.field_27433.field_3654 = class_3532.method_15362(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
      model.field_3392.field_3654 = class_3532.method_15362(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
      model.field_3397.field_3654 = class_3532.method_15362(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
      model.field_3392.field_3675 = 0.0F;
      model.field_3397.field_3675 = 0.0F;
      model.field_3401.field_3675 = 0.0F;
      model.field_27433.field_3675 = 0.0F;
      float headYaw = player.method_5791() - player.field_6283;
      float headPitch = player.method_36455();
      model.field_3398.field_3675 = (float)Math.toRadians(headYaw);
      model.field_3398.field_3654 = (float)Math.toRadians(headPitch);
      if (this.sneaking) {
         model.field_3391.field_3654 = 0.5F;
         model.field_3401.field_3654 += 0.4F;
         model.field_27433.field_3654 += 0.4F;
         model.field_3398.field_3656 = 4.2F;
         model.field_3391.field_3656 = 3.2F;
         model.field_27433.field_3656 = 3.2F;
         model.field_3401.field_3656 = 3.2F;
      } else {
         model.field_3391.field_3654 = 0.0F;
         model.field_3398.field_3656 = 0.0F;
         model.field_3391.field_3656 = 0.0F;
         model.field_27433.field_3656 = 2.0F;
         model.field_3401.field_3656 = 2.0F;
      }
   }

   public void collect(class_630 part, class_4587 stack) {
      if (part.field_3665) {
         part.method_35745(stack, (entry, path, index, cuboid) -> {
            for (class_593 quad : cuboid.field_3649) {
               this.quads.add(new Split$TransformedQuad(quad, entry.method_23761()));
            }
         });
      }
   }
}
