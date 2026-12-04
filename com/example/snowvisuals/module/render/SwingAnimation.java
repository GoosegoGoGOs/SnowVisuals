package com.example.snowvisuals.module.render;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import net.minecraft.class_1268;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

public class SwingAnimation extends Module {
   private static final String MODE_JELLY = "Желейка";
   public static final ModeSetting swingType = new ModeSetting(
      "Тип взмаха", "Swipe", "Swipe", "Down", "Smooth", "Smooth 2", "Power", "Feast", "Twist", "Default", "Желейка"
   );
   public static final NumberSetting hitStrength = new NumberSetting("Сила взмаха", 1.0, 0.5, 2.0, 0.1);
   public static final NumberSetting swingSpeed = new NumberSetting("Длительность взмаха", 0.8, 0.5, 1.5, 0.1);
   public static final BooleanSetting onlySwing = new BooleanSetting("Только при взмахе", false);

   public SwingAnimation() {
      super("SwingAnimation", "Анимации удара", Category.VISUALS);
      this.addSettings(swingType, hitStrength, swingSpeed, onlySwing);
   }

   public static int getSwingDurationOverride() {
      float speed = class_3532.method_15363(swingSpeed.getFloatValue(), 0.5F, 1.5F);
      return Math.max(1, Math.round(6.0F / speed));
   }

   public static void applyAnimation(class_4587 matrix, class_1268 hand, float swingProgress) {
      class_310 client = class_310.method_1551();
      if (client.field_1724 != null) {
         boolean jelly = swingType.is("Желейка");
         if (hand == class_1268.field_5808 || jelly) {
            float baseX = 0.0F;
            float baseY = 0.0F;
            float baseZ = 0.0F;
            float amplitudeScale = 1.0F;
            int i = hand == class_1268.field_5808 ? 1 : -1;
            if (onlySwing.getValue() && client.field_1724.field_6279 == 0) {
               matrix.method_46416(i * baseX, baseY, baseZ);
            } else {
               float sin1 = class_3532.method_15374(swingProgress * swingProgress * (float) Math.PI);
               float sin2 = class_3532.method_15374(class_3532.method_15355(swingProgress) * (float) Math.PI);
               float sinSmooth = class_3532.method_15374(swingProgress * (float) Math.PI) * 0.5F;
               float strength = hitStrength.getFloatValue();
               switch (swingType.getValue()) {
                  case "Twist":
                     matrix.method_46416(i * baseX, baseY + 0.16F, baseZ);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(80.0F * i));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sin2 * -90.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40718.rotationDegrees((sin1 - sin2) * 60.0F * i * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(-30.0F));
                     matrix.method_46416(0.0F, -0.1F, 0.05F);
                     break;
                  case "Swipe":
                     matrix.method_46416(baseX * i, baseY + 0.2F, baseZ);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(70.0F * i));
                     matrix.method_22907(class_7833.field_40718.rotationDegrees(-20.0F * i));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(sin2 * sin1 * -5.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sin2 * sin1 * -120.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(-70.0F));
                     break;
                  case "Default":
                     matrix.method_46416(i * baseX, baseY - sin2 * 0.5F * strength * amplitudeScale, baseZ);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(45.0F * i));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(-45.0F * i));
                     break;
                  case "Down":
                     matrix.method_46416(i * baseX, baseY + 0.2F, baseZ);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(76.0F * i));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(sin2 * -5.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40713.rotationDegrees(sin2 * -100.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sin2 * -155.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(-100.0F));
                     break;
                  case "Smooth":
                     matrix.method_46416(i * baseX, baseY + 0.1F, baseZ);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(i * (45.0F + sin1 * -20.0F * strength * amplitudeScale)));
                     matrix.method_22907(class_7833.field_40718.rotationDegrees(i * sin2 * -20.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sin2 * -80.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(i * -45.0F));
                     matrix.method_22904(0.0, -0.1, 0.0);
                     break;
                  case "Smooth 2":
                     matrix.method_46416(i * baseX, baseY + 0.1F, baseZ);
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sin2 * -80.0F * strength * amplitudeScale));
                     matrix.method_22904(0.0, -0.1, 0.0);
                     break;
                  case "Power":
                     matrix.method_46416(i * baseX, baseY + 0.2F, baseZ);
                     matrix.method_46416(-sinSmooth * sinSmooth * sin1 * i * strength * amplitudeScale, 0.0F, 0.0F);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(61.0F * i));
                     matrix.method_22907(class_7833.field_40718.rotationDegrees(sin2 * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(sin2 * sin1 * -5.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sin2 * sin1 * -30.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(-60.0F));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sinSmooth * -60.0F * strength * amplitudeScale));
                     break;
                  case "Feast":
                     matrix.method_46416(i * baseX, baseY + 0.2F, baseZ);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(30.0F * i));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(sin2 * 75.0F * i * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(sin2 * -45.0F * strength * amplitudeScale));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(30.0F * i));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(-80.0F));
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(35.0F * i));
                     break;
                  case "Желейка":
                     float jellyWave = class_3532.method_15374(swingProgress * (float) Math.PI);
                     matrix.method_46416(i * (baseX + jellyWave * 0.08F), baseY + 0.18F - sin2 * 0.1F, baseZ + sin1 * 0.08F);
                     matrix.method_22907(class_7833.field_40716.rotationDegrees(i * (66.0F + sin2 * 28.0F * strength * amplitudeScale)));
                     matrix.method_22907(class_7833.field_40718.rotationDegrees(i * ((sin1 - sin2) * 52.0F * strength * amplitudeScale + jellyWave * 12.0F)));
                     matrix.method_22907(class_7833.field_40714.rotationDegrees(-72.0F - sin2 * 64.0F * strength * amplitudeScale));
                     matrix.method_46416(0.0F, -0.12F * jellyWave, 0.0F);
               }
            }
         }
      }
   }
}
