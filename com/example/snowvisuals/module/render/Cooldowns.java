package com.example.snowvisuals.module.render;

import com.example.snowvisuals.mixin.accessor.ItemCooldownManagerAccessor;
import com.example.snowvisuals.mixin.accessor.ItemCooldownManagerEntryAccessor;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import java.util.Locale;
import net.minecraft.class_1796;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_332;

public class Cooldowns extends Module {
   private final BooleanSetting hotbar = new BooleanSetting("Хотбар", true);
   private final BooleanSetting inventory = new BooleanSetting("Инвентарь", true);

   public Cooldowns() {
      super("Cooldowns", "Показывает кулдауны в слотах", Category.VISUALS);
      this.addSettings(this.hotbar, this.inventory);
   }

   public static void renderHotbarCooldown(class_332 context, class_1799 stack, int x, int y) {
      Cooldowns module = ModuleManager.INSTANCE.getModule(Cooldowns.class);
      if (module != null && module.isEnabled() && module.hotbar.getValue()) {
         renderCooldown(context, stack, x, y);
      }
   }

   public static void renderInventoryCooldown(class_332 context, class_1799 stack, int x, int y) {
      Cooldowns module = ModuleManager.INSTANCE.getModule(Cooldowns.class);
      if (module != null && module.isEnabled() && module.inventory.getValue()) {
         renderCooldown(context, stack, x, y);
      }
   }

   private static void renderCooldown(class_332 context, class_1799 stack, int x, int y) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && stack != null && !stack.method_7960()) {
         float seconds = getRemainingSeconds(stack);
         if (!(seconds <= 0.0F)) {
            String text = seconds >= 10.0F ? String.valueOf((int)Math.ceil(seconds)) : String.format(Locale.US, "%.1f", seconds);
            context.method_25294(x, y, x + 16, y + 16, 1996488704);
            int textWidth = mc.field_1772.method_1727(text);
            int textX = x + 8 - textWidth / 2;
            int textY = y + 5;
            context.method_51448().pushMatrix();

            try {
               context.method_51448().translate(0.0F, 0.0F);
               context.method_51433(mc.field_1772, text, textX, textY, -1, true);
            } finally {
               context.method_51448().popMatrix();
            }
         }
      }
   }

   private static float getRemainingSeconds(class_1799 stack) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && !stack.method_7960()) {
         class_1796 manager = mc.field_1724.method_7357();
         if (!manager.method_7904(stack)) {
            return 0.0F;
         } else {
            ItemCooldownManagerAccessor accessor = (ItemCooldownManagerAccessor)manager;
            if (accessor.getEntries().get(manager.method_62836(stack)) instanceof ItemCooldownManagerEntryAccessor entry) {
               float tickDelta = mc.method_61966().method_60637(true);
               float remainingTicks = entry.getEndTick() - (accessor.getTick() + tickDelta);
               return Math.max(0.0F, remainingTicks / 20.0F);
            } else {
               return manager.method_7905(stack, 0.0F) * 10.0F;
            }
         }
      } else {
         return 0.0F;
      }
   }
}
