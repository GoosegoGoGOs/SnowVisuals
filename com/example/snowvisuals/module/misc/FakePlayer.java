package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.StringSetting;
import com.mojang.authlib.GameProfile;
import java.util.Random;
import java.util.UUID;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_2398;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3966;
import net.minecraft.class_745;
import net.minecraft.class_1297.class_5529;

public class FakePlayer extends Module {
   public static final BooleanSetting armor = new BooleanSetting("В броне", true);
   public static final BooleanSetting totem = new BooleanSetting("С тотемом", true);
   public static final StringSetting name = new StringSetting("Введите имя", "FakePlayer");
   private class_745 fakePlayer;
   private boolean wasSwinging = false;
   private String lastName = "FakePlayer";

   public FakePlayer() {
      super("FakePlayer", "Спавнит фейкового игрока", Category.MISC);
      this.addSettings(armor, totem, name);
   }

   public class_745 getFakePlayer() {
      return this.fakePlayer;
   }

   @Override
   public void onEnable() {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         this.spawnFakePlayer();
      } else {
         this.setEnabled(false);
      }
   }

   private void updateEquipment() {
      if (this.fakePlayer != null) {
         if (armor.getValue()) {
            this.fakePlayer.method_5673(class_1304.field_6169, new class_1799(class_1802.field_22027));
            this.fakePlayer.method_5673(class_1304.field_6174, new class_1799(class_1802.field_22028));
            this.fakePlayer.method_5673(class_1304.field_6172, new class_1799(class_1802.field_22029));
            this.fakePlayer.method_5673(class_1304.field_6166, new class_1799(class_1802.field_22030));
            this.fakePlayer.method_5673(class_1304.field_6173, new class_1799(class_1802.field_22022));
         } else {
            this.fakePlayer.method_5673(class_1304.field_6169, class_1799.field_8037);
            this.fakePlayer.method_5673(class_1304.field_6174, class_1799.field_8037);
            this.fakePlayer.method_5673(class_1304.field_6172, class_1799.field_8037);
            this.fakePlayer.method_5673(class_1304.field_6166, class_1799.field_8037);
            this.fakePlayer.method_5673(class_1304.field_6173, class_1799.field_8037);
         }

         if (totem.getValue()) {
            this.fakePlayer.method_6122(class_1268.field_5810, new class_1799(class_1802.field_8288));
         } else {
            this.fakePlayer.method_6122(class_1268.field_5810, class_1799.field_8037);
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.fakePlayer != null && this.mc.field_1687 != null) {
         this.mc.field_1687.method_2945(this.fakePlayer.method_5628(), class_5529.field_26999);
         this.fakePlayer = null;
      }
   }

   @Override
   public void onTick() {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         if (this.fakePlayer != null && !this.fakePlayer.method_5805()) {
         }

         if (this.fakePlayer != null) {
            String desiredName = name.getValue();
            if (desiredName == null || desiredName.isBlank()) {
               desiredName = "FakePlayer";
            }

            if (!desiredName.equals(this.lastName)) {
               this.respawnFakePlayer(desiredName);
            }
         }

         this.updateEquipment();
         if (this.mc.field_1724.field_6252 && !this.wasSwinging) {
            class_239 class_2392 = this.mc.field_1765;
            class_3966 hitResult;
            if (this.mc.field_1765 instanceof class_3966 && (hitResult = (class_3966)class_2392).method_17782() == this.fakePlayer) {
               this.handleHit();
            }
         }

         this.wasSwinging = this.mc.field_1724.field_6252;
      } else {
         this.setEnabled(false);
      }
   }

   private void handleHit() {
      try {
         this.fakePlayer.method_5711((byte)2);
         this.mc
            .field_1687
            .method_43128(
               null,
               this.fakePlayer.method_23317(),
               this.fakePlayer.method_23318(),
               this.fakePlayer.method_23321(),
               class_3417.field_15115,
               class_3419.field_15248,
               1.0F,
               1.0F
            );
         if (totem.getValue()) {
            this.mc.field_1713.method_3051(this.fakePlayer, class_2398.field_11220, 30);
            this.mc
               .field_1687
               .method_43128(
                  null,
                  this.fakePlayer.method_23317(),
                  this.fakePlayer.method_23318(),
                  this.fakePlayer.method_23321(),
                  class_3417.field_14931,
                  class_3419.field_15248,
                  1.0F,
                  1.0F
               );
            this.fakePlayer.method_5711((byte)35);
            TotemTracker totemTracker = ModuleManager.INSTANCE.getModule(TotemTracker.class);
            if (totemTracker != null && totemTracker.isEnabled()) {
               totemTracker.onTotemPop(this.fakePlayer);
            }

            this.fakePlayer.method_6122(class_1268.field_5810, new class_1799(class_1802.field_8288));
         }
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   private void spawnFakePlayer() {
      try {
         String desiredName = name.getValue();
         if (desiredName == null || desiredName.isBlank()) {
            desiredName = "FakePlayer";
         }

         this.lastName = desiredName;
         this.fakePlayer = new class_745(this.mc.field_1687, new GameProfile(UUID.randomUUID(), desiredName));
         this.fakePlayer.method_5838(-10000 - new Random().nextInt(10000));
         this.fakePlayer.method_5719(this.mc.field_1724);
         this.fakePlayer.method_5847(this.mc.field_1724.method_5791());
         this.fakePlayer.method_5636(this.mc.field_1724.method_73188());
         this.fakePlayer.method_31548().method_7377(this.mc.field_1724.method_31548());
         this.fakePlayer.field_5960 = true;
         this.fakePlayer.method_5875(true);
         this.fakePlayer.method_5684(true);
         this.updateEquipment();
         this.mc.field_1687.method_53875(this.fakePlayer);
      } catch (Exception e) {
         e.printStackTrace();
         this.setEnabled(false);
      }
   }

   private void respawnFakePlayer(String desiredName) {
      try {
         if (this.fakePlayer != null && this.mc.field_1687 != null) {
            this.mc.field_1687.method_2945(this.fakePlayer.method_5628(), class_5529.field_26999);
         }

         this.lastName = desiredName;
         this.fakePlayer = new class_745(this.mc.field_1687, new GameProfile(UUID.randomUUID(), desiredName));
         this.fakePlayer.method_5838(-10000 - new Random().nextInt(10000));
         this.fakePlayer.method_5719(this.mc.field_1724);
         this.fakePlayer.method_5847(this.mc.field_1724.method_5791());
         this.fakePlayer.method_5636(this.mc.field_1724.method_73188());
         this.fakePlayer.method_31548().method_7377(this.mc.field_1724.method_31548());
         this.fakePlayer.field_5960 = true;
         this.fakePlayer.method_5875(true);
         this.fakePlayer.method_5684(true);
         this.updateEquipment();
         this.mc.field_1687.method_53875(this.fakePlayer);
      } catch (Exception e) {
         e.printStackTrace();
      }
   }
}
