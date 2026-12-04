package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.client.gui.font.FontManager;
import com.example.snowvisuals.inventory.InventoryPresetManager;
import com.example.snowvisuals.inventory.InventoryPresetManager$MissingEntry;
import com.example.snowvisuals.inventory.InventoryPresetManager$Preset;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.ClickGui;
import com.example.snowvisuals.util.render.RenderUtil;
import java.awt.Color;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_490;

public class InventoryManager extends Module {
   private static String activePresetName;
   private static float missingScroll;

   public InventoryManager() {
      super("Inventory Manager", "Save and preview inventory presets", Category.MISC);
   }

   @Override
   public void onEnable() {
      if (this.mc != null && this.mc.field_1724 != null) {
         this.mc.execute(() -> {
            if (!(this.mc.field_1755 instanceof class_490)) {
               this.mc.method_1507(new class_490(this.mc.field_1724));
            }
         });
      }
   }

   public static void setActivePreset(String presetName) {
      activePresetName = presetName;
   }

   public static InventoryPresetManager$Preset getActivePreset() {
      InventoryPresetManager$Preset preset = InventoryPresetManager.INSTANCE.findPreset(activePresetName);
      return preset != null ? preset : InventoryPresetManager.INSTANCE.getFallbackPreset();
   }

   public static void renderInventoryOverlay(class_332 context, int mouseX, int mouseY, int guiX, int guiY, int backgroundWidth) {
      class_310 client = class_310.method_1551();
      InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
      if (module != null && module.isEnabled() && client.field_1724 != null) {
         InventoryPresetManager$Preset preset = getActivePreset();
         if (preset != null) {
            List<InventoryPresetManager$MissingEntry> entries = InventoryPresetManager.INSTANCE.getMissingEntries(preset);
            int panelX = guiX + backgroundWidth + 8;
            int panelY = guiY + 8;
            int panelW = 78;
            int panelH = Math.max(46, Math.min(142, entries.size() * 21 + 25));
            RenderUtil.drawRoundedRect(context, panelX, panelY, panelW, panelH, 4.0F, ClickGui.applyBackgroundOpacity(new Color(15, 15, 23, 214).getRGB()));
            int titleColor = entries.isEmpty() ? new Color(94, 230, 132).getRGB() : new Color(238, 74, 92).getRGB();
            FontManager.drawCustomTextScaled(context, entries.isEmpty() ? "Ready" : "Не хватает:", panelX + 7, panelY + 7, titleColor, false, 0.31F);
            if (!entries.isEmpty()) {
               int listY = panelY + 22;
               int listH = panelH - 26;
               int maxScroll = Math.max(0, entries.size() * 21 - listH);
               missingScroll = Math.max(0.0F, Math.min(missingScroll, maxScroll));
               context.method_44379(panelX, listY, panelX + panelW, panelY + panelH - 3);
               float y = listY - missingScroll;

               for (InventoryPresetManager$MissingEntry entry : entries) {
                  boolean hover = mouseX >= panelX + 4 && mouseX <= panelX + panelW - 4 && mouseY >= y - 1.0F && mouseY <= y + 19.0F;
                  if (hover) {
                     RenderUtil.drawRoundedRect(context, panelX + 4, y - 1.0F, panelW - 8, 20.0F, 3.0F, new Color(255, 255, 255, 24).getRGB());
                  }

                  drawTinyStack(context, entry.stack().toItemStack(), panelX + 7, Math.round(y + 1.0F));
                  FontManager.drawCustomTextScaled(context, "x" + entry.missingCount(), panelX + 29, y + 6.0F, -1, false, 0.32F);
                  y += 21.0F;
               }

               context.method_44380();
            }
         }
      }
   }

   public static boolean mouseClickedInventoryOverlay(double mouseX, double mouseY, int button, int guiX, int guiY, int backgroundWidth) {
      class_310 client = class_310.method_1551();
      InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
      if (button == 0 && module != null && module.isEnabled() && client.field_1724 != null) {
         InventoryPresetManager$Preset preset = getActivePreset();
         List<InventoryPresetManager$MissingEntry> entries = InventoryPresetManager.INSTANCE.getMissingEntries(preset);
         int panelX = guiX + backgroundWidth + 8;
         int panelY = guiY + 8;
         int panelW = 78;
         int panelH = Math.max(46, Math.min(142, entries.size() * 21 + 25));
         if (!(mouseX < panelX) && !(mouseX > panelX + panelW) && !(mouseY < panelY) && !(mouseY > panelY + panelH)) {
            float y = panelY + 22 - missingScroll;

            for (InventoryPresetManager$MissingEntry entry : entries) {
               if (mouseX >= panelX + 4 && mouseX <= panelX + panelW - 4 && mouseY >= y - 1.0F && mouseY <= y + 19.0F) {
                  AucSearch.searchStack(client, entry.stack().toItemStack());
                  client.field_1724.method_7346();
                  return true;
               }

               y += 21.0F;
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean mouseScrolledInventoryOverlay(double mouseX, double mouseY, double amount, int guiX, int guiY, int backgroundWidth) {
      InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
      if (module != null && module.isEnabled()) {
         InventoryPresetManager$Preset preset = getActivePreset();
         List<InventoryPresetManager$MissingEntry> entries = InventoryPresetManager.INSTANCE.getMissingEntries(preset);
         int panelX = guiX + backgroundWidth + 8;
         int panelY = guiY + 8;
         int panelW = 78;
         int panelH = Math.max(46, Math.min(142, entries.size() * 21 + 25));
         if (!(mouseX < panelX) && !(mouseX > panelX + panelW) && !(mouseY < panelY) && !(mouseY > panelY + panelH)) {
            int maxScroll = Math.max(0, entries.size() * 21 - (panelH - 26));
            missingScroll = Math.max(0.0F, Math.min(maxScroll, missingScroll - (float)amount * 18.0F));
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void drawTinyStack(class_332 context, class_1799 stack, int x, int y) {
      RenderUtil.drawRoundedRect(context, x - 1, y - 1, 18.0F, 18.0F, 3.0F, new Color(255, 255, 255, 18).getRGB());
      if (!stack.method_7960()) {
         context.method_51427(stack, x, y);
      }
   }
}
