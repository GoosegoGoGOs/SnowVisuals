package com.example.snowvisuals.inventory;

import com.google.gson.JsonObject;
import java.util.Objects;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class InventoryPresetManager$SavedStack {
   String itemId;
   int count;

   public InventoryPresetManager$SavedStack(String itemId, int count) {
      this.itemId = itemId;
      this.count = count;
   }

   public String itemId() {
      return this.itemId;
   }

   public int count() {
      return this.count;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o instanceof InventoryPresetManager$SavedStack other
            ? Objects.equals(this.itemId, other.itemId) && Objects.equals(this.count, other.count)
            : false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.itemId, this.count);
   }

   @Override
   public String toString() {
      return "InventoryPresetManager$SavedStack[itemId=" + this.itemId + ", count=" + this.count + "]";
   }

   public static InventoryPresetManager$SavedStack empty() {
      return new InventoryPresetManager$SavedStack("minecraft:air", 0);
   }

   public static InventoryPresetManager$SavedStack from(class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         class_2960 id = class_7923.field_41178.method_10221(stack.method_7909());
         return new InventoryPresetManager$SavedStack(id.toString(), stack.method_7947());
      } else {
         return empty();
      }
   }

   public static InventoryPresetManager$SavedStack fromJson(JsonObject json) {
      String item = json.has("item") ? json.get("item").getAsString() : "minecraft:air";
      int count = json.has("count") ? json.get("count").getAsInt() : 0;
      return new InventoryPresetManager$SavedStack(item, count);
   }

   public JsonObject toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("item", this.itemId);
      json.addProperty("count", this.count);
      return json;
   }

   public boolean isEmpty() {
      return this.count <= 0 || "minecraft:air".equals(this.itemId);
   }

   public class_1799 toItemStack() {
      if (this.isEmpty()) {
         return class_1799.field_8037;
      }

      class_2960 id = class_2960.method_12829(this.itemId);
      if (id == null) {
         return class_1799.field_8037;
      }

      class_1792 item = (class_1792)class_7923.field_41178.method_63535(id);
      return item == null ? class_1799.field_8037 : new class_1799(item, Math.max(1, this.count));
   }
}
