package com.example.snowvisuals.client;

import com.example.snowvisuals.account.AccountManager;
import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.client.gui.hud.Notifications;
import com.example.snowvisuals.client.hud.HUD;
import com.example.snowvisuals.command.CommandManager;
import com.example.snowvisuals.compat.WorldRenderContext;
import com.example.snowvisuals.config.ConfigManager;
import com.example.snowvisuals.cosmetics.CosmeticsManager;
import com.example.snowvisuals.cosmetics.CosmeticsNetworkClient;
import com.example.snowvisuals.live.LiveScriptManager;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.misc.AutoEvent;
import com.example.snowvisuals.module.misc.AutoLogin;
import com.example.snowvisuals.module.misc.Globals;
import com.example.snowvisuals.module.render.ClickGui;
import com.example.snowvisuals.module.render.FogBlur;
import com.example.snowvisuals.module.render.GuiCustomized;
import com.example.snowvisuals.module.render.Hud;
import com.example.snowvisuals.module.render.Saturation;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.theme.ThemeManager;
import com.example.snowvisuals.util.MessengerService;
import com.example.snowvisuals.util.integration.DiscordRPC;
import com.example.snowvisuals.util.policy.HolyServerPolicy;
import com.example.snowvisuals.util.render.StableWorldFrameCapture;
import com.example.snowvisuals.util.render.gui.Gifs;
import com.example.snowvisuals.util.render.gui.LiveUploader;
import com.example.snowvisuals.util.server.AutoReconnectTracker;
import com.example.snowvisuals.util.web.DpiBypassProxy;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.AllowChat;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.class_124;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_3264;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_307;

public class SnowVisualsClient implements ClientModInitializer {
   static class_304 openGuiKey;
   static boolean clickGuiBindWasPressed;

   public void onInitializeClient() {
      DpiBypassProxy.enable();
      FontManager.init();
      ResourceManagerHelper.get(class_3264.field_14188).registerReloadListener(new SnowVisualsClient$1(this));
      CosmeticsManager.INSTANCE.load();
      ThemeManager.INSTANCE.init();
      openGuiKey = KeyBindingHelper.registerKeyBinding(
         new class_304("key.SnowVisuals.opengui", class_307.field_1668, 344, class_11900.method_74698(class_2960.method_60655("snowvisuals", "main")))
      );
      ClientSendMessageEvents.ALLOW_CHAT.register((AllowChat)message -> !CommandManager.INSTANCE.execute(message));
      this.registerRenderCallbacks();
      this.registerLogicCallbacks();
      ClientPlayConnectionEvents.JOIN.register((Join)(handler, sender, client) -> {
         AutoReconnectTracker.captureCurrentServer(client);
         HolyServerPolicy.enforceDisabledModulesForCurrentServer();
         CosmeticsNetworkClient.INSTANCE.sendHello();
         CosmeticsNetworkClient.INSTANCE.requestSync();
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> AutoReconnectTracker.handleDisconnect());
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)client -> {
         AccountManager.restoreSelectedSession();
         Gifs.init();
         GuiCustomized.updateModes();
         ConfigManager.INSTANCE.loadConfig("default");
         ThemeManager.INSTANCE.loadPersistedSelectedTheme();
         CosmeticsNetworkClient.INSTANCE.init();
         LiveScriptManager.INSTANCE.init();
         DiscordRPC.start();
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> {
         LiveScriptManager.INSTANCE.clearVisuals();
         ConfigManager.INSTANCE.saveConfig("default");
         DiscordRPC.shutdown();
      });
   }

   void registerRenderCallbacks() {
      HUD hudRenderer = new HUD();
      HudRenderCallback.EVENT.register(hudRenderer);
      HudElementRegistry.attachElementAfter(
         VanillaHudElements.CROSSHAIR, class_2960.method_60655("snowvisuals", "notifications_above_crosshair"), hudRenderer::renderNotifications
      );
      WorldRenderEvents.END_MAIN.register((EndMain)fabricContext -> {
         StableWorldFrameCapture.captureCleanWorld();
         FogBlur.renderIfEnabled();
         Saturation.renderIfEnabled();
         WorldRenderContext context = new WorldRenderContext(fabricContext);
         int depth = ModuleManager.matrixDepth(context.matrixStack());

         try {
            ModuleManager.INSTANCE.onWorldRender(context);
            CosmeticsManager.INSTANCE.renderWorld(context);
            LiveScriptManager.INSTANCE.render3D(context);
         } catch (Throwable var7) {
         } finally {
            ModuleManager.restoreMatrixStack(context.matrixStack(), depth);
            ModuleManager.clearMatrixStack(context.matrixStack());
         }
      });
   }

