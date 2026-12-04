package com.example.snowvisuals.client.gui.hud;

import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.client.gui.render.TextRender;
import java.util.Comparator;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_490;
import net.minecraft.class_742;
import net.minecraft.class_7532;

public final class Target implements HudElement {
   public static final Target INSTANCE = new Target();
   private static final float X = 863.0F;
   private static final float Y = 755.0F;
   private static final float HEIGHT = 52.0F;
   private static final float HEAD_X = 10.0F;
   private static final float HEAD_Y = 10.0F;
   private static final float HEAD_SIZE = 32.0F;
   private static final float HEAD_RADIUS = 6.0F;
   private static final int SKIN_FACE_SIZE = 8;
   private static final float SEPARATOR_Y = 18.0F;
   private static final float SEPARATOR_HEIGHT = 16.0F;
   private static final float HEAD_SEPARATOR_X = 48.0F;
   private static final float CONTENT_X = 58.0F;
   private static final float NAME_BASELINE = 23.595F;
   private static final float ARMOR_Y = 29.0F;
   private static final float ARMOR_SIZE = 13.0F;
   private static final float ARMOR_STEP = 16.0F;
   private static final float CONTENT_GAP = 12.0F;
   private static final float BAR_GAP = 10.0F;
   private static final float HEALTH_TEXT_GAP = 10.0F;
   private static final float RIGHT_PAD = 14.0F;
   private static final float HEALTH_BAR_Y = 12.0F;
   private static final float HEALTH_BAR_WIDTH = 3.5F;
   private static final float HEALTH_BAR_HEIGHT = 28.0F;
   private static final float HEALTH_BASELINE = 31.083F;
   private static final float MIN_BAR_HEIGHT = 0.5F;
   private static final class_1304[] ARMOR_SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
   private static class_1657 currentTarget;
   private static int lastResolveAge = Integer.MIN_VALUE;
   private static class_1657 lastResolvedTarget;

   private Target() {
   }

   @Override
   public String id() {
      return "target";
   }

   @Override
   public float x() {
      return 863.0F;
   }

   @Override
   public float y() {
      return 755.0F;
   }

   @Override
   public float width() {
      class_1309 subject = subject();
      return barX(subject) - 863.0F + 3.5F + 10.0F + TextRender.width(healthText(subject), 13.224F) + 14.0F;
   }

   @Override
   public float height() {
      return 52.0F;
   }

   @Override
   public boolean hasContent() {
      return resolveTarget() != null;
   }

   @Override
   public void render(class_332 context, Hud hud) {
      class_1309 subject = subject();
      String health = healthText(subject);
      float separatorX = separatorX(subject);
      float barX = barX(subject);
      float textX = barX + 3.5F + 10.0F;
      float panelWidth = textX - 863.0F + TextRender.width(health, 13.224F) + 14.0F;
      hud.panel(context, 863.0F, 755.0F, panelWidth, 52.0F, 10.0F);
      RoundedRenderer.drawRoundedRect(context, 873.0F, 765.0F, 32.0F, 32.0F, 6.0F, Hud.animatedColor(452984831));
      if (subject instanceof class_742 playerSubject) {
         context.method_51448().pushMatrix();
         context.method_51448().translate(873.0F, 765.0F);
         context.method_51448().scale(4.0F, 4.0F);
         class_7532.method_44443(context, playerSubject.method_52814(), 0, 0, 8, Hud.animatedColor(-1));
         context.method_51448().popMatrix();
      } else if (subject != null) {
         try {
            int x1 = 873;
            int y1 = 765;
            int x2 = 905;
            int y2 = 797;
            class_490.method_2486(context, x1, y1, x2, y2, 14, 0.0625F, 0.0F, 0.0F, subject);
         } catch (Exception var14) {
         }
      }

      Hud.separator(context, 911.0F, 773.0F, 16.0F, 452984831);
      TextRender.draw(context, name(subject), 921.0F, 778.595F, 14.241F, Hud.animatedColor(-2434342));

      for (int index = 0; index < ARMOR_SLOTS.length; index++) {
         class_1799 stack = subject != null ? subject.method_6118(ARMOR_SLOTS[index]) : class_1799.field_8037;
         Hud.item(context, stack, 921.0F + index * 16.0F, 784.0F, 13.0F);
      }

      Hud.separator(context, separatorX, 773.0F, 16.0F, 452984831);
      float barHeight = 28.0F * healthRatio(subject);
      if (barHeight >= 0.5F) {
         float radius = Math.min(3.5F, barHeight) / 2.0F;
         RoundedRenderer.drawRoundedRect(context, barX, 795.0F - barHeight, 3.5F, barHeight, radius, Hud.animatedColor(Hud.accent()));
      }

      TextRender.draw(context, health, textX, 786.083F, 13.224F, Hud.animatedColor(Hud.accent()));
   }

   private static float separatorX(class_1309 subject) {
      float armor = (ARMOR_SLOTS.length - 1) * 16.0F + 13.0F;
      float content = Math.max(TextRender.width(name(subject), 14.241F), armor);
      return 921.0F + content + 12.0F;
   }

   private static float barX(class_1309 subject) {
      return separatorX(subject) + 2.0F + 10.0F;
   }

   private static String name(class_1309 subject) {
      return subject == null ? "" : subject.method_5477().getString();
   }

   private static String healthText(class_1309 subject) {
      return String.valueOf(Math.round(subject == null ? 0.0F : subject.method_6032()));
   }

   private static float healthRatio(class_1309 subject) {
      return subject == null ? 0.0F : class_3532.method_15363(subject.method_6032() / Math.max(subject.method_6063(), 1.0F), 0.0F, 1.0F);
   }

   private static class_1309 subject() {
      class_1309 target = resolveTarget();
      return (class_1309)(target != null ? target : class_310.method_1551().field_1724);
   }

   private static class_1657 resolveTarget() {
      class_310 client = class_310.method_1551();
      if (client.field_1724 == null || client.field_1687 == null) {
         currentTarget = null;
         lastResolvedTarget = null;
         lastResolveAge = Integer.MIN_VALUE;
         return null;
      }

      if (lastResolveAge == client.field_1724.field_6012) {
         return lastResolvedTarget;
      }

      lastResolveAge = client.field_1724.field_6012;
      class_1657 pointed = null;
      if (client.field_1692 instanceof class_1657 player) {
         pointed = player;
      } else if (client.field_1765 instanceof class_3966 hit && hit.method_17782() instanceof class_1657 player) {
         pointed = player;
      }

      if (isValidTarget(pointed) && client.field_1724.method_5739(pointed) <= 4.0F) {
         currentTarget = pointed;
         lastResolvedTarget = pointed;
         return pointed;
      }

      if (isValidTarget(currentTarget) && client.field_1724.method_5739(currentTarget) <= 10.0F) {
         return lastResolvedTarget = currentTarget;
      }

      currentTarget = client.field_1687
         .method_18456()
         .stream()
         .filter(Target::isValidTarget)
         .filter(playerx -> client.field_1724.method_5739(playerx) <= 4.0F)
         .min(Comparator.comparingDouble(playerx -> playerx.method_5858(client.field_1724)))
         .orElse(null);
      return lastResolvedTarget = currentTarget;
   }

   private static boolean isValidTarget(class_1657 player) {
      class_310 client = class_310.method_1551();
      return player != null && player != client.field_1724 && player.method_5805() && !player.method_5767();
   }
}
