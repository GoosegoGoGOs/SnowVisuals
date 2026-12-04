package com.example.snowvisuals.module.render;

import com.example.snowvisuals.client.gui.render.TextRender;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_332;
import net.minecraft.class_4081;
import net.minecraft.class_6880;

public class EffectRemind extends Module {
   public static final NumberSetting triggerTime = new NumberSetting("Время до окончания (старт)", 5.0, 1.0, 60.0, 0.5);
   public static final NumberSetting displayDuration = new NumberSetting("Длительность показа", 5.0, 1.0, 30.0, 0.5);
   public static final NumberSetting offsetY = new NumberSetting("Смещение Y", 20.0, 0.0, 80.0, 1.0);
   public static final NumberSetting iconSize = new NumberSetting("Размер иконки", 13.0, 8.0, 32.0, 1.0);
   public static final NumberSetting gap = new NumberSetting("Интервал", 4.0, 0.0, 16.0, 1.0);
   public static final BooleanSetting showTimer = new BooleanSetting("Отображать время", true);
   public static final BooleanSetting pulse = new BooleanSetting("Пульсация", true);
   public static final BooleanSetting onlyBeneficial = new BooleanSetting("Только баффы", false);
   final Map<class_6880<class_1291>, Long> triggeredAt = new HashMap<>();

   public EffectRemind() {
      super("EffectRemind", "Отображает под прицелом эффекты, которые скоро закончатся", Category.VISUALS);
      this.setEnabledSilently(true);
   }

   @Override
   public void onHudRender(class_332 context) {
      if (this.mc.field_1724 != null && !this.mc.field_1690.field_1842) {
         Collection<class_1293> activeEffects = this.mc.field_1724.method_6026();
         if (activeEffects != null && !activeEffects.isEmpty()) {
            long now = System.currentTimeMillis();
            float triggerSec = triggerTime.getValue().floatValue();
            float maxDisplaySec = displayDuration.getValue().floatValue();
            ArrayList<EffectRemind$ExpiringEntry> toRender = new ArrayList<>();
            HashSet<class_6880> currentTypes = new HashSet<>();

            for (class_1293 instance : activeEffects) {
               if (!instance.method_48559()) {
                  class_6880 type = instance.method_5579();
                  currentTypes.add(type);
                  if (!onlyBeneficial.getValue() || ((class_1291)type.comp_349()).method_18792() == class_4081.field_18271) {
                     float remainingSeconds = instance.method_5584() / 20.0F;
                     if (remainingSeconds <= triggerSec && remainingSeconds > 0.0F) {
                        Long firstTrigger = this.triggeredAt.putIfAbsent(type, now);
                        long l = firstTrigger != null ? firstTrigger : now;
                        long startTime = l;
                        float elapsedSec = (float)(now - startTime) / 1000.0F;
                        if (elapsedSec <= maxDisplaySec) {
                           toRender.add(new EffectRemind$ExpiringEntry(instance, remainingSeconds));
                        }
                     } else {
                        this.triggeredAt.remove(type);
                     }
                  }
               }
            }

            this.triggeredAt.keySet().removeIf(t -> !currentTypes.contains(t));
            if (!toRender.isEmpty()) {
               float size = iconSize.getValue().floatValue();
               float spacing = gap.getValue().floatValue();
               int count = toRender.size();
               float totalWidth = count * size + (count - 1) * spacing;
               float screenW = context.method_51421();
               float screenH = context.method_51443();
               float startX = (screenW - totalWidth) / 2.0F;
               float startY = screenH / 2.0F + offsetY.getValue().floatValue();
               float pulseFactor = 1.0F;
               if (pulse.getValue()) {
                  pulseFactor = 1.0F + (float)Math.sin(now / 120.0) * 0.1F;
               }

               for (int i = 0; i < count; i++) {
                  EffectRemind$ExpiringEntry entry = toRender.get(i);
                  float x = startX + i * (size + spacing);
                  float y = startY;
                  context.method_51448().pushMatrix();
                  if (pulseFactor != 1.0F) {
                     float cx = x + size / 2.0F;
                     float cy = y + size / 2.0F;
                     context.method_51448().translate(cx, cy);
                     context.method_51448().scale(pulseFactor, pulseFactor);
                     context.method_51448().translate(-cx, -cy);
                  }

                  com.example.snowvisuals.client.gui.hud.Hud.effect(context, entry.instance.method_5579(), x, y, size);
                  if (showTimer.getValue()) {
                     int secInt = Math.max(0, (int)Math.ceil(entry.remainingSeconds));
                     String timerStr = secInt + "s";
                     float textScale = Math.max(5.5F, size * 0.42F);
                     float tw = TextRender.width(timerStr, textScale);
                     float tx = x + (size - tw) / 2.0F;
                     float ty = y + size + textScale + 1.0F;
                     int textColor = secInt <= 2 ? -48060 : -1;
                     TextRender.draw(context, timerStr, tx, ty, textScale, textColor);
                  }

                  context.method_51448().popMatrix();
               }
            }
         } else {
            this.triggeredAt.clear();
         }
      }
   }
}
