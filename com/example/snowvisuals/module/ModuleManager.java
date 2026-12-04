package com.example.snowvisuals.module;

import com.example.snowvisuals.SnowVisuals;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.module.misc.AnarchyFinder;
import com.example.snowvisuals.module.misc.AucSearch;
import com.example.snowvisuals.module.misc.AutoEvent;
import com.example.snowvisuals.module.misc.AutoLogin;
import com.example.snowvisuals.module.misc.AutoMessage;
import com.example.snowvisuals.module.misc.AutoReconnect;
import com.example.snowvisuals.module.misc.AutoResell;
import com.example.snowvisuals.module.misc.ChatHelper;
import com.example.snowvisuals.module.misc.ClanInvest;
import com.example.snowvisuals.module.misc.CustomSword;
import com.example.snowvisuals.module.misc.FTHelper;
import com.example.snowvisuals.module.misc.FakePlayer;
import com.example.snowvisuals.module.misc.FastLabel;
import com.example.snowvisuals.module.misc.FreeFPS;
import com.example.snowvisuals.module.misc.Freelook;
import com.example.snowvisuals.module.misc.HWHelper;
import com.example.snowvisuals.module.misc.Joiner;
import com.example.snowvisuals.module.misc.Macros;
import com.example.snowvisuals.module.misc.NoCapsLock;
import com.example.snowvisuals.module.misc.PickUpLogger;
import com.example.snowvisuals.module.misc.PvPSafe;
import com.example.snowvisuals.module.misc.StreamerMode;
import com.example.snowvisuals.module.misc.TotemTracker;
import com.example.snowvisuals.module.misc.Xeaklt;
import com.example.snowvisuals.module.player.AutoEat;
import com.example.snowvisuals.module.player.AutoSprint;
import com.example.snowvisuals.module.player.AutoSwap;
import com.example.snowvisuals.module.player.FastExp;
import com.example.snowvisuals.module.player.HealHelper;
import com.example.snowvisuals.module.player.ItemScroller;
import com.example.snowvisuals.module.player.LockSlot;
import com.example.snowvisuals.module.player.QuickRespawn;
import com.example.snowvisuals.module.player.ShiftTap;
import com.example.snowvisuals.module.player.TapeMouse;
import com.example.snowvisuals.module.render.Ambience;
import com.example.snowvisuals.module.render.Animations;
import com.example.snowvisuals.module.render.ArmorNotifier;
import com.example.snowvisuals.module.render.AspectRatio;
import com.example.snowvisuals.module.render.BlockOverlay;
import com.example.snowvisuals.module.render.Cape;
import com.example.snowvisuals.module.render.ChangeHand;
import com.example.snowvisuals.module.render.ClickGui;
import com.example.snowvisuals.module.render.Cooldowns;
import com.example.snowvisuals.module.render.Crosshair;
import com.example.snowvisuals.module.render.Cubes;
import com.example.snowvisuals.module.render.CustomHand;
import com.example.snowvisuals.module.render.CustomHitBox;
import com.example.snowvisuals.module.render.CustomModels;
import com.example.snowvisuals.module.render.CustomWorld;
import com.example.snowvisuals.module.render.EffectRemind;
import com.example.snowvisuals.module.render.Emotions;
import com.example.snowvisuals.module.render.Firefly;
import com.example.snowvisuals.module.render.FogBlur;
import com.example.snowvisuals.module.render.FrameESP;
import com.example.snowvisuals.module.render.FriendLabels;
import com.example.snowvisuals.module.render.FriendScreen;
import com.example.snowvisuals.module.render.Gamma;
import com.example.snowvisuals.module.render.GuiCustomized;
import com.example.snowvisuals.module.render.Hands;
import com.example.snowvisuals.module.render.Hats;
import com.example.snowvisuals.module.render.HitBubbles;
import com.example.snowvisuals.module.render.HitColor;
import com.example.snowvisuals.module.render.HitCounter;
import com.example.snowvisuals.module.render.HitRange;
import com.example.snowvisuals.module.render.Hud;
import com.example.snowvisuals.module.render.ItemHelper;
import com.example.snowvisuals.module.render.ItemPhysic;
import com.example.snowvisuals.module.render.JumpCircle;
import com.example.snowvisuals.module.render.Karaoke;
import com.example.snowvisuals.module.render.KillEffect;
import com.example.snowvisuals.module.render.MainMenu;
import com.example.snowvisuals.module.render.Markers;
import com.example.snowvisuals.module.render.MeteorFly;
import com.example.snowvisuals.module.render.NameTag;
import com.example.snowvisuals.module.render.NoFluids;
import com.example.snowvisuals.module.render.NoRender;
import com.example.snowvisuals.module.render.Optimization;
import com.example.snowvisuals.module.render.Particles;
import com.example.snowvisuals.module.render.PotionHighlight;
import com.example.snowvisuals.module.render.Prediction;
import com.example.snowvisuals.module.render.Saturation;
import com.example.snowvisuals.module.render.Scoreboard;
import com.example.snowvisuals.module.render.SeeInvisible;
import com.example.snowvisuals.module.render.ShulkerPreview;
import com.example.snowvisuals.module.render.SpeechBubbles;
import com.example.snowvisuals.module.render.Split;
import com.example.snowvisuals.module.render.SwingAnimation;
import com.example.snowvisuals.module.render.TargetESP;
import com.example.snowvisuals.module.render.TntTimer;
import com.example.snowvisuals.module.render.Trails;
import com.example.snowvisuals.module.render.ViewModel;
import com.example.snowvisuals.module.render.Wave;
import com.example.snowvisuals.module.render.WorldLines;
import com.example.snowvisuals.module.render.Zoom;
import com.example.snowvisuals.util.render.RenderUtil;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.class_243;
import net.minecraft.class_332;
import net.minecraft.class_4587;

