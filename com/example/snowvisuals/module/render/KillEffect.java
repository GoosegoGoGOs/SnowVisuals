package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.render.JumpWaveRenderer;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_1109;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1538;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2397;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_7923;
import net.minecraft.class_2350.class_2351;
import org.joml.Matrix4f;

public class KillEffect extends Module {
   public static final ModeSetting style = new ModeSetting("Режим", "Лазер", "Обычный", "Лазер", "Частицы");
   public static final BooleanSetting mobs = new BooleanSetting("Мобы", false);
   public static final BooleanSetting lightning = new BooleanSetting("Молния", true, () -> style.is("Обычный"));
   public static final BooleanSetting shatter = new BooleanSetting("Разрушение", true, () -> style.is("Обычный"));
   public static final ModeSetting particleMode = new ModeSetting("Частицы", "Огонь", () -> style.is("Обычный"), "Огонь", "Сердца", "Облако", "Эндер", "Нет");
   public static final NumberSetting speed = new NumberSetting("Скорость", 1.0, 0.1, 5.0, 0.1, () -> style.is("Обычный"));
   public static final NumberSetting amount = new NumberSetting("Количество", 20.0, 5.0, 100.0, 5.0, () -> style.is("Обычный"));
   public static final BooleanSetting wave = new BooleanSetting("Волна", true, () -> style.is("Лазер"));
   public static final NumberSetting waveRadius = new NumberSetting("Радиус", 10.0, 5.0, 20.0, 0.5, () -> style.is("Лазер") && wave.getValue());
   public static final NumberSetting bodyAmount = new NumberSetting("Количество частиц тела", 200.0, 100.0, 350.0, 10.0, () -> style.is("Частицы"));
   public static final NumberSetting bodySize = new NumberSetting("Размер", 1.0, 0.5, 2.0, 0.1, () -> style.is("Частицы"));
   public static final NumberSetting bodyForce = new NumberSetting("Сила разлёта частиц тела", 2.0, 1.0, 4.0, 0.1, () -> style.is("Частицы"));
   public static final NumberSetting bodyLifetime = new NumberSetting("Время жизни", 4.0, 1.5, 8.0, 0.5, () -> style.is("Частицы"));
   public static final BooleanSetting sound = new BooleanSetting("Звук", true);
   public static final class_2960 BLOOM_TEX = class_2960.method_60655("snowvisuals", "textures/bloom.png");
   static final float LASER_DURATION = 1.5F;
   static final float LASER_HEIGHT = 4.0F;
   static final float LASER_MAX_RADIUS = 1.0F;
   static final int LASER_SLICES = 40;
   static final int MAX_BODY_SHARDS = 520;
   final List<KillEffect$KillGhost> ghosts = new ArrayList<>();
   final List<KillEffect$LaserEffect> lasers = new ArrayList<>();
   final List<KillEffect$LaserWave> laserWaves = new ArrayList<>();
   final List<KillEffect$BodyShard> bodyShards = new ArrayList<>();
   final Random random = new Random();
   final Set<UUID> deadEntities = new HashSet<>();
   final Map<UUID, KillEffect$TrackedTarget> attackedTargets = new HashMap<>();
   final Map<UUID, Long> hiddenBodies = new HashMap<>();

   public KillEffect() {
      super("KillEffect", "Эффекты при убийстве сущности", Category.VISUALS);
      bodyAmount.setDisplayName("Количество");
      bodyForce.setDisplayName("Сила разлёта");
      this.addSettings(style, mobs, lightning, shatter, particleMode, speed, amount, wave, waveRadius, bodyAmount, bodySize, bodyForce, bodyLifetime, sound);
   }

