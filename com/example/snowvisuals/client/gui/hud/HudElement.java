package com.example.snowvisuals.client.gui.hud;

import net.minecraft.class_332;

public interface HudElement {
   String id();

   float x();

   float y();

   float width();

   float height();

   boolean hasContent();

   void render(class_332 var1, Hud var2);
}