public class ModuleManager {
   public static final ModuleManager INSTANCE = new ModuleManager();
   private static final double FAR_WORLD_COORD = 5000000.0;
   private static final double EXTREME_WORLD_COORD = 1.8E7;
   private static final double TELEPORT_DISTANCE_SQ = 262144.0;
   private static final long TELEPORT_SETTLE_MS = 2500L;
   private final List<Module> modules = new ArrayList<>();
   private final Map<Class<?>, Module> moduleByClass = new IdentityHashMap<>();
   private final Map<Class<?>, Long> lastRenderErrorLog = new IdentityHashMap<>();
   private final Set<Module> farWorldRenderModules = Collections.newSetFromMap(new IdentityHashMap<>());
   private class_243 lastWorldRenderCameraPos = null;
   private long lastFarWorldTeleportMs = 0L;

   private ModuleManager() {
      this.addModule(new QuickRespawn());
      this.addModule(new TapeMouse());
      this.addModule(new LockSlot());
      this.addModule(new ItemScroller());
      this.addModule(new ShiftTap());
      this.addModule(new AutoSprint());
      this.addModule(new MainMenu());
      this.addModule(new Hud());
      this.addModule(new NoRender());
      this.addModule(new SeeInvisible());
      this.addModule(new NoFluids());
      this.addModule(new Crosshair());
      this.addModule(new AspectRatio());
      this.addModule(new HitColor());
      this.addFarWorldRenderModule(new Ambience());
      this.addFarWorldRenderModule(new HitBubbles());
      this.addFarWorldRenderModule(new Cubes());
      this.addFarWorldRenderModule(new Particles());
      this.addFarWorldRenderModule(new JumpCircle());
      this.addFarWorldRenderModule(new Wave());
      this.addFarWorldRenderModule(new WorldLines());
      this.addModule(new HitRange());
      this.addModule(new HitCounter());
      this.addModule(new AutoSwap());
      this.addModule(new AutoEat());
      this.addModule(new CustomModels());
      this.addFarWorldRenderModule(new TargetESP());
      this.addModule(new FrameESP());
      this.addFarWorldRenderModule(new Trails());
      this.addModule(new CustomHitBox());
      this.addModule(new BlockOverlay());
      this.addModule(new TntTimer());
      this.addModule(new Cooldowns());
      this.addModule(new Scoreboard());
      this.addModule(new CustomWorld());
      this.addModule(new Emotions());
      this.addFarWorldRenderModule(new Split());
      this.addModule(new ItemPhysic());
      this.addFarWorldRenderModule(new Firefly());
      this.addFarWorldRenderModule(new KillEffect());
      this.addFarWorldRenderModule(new Prediction());
      this.addModule(new ItemHelper());
      this.addModule(new FTHelper());
      this.addModule(new AucSearch());
      this.addModule(new AutoReconnect());
      this.addModule(new PickUpLogger());
      this.addModule(new AutoEvent());
      this.addModule(new AutoResell());
      this.addModule(new ClanInvest());
      this.addModule(new AutoMessage());
      this.addModule(new AutoLogin());
      this.addModule(new NoCapsLock());
      this.addModule(new CustomSword());
      this.addModule(new HWHelper());
      this.addModule(new Joiner());
      this.addModule(new Macros());
      this.addModule(new PvPSafe());
      this.addModule(new ChangeHand());
      this.addModule(new CustomHand());
      this.addModule(new ViewModel());
      this.addModule(new ClickGui());
      this.addModule(new Markers());
      this.addFarWorldRenderModule(new Hats());
      this.addModule(new SwingAnimation());
      this.addModule(new StreamerMode());
      this.addModule(new FreeFPS());
      this.addModule(new Freelook());
      this.addModule(new FakePlayer());
      this.addModule(new NameTag());
      this.addModule(new Hands());
      this.addModule(new SpeechBubbles());
      this.addModule(new FastLabel());
      this.addModule(new Xeaklt());
      this.addModule(new TotemTracker());
      this.addModule(new Cape());
      this.addFarWorldRenderModule(new MeteorFly());
      this.addModule(new Zoom());
      this.addModule(new Gamma());
      this.addModule(new Animations());
      this.addModule(new FastExp());
      this.addModule(new ChatHelper());
      this.addModule(new FriendScreen());
      this.addFarWorldRenderModule(new FriendLabels());
      this.addFarWorldRenderModule(new Karaoke());
      this.addModule(new ArmorNotifier());
      this.addModule(new AnarchyFinder());
      this.addModule(new ShulkerPreview());
      this.addModule(new HealHelper());
      this.addModule(new EffectRemind());
      this.addModule(new GuiCustomized());
      this.addModule(new PotionHighlight());
      this.addModule(new Optimization());
      this.addModule(new Saturation());
      this.addModule(new FogBlur());
   }

