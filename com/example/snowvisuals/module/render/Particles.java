package com.example.snowvisuals.module.render;

import com.example.snowvisuals.compat.AuraRender;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.ActionSetting;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ColorSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.MultiBooleanSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1297;
import net.minecraft.class_156;
import net.minecraft.class_1684;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Matrix4f;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class Particles extends Module {
   static final int MAX_PARTICLES = 240;
   static final double MAX_RENDER_DISTANCE_SQ = 4096.0;
   public static final List<String> BUILT_IN_MODES = List.of(
      "Звёздочки", "Сердечко", "Снежинки", "Доллар", "Корона", "Череп", "Крест", "Молния", "Куб", "Блум", "Рандом"
   );
   public static final MultiBooleanSetting mode = new MultiBooleanSetting(
      "Режим", "Звёздочки", "Сердечко", "Снежинки", "Доллар", "Корона", "Череп", "Крест", "Молния", "Куб", "Блум", "Рандом"
   );
   public static final BooleanSetting rainbow = new BooleanSetting("Разноцветные", true);
   public static final BooleanSetting customColor = new BooleanSetting("Свой цвет", false, () -> !rainbow.getValue());
   public static final ColorSetting clientColor = new ColorSetting("Цвет", new Color(255, 255, 255), () -> !rainbow.getValue() && customColor.getValue());
   public static final MultiBooleanSetting triggers = new MultiBooleanSetting("Когда применять", "Удар", "Бег", "Прыжок", "Перка", "В мире", "Тотем");
   public static final ModeSetting flightLogic = new ModeSetting("Логика полёта", "Свободный полёт", "Свободный полёт", "Взлёт", "Падение");
   public static final NumberSetting speed = new NumberSetting("Скорость", 1.0, 0.1, 5.0, 0.1);
   public static final NumberSetting lifeTime = new NumberSetting("Время жизни", 20.0, 1.0, 100.0, 1.0);
   public static final NumberSetting size = new NumberSetting("Размер", 1.0, 0.1, 3.0, 0.1);
   public static final NumberSetting attackAmount = new NumberSetting("Кол-во при атаке", 5.0, 1.0, 50.0, 1.0, () -> triggers.isEnabled("Удар"));
   public static final NumberSetting jumpAmount = new NumberSetting("Кол-во при прыжке", 5.0, 1.0, 50.0, 1.0, () -> triggers.isEnabled("Прыжок"));
   public static final NumberSetting worldAmount = new NumberSetting("Кол-во в мире", 1.0, 0.0, 10.0, 1.0, () -> triggers.isEnabled("В мире"));
   public static final NumberSetting sprintAmount = new NumberSetting("Кол-во при беге", 2.0, 1.0, 20.0, 1.0, () -> triggers.isEnabled("Бег"));
   public static final NumberSetting totemAmount = new NumberSetting("Кол-во при тотеме", 15.0, 1.0, 50.0, 1.0, () -> triggers.isEnabled("Тотем"));
   public static final BooleanSetting glow = new BooleanSetting("Свечение", true);
   public static final NumberSetting glowIntensity = new NumberSetting("Сила свечения", 0.35, 0.05, 1.0, 0.05, () -> glow.getValue());
   public static final ActionSetting addCustom = new ActionSetting("Добавить свой PNG...", Particles::pickCustomPng);
   public static final ActionSetting openFolder = new ActionSetting("Открыть папку PNG", Particles::openCustomFolder);
   final List<Particles$CustomParticle> particles = new ArrayList<>();
   final List<Particles$CustomParticle> renderParticlesScratch = new ArrayList<>(240);
   final Map<class_2960, List<Particles$CustomParticle>> renderBucketsScratch = new LinkedHashMap<>();
   final Random random = new Random();
   final Queue<Particles$TimedPos> posHistory = new ArrayDeque<>();
   class_1297 currentTotemTarget = null;
   long totemStartTime = 0L;
   boolean spawningTotemParticles = false;
   static final long totemSpawnDuration = 1000L;
   long lastWorldSpawnMs = 0L;
   long lastPearlScanMs = 0L;
   long lastSprintSpawnMs = 0L;
   static final class_2960 STAR = class_2960.method_60655("snowvisuals", "textures/particles/star.png");
   static final class_2960 HEART = class_2960.method_60655("snowvisuals", "textures/particles/heart.png");
   static final class_2960 SNOWFLAKE = class_2960.method_60655("snowvisuals", "textures/particles/snowflake.png");
   static final class_2960 DOLLAR = class_2960.method_60655("snowvisuals", "textures/particles/dollar.png");
   static final class_2960 CROWN = class_2960.method_60655("snowvisuals", "textures/particles/crown.png");
   static final class_2960 SKULL = class_2960.method_60655("snowvisuals", "textures/particles/ded.png");
   static final class_2960 CREST = class_2960.method_60655("snowvisuals", "textures/particles/crest.png");
   static final class_2960 LIGHTNING = class_2960.method_60655("snowvisuals", "textures/particles/light.png");
   static final class_2960 CUBE = class_2960.method_60655("snowvisuals", "textures/particles/cube.png");
   static final class_2960 BLOOM = class_2960.method_60655("snowvisuals", "textures/bloom.png");
   static final class_2960 GLOW_TEXTURE = class_2960.method_60655("snowvisuals", "textures/glow.png");
   static final class_2960[] PARTICLE_TEXTURES = new class_2960[]{STAR, HEART, SNOWFLAKE, DOLLAR, CROWN, SKULL, CREST, LIGHTNING, CUBE};
   static final float SPRINT_AMOUNT_FACTOR = 0.5F;
   static final Map<String, class_2960> CUSTOM_PNG_MAP = new ConcurrentHashMap<>();

   public Particles() {
      super("Particles", "Кастомные партиклы и свои PNG картинки", Category.VISUALS);
      this.addSettings(
         mode,
         flightLogic,
         rainbow,
         customColor,
         clientColor,
         triggers,
         speed,
         lifeTime,
         size,
         attackAmount,
         jumpAmount,
         worldAmount,
         sprintAmount,
         totemAmount,
         glow,
         glowIntensity,
         addCustom,
         openFolder
      );
      reloadCustomPngs();
   }

   static File getCustomParticlesFolder() {
      class_310 client = class_310.method_1551();
      File runDirectory = client != null && client.field_1697 != null ? client.field_1697 : new File(".");
      File folder = new File(runDirectory, "SnowVisuals/custom_particles");
      if (!folder.exists()) {
         folder.mkdirs();
      }

      return folder;
   }

   public static synchronized void reloadCustomPngs() {
      File[] files = getCustomParticlesFolder().listFiles();
      ArrayList<String> modes = new ArrayList<>(BUILT_IN_MODES);
      CUSTOM_PNG_MAP.clear();
      if (files != null) {
         Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));

         for (File file : files) {
            String lowerName = file.getName().toLowerCase(Locale.ROOT);
            if (file.isFile()
               && !file.getName().startsWith(".")
               && (lowerName.endsWith(".png") || lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".webp"))) {
               String displayName = file.getName().replaceFirst("[.][^.]+$", "");
               String safeName = lowerName.replaceAll("[^a-z0-9]", "_");
               class_2960 identifier = class_2960.method_60655("snowvisuals", "custom_particle_" + safeName);

               try {
                  BufferedImage image = ImageIO.read(file);
                  class_310 client = class_310.method_1551();
                  if (image != null && client != null && client.method_1531() != null) {
                     int width = image.getWidth();
                     int height = image.getHeight();
                     int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
                     class_1011 nativeImage = new class_1011(width, height, false);

                     for (int y = 0; y < height; y++) {
                        for (int x = 0; x < width; x++) {
                           nativeImage.method_61941(x, y, pixels[y * width + x]);
                        }
                     }

                     class_1043 texture = new class_1043(() -> "custom_particle_" + safeName, nativeImage);
                     texture.method_4524();
                     client.method_1531().method_4616(identifier, texture);
                     CUSTOM_PNG_MAP.put(displayName, identifier);
                     if (!modes.contains(displayName)) {
                        modes.add(displayName);
                     }
                  }
               } catch (Throwable throwable) {
                  throwable.printStackTrace();
               }
            }
         }
      }

      mode.setValues(modes);
   }

   public static void pickCustomPng() {
      new Thread(
            () -> {
               try {
                  MemoryStack stack = MemoryStack.stackPush();

                  String selectedPath;
                  try {
                     PointerBuffer filters = stack.mallocPointer(5);
                     filters.put(stack.UTF8("*.png"));
                     filters.put(stack.UTF8("*.jpg"));
                     filters.put(stack.UTF8("*.jpeg"));
                     filters.put(stack.UTF8("*.webp"));
                     filters.put(stack.UTF8("*.*"));
                     filters.flip();
                     selectedPath = TinyFileDialogs.tinyfd_openFileDialog(
                        "Выберите картинку для партикла", "", filters, "PNG и изображения (*.png, *.jpg)", false
                     );
                  } catch (Throwable var5) {
                     if (stack != null) {
                        try {
                           stack.close();
                        } catch (Throwable var4) {
                           var5.addSuppressed(var4);
                        }
                     }

                     throw var5;
                  }

                  if (stack != null) {
                     stack.close();
                  }

                  if (selectedPath == null || selectedPath.isEmpty()) {
                     return;
                  }

                  File source = new File(selectedPath);
                  if (!source.isFile()) {
                     return;
                  }

                  Files.copy(source.toPath(), new File(getCustomParticlesFolder(), source.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                  class_310 client = class_310.method_1551();
                  if (client != null) {
                     String cleanName = source.getName().replaceFirst("[.][^.]+$", "");
                     client.execute(
                        () -> {
                           reloadCustomPngs();
                           mode.set(cleanName, true);
                           if (client.field_1724 != null) {
                              client.field_1724
                                 .method_7353(class_2561.method_43470("§a[SnowVisuals] §fКастомный партикл §e" + cleanName + " §fуспешно добавлен!"), false);
                           }
                        }
                     );
                  }
               } catch (Throwable throwable) {
                  throwable.printStackTrace();
               }
            },
            "snowvisuals-Particle-Picker"
         )
         .start();
   }

   public static void openCustomFolder() {
      try {
         class_156.method_668().method_672(getCustomParticlesFolder());
      } catch (Throwable var1) {
      }
   }

   @Override
   public void onEnable() {
      reloadCustomPngs();
   }

   public void spawnTotemParticles(class_1297 target) {
      if (triggers.isEnabled("Тотем") && target != null) {
         this.currentTotemTarget = target;
         this.totemStartTime = System.currentTimeMillis();
         this.spawningTotemParticles = true;
      }
   }

   public void onEvent(String event, class_243 pos) {
      if (triggers.isEnabled(event)) {
         int amount = (int)attackAmount.getValue().doubleValue();
         String logic = flightLogic.getValue();
         if (event.equals("Прыжок")) {
            amount = (int)jumpAmount.getValue().doubleValue();

            for (int i = 0; i < amount; i++) {
               class_243 motion = new class_243(
                  (this.random.nextDouble() - 0.5) * speed.getValue() * 0.5,
                  this.random.nextDouble() * 0.5 * speed.getValue() * 0.5,
                  (this.random.nextDouble() - 0.5) * speed.getValue() * 0.5
               );
               Particles$ParticleChoice choice = this.pickParticle();
               this.addParticle(
                  new Particles$CustomParticle(
                     this, pos, motion, (float)lifeTime.getValue().doubleValue(), this.getClientColor(choice.isCustom), choice.texture, logic
                  )
               );
            }
         } else {
            float hitSpread = 0.72F;

            for (int i = 0; i < amount; i++) {
               class_243 motion = new class_243(
                  (this.random.nextDouble() - 0.5) * speed.getValue() * hitSpread,
                  (this.random.nextDouble() - 0.5) * speed.getValue() * hitSpread,
                  (this.random.nextDouble() - 0.5) * speed.getValue() * hitSpread
               );
               Particles$ParticleChoice choice = this.pickParticle();
               this.addParticle(
                  new Particles$CustomParticle(
                     this, pos, motion, (float)lifeTime.getValue().doubleValue(), this.getClientColor(choice.isCustom), choice.texture, logic
                  )
               );
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         long nowMs = System.currentTimeMillis();
         Iterator<Particles$CustomParticle> it = this.particles.iterator();

         while (it.hasNext()) {
            Particles$CustomParticle p = it.next();
            p.update();
            if (p.isDead()) {
               it.remove();
            }
         }

         if (triggers.isEnabled("В мире")) {
            int amount = nowMs - this.lastWorldSpawnMs >= 100L ? (int)worldAmount.getValue().doubleValue() : 0;
            if (amount > 0) {
               this.lastWorldSpawnMs = nowMs;
            }

            for (int i = 0; i < amount; i++) {
               double x = this.mc.field_1724.method_23317() + (this.random.nextDouble() - 0.5) * 32.0;
               double y = this.mc.field_1724.method_23318() + this.random.nextDouble() * 21.0 - 5.0;
               double z = this.mc.field_1724.method_23321() + (this.random.nextDouble() - 0.5) * 32.0;
               Particles$ParticleChoice choice = this.pickParticle();
               this.addParticle(
                  new Particles$CustomParticle(
                     this,
                     new class_243(x, y, z),
                     new class_243(
                        (this.random.nextDouble() - 0.5) * 0.1 * speed.getValue(),
                        (this.random.nextDouble() - 0.5) * 0.1 * speed.getValue(),
                        (this.random.nextDouble() - 0.5) * 0.1 * speed.getValue()
                     ),
                     (float)lifeTime.getValue().doubleValue(),
                     this.getClientColor(choice.isCustom),
                     choice.texture,
                     flightLogic.getValue()
                  )
               );
            }
         }

         if (triggers.isEnabled("Перка")) {
            for (class_1297 entity : this.shouldScanPearls(nowMs) ? this.mc.field_1687.method_18112() : Collections.emptyList()) {
               if (entity instanceof class_1684) {
                  for (int i2 = 0; i2 < 3; i2++) {
                     class_243 pPos = entity.method_73189();
                     Particles$ParticleChoice choice2 = this.pickParticle();
                     this.addParticle(
                        new Particles$CustomParticle(
                           this,
                           new class_243(
                              pPos.field_1352 + (this.random.nextDouble() - 0.5),
                              pPos.field_1351 + this.random.nextDouble() * entity.method_17682(),
                              pPos.field_1350 + (this.random.nextDouble() - 0.5)
                           ),
                           new class_243((this.random.nextDouble() - 0.5) * 0.1, (this.random.nextDouble() - 0.5) * 0.1, (this.random.nextDouble() - 0.5) * 0.1),
                           (float)lifeTime.getValue().doubleValue(),
                           this.getClientColor(choice2.isCustom),
                           choice2.texture,
                           flightLogic.getValue()
                        )
                     );
                  }
               }
            }
         }

         if (triggers.isEnabled("Бег")) {
            this.posHistory.add(new Particles$TimedPos(nowMs, this.mc.field_1724.method_73189()));

            while (!this.posHistory.isEmpty() && nowMs - this.posHistory.peek().time > 1000L) {
               this.posHistory.poll();
            }

            if (this.mc.field_1724.field_6250 != 0.0F || this.mc.field_1724.field_6212 != 0.0F) {
               class_243 spawnPos = this.mc.field_1724.method_73189();
               long targetTime = nowMs - 250L;

               for (Particles$TimedPos tp : this.posHistory) {
                  if (tp.time >= targetTime) {
                     spawnPos = tp.pos;
                     break;
                  }
               }

               int amount = nowMs - this.lastSprintSpawnMs >= 50L ? Math.max(1, Math.round(sprintAmount.getValue().floatValue() * 0.5F)) : 0;
               if (amount > 0) {
                  this.lastSprintSpawnMs = nowMs;
               }

               for (int i3 = 0; i3 < amount; i3++) {
                  Particles$ParticleChoice choice3 = this.pickParticle();
                  this.addParticle(
                     new Particles$CustomParticle(
                        this,
                        new class_243(
                           spawnPos.field_1352 + (this.random.nextDouble() - 0.5),
                           spawnPos.field_1351 + this.random.nextDouble() * this.mc.field_1724.method_17682(),
                           spawnPos.field_1350 + (this.random.nextDouble() - 0.5)
                        ),
                        new class_243((this.random.nextDouble() - 0.5) * 0.1, (this.random.nextDouble() - 0.5) * 0.1, (this.random.nextDouble() - 0.5) * 0.1),
                        (float)lifeTime.getValue().doubleValue(),
                        this.getClientColor(choice3.isCustom),
                        choice3.texture,
                        flightLogic.getValue()
                     )
                  );
               }
            }
         }

         if (this.spawningTotemParticles && triggers.isEnabled("Тотем")) {
            if (nowMs - this.totemStartTime <= 1000L && this.currentTotemTarget != null) {
               int amount = (int)totemAmount.getValue().doubleValue();

               for (int i = 0; i < amount; i++) {
                  double x = this.currentTotemTarget.method_23317() + (this.random.nextDouble() - 0.5) * 1.5;
                  double y = this.currentTotemTarget.method_23318() + this.random.nextDouble() * 2.0;
                  double z = this.currentTotemTarget.method_23321() + (this.random.nextDouble() - 0.5) * 1.5;
                  Particles$ParticleChoice choice = this.pickParticle();
                  this.addParticle(
                     new Particles$CustomParticle(
                        this,
                        new class_243(x, y, z),
                        new class_243(
                           (this.random.nextDouble() - 0.5) * 0.4 * speed.getValue(),
                           (this.random.nextDouble() - 0.5) * 0.4 * speed.getValue(),
                           (this.random.nextDouble() - 0.5) * 0.4 * speed.getValue()
                        ),
                        (float)lifeTime.getValue().doubleValue(),
                        this.getClientColor(choice.isCustom),
                        choice.texture,
                        flightLogic.getValue()
                     )
                  );
               }
            } else {
               this.spawningTotemParticles = false;
               this.currentTotemTarget = null;
            }
         }
      }
   }

   @Override
   public void onWorldRender(WorldRenderContext context) {
      if (!this.particles.isEmpty()) {
         List<Particles$CustomParticle> renderParticles = this.renderParticlesScratch;
         renderParticles.clear();
         renderParticles.addAll(this.particles);
         if (!renderParticles.isEmpty()) {
            class_4587 matrices = context.matrixStack();
            class_243 cameraPos = context.camera().method_71156();
            renderParticles.sort((a, b) -> Double.compare(b.pos.method_1025(cameraPos), a.pos.method_1025(cameraPos)));
            float tickDelta = this.mc.method_61966().method_60637(true);

            for (Entry<class_2960, List<Particles$CustomParticle>> entry : this.collectRenderBuckets(renderParticles).entrySet()) {
               class_289 tessellator = class_289.method_1348();
               class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);

               for (Particles$CustomParticle p : entry.getValue()) {
                  this.renderParticle(p, matrices, buffer, cameraPos, tickDelta);
               }

               AuraRender.drawTextured(buffer, AuraRender.POS_TEX_COLOR_QUADS, entry.getKey());
            }

            if (glow.getValue()) {
               this.renderGlowPass(renderParticles, matrices, cameraPos, tickDelta);
            }
         }
      }
   }

   Map<class_2960, List<Particles$CustomParticle>> collectRenderBuckets(List<Particles$CustomParticle> renderParticles) {
      for (List<Particles$CustomParticle> bucket : this.renderBucketsScratch.values()) {
         bucket.clear();
      }

      for (Particles$CustomParticle particle : renderParticles) {
         if (particle.texture != null) {
            this.renderBucketsScratch.computeIfAbsent(particle.texture, ignored -> new ArrayList<>()).add(particle);
         }
      }

      this.renderBucketsScratch.entrySet().removeIf(entry -> entry.getValue().isEmpty());
      return this.renderBucketsScratch;
   }

   void renderGlowPass(List<Particles$CustomParticle> renderParticles, class_4587 matrices, class_243 cameraPos, float tickDelta) {
      class_289 tess = class_289.method_1348();
      class_287 buf = tess.method_60827(class_5596.field_27382, class_290.field_1575);
      float glowScale = (float)(size.getValue() * 0.5);
      boolean useOcclusion = renderParticles.size() <= 32 && Math.abs(cameraPos.field_1352) < 1000000.0 && Math.abs(cameraPos.field_1350) < 1000000.0;
      int glowStride = Optimization.customGlowStride();

      for (int i = 0; i < renderParticles.size(); i += glowStride) {
         Particles$CustomParticle p = renderParticles.get(i);
         double x = class_3532.method_16436(tickDelta, p.prevPos.field_1352, p.pos.field_1352);
         double dx = x - cameraPos.field_1352;
         double z;
         double dz;
         double y;
         double dy;
         if (!(
               dx * dx
                     + (dy = (y = class_3532.method_16436(tickDelta, p.prevPos.field_1351, p.pos.field_1351)) - cameraPos.field_1351) * dy
                     + (dz = (z = class_3532.method_16436(tickDelta, p.prevPos.field_1350, p.pos.field_1350)) - cameraPos.field_1350) * dz
                  > Optimization.customEffectDistanceSq()
            )
            && (!useOcclusion || !this.isOccluded(cameraPos, new class_243(x, y, z)))) {
            float visLife = p.getVisualLife(tickDelta);
            float lifeRatio = p.maxLife > 1.0E-4F ? class_3532.method_15363(visLife / p.maxLife, 0.0F, 1.0F) : 0.0F;
            float fade = lifeRatio * lifeRatio * (3.0F - 2.0F * lifeRatio);
            float alpha = class_3532.method_15363(fade * glowIntensity.getValue().floatValue(), 0.0F, 1.0F);
            if (!(alpha <= 0.04F)) {
               matrices.method_22903();

               try {
                  matrices.method_22904(dx, dy, dz);
                  matrices.method_22907(this.mc.field_1773.method_19418().method_23767());
                  float s = p.scale * glowScale;
                  matrices.method_22905(s, s, s);
                  Matrix4f matrix = matrices.method_23760().method_23761();
                  int c = p.color;
                  int r = c >> 16 & 0xFF;
                  int g = c >> 8 & 0xFF;
                  int b = c & 0xFF;
                  int a = Math.max(0, (int)(255.0F * alpha));
                  buf.method_22918(matrix, -1.0F, 1.0F, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, a);
                  buf.method_22918(matrix, -1.0F, -1.0F, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, a);
                  buf.method_22918(matrix, 1.0F, -1.0F, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, a);
                  buf.method_22918(matrix, 1.0F, 1.0F, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, a);
               } finally {
                  matrices.method_22909();
               }
            }
         }
      }

      AuraRender.drawTextured(buf, AuraRender.POS_TEX_COLOR_QUADS_ADD, GLOW_TEXTURE);
   }

   boolean isOccluded(class_243 from, class_243 to) {
      if (this.mc.field_1687 == null) {
         return false;
      }

      class_3965 hit = this.mc.field_1687.method_17742(new class_3959(from, to, class_3960.field_17558, class_242.field_1348, this.mc.field_1724));
      return hit != null && hit.method_17783() == class_240.field_1332 && hit.method_17784().method_1025(from) + 0.04 < to.method_1025(from);
   }

   boolean renderParticle(Particles$CustomParticle p, class_4587 matrices, class_287 buffer, class_243 cameraPos, float tickDelta) {
      double x = class_3532.method_16436(tickDelta, p.prevPos.field_1352, p.pos.field_1352);
      double dx = x - cameraPos.field_1352;
      double dz;
      double dy;
      if (dx * dx
            + (dy = class_3532.method_16436(tickDelta, p.prevPos.field_1351, p.pos.field_1351) - cameraPos.field_1351) * dy
            + (dz = class_3532.method_16436(tickDelta, p.prevPos.field_1350, p.pos.field_1350) - cameraPos.field_1350) * dz
         > Optimization.customEffectDistanceSq()) {
         return false;
      }

      matrices.method_22903();

      try {
         matrices.method_22904(dx, dy, dz);
         matrices.method_22907(this.mc.field_1773.method_19418().method_23767());
         float rot = class_3532.method_16439(tickDelta, p.prevRotation, p.rotation);
         matrices.method_22907(class_7833.field_40718.rotationDegrees(rot));
         float s = (float)(p.scale * size.getValue() * 0.2);
         matrices.method_22905(s, s, s);
         Matrix4f matrix = matrices.method_23760().method_23761();
         float visLife = p.getVisualLife(tickDelta);
         float lifeRatio = p.maxLife > 1.0E-4F ? class_3532.method_15363(visLife / p.maxLife, 0.0F, 1.0F) : 0.0F;
         float fade = lifeRatio * lifeRatio * (3.0F - 2.0F * lifeRatio);
         int alpha = Math.min(255, Math.max(0, (int)(255.0F * fade)));
         int c = p.color;
         int r = c >> 16 & 0xFF;
         int g = c >> 8 & 0xFF;
         int b = c & 0xFF;
         if (alpha <= 0) {
            return false;
         }

         buffer.method_22918(matrix, -1.0F, 1.0F, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, alpha);
         buffer.method_22918(matrix, -1.0F, -1.0F, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, alpha);
         buffer.method_22918(matrix, 1.0F, -1.0F, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, alpha);
         buffer.method_22918(matrix, 1.0F, 1.0F, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, alpha);
         return true;
      } finally {
         matrices.method_22909();
      }
   }

   Particles$ParticleChoice pickParticle() {
      String chosen = null;
      int activeCount = 0;

      for (String m : mode.getValues()) {
         if (mode.isEnabled(m)) {
            if (this.random.nextInt(++activeCount) == 0) {
               chosen = m;
            }
         }
      }

      if (chosen == null) {
         chosen = "Звёздочки";
      }

      if (CUSTOM_PNG_MAP.containsKey(chosen)) {
         return new Particles$ParticleChoice(CUSTOM_PNG_MAP.get(chosen), true);
      }

      if ("Рандом".equals(chosen)) {
         return new Particles$ParticleChoice(PARTICLE_TEXTURES[this.random.nextInt(PARTICLE_TEXTURES.length)], false);
      }

      class_2960 tex = switch (chosen) {
         case "Сердечко" -> HEART;
         case "Снежинки" -> SNOWFLAKE;
         case "Доллар" -> DOLLAR;
         case "Корона" -> CROWN;
         case "Череп" -> SKULL;
         case "Крест" -> CREST;
         case "Молния" -> LIGHTNING;
         case "Куб" -> CUBE;
         case "Блум" -> BLOOM;
         default -> STAR;
      };
      return new Particles$ParticleChoice(tex, false);
   }

   int getClientColor(boolean isCustom) {
      if (rainbow.getValue()) {
         return Color.HSBtoRGB((float)(System.currentTimeMillis() % 2000L) / 2000.0F, 0.8F, 1.0F);
      } else if (customColor.getValue()) {
         return clientColor.getValue();
      } else {
         return isCustom ? -1 : ThemeManager.INSTANCE.getVisualModulesColor();
      }
   }

   void addParticle(Particles$CustomParticle particle) {
      if (this.particles.size() < Optimization.customParticleLimit()) {
         this.particles.add(particle);
      }
   }

   boolean shouldScanPearls(long nowMs) {
      if (nowMs - this.lastPearlScanMs < 75L) {
         return false;
      }

      this.lastPearlScanMs = nowMs;
      return true;
   }

   public boolean isSolidBlock(class_2338 pos) {
      if (this.mc.field_1687 == null) {
         return false;
      }

      class_2680 state = this.mc.field_1687.method_8320(pos);
      return !state.method_26215() && !state.method_26220(this.mc.field_1687, pos).method_1110();
   }

   static class_310 access$000(Particles x0) {
      return x0.mc;
   }
}
