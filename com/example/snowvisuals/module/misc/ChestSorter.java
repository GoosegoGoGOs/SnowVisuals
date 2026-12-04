package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.setting.NumberSetting;
import com.example.snowvisuals.util.render.RenderUtil;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_332;
import net.minecraft.class_465;
import net.minecraft.class_490;
import net.minecraft.class_7923;
import net.minecraft.class_9334;

public class ChestSorter extends Module {
   final BooleanSetting autoSort = new BooleanSetting("Auto Sort", false);
   final ModeSetting order = new ModeSetting("Order", "Loadout", "Loadout", "Name", "Count");
   final NumberSetting delay = new NumberSetting("Delay", 2.0, 0.0, 10.0, 1.0);
   final Queue<ChestSorter$Swap> swaps = new ArrayDeque<>();
   int lastSyncId = -1;
   int delayTicks;

   public ChestSorter() {
      super("ChestSorter", "Sorts chest resources neatly", Category.MISC);
      this.addSettings(this.autoSort, this.order, this.delay);
   }

   @Override
   public void onEnable() {
      this.swaps.clear();
      this.lastSyncId = -1;
   }

   @Override
   public void onTick() {
      if (this.mc != null && this.mc.field_1724 != null && this.mc.field_1761 != null) {
         if (this.mc.field_1755 instanceof class_465 screen && !(this.mc.field_1755 instanceof class_490)) {
            class_1703 handler = screen.method_17577();
            if (this.autoSort.getValue() && handler.field_7763 != this.lastSyncId && this.swaps.isEmpty()) {
               this.requestSort();
            }

            if (!this.swaps.isEmpty() && this.delayTicks-- <= 0) {
               this.delayTicks = this.delay.getIntValue();
               this.runNextSwap(handler);
            }
         } else {
            this.swaps.clear();
            this.lastSyncId = -1;
         }
      }
   }

   public void requestSort() {
      this.swaps.clear();
      if (this.mc != null && this.mc.field_1724 != null && this.mc.field_1755 instanceof class_465 screen && !(this.mc.field_1755 instanceof class_490)) {
         class_1703 handler = screen.method_17577();
         if (handler.method_34255().method_7960()) {
            List<class_1735> chestSlots = this.chestSlots(handler);
            if (chestSlots.size() >= 2) {
               this.lastSyncId = handler.field_7763;
               ArrayList<class_1799> current = new ArrayList<>(chestSlots.size());

               for (class_1735 slot : chestSlots) {
                  current.add(slot.method_7677().method_7972());
               }

               ArrayList<class_1799> sorted = new ArrayList<>(current);
               sorted.sort(this.stackComparator());
               boolean[] fixed = new boolean[current.size()];

               for (int i = 0; i < current.size(); i++) {
                  if (!fixed[i] && !this.equivalentForSort(current.get(i), sorted.get(i))) {
                     int j = this.findMatching(current, sorted.get(i), fixed, i + 1);
                     if (j >= 0) {
                        this.swaps.add(new ChestSorter$Swap(chestSlots.get(i).field_7874, chestSlots.get(j).field_7874));
                        class_1799 tmp = current.get(i);
                        current.set(i, current.get(j));
                        current.set(j, tmp);
                        fixed[i] = true;
                     }
                  } else {
                     fixed[i] = true;
                  }
               }

               this.delayTicks = 0;
            }
         }
      }
   }

   public static void renderSortButton(class_332 context, class_465<?> screen, int mouseX, int mouseY, int guiX, int guiY, int backgroundWidth) {
      ChestSorter module = ModuleManager.INSTANCE.getModule(ChestSorter.class);
      if (module != null && module.isEnabled() && module.canShowButton(screen)) {
         int bx = guiX + backgroundWidth - 24;
         int by = guiY + 5;
         boolean hover = mouseX >= bx && mouseX <= bx + 20 && mouseY >= by && mouseY <= by + 20;
         int fill = hover ? -399099064 : -400547028;
         int border = hover ? -10520321 : -12960182;
         RenderUtil.drawRoundedRect(context, bx, by, 20.0F, 20.0F, 4.0F, fill);
         RenderUtil.drawBorder(context, bx, by, 20, 20, border);
         context.method_51427(new class_1799(class_1802.field_8239), bx + 2, by + 2);
      }
   }