   public void setTarget(class_1309 target) {
      if (target != null && target != this.mc.field_1724) {
         this.attackedTargets.put(target.method_5667(), new KillEffect$TrackedTarget(target, System.currentTimeMillis()));
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.deadEntities.clear();
      this.ghosts.clear();
      this.lasers.clear();
      this.laserWaves.clear();
      this.bodyShards.clear();
      this.attackedTargets.clear();
      this.hiddenBodies.clear();
   }

   @Override
   public void onDisable() {
      this.ghosts.clear();
      this.lasers.clear();
      this.laserWaves.clear();
      this.bodyShards.clear();
      this.attackedTargets.clear();
      this.deadEntities.clear();
      this.hiddenBodies.clear();
   }

   @Override
   public void onTick() {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         for (class_1297 entity : this.mc.field_1687.method_18112()) {
            class_1309 living;
            if (entity instanceof class_1309 && (living = (class_1309)entity) != this.mc.field_1724) {
               if (living.method_6032() > 0.0F && living.method_5805()) {
                  this.deadEntities.remove(living.method_5667());
               } else if (!this.deadEntities.contains(living.method_5667())) {
                  if (living.method_5858(this.mc.field_1724) < 144.0) {
                     this.onKill(living);
                  }

                  this.markDead(living);
               }
            }
         }

         long now = System.currentTimeMillis();
         this.hiddenBodies.entrySet().removeIf(entry -> entry.getValue() <= now);
         Iterator<Entry<UUID, KillEffect$TrackedTarget>> tracked = this.attackedTargets.entrySet().iterator();

         while (tracked.hasNext()) {
            KillEffect$TrackedTarget target = tracked.next().getValue();
            class_1309 living = target.entity;
            boolean confirmedDeath = living.method_6032() <= 0.0F || !living.method_5805();
            boolean removedAfterHit = living.method_31481() && now - target.lastHitAt >= 75L && now - target.lastHitAt <= 1800L;
            if ((confirmedDeath || removedAfterHit) && !this.deadEntities.contains(target.uuid)) {
               this.onKillAt(target.uuid, living, target.lastPosition, target.player);
               tracked.remove();
            } else if (now - target.lastHitAt > 2500L) {
               tracked.remove();
            } else if (!living.method_31481()) {
               target.lastPosition = living.method_73189();
            }
         }

         this.ghosts.removeIf(KillEffect$KillGhost::update);
         this.updateBodyShards();
      }
   }

