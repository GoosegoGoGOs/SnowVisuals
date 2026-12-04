package com.example.snowvisuals.client;

import com.example.snowvisuals.client.gui.render.IconRender;
import com.example.snowvisuals.client.gui.render.TextRender;
import com.example.snowvisuals.cosmetics.CosmeticsManager;
import com.example.snowvisuals.util.render.RenderUtil;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.class_2960;
import net.minecraft.class_3300;

public class SnowVisualsClient$1 implements SimpleSynchronousResourceReloadListener {
   SnowVisualsClient$1(SnowVisualsClient this$0) {
   }

   public class_2960 getFabricId() {
      return class_2960.method_60655("snowvisuals", "reload_gui_icons");
   }

   public void method_14491(class_3300 manager) {
      RenderUtil.onResourcesReloaded();
      IconRender.reload();
      TextRender.reload();
      CosmeticsManager.INSTANCE.load();
   }
}
