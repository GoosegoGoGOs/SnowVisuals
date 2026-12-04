package com.example.snowvisuals.client.hud;

import com.example.snowvisuals.client.gui.IrcChatMessengerScreen;
import com.example.snowvisuals.live.LiveScriptManager;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.Hud;
import com.example.snowvisuals.module.render.Scoreboard;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_9779;

public class HUD implements HudRenderCallback {
   private final class_310 mc = class_310.method_1551();

   public void onHudRender(class_332 context, class_9779 tickCounter) {
      if (!this.mc.field_1690.field_1842) {
         Hud hudModule = ModuleManager.INSTANCE.getModule(Hud.class);
         if (hudModule == null || hudModule.isEnabled()) {
            com.example.snowvisuals.client.gui.hud.Hud.INSTANCE.render(context);
         }

         boolean hideNonScoreboardModules = this.mc.method_53526().method_53536();

         for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (module.isEnabled() && !(module instanceof Hud) && (!hideNonScoreboardModules || module instanceof Scoreboard)) {
               try {
                  module.onHudRender(context);
               } catch (Throwable var9) {
                  ModuleManager.INSTANCE.reportRenderFailure(module, var9);
               }
            }
         }

         try {
            LiveScriptManager.INSTANCE.render2D(context, tickCounter.method_60637(false));
         } catch (Throwable var8) {
         }
      }
   }

   public void renderNotifications(class_332 context, class_9779 tickCounter) {
      if (!this.mc.field_1690.field_1842) {
         Hud hudModule = ModuleManager.INSTANCE.getModule(Hud.class);
         if (hudModule == null || hudModule.isEnabled()) {
            com.example.snowvisuals.client.gui.hud.Hud.INSTANCE.renderNotifications(context);
         }

         IrcChatMessengerScreen.renderToasts(context, tickCounter.method_60637(false));
      }
   }
}