   public void onEntityDeath(class_1297 entity) {
      if (this.mc.field_1724 != null
         && entity instanceof class_1309 living
         && entity != this.mc.field_1724
         && !this.deadEntities.contains(living.method_5667())) {
         if (living.method_5858(this.mc.field_1724) < 144.0) {
            this.onKill(living);
         }

         this.markDead(living);
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (!this.lasers.isEmpty()) {
         long now = System.currentTimeMillis();
         Iterator<KillEffect$LaserEffect> lit = this.lasers.iterator();

         while (lit.hasNext()) {
            KillEffect$LaserEffect laser = lit.next();
            float progress = (float)(now - laser.startTime) / 1500.0F;
            if (progress >= 1.0F) {
               lit.remove();
            } else {
               try {
                  laser.render(context, progress);
               } catch (Throwable ignored) {
                  lit.remove();
               }
            }
         }
      }

      this.renderLaserWaves(context);
      this.renderBodyShards(context);
      if (!this.ghosts.isEmpty()) {
         Iterator<KillEffect$KillGhost> it = this.ghosts.iterator();

         while (it.hasNext()) {
            KillEffect$KillGhost ghost = it.next();

            boolean remove;
            try {
               remove = ghost.render(context);
            } catch (Throwable ignored) {
               remove = true;
            }

            if (remove) {
               it.remove();
            }
         }
      }
   }

   void onKill(class_1309 entity) {
      if (mobs.getValue() || entity instanceof class_1657) {
         if (sound.getValue()) {
            this.mc.method_1483().method_4873(class_1109.method_4757(class_3417.field_14956, 0.8F, 1.15F));
            this.mc.method_1483().method_4873(class_1109.method_4757(class_3417.field_14627, 0.8F, 0.85F));
         }

         if (style.is("Лазер")) {
            this.lasers.add(new KillEffect$LaserEffect(this, entity.method_73189(), System.currentTimeMillis()));
            if (wave.getValue()) {
               this.addLaserWave(entity.method_73189());
            }
         } else if (style.is("Частицы")) {
            this.spawnBodyShards(entity, entity.method_73189());
         } else {
            if (lightning.getValue()) {
               class_1538 bolt = new class_1538(class_1299.field_6112, this.mc.field_1687);
               bolt.method_33574(entity.method_73189());
               bolt.method_5838(-this.random.nextInt(100000));
               this.mc.field_1687.method_53875(bolt);
               this.mc
                  .field_1687
                  .method_43128(
                     this.mc.field_1724,
                     entity.method_23317(),
                     entity.method_23318(),
                     entity.method_23321(),
                     class_3417.field_14865,
                     class_3419.field_15252,
                     0.9F,
                     1.1F
                  );
            }

            if (shatter.getValue()) {
               this.spawnShatterParticles(entity);
            }

            this.spawnCustomParticles(entity);
         }
      }
   }

   void onKillAt(UUID uuid, class_1309 entity, class_243 position, boolean player) {
      if (!mobs.getValue() && !player) {
         this.deadEntities.add(uuid);
      } else {
         this.deadEntities.add(uuid);
         if (sound.getValue()) {
            this.mc.method_1483().method_4873(class_1109.method_4757(class_3417.field_14956, 0.8F, 1.15F));
            this.mc.method_1483().method_4873(class_1109.method_4757(class_3417.field_14627, 0.8F, 0.85F));
         }

         if (style.is("Лазер")) {
            this.lasers.add(new KillEffect$LaserEffect(this, position, System.currentTimeMillis()));
            if (wave.getValue()) {
               this.addLaserWave(position);
            }
         } else if (style.is("Частицы")) {
            this.spawnBodyShards(entity, position);
         } else {
            if (lightning.getValue()) {
               class_1538 bolt = new class_1538(class_1299.field_6112, this.mc.field_1687);
               bolt.method_33574(position);
               bolt.method_5838(-this.random.nextInt(100000));
               this.mc.field_1687.method_53875(bolt);
               this.mc
                  .field_1687
                  .method_43128(
                     this.mc.field_1724,
                     position.field_1352,
                     position.field_1351,
                     position.field_1350,
                     class_3417.field_14865,
                     class_3419.field_15252,
                     0.9F,
                     1.1F
                  );
            }

            if (shatter.getValue()) {
               this.spawnShatterParticles(entity);
            }

            this.spawnCustomParticles(entity);
         }
      }
   }

   void markDead(class_1309 living) {
      UUID uuid = living.method_5667();
      this.deadEntities.add(uuid);
      this.attackedTargets.remove(uuid);
   }

   void spawnBodyShards(class_1309 entity, class_243 feetPosition) {
      this.hiddenBodies.put(entity.method_5667(), System.currentTimeMillis() + 1350L);
      float width = Math.max(0.45F, entity.method_17681());
      float height = Math.max(0.65F, entity.method_17682());
      int shardCount = bodyAmount.getIntValue();
      int overflow = this.bodyShards.size() + shardCount - 520;
      if (overflow > 0) {
         this.bodyShards.subList(0, Math.min(overflow, this.bodyShards.size())).clear();
      }

      int[] palette = this.bodyPalette(entity);
      double centerY = feetPosition.field_1351 + height * 0.52;
      float force = bodyForce.getFloatValue();
      float sizeMultiplier = bodySize.getFloatValue();
      int baseLifetime = Math.max(20, Math.round(bodyLifetime.getFloatValue() * 20.0F));

      for (int i = 0; i < shardCount; i++) {
         float vertical = this.random.nextFloat();
         float silhouette = this.bodySilhouette(entity, vertical);
         double localX = (this.random.nextDouble() * 2.0 - 1.0) * width * 0.48 * silhouette;
         double localZ = (this.random.nextDouble() * 2.0 - 1.0) * width * 0.4 * silhouette;
         double x = feetPosition.field_1352 + localX;
         double y = feetPosition.field_1351 + 0.05 + vertical * Math.max(0.2F, height - 0.1F);
         double z = feetPosition.field_1350 + localZ;
         double radialLength = Math.max(0.08, Math.sqrt(localX * localX + localZ * localZ));
         double outward = (0.014 + this.random.nextDouble() * 0.022) * force;
         double velocityNoise = 0.016 * force;
         double vx = localX / radialLength * outward + (this.random.nextDouble() - 0.5) * velocityNoise;
         double verticalForce = Math.sqrt(force);
         double vy = (0.018 + this.random.nextDouble() * 0.052) * verticalForce + Math.max(0.0, y - centerY) * 0.004;
         double vz = localZ / radialLength * outward + (this.random.nextDouble() - 0.5) * velocityNoise;
         float shardSize = 0.043F * sizeMultiplier * (0.92F + this.random.nextFloat() * 0.16F);
         int baseColor = palette[this.random.nextInt(palette.length)];
         int color = varyColor(baseColor, 0.82F + this.random.nextFloat() * 0.3F);
         int life = Math.max(20, Math.round(baseLifetime * (0.92F + this.random.nextFloat() * 0.16F)));
         this.bodyShards
            .add(
               new KillEffect$BodyShard(
                  x,
                  y,
                  z,
                  vx,
                  vy,
                  vz,
                  shardSize,
                  color,
                  life,
                  this.random.nextFloat() * 360.0F,
                  this.random.nextFloat() * 360.0F,
                  this.random.nextFloat() * 360.0F,
                  (this.random.nextFloat() - 0.5F) * 16.0F,
                  (this.random.nextFloat() - 0.5F) * 16.0F,
                  (this.random.nextFloat() - 0.5F) * 16.0F
               )
            );
      }
   }

   public static boolean shouldHideBody(class_1309 entity) {
      if (entity != null && ModuleManager.INSTANCE != null) {
         KillEffect effect = ModuleManager.INSTANCE.getModule(KillEffect.class);
         if (effect != null && effect.isEnabled() && style.is("Частицы")) {
            Long until = effect.hiddenBodies.get(entity.method_5667());
            return until != null && until > System.currentTimeMillis();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   float bodySilhouette(class_1309 entity, float vertical) {
      String id = class_7923.field_41177.method_10221(entity.method_5864()).method_12832();
      boolean humanoid = entity instanceof class_1657
         || id.contains("zombie")
         || id.contains("skeleton")
         || id.contains("villager")
         || id.contains("piglin")
         || id.contains("witch");
      if (!humanoid) {
         return vertical > 0.78F ? 0.78F : 1.0F;
      } else if (vertical < 0.42F) {
         return 0.52F;
      } else {
         return vertical > 0.78F ? 0.76F : 1.0F;
      }
   }

   int[] bodyPalette(class_1309 entity) {
      String id = class_7923.field_41177.method_10221(entity.method_5864()).method_12832();
      if (id.contains("drowned")) {
         return new int[]{5077100, 6198661, 3244177, 3631746, 7952954};
      } else if (id.contains("zombie") || id.contains("husk")) {
         return new int[]{6061634, 7575117, 3232605, 4353400, 2505264};
      } else if (id.contains("skeleton") || id.contains("stray")) {
         return new int[]{14013119, 11184534, 7830904, 14934222, 5593952};
      } else if (id.contains("creeper")) {
         return new int[]{5020230, 6468955, 3042610, 7980650, 1522722};
      } else if (id.contains("enderman")) {
         return new int[]{1512219, 2629678, 3679805, 10172854};
      } else if (id.contains("spider")) {
         return new int[]{2892834, 4995122, 1512983, 10167592};
      } else if (id.contains("pig")) {
         return new int[]{14981786, 13203833, 15904936, 9262416};
      } else if (id.contains("cow")) {
         return new int[]{4796453, 6833978, 15130320, 2892061};
      } else if (id.contains("sheep")) {
         return new int[]{15000024, 13157562, 9210243, 4933186};
      } else if (id.contains("chicken")) {
         return new int[]{15658469, 13619144, 12135979, 14989371};
      } else if (id.contains("villager") || id.contains("witch")) {
         return new int[]{10118992, 7029560, 7755082, 12159600};
      } else if (id.contains("blaze") || id.contains("magma")) {
         return new int[]{15901995, 14248470, 16763978, 8205333};
      } else if (id.contains("slime")) {
         return new int[]{7980138, 5086800, 10739336, 3235383};
      } else if (entity instanceof class_1657) {
         int seed = entity.method_5667().hashCode();
         int cloth = Color.HSBtoRGB(Math.floorMod(seed, 360) / 360.0F, 0.48F, 0.72F) & 16777215;
         return new int[]{12946024, 11103826, 14723715, cloth, varyColor(cloth, 0.68F), 3420728};
      } else {
         int fallback = ThemeManager.INSTANCE.getVisualModulesColor() & 16777215;
         return new int[]{fallback, varyColor(fallback, 0.72F), varyColor(fallback, 1.18F), 7829367};
      }
   }

   static int varyColor(int rgb, float factor) {
      int r = class_3532.method_15340(Math.round((rgb >> 16 & 0xFF) * factor), 0, 255);
      int g = class_3532.method_15340(Math.round((rgb >> 8 & 0xFF) * factor), 0, 255);
      int b = class_3532.method_15340(Math.round((rgb & 0xFF) * factor), 0, 255);
      return r << 16 | g << 8 | b;
   }

   void updateBodyShards() {
      if (!this.bodyShards.isEmpty() && this.mc.field_1687 != null) {
         class_238 playerBox = this.mc.field_1724 == null ? null : this.mc.field_1724.method_5829();
         class_243 playerVelocity = this.mc.field_1724 == null ? class_243.field_1353 : this.mc.field_1724.method_18798();

         for (int i = this.bodyShards.size() - 1; i >= 0; i--) {
            KillEffect$BodyShard shard = this.bodyShards.get(i);
            shard.prevX = shard.x;
            shard.prevY = shard.y;
            shard.prevZ = shard.z;
            shard.prevRotX = shard.rotX;
            shard.prevRotY = shard.rotY;
            shard.prevRotZ = shard.rotZ;
            shard.life--;
            if (shard.life <= 0) {
               this.bodyShards.remove(i);
            } else {
               if (playerBox != null) {
                  this.pushShardFromPlayer(shard, playerBox, playerVelocity);
               }

               if (!shard.grounded) {
                  shard.vy -= 0.0135;
                  shard.vx *= 0.986;
                  shard.vz *= 0.986;
                  double nextX = shard.x + shard.vx;
                  double nextY = shard.y + shard.vy;
                  double nextZ = shard.z + shard.vz;
                  double floor = this.collisionTop(nextX, nextY - shard.size, nextZ);
                  if (Double.isFinite(floor) && shard.y - shard.size >= floor - 0.12 && nextY - shard.size <= floor + 0.035) {
                     nextY = floor + shard.size;
                     shard.vy = -shard.vy * 0.24;
                     shard.vx *= 0.62;
                     shard.vz *= 0.62;
                     if (Math.abs(shard.vy) < 0.018) {
                        shard.vy = 0.0;
                        shard.grounded = true;
                     }
                  }

                  shard.x = nextX;
                  shard.y = nextY;
                  shard.z = nextZ;
               } else {
                  shard.vx *= 0.72;
                  shard.vz *= 0.72;
                  double nextX = shard.x + shard.vx;
                  double nextZ = shard.z + shard.vz;
                  double floor = this.collisionTop(nextX, shard.y - shard.size - 0.05, nextZ);
                  shard.x = nextX;
                  shard.z = nextZ;
                  if (Double.isFinite(floor)) {
                     shard.y = floor + shard.size;
                  } else {
                     shard.grounded = false;
                  }
               }

               float spin = shard.grounded ? 0.28F : 1.0F;
               shard.rotX = shard.rotX + shard.spinX * spin;
               shard.rotY = shard.rotY + shard.spinY * spin;
               shard.rotZ = shard.rotZ + shard.spinZ * spin;
               if (shard.grounded) {
                  shard.spinX *= 0.82F;
                  shard.spinY *= 0.82F;
                  shard.spinZ *= 0.82F;
               }
            }
         }
      }
   }

   void pushShardFromPlayer(KillEffect$BodyShard shard, class_238 playerBox, class_243 playerVelocity) {
      double margin = shard.size + 0.1;
      if (!(shard.x < playerBox.field_1323 - margin)
         && !(shard.x > playerBox.field_1320 + margin)
         && !(shard.z < playerBox.field_1321 - margin)
         && !(shard.z > playerBox.field_1324 + margin)
         && !(shard.y + shard.size < playerBox.field_1322 - 0.08)
         && !(shard.y - shard.size > playerBox.field_1325 + 0.08)) {
         double centerX = (playerBox.field_1323 + playerBox.field_1320) * 0.5;
         double dx = shard.x - centerX;
         double centerZ = (playerBox.field_1321 + playerBox.field_1324) * 0.5;
         double dz = shard.z - centerZ;
         double length = Math.sqrt(dx * dx + dz * dz);
         if (length < 1.0E-4) {
            double movement = Math.sqrt(playerVelocity.field_1352 * playerVelocity.field_1352 + playerVelocity.field_1350 * playerVelocity.field_1350);
            if (movement > 1.0E-4) {
               dx = playerVelocity.field_1352 / movement;
               dz = playerVelocity.field_1350 / movement;
            } else {
               double angle = Math.toRadians(shard.rotY);
               dx = Math.cos(angle);
               dz = Math.sin(angle);
            }

            length = 1.0;
         }

         double movementSpeed = Math.sqrt(playerVelocity.field_1352 * playerVelocity.field_1352 + playerVelocity.field_1350 * playerVelocity.field_1350);
         double push = 0.024 + Math.min(0.075, movementSpeed * 0.55);
         double nx = dx / length;
         double nz = dz / length;
         shard.vx = class_3532.method_15350(shard.vx * 0.58 + nx * push + playerVelocity.field_1352 * 0.28, -0.16, 0.16);
         shard.vz = class_3532.method_15350(shard.vz * 0.58 + nz * push + playerVelocity.field_1350 * 0.28, -0.16, 0.16);
         shard.spinX += (float)(-nz * 1.8);
         shard.spinZ += (float)(nx * 1.8);
      }
   }

   double collisionTop(double x, double bottomY, double z) {
      class_2338 pos = class_2338.method_49637(x, bottomY, z);
      class_2680 state = this.mc.field_1687.method_8320(pos);
      if (state.method_26215()) {
         return Double.NaN;
      }

      class_265 shape = state.method_26220(this.mc.field_1687, pos);
      return shape.method_1110() ? Double.NaN : pos.method_10264() + shape.method_1105(class_2351.field_11052);
   }

   void renderBodyShards(WorldRenderContext context) {
      if (!this.bodyShards.isEmpty()) {
         float tickDelta = context.tickCounter().method_60637(true);
         class_243 camera = context.camera().method_71156();
         class_4587 matrices = context.matrixStack();
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         int rendered = 0;

         for (KillEffect$BodyShard shard : this.bodyShards) {
            double x = class_3532.method_16436(tickDelta, shard.prevX, shard.x) - camera.field_1352;
            double z;
            double y;
            if (!(
               x * x
                     + (y = class_3532.method_16436(tickDelta, shard.prevY, shard.y) - camera.field_1351) * y
                     + (z = class_3532.method_16436(tickDelta, shard.prevZ, shard.z) - camera.field_1350) * z
                  > 2304.0
            )) {
               float fade = class_3532.method_15363(shard.life / 28.0F, 0.0F, 1.0F);
               int alpha = class_3532.method_15340(Math.round(235.0F * smoothStep(fade)), 0, 235);
               float rotX = class_3532.method_16439(tickDelta, shard.prevRotX, shard.rotX);
               float rotY = class_3532.method_16439(tickDelta, shard.prevRotY, shard.rotY);
               float rotZ = class_3532.method_16439(tickDelta, shard.prevRotZ, shard.rotZ);
               matrices.method_22903();
               matrices.method_22904(x, y, z);
               matrices.method_22907(class_7833.field_40714.rotationDegrees(rotX));
               matrices.method_22907(class_7833.field_40716.rotationDegrees(rotY));
               matrices.method_22907(class_7833.field_40718.rotationDegrees(rotZ));
               appendBodyShard(buffer, matrices.method_23760().method_23761(), shard.size, shard.color, alpha);
               matrices.method_22909();
               rendered++;
            }
         }

         if (rendered > 0) {
            try {
               AuraRender.drawColor(buffer, AuraRender.POS_COLOR_QUADS);
            } catch (Throwable var20) {
            }
         }
      }
   }

   static void appendBodyShard(class_287 buffer, Matrix4f m, float s, int rgb, int alpha) {
      int light = varyColor(rgb, 1.16F);
      int side = varyColor(rgb, 0.88F);
      int dark = varyColor(rgb, 0.68F);
      shardQuad(buffer, m, -s, -s, s, s, -s, s, s, s, s, -s, s, s, rgb, alpha);
      shardQuad(buffer, m, s, -s, -s, -s, -s, -s, -s, s, -s, s, s, -s, dark, alpha);
      shardQuad(buffer, m, -s, s, s, s, s, s, s, s, -s, -s, s, -s, light, alpha);
      shardQuad(buffer, m, -s, -s, -s, s, -s, -s, s, -s, s, -s, -s, s, dark, alpha);
      shardQuad(buffer, m, s, -s, s, s, -s, -s, s, s, -s, s, s, s, side, alpha);
      shardQuad(buffer, m, -s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, side, alpha);
   }

   static void shardQuad(
      class_287 b,
      Matrix4f m,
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
      int rgb,
      int alpha
   ) {
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int blue = rgb & 0xFF;
      b.method_22918(m, x1, y1, z1).method_1336(r, g, blue, alpha);
      b.method_22918(m, x2, y2, z2).method_1336(r, g, blue, alpha);
      b.method_22918(m, x3, y3, z3).method_1336(r, g, blue, alpha);
      b.method_22918(m, x4, y4, z4).method_1336(r, g, blue, alpha);
   }

   void addLaserWave(class_243 position) {
      while (this.laserWaves.size() >= 4) {
         this.laserWaves.remove(0);
      }

      int color = ThemeManager.INSTANCE.getVisualModulesColor() | 0xFF000000;
      float radius = waveRadius.getFloatValue();
      this.laserWaves.add(new KillEffect$LaserWave(position, System.currentTimeMillis(), color, radius, this.buildTerrainMesh(position, radius)));
   }

   void renderLaserWaves(WorldRenderContext context) {
      if (!this.laserWaves.isEmpty()) {
         long now = System.currentTimeMillis();
         Matrix4f modelView = context.matrixStack().method_23760().method_23761();
         class_243 camera = context.camera().method_71156();
         Iterator<KillEffect$LaserWave> iterator = this.laserWaves.iterator();

         while (iterator.hasNext()) {
            KillEffect$LaserWave glass = iterator.next();
            float raw = class_3532.method_15363((float)(now - glass.createdAt) / 1750.0F, 0.0F, 1.0F);
            if (raw >= 1.0F) {
               iterator.remove();
            } else {
               float inverse = 1.0F - raw;
               float ring = 1.0F - inverse * inverse * inverse;
               float appear = smoothStep(raw / 0.18F);
               float disappear = smoothStep((1.0F - raw) / 0.82F);
               float fade = class_3532.method_15363(appear * disappear, 0.0F, 1.0F);

               try {
                  JumpWaveRenderer.renderTerrain(modelView, camera, glass.position, glass.radius, ring, 0.5F, fade, glass.color, glass.terrainVertices);
               } catch (Throwable ignored) {
                  iterator.remove();
               }
            }
         }
      }
   }

   static float smoothStep(float value) {
      float t = class_3532.method_15363(value, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   float[] buildTerrainMesh(class_243 center, float radius) {
      if (this.mc.field_1687 == null) {
         return new float[0];
      }

      ArrayList<Float> vertices = new ArrayList<>();
      class_2338 origin = class_2338.method_49638(center);
      int extent = class_3532.method_15386(radius);

      for (int x = -extent; x <= extent; x++) {
         for (int z = -extent; z <= extent; z++) {
            double cellX = origin.method_10263() + x + 0.5 - center.field_1352;
            class_2338 top;
            double cellZ;
            if (!(cellX * cellX + (cellZ = origin.method_10260() + z + 0.5 - center.field_1350) * cellZ > (radius + 0.8F) * (radius + 0.8F))
               && (top = this.findTerrainTop(origin, x, z)) != null) {
               float minX = top.method_10263();
               float maxX = minX + 1.0F;
               float y = top.method_10264() + 1.015F;
               float minZ = top.method_10260();
               float maxZ = minZ + 1.0F;
               float u0 = class_3532.method_15363((minX - (float)center.field_1352 + radius) / (radius * 2.0F), 0.0F, 1.0F);
               float u1 = class_3532.method_15363((maxX - (float)center.field_1352 + radius) / (radius * 2.0F), 0.0F, 1.0F);
               float v0 = class_3532.method_15363((minZ - (float)center.field_1350 + radius) / (radius * 2.0F), 0.0F, 1.0F);
               float v1 = class_3532.method_15363((maxZ - (float)center.field_1350 + radius) / (radius * 2.0F), 0.0F, 1.0F);
               terrainVertex(vertices, maxX, y, maxZ, u1, v1);
               terrainVertex(vertices, maxX, y, minZ, u1, v0);
               terrainVertex(vertices, minX, y, minZ, u0, v0);
               terrainVertex(vertices, maxX, y, maxZ, u1, v1);
               terrainVertex(vertices, minX, y, minZ, u0, v0);
               terrainVertex(vertices, minX, y, maxZ, u0, v1);
            }
         }
      }

      float[] mesh = new float[vertices.size()];

      for (int i = 0; i < vertices.size(); i++) {
         mesh[i] = vertices.get(i);
      }

      return mesh;
   }

   class_2338 findTerrainTop(class_2338 origin, int x, int z) {
      for (int dy = 0; dy <= 18; dy++) {
         class_2338 down = origin.method_10069(x, -1 - dy, z);
         if (this.isTerrainSurface(down)) {
            return down;
         }

         class_2338 up;
         if (dy > 0 && this.isTerrainSurface(up = origin.method_10069(x, -1 + dy, z))) {
            return up;
         }
      }

      return null;
   }

   boolean isTerrainSurface(class_2338 pos) {
      if (this.mc.field_1687 == null) {
         return false;
      }

      class_2680 state = this.mc.field_1687.method_8320(pos);
      return !state.method_26215() && !(state.method_26204() instanceof class_2397)
         ? state.method_26234(this.mc.field_1687, pos) && state.method_26216() && !this.isTerrainSolid(pos.method_10084())
         : false;
   }

   boolean isTerrainSolid(class_2338 pos) {
      if (this.mc.field_1687 == null) {
         return false;
      }

      class_2680 state = this.mc.field_1687.method_8320(pos);
      return !state.method_26215() && !(state.method_26204() instanceof class_2397) && state.method_26234(this.mc.field_1687, pos) && state.method_26216();
   }

   static void terrainVertex(List<Float> out, float x, float y, float z, float u, float v) {
      out.add(x);
      out.add(y);
      out.add(z);
      out.add(u);
      out.add(v);
   }

   void spawnShatterParticles(class_1309 entity) {
      class_238 box = entity.method_5829();
      int count = Math.max(8, amount.getIntValue());

      for (int i = 0; i < count; i++) {
         double x = class_3532.method_16436(this.random.nextDouble(), box.field_1323, box.field_1320);
         double y = class_3532.method_16436(this.random.nextDouble(), box.field_1322, box.field_1325);
         double z = class_3532.method_16436(this.random.nextDouble(), box.field_1321, box.field_1324);
         double vx = (this.random.nextDouble() - 0.5) * 0.45 * speed.getValue();
         double vy = (this.random.nextDouble() - 0.15) * 0.45 * speed.getValue();
         double vz = (this.random.nextDouble() - 0.5) * 0.45 * speed.getValue();
         this.mc.field_1687.method_8406(class_2398.field_11205, x, y, z, vx, vy, vz);
         this.mc.field_1687.method_8406(class_2398.field_11251, x, y, z, vx * 0.3, vy * 0.15, vz * 0.3);
      }
   }

   void spawnCustomParticles(class_1309 entity) {
      String selectedMode = particleMode.getValue();
      if (!selectedMode.equals("Нет")) {
         class_238 box = entity.method_5829();
         int count = amount.getIntValue();

         for (int i = 0; i < count; i++) {
            double x = class_3532.method_16436(this.random.nextDouble(), box.field_1323, box.field_1320);
            double y = class_3532.method_16436(this.random.nextDouble(), box.field_1322, box.field_1325);
            double z = class_3532.method_16436(this.random.nextDouble(), box.field_1321, box.field_1324);
            double vx = (this.random.nextDouble() - 0.5) * 0.45 * speed.getValue();
            double vy = (this.random.nextDouble() - 0.5) * 0.45 * speed.getValue();
            double vz = (this.random.nextDouble() - 0.5) * 0.45 * speed.getValue();
            switch (selectedMode) {
               case "Огонь":
                  this.mc.field_1687.method_8406(class_2398.field_11240, x, y, z, vx, vy, vz);
                  break;
               case "Сердца":
                  this.mc.field_1687.method_8406(class_2398.field_11201, x, y, z, vx, vy, vz);
                  break;
               case "Облако":
                  this.mc.field_1687.method_8406(class_2398.field_11204, x, y, z, vx, vy, vz);
                  break;
               case "Эндер":
                  this.mc.field_1687.method_8406(class_2398.field_11214, x, y, z, vx, vy, vz);
            }
         }
      }
   }
}