   public static boolean mouseClickedSortButton(class_465<?> screen, double mouseX, double mouseY, int button, int guiX, int guiY, int backgroundWidth) {
      ChestSorter module = ModuleManager.INSTANCE.getModule(ChestSorter.class);
      if (button == 0 && module != null && module.isEnabled() && module.canShowButton(screen)) {
         int bx = guiX + backgroundWidth - 24;
         int by = guiY + 5;
         if (!(mouseX < bx) && !(mouseX > bx + 20) && !(mouseY < by) && !(mouseY > by + 20)) {
            module.requestSort();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   boolean canShowButton(class_465<?> screen) {
      if (this.mc != null && this.mc.field_1724 != null && screen != null && !(screen instanceof class_490)) {
         class_1703 handler = screen.method_17577();

         for (class_1735 slot : handler.field_7761) {
            if (slot.field_7871 != this.mc.field_1724.method_31548()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   void runNextSwap(class_1703 handler) {
      if (handler.method_34255() != null && !handler.method_34255().method_7960()) {
         this.swaps.clear();
      } else {
         ChestSorter$Swap swap = this.swaps.poll();
         if (swap != null && swap.from != swap.to) {
            this.mc.field_1761.method_2906(handler.field_7763, swap.from, 0, class_1713.field_7790, this.mc.field_1724);
            this.mc.field_1761.method_2906(handler.field_7763, swap.to, 0, class_1713.field_7790, this.mc.field_1724);
            this.mc.field_1761.method_2906(handler.field_7763, swap.from, 0, class_1713.field_7790, this.mc.field_1724);
         }
      }
   }

   List<class_1735> chestSlots(class_1703 handler) {
      ArrayList<class_1735> slots = new ArrayList<>();

      for (class_1735 slot : handler.field_7761) {
         if (slot.field_7871 != this.mc.field_1724.method_31548()) {
            slots.add(slot);
         }
      }

      return slots;
   }

   Comparator<class_1799> stackComparator() {
      return (a, b) -> {
         boolean ae = a.method_7960();
         boolean be = b.method_7960();
         if (!ae && !be) {
            int mode = switch (this.order.getValue().toLowerCase(Locale.ROOT)) {
               case "name" -> this.compareName(a, b);
               case "count" -> this.compareCount(a, b);
               default -> this.compareLoadout(a, b);
            };
            if (mode != 0) {
               return mode;
            }

            int count = Integer.compare(b.method_7947(), a.method_7947());
            return count != 0 ? count : this.compareName(a, b);
         } else {
            return ae == be ? 0 : (ae ? 1 : -1);
         }
      };
   }

   int compareLoadout(class_1799 a, class_1799 b) {
      int group = Integer.compare(this.group(a), this.group(b));
      if (group != 0) {
         return group;
      }

      int sub = Integer.compare(this.subGroup(a), this.subGroup(b));
      return sub != 0 ? sub : this.compareType(a, b);
   }

   int group(class_1799 stack) {
      if (stack.method_7960()) {
         return 99;
      } else {
         String id = this.itemId(stack);
         if (this.isArmor(stack)) {
            return 0;
         } else if (this.isSword(stack, id)) {
            return 1;
         } else if (this.isTool(stack, id)) {
            return 2;
         } else if (this.isBuff(stack, id)) {
            return 3;
         } else if (this.isConsumable(stack, id)) {
            return 4;
         } else {
            return this.isBlockOrResource(id) ? 5 : 6;
         }
      }
   }

   int subGroup(class_1799 stack) {
      String id = this.itemId(stack);
      class_10192 equippable = (class_10192)stack.method_58694(class_9334.field_54196);
      if (equippable != null) {
         class_1304 slot = equippable.comp_3174();
         if (slot == class_1304.field_6169) {
            return 0;
         }

         if (slot == class_1304.field_6174) {
            return 1;
         }

         if (slot == class_1304.field_6172) {
            return 2;
         }

         if (slot == class_1304.field_6166) {
            return 3;
         }

         if (slot == class_1304.field_6171) {
            return 4;
         }
      }

      if (id.contains("netherite")) {
         return 0;
      } else if (id.contains("diamond")) {
         return 1;
      } else if (id.contains("iron")) {
         return 2;
      } else if (id.contains("gold")) {
         return 3;
      } else if (id.contains("stone")) {
         return 4;
      } else if (id.contains("wood")) {
         return 5;
      } else if (id.contains("pickaxe")) {
         return 0;
      } else if (id.contains("axe")) {
         return 1;
      } else if (id.contains("shovel")) {
         return 2;
      } else if (id.contains("hoe")) {
         return 3;
      } else if (id.contains("potion")) {
         return 0;
      } else if (id.contains("golden_apple")) {
         return 1;
      } else if (id.contains("totem")) {
         return 2;
      } else {
         return id.contains("ender_pearl") ? 3 : 10;
      }
   }

   boolean isArmor(class_1799 stack) {
      class_10192 equippable = (class_10192)stack.method_58694(class_9334.field_54196);
      return equippable != null && equippable.comp_3174().method_46643();
   }

   boolean isSword(class_1799 stack, String id) {
      return id.contains("_sword") || id.endsWith(":mace") || stack.method_57826(class_9334.field_55878) && !this.isTool(stack, id);
   }

   boolean isTool(class_1799 stack, String id) {
      return id.contains("_pickaxe")
         || id.contains("_axe")
         || id.contains("_shovel")
         || id.contains("_hoe")
         || id.contains("trident")
         || stack.method_57826(class_9334.field_50077);
   }

   boolean isBuff(class_1799 stack, String id) {
      return stack.method_57826(class_9334.field_49651)
         || stack.method_31574(class_1802.field_8463)
         || stack.method_31574(class_1802.field_8367)
         || id.contains("potion")
         || id.contains("totem");
   }

   boolean isConsumable(class_1799 stack, String id) {
      return stack.method_57826(class_9334.field_50075)
         || stack.method_57826(class_9334.field_53964)
         || stack.method_31574(class_1802.field_8634)
         || id.contains("firework_rocket")
         || id.contains("experience_bottle");
   }

   boolean isBlockOrResource(String id) {
      return id.contains("_block")
         || id.contains("_ore")
         || id.contains("_ingot")
         || id.contains("_nugget")
         || id.contains("_gem")
         || id.contains("diamond")
         || id.contains("emerald")
         || id.contains("redstone")
         || id.contains("lapis")
         || id.contains("coal")
         || id.contains("quartz")
         || id.contains("netherite")
         || id.contains("cobblestone")
         || id.contains("stone")
         || id.contains("wood")
         || id.contains("log")
         || id.contains("planks");
   }

   int compareType(class_1799 a, class_1799 b) {
      return this.itemId(a).compareTo(this.itemId(b));
   }

   int compareName(class_1799 a, class_1799 b) {
      return a.method_7964().getString().compareToIgnoreCase(b.method_7964().getString());
   }

   int compareCount(class_1799 a, class_1799 b) {
      int count = Integer.compare(b.method_7947(), a.method_7947());
      return count != 0 ? count : this.compareLoadout(a, b);
   }

   String itemId(class_1799 stack) {
      return class_7923.field_41178.method_10221(stack.method_7909()).toString().toLowerCase(Locale.ROOT);
   }

   int findMatching(List<class_1799> current, class_1799 desired, boolean[] fixed, int start) {
      for (int i = start; i < current.size(); i++) {
         if (!fixed[i] && this.equivalentForSort(current.get(i), desired)) {
            return i;
         }
      }

      return -1;
   }

   boolean equivalentForSort(class_1799 a, class_1799 b) {
      return !a.method_7960() && !b.method_7960() ? class_1799.method_31577(a, b) && a.method_7947() == b.method_7947() : a.method_7960() && b.method_7960();
   }
}
