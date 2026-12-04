package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.client.gui.hud.Notifications;
import com.example.snowvisuals.command.CommandManager;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.Particles;
import com.example.snowvisuals.util.item.TotemUtil;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public class TotemTracker extends Module {
   public TotemTracker() {
      super("TotemTracker", "Отслеживает потерю тотема игроками", Category.MISC);
   }

   public void onTotemPop(class_1297 entity) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null && entity instanceof class_1657 player && this.isInFieldOfView(player)) {
         boolean enchanted = false;
         class_1799 main = player.method_6047();
         class_1799 off = player.method_6079();
         if (TotemUtil.isEnchantedTotem(main)) {
            enchanted = true;
         } else if (TotemUtil.isEnchantedTotem(off)) {
            enchanted = true;
         }

         CommandManager.addChatMessage("Игрок " + player.method_5477().getString() + " потерял тотем. Зачарован: " + (enchanted ? "да" : "нет"));
         Notifications.postMessage("Тотем: " + player.method_5477().getString() + (enchanted ? " (зачар.)" : " (не зачар.)"));
         Particles particles = ModuleManager.INSTANCE.getModule(Particles.class);
         if (particles != null && particles.isEnabled()) {
            particles.spawnTotemParticles(player);
         }
      }
   }

   private boolean isInFieldOfView(class_1657 player) {
      if (player == this.mc.field_1724) {
         return true;
      }

      class_243 eyePos = this.mc.field_1724.method_5836(1.0F);
      class_243 targetPos = player.method_5829().method_1005();
      class_243 toTarget = targetPos.method_1020(eyePos);
      double lengthSquared = toTarget.method_1027();
      if (lengthSquared < 1.0E-4) {
         return true;
      }

      class_243 look = this.mc.field_1724.method_5828(1.0F).method_1029();
      class_243 direction = toTarget.method_1029();
      double dot = look.method_1026(direction);
      double fov = 90.0;

      try {
         fov = ((Integer)this.mc.field_1690.method_41808().method_41753()).intValue();
      } catch (Throwable var14) {
      }

      fov = class_3532.method_15350(fov + 20.0, 30.0, 170.0);
      return dot >= Math.cos(Math.toRadians(fov * 0.5));
   }
}
