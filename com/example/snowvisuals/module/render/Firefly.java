package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.color.ColorUtil;
import com.example.snowvisuals.util.render.GlowRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;

public class Firefly extends Module {
   static final double DEFAULT_FLIGHT_SMOOTHNESS = 0.285;
   final NumberSetting count = new NumberSetting("Количество", 20.0, 10.0, 50.0, 1.0);
   final NumberSetting speed = new NumberSetting("Плавность полета", 0.05, 0.01, 0.3, 0.01);
   final NumberSetting orbitSpeed = new NumberSetting("Скор. вращения", 1.0, 0.1, 5.0, 0.1);
   final NumberSetting size = new NumberSetting("Размер", 0.05, 0.01, 0.15, 0.01);
   final BooleanSetting shaderGlow = new BooleanSetting("Свечение", false);
   final BooleanSetting customColor = new BooleanSetting("Свой цвет", false);
   final ColorSetting color = new ColorSetting("Цвет", new Color(255, 200, 50), () -> this.customColor.getValue());
   final List<Firefly$Particle> particles = new ArrayList<>();
   public final Random random = new Random();
   class_1297 currentTarget = null;
   long startFlyOutTime = 0L;
   long startReturnTime = 0L;
   static final long TIMEOUT = 15000L;

   public Firefly() {
      super("Firefly", "Красивые светлячки при ударе", Category.VISUALS);
      this.addSettings(this.count, this.orbitSpeed, this.size, this.shaderGlow, this.customColor, this.color);
   }

   public void onAttack(class_1297 target) {
      if (this.isEnabled() && target != null) {
         long now = System.currentTimeMillis();
         if (this.currentTarget != target) {
            this.currentTarget = target;
            this.startFlyOutTime = now;
         }

         this.startReturnTime = now + 15000L;
      }
   }

   @Override
   public void onDisable() {
      this.particles.clear();
      this.currentTarget = null;
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.isEnabled() && this.mc.field_1724 != null) {
         long now = System.currentTimeMillis();
         boolean shouldReturn = false;
         if (this.currentTarget != null) {
            if (!this.currentTarget.method_5805() || this.mc.field_1724.method_5739(this.currentTarget) > 20.0F) {
               if (this.startReturnTime > now) {
                  this.startReturnTime = now;
               }

               shouldReturn = true;
            }
         } else {
            shouldReturn = true;
         }

         if (now > this.startReturnTime) {
            shouldReturn = true;
         }

         if (this.currentTarget != null) {
            class_1297 class_12972 = this.currentTarget;
            class_1309 living;
            if (this.currentTarget instanceof class_1309 && (living = (class_1309)class_12972).method_5767()) {
               this.currentTarget = null;
               shouldReturn = true;
            }
         }

         if (shouldReturn && this.currentTarget != null && now > this.startReturnTime + this.particles.size() * 100) {
            this.currentTarget = null;
         }

         int targetCount = Math.min(this.count.getValue().intValue(), 40);

         while (this.particles.size() < targetCount) {
            this.particles.add(new Firefly$Particle(this));
         }

         while (this.particles.size() > targetCount) {
            this.particles.remove(0);
         }

         for (int i = 0; i < this.particles.size(); i++) {
            Firefly$Particle p = this.particles.get(i);
            long delay = i * 50L;
            boolean isFlyingToTarget = false;
            if (this.currentTarget != null && !shouldReturn) {
               if (now > this.startFlyOutTime + delay) {
                  isFlyingToTarget = true;
               }
            } else if (this.currentTarget != null && shouldReturn && now < this.startReturnTime + delay) {
               isFlyingToTarget = true;
            }

            double targetSizeVal;
            double targetRadius;
            class_1297 destEntity;
            if (isFlyingToTarget) {
               destEntity = this.currentTarget;
               targetRadius = destEntity.method_17681() + 0.5;
               targetSizeVal = this.size.getValue().floatValue();
            } else {
               destEntity = this.mc.field_1724;
               targetRadius = 0.1;
               targetSizeVal = 0.0;
            }

            double yOffset = destEntity == this.mc.field_1724 ? destEntity.method_17682() * 0.7 : destEntity.method_17682() * 0.5;
            class_243 center = destEntity.method_73189().method_1031(0.0, yOffset, 0.0);
            p.update(center, 0.285, this.orbitSpeed.getValue(), targetRadius, targetSizeVal);
         }
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.isEnabled() && !this.particles.isEmpty()) {
         class_4587 matrices = context.matrixStack();
         class_243 camera = context.camera().method_71156();
         int col = this.getActiveColor();
         float tickDelta = this.mc.method_61966().method_60637(true);

         for (Firefly$Particle p : this.particles) {
            double dz;
            double dy;
            double dx;
            if (!(p.currentSize < 0.005F)
               && !(
                  (dx = class_3532.method_16436(tickDelta, p.prevX, p.x) - camera.field_1352) * dx
                        + (dy = class_3532.method_16436(tickDelta, p.prevY, p.y) - camera.field_1351) * dy
                        + (dz = class_3532.method_16436(tickDelta, p.prevZ, p.z) - camera.field_1350) * dz
                     > 4096.0
               )) {
               matrices.method_22903();

               try {
                  matrices.method_22904(dx, dy, dz);
                  matrices.method_22907(context.camera().method_23767());
                  float pr = (float)p.currentSize;
                  GlowRenderer.drawGlowingCircle(matrices, pr, col);
                  if (this.shaderGlow.getValue() && pr >= 0.005F) {
                     int baseA = ColorUtil.getAlpha(col);
                     int haloA = Math.max(8, (int)(baseA * 0.22F));
                     GlowRenderer.drawGlowingCircle(matrices, pr * 2.35F, ColorUtil.withAlpha(col, haloA));
                  }
               } finally {
                  matrices.method_22909();
               }
            }
         }
      }
   }

   int getActiveColor() {
      return this.customColor.getValue() ? this.color.getValue() : ThemeManager.INSTANCE.getVisualModulesColor();
   }

   static class_310 access$000(Firefly x0) {
      return x0.mc;
   }

   static class_310 access$100(Firefly x0) {
      return x0.mc;
   }

   static class_310 access$200(Firefly x0) {
      return x0.mc;
   }

   static class_310 access$300(Firefly x0) {
      return x0.mc;
   }
}