   void registerLogicCallbacks() {
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         LiveScriptManager.INSTANCE.tick();
         MessengerService.tick();
         CosmeticsNetworkClient.INSTANCE.tick();
         LiveUploader.tick();
         Globals.tick();
         boolean guiToggleRequested = false;

         while (openGuiKey.method_1436()) {
            guiToggleRequested = true;
         }

         if (client.field_1724 != null) {
            Integer clickGuiBind = ClickGui.openBind.getValue();
            boolean clickGuiPressed = clickGuiBind != null && clickGuiBind != -1 && BindSetting.isPressed(client.method_22683().method_4490(), clickGuiBind);
            guiToggleRequested |= clickGuiPressed && !clickGuiBindWasPressed;
            clickGuiBindWasPressed = clickGuiPressed;
         } else {
            clickGuiBindWasPressed = false;
         }

         if (guiToggleRequested) {
            boolean handledByScreen = ClickGui.consumeToggleHandledByScreen();
            if (!handledByScreen && !BindSetting.shouldBlockKeyInput()) {
               ClickGui.toggleMainGui(client);
            }
         }

         if (client.field_1724 != null) {
            ModuleManager.INSTANCE.onUpdate();

            for (Module module : ModuleManager.INSTANCE.getModules()) {
               if (module.getKey() != 0) {
                  boolean isPressed = BindSetting.isPressed(client.method_22683().method_4490(), module.getKey());
                  if (isPressed && !module.wasPressed && !BindSetting.shouldBlockKeyInput() && !HolyServerPolicy.shouldBlockKeybindToggle(module)) {
                     module.toggle();
                  }

                  module.wasPressed = isPressed;
               }
            }
         } else {
            Hud hudModule = ModuleManager.INSTANCE.getModule(Hud.class);
            if (hudModule != null && hudModule.isEnabled()) {
               hudModule.onTick();
            }
         }
      });
      ClientReceiveMessageEvents.GAME.register((Game)(message, overlay) -> {
         String text = class_124.method_539(message.getString());
         if (text == null) {
            text = message.getString();
         }

         AutoLogin autoLogin = ModuleManager.INSTANCE.getModule(AutoLogin.class);
         if (autoLogin != null && autoLogin.isEnabled()) {
            autoLogin.onGameMessage(text);
         }

         if (text.startsWith("[") && text.contains("]")) {
            int idx = text.indexOf(93);
            if (idx >= 0 && idx + 1 < text.length()) {
               text = text.substring(idx + 1).trim();
            }
         }

         if (text.contains("Координаты:")) {
            String coords = text.substring(text.indexOf("Координаты:") + "Координаты:".length()).trim();
            if (!coords.isEmpty()) {
               if (Hud.notifications.getValue()) {
                  Notifications.postMessage(Hud.text("Ивент активен: ", "Event active: ") + coords);
               }

               AutoEvent autoEvent = ModuleManager.INSTANCE.getModule(AutoEvent.class);
               if (autoEvent != null && autoEvent.isEnabled() && autoEvent.autoPoint.getValue()) {
                  double[] parsed = parseCoords(coords);
                  if (parsed != null) {
                     CommandManager.INSTANCE.execute(".gps " + parsed[0] + " " + parsed[1]);
                  }
               }
            }
         }

         if ((text.contains("До следующего ивента:") || text.contains("Начнётся через")) && Hud.notifications.getValue()) {
            String notification = text;
            if (Hud.isEnglish()) {
               notification = text.replace("До следующего ивента:", "Until next event:").replace("Начнётся через", "Starts in");
            }

            Notifications.postMessage(notification);
         }
      });
   }

   static double[] parseCoords(String text) {
      Matcher matcher = Pattern.compile("-?\\d+(?:[.,]\\d+)?").matcher(text);
      double[] values = new double[3];
      int count = 0;

      while (matcher.find() && count < 3) {
         String value = matcher.group().replace(',', '.');

         try {
            values[count++] = Double.parseDouble(value);
         } catch (NumberFormatException var6) {
         }
      }

      if (count >= 3) {
         return new double[]{values[0], values[2]};
      } else {
         return count == 2 ? new double[]{values[0], values[1]} : null;
      }
   }
}
