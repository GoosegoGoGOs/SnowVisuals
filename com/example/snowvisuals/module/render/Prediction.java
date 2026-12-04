package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1667;
import net.minecraft.class_1684;
import net.minecraft.class_1685;
import net.minecraft.class_1686;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_3857;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_4587;
import net.minecraft.class_9278;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Prediction extends Module {
   final BooleanSetting enderPearl = new BooleanSetting("Эндер пёрл", true);
   final BooleanSetting arrow = new BooleanSetting("Стрела", true);
   final BooleanSetting trident = new BooleanSetting("Трезубец", true);
   final BooleanSetting potions = new BooleanSetting("Зелья", false);
   final BooleanSetting windCharge = new BooleanSetting("Заряд ветра", true);
   final BooleanSetting useCustomColor = new BooleanSetting("Свой цвет", false);
   final ColorSetting color = new ColorSetting("Цвет", new Color(0, 255, 0), () -> this.useCustomColor.getValue());
   static final int MAX_SIMULATION_TICKS = 300;

   public Prediction() {
      super("Prediction", "Рисует траекторию полёта снарядов", Category.VISUALS);
      this.addSettings(this.enderPearl, this.arrow, this.trident, this.potions, this.windCharge, this.useCustomColor, this.color);
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         for (class_1297 entity : this.mc.field_1687.method_18112()) {
            if (this.isValidEntity(entity) && this.isLocalOwner(entity) && !(entity.method_18798().method_1027() < 0.01)) {
               this.calculateAndRender(context, entity);
            }
         }

         this.renderHandPreview(context);
      }
   }

   boolean isValidEntity(class_1297 entity) {
      if (entity instanceof class_1684) {
         return this.enderPearl.getValue();
      } else if (entity instanceof class_1667) {
         return this.arrow.getValue();
      } else if (entity instanceof class_1685) {
         return this.trident.getValue();
      } else if (entity instanceof class_1686) {
         return this.potions.getValue();
      } else {
         return entity.method_5864() == class_1299.field_47243 ? this.windCharge.getValue() : false;
      }
   }

   boolean isLocalOwner(class_1297 entity) {
      class_1297 owner = null;
      if (entity instanceof class_1665 projectile) {
         owner = projectile.method_24921();
      } else if (entity instanceof class_3857 thrown) {
         owner = thrown.method_24921();
      }

      return owner == this.mc.field_1724;
   }

   void calculateAndRender(WorldRenderContext context, class_1297 entity) {
      Prediction$SimulationResult simulation = this.simulateTrajectory(
         entity.method_73189(),
         entity.method_18798(),
         entity,
         (motion, position) -> this.updateEntityMotion(entity, motion, position),
         entity instanceof class_3857
      );
      class_243 visualPos = entity.method_30950(context.tickCounter().method_60637(true));
      if (!simulation.path.isEmpty()) {
         ArrayList<class_243> connection = new ArrayList<>(2);
         connection.add(visualPos);
         connection.add(simulation.path.get(0));
         int lineColor = simulation.hitEntity ? -65536 : this.getActiveColor();
         this.renderLine(context, connection, lineColor);
         this.renderLine(context, simulation.path, lineColor);
      }

      if (simulation.hitPos != null) {
         int circleColor = simulation.hitEntity ? -65536 : this.getActiveColor();
         float radius = this.getImpactRadius(entity);
         this.renderWorldCircle(context, simulation.hitPos, radius, this.getHitNormal(simulation.hitResult), circleColor);
         if (entity instanceof class_1686) {
            this.renderWorldCircle(context, simulation.hitPos, 0.25F, this.getHitNormal(simulation.hitResult), circleColor);
         }
      }
   }

   class_243 calculateHandPreviewMotion(float tickDelta, float rollDeg, float yawOffsetDeg, float throwSpeed) {
      float pitch = this.mc.field_1724.method_5695(tickDelta);
      float yaw = this.mc.field_1724.method_5705(tickDelta) + yawOffsetDeg;
      float radPitch = pitch * (float) (Math.PI / 180.0);
      float radYaw = yaw * (float) (Math.PI / 180.0);
      float cosPitch = class_3532.method_15362(radPitch);
      class_243 aim = new class_243(
         -class_3532.method_15374(radYaw) * cosPitch,
         -class_3532.method_15374((pitch + rollDeg) * (float) (Math.PI / 180.0)),
         class_3532.method_15362(radYaw) * cosPitch
      );
      if (aim.method_1027() > 1.0E-12) {
         aim = aim.method_1029();
      }

      class_243 playerVelocity = this.mc.field_1724.method_18798();
      class_243 motion = aim.method_1021(throwSpeed);
      return motion.method_1031(playerVelocity.field_1352, this.mc.field_1724.method_24828() ? 0.0 : playerVelocity.field_1351, playerVelocity.field_1350);
   }

   void renderHandPreview(WorldRenderContext context) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         float tickDelta = context.tickCounter().method_60637(true);
         class_243 startPos = this.mc.field_1724.method_5836(tickDelta);
         class_1799 mainHand = this.mc.field_1724.method_6047();
         class_1799 offHand = this.mc.field_1724.method_6079();
         if (this.enderPearl.getValue()) {
            class_1799 pearlStack = mainHand;
            if (!mainHand.method_31574(class_1802.field_8634)) {
               pearlStack = offHand.method_31574(class_1802.field_8634) ? offHand : class_1799.field_8037;
            }

            if (!pearlStack.method_7960()) {
               class_243 motion2 = this.calculateHandPreviewMotion(tickDelta, 0.0F, 0.0F, 1.5F);
               this.renderPreviewTrajectory(context, class_1802.field_8634, startPos, motion2, 0.25F);
            }
         }

         float pull;
         class_1799 active;
         if (this.arrow.getValue()
            && this.mc.field_1724.method_6115()
            && (active = this.mc.field_1724.method_6030()).method_31574(class_1802.field_8102)
            && (pull = class_1753.method_7722(active.method_7935(this.mc.field_1724) - this.mc.field_1724.method_6014())) > 0.05F) {
            class_243 motion = this.calculateHandPreviewMotion(tickDelta, 0.0F, 0.0F, pull * 3.0F);
            this.renderPreviewTrajectory(context, class_1802.field_8107, startPos, motion, 0.25F);
         }

         if (this.arrow.getValue()) {
            class_1799 crossbowStack = mainHand;
            if (!mainHand.method_31574(class_1802.field_8399)) {
               crossbowStack = offHand.method_31574(class_1802.field_8399) ? offHand : class_1799.field_8037;
            }

            if (!crossbowStack.method_7960() && class_1764.method_7781(crossbowStack)) {
               class_9278 charged = (class_9278)crossbowStack.method_58694(class_9334.field_49649);
               boolean multishot = charged != null && charged.method_57437().size() >= 3;
               float[] fArray;
               if (multishot) {
                  float[] fArray2 = new float[]{-10.0F, 0.0F, 0.0F};
                  fArray = fArray2;
                  fArray2[2] = 10.0F;
               } else {
                  float[] fArray3 = new float[1];
                  fArray = fArray3;
                  fArray3[0] = 0.0F;
               }

               for (float yawOffset : fArray) {
                  class_243 motion3 = this.calculateHandPreviewMotion(tickDelta, 0.0F, yawOffset, 3.15F);
                  this.renderPreviewTrajectory(context, class_1802.field_8107, startPos, motion3, 0.25F);
               }
            }
         }

         if (this.trident.getValue()
            && this.mc.field_1724.method_6115()
            && (active = this.mc.field_1724.method_6030()).method_31574(class_1802.field_8547)
            && (pull = class_3532.method_15363((active.method_7935(this.mc.field_1724) - this.mc.field_1724.method_6014()) / 10.0F, 0.0F, 1.0F)) > 0.05F) {
            class_243 motion = this.calculateHandPreviewMotion(tickDelta, 0.0F, 0.0F, pull * 2.5F);
            this.renderPreviewTrajectory(context, class_1802.field_8547, startPos, motion, 0.25F);
         }

         if (this.potions.getValue()) {
            class_1799 potionStack = mainHand;
            if (!this.isThrowablePotion(mainHand)) {
               potionStack = this.isThrowablePotion(offHand) ? offHand : class_1799.field_8037;
            }

            if (!potionStack.method_7960()) {
               class_243 motion4 = this.calculateHandPreviewMotion(tickDelta, -20.0F, 0.0F, 0.5F);
               this.renderPreviewTrajectory(context, potionStack.method_7909(), startPos.method_1031(0.0, -0.1, 0.0), motion4, 2.8F);
            }
         }

         if (this.windCharge.getValue()) {
            class_1799 windStack = mainHand;
            if (!mainHand.method_31574(class_1802.field_49098)) {
               windStack = offHand.method_31574(class_1802.field_49098) ? offHand : class_1799.field_8037;
            }

            if (!windStack.method_7960()) {
               class_243 motion5 = this.calculateHandPreviewMotion(tickDelta, 0.0F, 0.0F, 1.5F);
               this.renderPreviewTrajectory(context, class_1802.field_49098, startPos, motion5, 0.3F);
            }
         }
      }
   }

   void renderPreviewTrajectory(WorldRenderContext context, class_1792 item, class_243 startPos, class_243 startMotion, float endCircleRadius) {
      Prediction$SimulationResult simulation = this.simulateTrajectory(
         startPos,
         startMotion,
         this.mc.field_1724,
         (motion, position) -> this.updateItemMotion(item, motion, position),
         item == class_1802.field_8634 || this.isThrowablePotion(item)
      );
      boolean hasOtherPlayer = false;
      if (simulation.hitPos != null) {
         class_243 hitNormal = this.getHitNormal(simulation.hitResult);
         int circleColor = this.getActiveColor();
         if (this.isThrowablePotion(item) && this.mc.field_1687 != null) {
            double radiusSq = endCircleRadius * endCircleRadius;

            for (class_1657 player : this.mc.field_1687.method_18456()) {
               if (player != null && player.method_5805() && player != this.mc.field_1724 && player.method_5707(simulation.hitPos) <= radiusSq) {
                  hasOtherPlayer = true;
                  break;
               }
            }

            if (hasOtherPlayer) {
               circleColor = -65536;
            }
         }

         if (simulation.hitEntity) {
            circleColor = -65536;
         }

         this.renderWorldCircle(context, simulation.hitPos, endCircleRadius, hitNormal, circleColor);
         if (this.isThrowablePotion(item)) {
            this.renderWorldCircle(context, simulation.hitPos, 0.25F, hitNormal, circleColor);
         }
      }

      int lineColor = !simulation.hitEntity && !hasOtherPlayer ? this.getActiveColor() : -65536;
      List<class_243> renderPath = this.createPreviewRenderPath(context, simulation.path, this.isThrowablePotion(item));
      this.renderLine(context, this.clipPreviewPathAtImpact(renderPath, simulation.hitPos, simulation.hitResult), lineColor);
   }

   List<class_243> clipPreviewPathAtImpact(List<class_243> path, class_243 impactPos, class_239 hitResult) {
      if (path.size() >= 2 && impactPos != null && hitResult != null) {
         class_243 normal = this.getHitNormal(hitResult);
         if (normal.method_1027() < 1.0E-8) {
            return path;
         }

         normal = normal.method_1029();
         ArrayList<class_243> clipped = new ArrayList<>(path.size());

         class_243 point;
         for (int i = 0; i < path.size() - 1 && !((point = path.get(i)).method_1020(impactPos).method_1026(normal) < -1.0E-4); i++) {
            clipped.add(point);
         }

         if (clipped.isEmpty()) {
            clipped.add(path.get(0));
         }

         clipped.add(impactPos);
         return clipped;
      } else {
         return path;
      }
   }

   List<class_243> createPreviewRenderPath(WorldRenderContext context, List<class_243> simulatedPath, boolean levelPotionArc) {
      if (simulatedPath.size() >= 2 && this.mc.field_1690.method_31044().method_31034()) {
         class_243 cameraPos = context.camera().method_71156();
         class_243 viewDirection = this.getCrosshairDirection(context);
         class_243 crosshairStart = cameraPos.method_1019(viewDirection.method_1021(0.2));
         class_243 crosshairGuide = cameraPos.method_1019(viewDirection.method_1021(0.38));
         class_243 originCorrection = crosshairStart.method_1020(simulatedPath.get(0));
         ArrayList<class_243> controlPath = new ArrayList<>(simulatedPath.size());
         controlPath.add(crosshairGuide);
         int transitionPoints = Math.min(4, simulatedPath.size() - 1);

         for (int i = 1; i < simulatedPath.size(); i++) {
            double progress = Math.min(1.0, (double)i / transitionPoints);
            double smoothProgress = progress * progress * (3.0 - 2.0 * progress);
            class_243 correction = originCorrection.method_1021(1.0 - smoothProgress);
            controlPath.add(simulatedPath.get(i).method_1019(correction));
         }

         List<class_243> smoothTail = this.smoothPath(controlPath, 3);
         ArrayList<class_243> renderPath = new ArrayList<>(smoothTail.size() + 1);
         renderPath.add(crosshairStart);
         renderPath.addAll(smoothTail);
         return levelPotionArc ? this.levelPotionPreviewArc(renderPath, viewDirection) : renderPath;
      } else {
         return simulatedPath;
      }
   }

   List<class_243> levelPotionPreviewArc(List<class_243> path, class_243 viewDirection) {
      if (path.size() < 4) {
         return path;
      }

      class_243 side = viewDirection.method_1036(new class_243(0.0, 1.0, 0.0));
      side = side.method_1027() < 1.0E-8 ? new class_243(1.0, 0.0, 0.0) : side.method_1029();
      class_243 screenUp = side.method_1036(viewDirection).method_1029();
      class_243 start = path.get(0);
      class_243 end = path.get(path.size() - 1);
      double endScreenHeight = end.method_1020(start).method_1026(screenUp);
      int guideIndex = 1;
      int transitionLength = path.size() - 1 - guideIndex;
      ArrayList<class_243> leveled = new ArrayList<>(path.size());

      for (int i = 0; i < path.size(); i++) {
         if (i <= guideIndex) {
            leveled.add(path.get(i));
         } else {
            double t = (double)(i - guideIndex) / transitionLength;
            double smooth = t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
            class_243 point = path.get(i);
            double currentScreenHeight = point.method_1020(start).method_1026(screenUp);
            double desiredScreenHeight = endScreenHeight * smooth;
            leveled.add(point.method_1019(screenUp.method_1021(desiredScreenHeight - currentScreenHeight)));
         }
      }

      return leveled;
   }

   class_243 getCrosshairDirection(WorldRenderContext context) {
      Vector3f forward = new Vector3f(context.camera().method_19335());
      if (Float.isFinite(forward.x) && Float.isFinite(forward.y) && Float.isFinite(forward.z) && !(forward.lengthSquared() < 1.0E-6F)) {
         forward.normalize();
         return new class_243(forward.x, forward.y, forward.z);
      } else {
         return this.mc.field_1724.method_5828(context.tickCounter().method_60637(true));
      }
   }

   List<class_243> smoothPath(List<class_243> controlPath, int subdivisions) {
      if (controlPath.size() >= 3 && subdivisions > 1) {
         ArrayList<class_243> smoothed = new ArrayList<>((controlPath.size() - 1) * subdivisions + 1);
         smoothed.add(controlPath.get(0));

         for (int i = 0; i < controlPath.size() - 1; i++) {
            class_243 p0 = controlPath.get(Math.max(0, i - 1));
            class_243 p1 = controlPath.get(i);
            class_243 p2 = controlPath.get(i + 1);
            class_243 p3 = controlPath.get(Math.min(controlPath.size() - 1, i + 2));

            for (int step = 1; step <= subdivisions; step++) {
               double t = (double)step / subdivisions;
               smoothed.add(this.catmullRom(p0, p1, p2, p3, t));
            }
         }

         return smoothed;
      } else {
         return controlPath;
      }
   }

   class_243 catmullRom(class_243 p0, class_243 p1, class_243 p2, class_243 p3, double t) {
      double t2 = t * t;
      double t3 = t2 * t;
      double x = 0.5
         * (
            2.0 * p1.field_1352
               + (-p0.field_1352 + p2.field_1352) * t
               + (2.0 * p0.field_1352 - 5.0 * p1.field_1352 + 4.0 * p2.field_1352 - p3.field_1352) * t2
               + (-p0.field_1352 + 3.0 * p1.field_1352 - 3.0 * p2.field_1352 + p3.field_1352) * t3
         );
      double y = 0.5
         * (
            2.0 * p1.field_1351
               + (-p0.field_1351 + p2.field_1351) * t
               + (2.0 * p0.field_1351 - 5.0 * p1.field_1351 + 4.0 * p2.field_1351 - p3.field_1351) * t2
               + (-p0.field_1351 + 3.0 * p1.field_1351 - 3.0 * p2.field_1351 + p3.field_1351) * t3
         );
      double z = 0.5
         * (
            2.0 * p1.field_1350
               + (-p0.field_1350 + p2.field_1350) * t
               + (2.0 * p0.field_1350 - 5.0 * p1.field_1350 + 4.0 * p2.field_1350 - p3.field_1350) * t2
               + (-p0.field_1350 + 3.0 * p1.field_1350 - 3.0 * p2.field_1350 + p3.field_1350) * t3
         );
      return new class_243(x, y, z);
   }

   Prediction$SimulationResult simulateTrajectory(
      class_243 startPos, class_243 startMotion, class_1297 ignore, Prediction$MotionUpdater motionUpdater, boolean updateBeforeMove
   ) {
      ArrayList<class_243> path = new ArrayList<>();
      class_243 lastPos = startPos;
      class_243 motion = startMotion;
      path.add(lastPos);
      class_239 hitResult = null;
      boolean hitEntity = false;
      int ticks = 0;

      for (int i = 0; i < 300; ticks = i++) {
         if (updateBeforeMove) {
            motion = motionUpdater.update(motion, lastPos);
         }

         class_243 nextPos = lastPos.method_1019(motion);
         int cx = (int)Math.floor(nextPos.field_1352) >> 4;
         if (!this.mc.field_1687.method_8393(cx, (int)Math.floor(nextPos.field_1350) >> 4)) {
            ticks = i;
            break;
         }

         class_3965 blockHit = this.mc.field_1687.method_17742(new class_3959(lastPos, nextPos, class_3960.field_17558, class_242.field_1348, ignore));
         class_3966 entityHit = this.raycastEntity(lastPos, nextPos, ignore);
         if (entityHit != null) {
            double entityDistSq = lastPos.method_1025(entityHit.method_17784());
            double blockDistSq = blockHit.method_17783() != class_240.field_1333 ? lastPos.method_1025(blockHit.method_17784()) : Double.MAX_VALUE;
            if (entityDistSq <= blockDistSq) {
               hitResult = entityHit;
               hitEntity = true;
               path.add(entityHit.method_17784());
               ticks = i;
               break;
            }
         }

         if (blockHit.method_17783() != class_240.field_1333) {
            hitResult = blockHit;
            path.add(blockHit.method_17784());
            ticks = i;
            break;
         }

         path.add(nextPos);
         lastPos = nextPos;
         if (!updateBeforeMove) {
            motion = motionUpdater.update(motion, lastPos);
         }
      }

      class_243 hitPos = hitResult != null ? hitResult.method_17784() : path.get(path.size() - 1);
      return new Prediction$SimulationResult(path, hitPos, hitResult, hitEntity, ticks / 20.0F);
   }

   class_243 updateEntityMotion(class_1297 entity, class_243 motion, class_243 position) {
      if (entity instanceof class_3857) {
         double gravity = entity instanceof class_1684 ? 0.03 : 0.05;
         double drag = this.isInWater(position) ? 0.8 : 0.99;
         return motion.method_1023(0.0, gravity, 0.0).method_1021(drag);
      }

      motion = this.isInWater(position) && !(entity instanceof class_1685)
         ? motion.method_1021(entity instanceof class_1684 ? 0.8F : 0.6F)
         : motion.method_1021(0.99F);
      if (entity.method_5864() != class_1299.field_47243 && !entity.method_5740()) {
         motion = motion.method_1023(0.0, entity instanceof class_1684 ? 0.03 : 0.05, 0.0);
      }

      return motion;
   }

   class_243 updateItemMotion(class_1792 item, class_243 motion, class_243 position) {
      if (item != class_1802.field_8634 && !this.isThrowablePotion(item)) {
         motion = this.isInWater(position) && item != class_1802.field_8547
            ? motion.method_1021(item == class_1802.field_8634 ? 0.8F : 0.6F)
            : motion.method_1021(0.99F);
         return item == class_1802.field_49098 ? motion : motion.method_1023(0.0, item == class_1802.field_8634 ? 0.03 : 0.05, 0.0);
      } else {
         double gravity = item == class_1802.field_8634 ? 0.03 : 0.05;
         double drag = this.isInWater(position) ? 0.8 : 0.99;
         return motion.method_1023(0.0, gravity, 0.0).method_1021(drag);
      }
   }

   boolean isInWater(class_243 position) {
      return this.mc.field_1687 != null && this.mc.field_1687.method_8320(class_2338.method_49638(position)).method_26204() == class_2246.field_10382;
   }

   boolean isThrowablePotion(class_1799 stack) {
      return !stack.method_7960() && this.isThrowablePotion(stack.method_7909());
   }

   boolean isThrowablePotion(class_1792 item) {
      return item == class_1802.field_8436 || item == class_1802.field_8150;
   }

   float getImpactRadius(class_1297 entity) {
      if (entity instanceof class_1686) {
         return 2.8F;
      } else {
         return entity.method_5864() == class_1299.field_47243 ? 0.3F : 0.25F;
      }
   }

   class_3966 raycastEntity(class_243 start, class_243 end, class_1297 ignore) {
      if (this.mc.field_1687 == null) {
         return null;
      }

      class_238 searchBox = new class_238(start, end).method_1014(0.5);
      double closestDistSq = Double.MAX_VALUE;
      class_3966 closestHit = null;

      for (class_1297 entity : this.mc
         .field_1687
         .method_8333(
            ignore,
            searchBox,
            target -> target.method_5805()
               && target != this.mc.field_1724
               && target instanceof class_1309
               && !target.method_5767()
               && !target.method_7325()
               && !(target instanceof class_1531)
         )) {
         double distSq;
         Optional hitPos;
         if (entity.method_5628() >= -1000
            && !(hitPos = entity.method_5829().method_1014(0.1).method_992(start, end)).isEmpty()
            && (distSq = start.method_1025((class_243)hitPos.get())) < closestDistSq) {
            closestDistSq = distSq;
            closestHit = new class_3966(entity, (class_243)hitPos.get());
         }
      }

      return closestHit;
   }

   void renderWorldCircle(WorldRenderContext context, class_243 center, float radius, class_243 normal, int color) {
      if (!(radius <= 0.0F)) {
         class_4587 matrices = context.matrixStack();
         matrices.method_22903();

         try {
            class_243 cameraPos = context.camera().method_71156();
            matrices.method_22904(center.field_1352 - cameraPos.field_1352, center.field_1351 - cameraPos.field_1351, center.field_1350 - cameraPos.field_1350);
            Vector3f targetNormal = new Vector3f((float)normal.field_1352, (float)normal.field_1351, (float)normal.field_1350);
            if (targetNormal.lengthSquared() < 1.0E-4F) {
               targetNormal.set(0.0F, 1.0F, 0.0F);
            } else {
               targetNormal.normalize();
            }

            Quaternionf rotation = new Quaternionf().rotateTo(new Vector3f(0.0F, 1.0F, 0.0F), targetNormal);
            matrices.method_22907(rotation);
            Matrix4f matrix = matrices.method_23760().method_23761();
            int r = color >> 16 & 0xFF;
            int g = color >> 8 & 0xFF;
            int b = color & 0xFF;
            int a = radius >= 3.0F ? 220 : 255;
            class_289 tessellator = class_289.method_1348();
            int segments = 48;
            float ringThickness = Math.max(0.08F, radius * 0.075F);
            class_287 fill = tessellator.method_60827(class_5596.field_27380, class_290.field_1576);

            for (int i = 0; i <= segments; i++) {
               double angle = (Math.PI * 2) * i / segments;
               float cos = (float)Math.cos(angle);
               float sin = (float)Math.sin(angle);
               fill.method_22918(matrix, cos * (radius + ringThickness), 0.0F, sin * (radius + ringThickness))
                  .method_1336(r, g, b, Math.max(1, (int)(a * 0.55F)));
               fill.method_22918(matrix, cos * Math.max(0.01F, radius - ringThickness), 0.0F, sin * Math.max(0.01F, radius - ringThickness))
                  .method_1336(r, g, b, Math.max(1, (int)(a * 0.18F)));
            }

            AuraRender.drawColor(fill, AuraRender.color(class_5596.field_27380, false, false));

            for (int glowLayer = 2; glowLayer >= 1; glowLayer--) {
               class_287 glow = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
               int glowAlpha = Math.max(1, (int)(a * 0.07F * glowLayer));

               for (int i = 0; i < segments; i++) {
                  double angle1 = (Math.PI * 2) * i / segments;
                  double angle2 = (Math.PI * 2) * (i + 1) / segments;
                  float x1 = (float)(Math.cos(angle1) * radius);
                  float z1 = (float)(Math.sin(angle1) * radius);
                  float x2 = (float)(Math.cos(angle2) * radius);
                  float z2 = (float)(Math.sin(angle2) * radius);
                  glow.method_22918(matrix, x1, 0.0F, z1).method_1336(r, g, b, glowAlpha);
                  glow.method_22918(matrix, x2, 0.0F, z2).method_1336(r, g, b, glowAlpha);
               }

               AuraRender.drawColorLines(glow, AuraRender.color(class_5596.field_29344, false, false), 1.8F + glowLayer * 1.0F);
            }

            class_287 buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

            for (int i = 0; i < segments; i++) {
               double angle1 = (Math.PI * 2) * i / segments;
               double angle2 = (Math.PI * 2) * (i + 1) / segments;
               float x1 = (float)(Math.cos(angle1) * radius);
               float z1 = (float)(Math.sin(angle1) * radius);
               float x2 = (float)(Math.cos(angle2) * radius);
               float z2 = (float)(Math.sin(angle2) * radius);
               buffer.method_22918(matrix, x1, 0.0F, z1).method_1336(r, g, b, a);
               buffer.method_22918(matrix, x2, 0.0F, z2).method_1336(r, g, b, a);
            }

            AuraRender.drawColorLines(buffer, AuraRender.color(class_5596.field_29344, false, false), radius >= 3.0F ? 2.8F : 2.2F);
         } finally {
            matrices.method_22909();
         }
      }
   }

   class_243 getHitNormal(class_239 hitResult) {
      if (hitResult instanceof class_3966 entityHit) {
         class_1297 entity = entityHit.method_17782();
         class_243 hitPos = entityHit.method_17784();
         class_238 box = entity.method_5829();
         class_243 center = new class_243(
            (box.field_1323 + box.field_1320) * 0.5, (box.field_1322 + box.field_1325) * 0.5, (box.field_1321 + box.field_1324) * 0.5
         );
         class_243 normal = hitPos.method_1020(center);
         if (normal.method_1027() > 1.0E-6) {
            return normal.method_1029();
         }
      }

      if (hitResult instanceof class_3965 blockHit) {
         class_2350 side = blockHit.method_17780();
         class_2382 vec = side.method_62675();
         return new class_243(vec.method_10263(), vec.method_10264(), vec.method_10260());
      } else {
         return new class_243(0.0, 1.0, 0.0);
      }
   }

   void renderLine(WorldRenderContext context, List<class_243> path) {
      this.renderLine(context, path, this.getActiveColor());
   }

   void renderLine(WorldRenderContext context, List<class_243> path, int color) {
      if (path.size() >= 2) {
         class_4587 matrices = context.matrixStack();
         matrices.method_22903();

         try {
            class_243 cameraPos = context.camera().method_71156();
            class_289 tessellator = class_289.method_1348();
            Matrix4f matrix = matrices.method_23760().method_23761();
            int r = color >> 16 & 0xFF;
            int g = color >> 8 & 0xFF;
            int b = color & 0xFF;
            class_287 glowBuffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

            for (int i = 0; i < path.size() - 1; i++) {
               class_243 p1 = path.get(i).method_1020(cameraPos);
               class_243 p2 = path.get(i + 1).method_1020(cameraPos);
               glowBuffer.method_22918(matrix, (float)p1.field_1352, (float)p1.field_1351, (float)p1.field_1350).method_1336(r, g, b, 40);
               glowBuffer.method_22918(matrix, (float)p2.field_1352, (float)p2.field_1351, (float)p2.field_1350).method_1336(r, g, b, 40);
            }

            AuraRender.drawColorLines(glowBuffer, AuraRender.color(class_5596.field_29344, true, false), 6.0F);
            class_287 buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

            for (int i = 0; i < path.size() - 1; i++) {
               class_243 p1 = path.get(i).method_1020(cameraPos);
               class_243 p2 = path.get(i + 1).method_1020(cameraPos);
               buffer.method_22918(matrix, (float)p1.field_1352, (float)p1.field_1351, (float)p1.field_1350).method_1336(r, g, b, 255);
               buffer.method_22918(matrix, (float)p2.field_1352, (float)p2.field_1351, (float)p2.field_1350).method_1336(r, g, b, 255);
            }

            AuraRender.drawColorLines(buffer, AuraRender.color(class_5596.field_29344, false, false), 2.0F);
         } finally {
            matrices.method_22909();
         }
      }
   }

   int getActiveColor() {
      return this.useCustomColor.getValue() ? this.color.getValue() : ThemeManager.INSTANCE.getVisualModulesColor();
   }
}
