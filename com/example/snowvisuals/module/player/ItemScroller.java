package com.example.snowvisuals.module.player;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_310;

public class ItemScroller extends Module {
   private static final Set<Integer> processedSlots = new HashSet<>();
   private static boolean dragging = false;

   public ItemScroller() {
      super("ItemScroller", "Быстрое перекладывание предметов", Category.PLAYER);
   }

   public static void startDrag(class_1735 initialSlot) {
      dragging = true;
      processedSlots.clear();
      if (initialSlot != null && initialSlot.method_7681()) {
         processedSlots.add(initialSlot.field_7874);
      }
   }

   public static void onDragOver(class_1735 slot, class_1703 handler) {
      if (dragging && slot != null && !slot.method_7677().method_7960() && !processedSlots.contains(slot.field_7874)) {
         moveSlot(slot, handler);
      }
   }

   public static void stopDrag() {
      dragging = false;
      processedSlots.clear();
   }

   public static boolean isDragging() {
      return dragging;
   }

   private static void moveSlot(class_1735 slot, class_1703 handler) {
      if (slot != null && !slot.method_7677().method_7960()) {
         processedSlots.add(slot.field_7874);
         class_310 mc = class_310.method_1551();
         if (mc.field_1761 != null && mc.field_1724 != null) {
            mc.field_1761.method_2906(handler.field_7763, slot.field_7874, 0, class_1713.field_7794, mc.field_1724);
         }
      }
   }
}