   public <T extends Module> T getModule(Class<T> clazz) {
      return clazz.cast(this.moduleByClass.get(clazz));
   }

   private void addModule(Module module) {
      if (module != null && ModuleProfile.shouldRegister(module.getName())) {
         this.modules.add(module);
         this.moduleByClass.put(module.getClass(), module);
      }
   }

   private void addFarWorldRenderModule(Module module) {
      if (module != null && ModuleProfile.shouldRegister(module.getName())) {
         this.modules.add(module);
         this.moduleByClass.put(module.getClass(), module);
         this.farWorldRenderModules.add(module);
      }
   }

   public void onUpdate() {
      for (Module module : this.modules) {
         if (module.isEnabled()) {
            module.onTick();
         }
      }
   }

   public void onHudRender(class_332 context) {
      for (Module module : this.modules) {
         if (module.isEnabled()) {
            try {
               module.onHudRender(context);
            } catch (Throwable throwable) {
               this.reportRenderFailure(module, throwable);
            }
         }
      }
   }

   public void onWorldRender(WorldRenderContext context) {
      this.updateFarWorldTeleport(context);

      for (Module module : this.modules) {
         if (module.isEnabled() && !this.shouldSkipFarWorldRender(module, context)) {
            int depth = matrixDepth(context.matrixStack());

            try {
               module.onWorldRender(context);
            } catch (Throwable throwable) {
               this.reportRenderFailure(module, throwable);
            } finally {
               restoreMatrixStack(context.matrixStack(), depth);
               this.restoreWorldRenderState();
            }
         }
      }
   }

   public void reportRenderFailure(Module module, Throwable throwable) {
      if (module != null && throwable != null) {
         long now = System.currentTimeMillis();
         Long last = this.lastRenderErrorLog.get(module.getClass());
         if (last == null || now - last >= 10000L) {
            this.lastRenderErrorLog.put(module.getClass(), now);
            SnowVisuals.LOGGER.error("Render failure in module {} ({})", new Object[]{module.getName(), module.getClass().getSimpleName(), throwable});
         }
      }
   }

   private boolean shouldSkipFarWorldRender(Module module, WorldRenderContext context) {
      try {
         class_243 pos = context.camera().method_71156();
         double maxCoord = Math.max(Math.abs(pos.field_1352), Math.abs(pos.field_1350));
         if (maxCoord >= 1.8E7) {
            return this.farWorldRenderModules.contains(module)
               || module instanceof CustomModels
               || module instanceof CustomHitBox
               || module instanceof BlockOverlay;
         } else {
            return maxCoord < 5000000.0
               ? false
               : this.farWorldRenderModules.contains(module) && System.currentTimeMillis() - this.lastFarWorldTeleportMs < 2500L;
         }
      } catch (Throwable ignored) {
         return false;
      }
   }

   private void updateFarWorldTeleport(WorldRenderContext context) {
      try {
         class_243 pos = context.camera().method_71156();
         double maxCoord = Math.max(Math.abs(pos.field_1352), Math.abs(pos.field_1350));
         if (this.lastWorldRenderCameraPos != null && maxCoord >= 5000000.0 && pos.method_1025(this.lastWorldRenderCameraPos) > 262144.0) {
            this.lastFarWorldTeleportMs = System.currentTimeMillis();
         }

         this.lastWorldRenderCameraPos = pos;
      } catch (Throwable var5) {
      }
   }

   private void restoreWorldRenderState() {
      try {
         RenderUtil.resetShaderColor();
      } catch (Throwable var2) {
      }
   }

   public static int matrixDepth(class_4587 matrices) {
      try {
         for (Field field : matrices.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            if (field.get(matrices) instanceof Collection collection) {
               return collection.size();
            }
         }
      } catch (Throwable var7) {
      }

      return -1;
   }

   public static void restoreMatrixStack(class_4587 matrices, int depth) {
      if (depth >= 0) {
         try {
            while (matrixDepth(matrices) > depth) {
               matrices.method_22909();
            }
         } catch (Throwable var3) {
         }
      }
   }

   public static void clearMatrixStack(class_4587 matrices) {
      try {
         while (!matrices.method_67795()) {
            matrices.method_22909();
         }
      } catch (Throwable var2) {
      }
   }

   public List<Module> getModules() {
      return this.modules;
   }

   public List<Module> getModulesByCategory(Category category) {
      return this.modules.stream().filter(module -> module.getCategory() == category).collect(Collectors.toList());
   }
}
