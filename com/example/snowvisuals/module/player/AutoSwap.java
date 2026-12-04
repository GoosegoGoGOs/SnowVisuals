package com.example.snowvisuals.module.player;

import com.example.snowvisuals.client.gui.hud.Notifications;
import com.example.snowvisuals.client.gui.render.RoundedRenderer;
import com.example.snowvisuals.compat.Gui;
import com.example.snowvisuals.mixin.accessor.HandledScreenInvoker;
import com.example.snowvisuals.mixin.accessor.InputAccessor;
import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.module.ModuleManager;
import com.example.snowvisuals.module.render.Hud;
import com.example.snowvisuals.setting.BindSetting;
import com.example.snowvisuals.setting.BooleanSetting;
import com.example.snowvisuals.setting.ModeSetting;
import com.example.snowvisuals.util.item.TotemUtil;
import com.example.snowvisuals.util.language.LanguageManager;
import com.example.snowvisuals.util.policy.HolyServerPolicy;
import com.example.snowvisuals.util.render.MirageGlassPipeline;
import com.example.snowvisuals.util.render.RenderUtil;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.class_10185;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_241;
import net.minecraft.class_2815;
import net.minecraft.class_2846;
import net.minecraft.class_2848;
import net.minecraft.class_2868;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_465;
import net.minecraft.class_490;
import net.minecraft.class_7923;
import net.minecraft.class_2846.class_2847;
import net.minecraft.class_2848.class_2849;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public class AutoSwap extends Module {
   private static final int PACKET_SWAP_DELAY_TICKS = 4;
   private static final float TRIPLE_WHEEL_OUTER_RADIUS = 112.0F;
   private static final float TRIPLE_WHEEL_INNER_RADIUS = 38.0F;
   private static final float TRIPLE_WHEEL_ICON_RADIUS = 75.0F;
   private static final String MODE_DOUBLE = "Двойной";
   private static final String MODE_TRIPLE = "Тройной";
   private final ModeSetting swapType = new ModeSetting("Режим", "Двойной", "Двойной", "Тройной");
   private final ModeSetting item1 = new ModeSetting("Предмет 1", "Тотем", () -> this.swapType.is("Двойной"), "Тотем", "Щит", "Яблоко", "Сфера");
   private final ModeSetting item2 = new ModeSetting("Предмет 2", "Щит", () -> this.swapType.is("Двойной"), "Тотем", "Щит", "Яблоко", "Сфера");
   private final BooleanSetting priorityEnchanted = new BooleanSetting("Только зачар. тотемы", false, () -> this.swapType.is("Двойной"));
   private final BindSetting swapKey = new BindSetting("Кнопка свапа", -1);
   private boolean wasPressed = false;
   private int pendingSwapSlot = -1;
   private int pendingSwapTicks = -1;
   private final class_1799[] tripleSlots = new class_1799[]{class_1799.field_8037, class_1799.field_8037, class_1799.field_8037};
   private int pendingPickSlotIndex = -1;
   private boolean wasPickInventoryOpen = false;
   private boolean tripleKeyWasDown = false;
   private boolean wasLeftMouseDown = false;
   private boolean wasRightMouseDown = false;
   private int tripleScaledPtrX;
   private int tripleScaledPtrY;
   private boolean unlockedCursorForTripleOverlay = false;
   private boolean triplePickInventoryClosing = false;
   private boolean tripleSetupActive = false;
   private boolean tripleSuppressSwapUntilRelease = false;
   private int tripleLastHudHoveredSlot = -1;
   private final float[] tripleSlotHover = new float[3];
   private float tripleWheelAnim;
   private long tripleLastAnimMs;
   private boolean tripleWheelOpen;
   private boolean tripleWheelClosing;

   public AutoSwap() {
      super("AutoSwap", "Свапает предметы", Category.PLAYER);
      this.addSettings(this.swapType, this.item1, this.item2, this.priorityEnchanted, this.swapKey);
   }

   public boolean shouldHideAutoSwapInventoryScreen() {
      return false;
   }

   public boolean shouldSuppressPacketInventoryMovement() {
      return this.pendingSwapSlot >= 0;
   }

   public boolean shouldKeepCursorLockedForHiddenAutoSwap() {
      return false;
   }

   @Override
   public void onDisable() {
      this.cancelPendingSwap();
      this.forceReleaseTripleOverlayCursor();
   }

   private class_1735 findPlayerInventorySlot(class_1703 handler, int inventoryIndex) {
      for (class_1735 s : handler.field_7761) {
         if (s.field_7871 == this.mc.field_1724.method_31548() && s.method_34266() == inventoryIndex) {
            return s;
         }
      }

      return null;
   }

   private boolean beginLegitSwap(int slot) {
      if (this.mc.field_1724 == null || this.mc.field_1761 == null || this.mc.method_1562() == null) {
         return false;
      }

      if (slot < 0 || slot > 35) {
         return false;
      }

      if (this.pendingSwapSlot >= 0) {
         return false;
      }

      if (this.findPlayerInventorySlot(this.mc.field_1724.field_7498, slot) == null) {
         return false;
      }

      if (slot < 9) {
         return this.performInstantHotbarSwap(slot);
      }

      this.pendingSwapSlot = slot;
      this.pendingSwapTicks = 4;
      this.mc.method_1562().method_52787(new class_2848(this.mc.field_1724, class_2849.field_12988));
      this.stopPlayerMovementInput();
      return true;
   }

   private boolean performInstantHotbarSwap(int hotbarSlot) {
      if (this.mc.field_1724 != null && this.mc.method_1562() != null) {
         int previousSlot = this.mc.field_1724.method_31548().method_67532();
         this.mc.method_1562().method_52787(new class_2868(hotbarSlot));
         this.mc.method_1562().method_52787(new class_2846(class_2847.field_12969, class_2338.field_10980, class_2350.field_11033));
         this.mc.method_1562().method_52787(new class_2868(previousSlot));
         return true;
      } else {
         return false;
      }
   }

   private void tickPendingSwap() {
      if (this.pendingSwapSlot >= 0) {
         if (this.mc.field_1724 != null && this.mc.field_1761 != null && this.mc.method_1562() != null) {
            this.stopPlayerMovementInput();
            if (--this.pendingSwapTicks <= 0) {
               class_1723 handler = this.mc.field_1724.field_7498;
               int slot = this.pendingSwapSlot;
               class_1735 targetSlot = this.findPlayerInventorySlot(handler, slot);
               if (targetSlot != null) {
                  if (slot < 9) {
                     this.mc.field_1761.method_2906(handler.field_7763, 45, slot, class_1713.field_7791, this.mc.field_1724);
                  } else {
                     this.mc.field_1761.method_2906(handler.field_7763, targetSlot.field_7874, 40, class_1713.field_7791, this.mc.field_1724);
                  }

                  this.mc.method_1562().method_52787(new class_2815(handler.field_7763));
                  this.cancelPendingSwap();
                  this.mc.field_1724.field_3913.method_3129();
               } else {
                  this.cancelPendingSwap();
                  this.mc.field_1724.field_3913.method_3129();
               }
            }
         } else {
            this.cancelPendingSwap();
         }
      }
   }

   private void cancelPendingSwap() {
      this.pendingSwapSlot = -1;
      this.pendingSwapTicks = -1;
   }

   private void stopPlayerMovementInput() {
      if (this.mc.field_1724 != null && this.mc.field_1724.field_3913 != null) {
         InputAccessor input = (InputAccessor)this.mc.field_1724.field_3913;
         input.snowvisuals$setPlayerInput(new class_10185(false, false, false, false, false, false, false));
         input.snowvisuals$setMovementVector(class_241.field_1340);
      }
   }

   private void forceReleaseTripleOverlayCursor() {
      this.triplePickInventoryClosing = false;
      this.tripleSetupActive = false;
      this.tripleSuppressSwapUntilRelease = false;
      this.tripleWheelAnim = 0.0F;
      this.tripleWheelOpen = false;
      this.tripleWheelClosing = false;
      this.tripleLastAnimMs = 0L;
      if (this.unlockedCursorForTripleOverlay && this.mc != null && this.mc.field_1729 != null) {
         this.mc.field_1729.method_1612();
         this.unlockedCursorForTripleOverlay = false;
      }
   }

   private void syncTripleOverlayCursor() {
      if (!this.isEnabled() || this.mc == null || this.mc.field_1729 == null || this.mc.field_1724 == null) {
         this.forceReleaseTripleOverlayCursor();
      } else if (!this.isTripleMode()) {
         this.forceReleaseTripleOverlayCursor();
      } else if (this.swapKey.getValue() == -1) {
         this.forceReleaseTripleOverlayCursor();
      } else if (this.mc.field_1755 instanceof class_408) {
         if (this.unlockedCursorForTripleOverlay) {
            this.mc.field_1729.method_1612();
            this.unlockedCursorForTripleOverlay = false;
         }
      } else {
         boolean needCursor = this.tripleOverlayNeedsFreeCursor();
         if (needCursor) {
            if (!this.unlockedCursorForTripleOverlay) {
               this.mc.field_1729.method_1610();
               this.unlockedCursorForTripleOverlay = true;
            }
         } else if (this.unlockedCursorForTripleOverlay) {
            this.mc.field_1729.method_1612();
            this.unlockedCursorForTripleOverlay = false;
         }
      }
   }

   private boolean tripleOverlayNeedsFreeCursor() {
      boolean invPick = this.mc.field_1755 instanceof class_490 && (this.pendingPickSlotIndex >= 0 || this.triplePickInventoryClosing);
      boolean configUi = this.tripleSetupActive && !this.tripleSlotsFilled() && this.isSwapKeyDown();
      boolean swapUi = this.tripleSlotsFilled() && this.isSwapKeyDown();
      return invPick || configUi || swapUi;
   }

   private void reassertTripleOverlayCursorUnlockedIfNeeded() {
      if (this.isEnabled()
         && this.mc != null
         && this.mc.field_1729 != null
         && this.mc.field_1724 != null
         && this.isTripleMode()
         && this.swapKey.getValue() != -1
         && !(this.mc.field_1755 instanceof class_408)
         && this.tripleOverlayNeedsFreeCursor()) {
         if (this.mc.field_1729.method_1613()) {
            this.mc.field_1729.method_1610();
         }

         this.unlockedCursorForTripleOverlay = true;
      }
   }

   public boolean isTripleMode() {
      return this.swapType.is("Тройной");
   }

   public boolean isPickingTripleSlot() {
      return this.pendingPickSlotIndex >= 0;
   }

   public boolean shouldSuppressCursorLockWhileTripleOverlay() {
      if (!this.isEnabled() || !this.isTripleMode() || this.swapKey.getValue() == -1 || this.mc == null || this.mc.field_1724 == null) {
         return false;
      } else if (!this.tripleOverlayNeedsFreeCursor()) {
         return false;
      } else if (this.mc.field_1755 instanceof class_408) {
         return false;
      } else {
         return this.mc.field_1755 == null
            ? true
            : this.mc.field_1755 instanceof class_490 && (this.pendingPickSlotIndex >= 0 || this.triplePickInventoryClosing);
      }
   }

   public boolean shouldConsumeTripleOverlayMouseButton(int button, int action) {
      if (this.isEnabled() && this.isTripleMode() && this.mc != null && this.mc.field_1724 != null && this.mc.field_1755 == null) {
         return button != 0 && button != 1 ? false : this.tripleWheelOpen && this.isSwapKeyDown();
      } else {
         return false;
      }
   }

   @Nullable
   public JsonObject serializeTripleSlot(int index) {
      if (index >= 0 && index <= 2) {
         class_1799 s = this.tripleSlots[index];
         if (s.method_7960()) {
            return null;
         }

         JsonObject o = new JsonObject();
         o.addProperty("id", class_7923.field_41178.method_10221(s.method_7909()).toString());
         o.addProperty("count", Math.min(s.method_7914(), Math.max(1, s.method_7947())));
         return o;
      } else {
         return null;
      }
   }

   public void deserializeTripleSlot(int index, JsonObject o) {
      if (index >= 0 && index <= 2) {
         if (o != null && o.has("id")) {
            class_2960 id = class_2960.method_12829(o.get("id").getAsString());
            if (id == null) {
               this.tripleSlots[index] = class_1799.field_8037;
            } else {
               class_1792 item = (class_1792)class_7923.field_41178.method_63535(id);
               if (item == class_1802.field_8162) {
                  this.tripleSlots[index] = class_1799.field_8037;
               } else {
                  int c = o.has("count") ? o.get("count").getAsInt() : 1;
                  this.tripleSlots[index] = new class_1799(item, Math.min(item.method_7882(), Math.max(1, c)));
               }
            }
         } else {
            this.tripleSlots[index] = class_1799.field_8037;
         }
      }
   }

   public void clearTripleSlot(int index) {
      if (index >= 0 && index < 3) {
         this.tripleSlots[index] = class_1799.field_8037;
      }
   }

   public boolean tryConsumeTriplePickClick(class_465<?> screen, double mouseX, double mouseY, int button) {
      if (!this.isEnabled() || HolyServerPolicy.isAutoSwapBlockedOnCurrentServer() || !this.isTripleMode() || this.pendingPickSlotIndex < 0) {
         return false;
      }

      if (button != 0) {
         return false;
      }

      if (!(screen.method_17577() instanceof class_1723)) {
         return false;
      }

      class_1735 slot = ((HandledScreenInvoker)screen).snowvisuals$getSlotAt(mouseX, mouseY);
      if (slot != null && slot.method_7681()) {
         class_1799 copy = slot.method_7677().method_7972();
         copy.method_7939(Math.min(copy.method_7914(), Math.max(1, copy.method_7947())));
         this.tripleSlots[this.pendingPickSlotIndex] = copy;
         this.pendingPickSlotIndex = -1;
         this.wasPickInventoryOpen = false;
         this.triplePickInventoryClosing = true;
         this.tripleSuppressSwapUntilRelease = true;
         this.tripleSetupActive = !this.tripleSlotsFilled();
         if (this.mc.field_1724 != null) {
            this.mc.field_1724.method_7346();
         }

         this.syncTripleMouseButtonStateFromGlfw();
         this.syncTripleOverlayCursor();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void toggle() {
      if (!HolyServerPolicy.isAutoSwapBlockedOnCurrentServer() || this.isEnabled()) {
         super.toggle();
      }
   }

   @Override
   public void setEnabled(boolean enabled) {
      if (!HolyServerPolicy.isAutoSwapBlockedOnCurrentServer() || !enabled) {
         super.setEnabled(enabled);
      }
   }

   private void performDoubleSwap() {
      if (this.mc.field_1724 != null) {
         class_1799 currentOffhand = this.mc.field_1724.method_6079();
         String targetName = this.item1.getValue();
         if (this.isDoubleItem(currentOffhand, this.item1.getValue())) {
            targetName = this.item2.getValue();
         }

         int slot;
         if ((slot = this.findDoubleItemSlot(targetName)) != -1) {
            boolean started = this.beginLegitSwap(slot);
            if (started) {
               Notifications.postMessage(Hud.text("Свапнул на: ", "Swapped to: ") + notificationItemName(targetName));
            } else {
               Notifications.postLocalized("Свап не выполнен", "Swap failed");
            }
         } else {
            Notifications.postMessage(Hud.text("Предмет ", "Item ") + notificationItemName(targetName) + Hud.text(" не найден!", " not found!"));
         }
      }
   }

   private static String notificationItemName(String name) {
      String repaired = LanguageManager.repairIrcMojibake(name == null ? "" : name);
      if (!Hud.isEnglish()) {
         return repaired;
      }

      return switch (repaired) {
         case "Тотем" -> "Totem";
         case "Щит" -> "Shield";
         case "Яблоко" -> "Golden Apple";
         case "Сфера" -> "Sphere";
         default -> repaired;
      };
   }

   private boolean isDoubleItem(class_1799 stack, String name) {
      if (stack.method_7960()) {
         return false;
      }

      switch (name) {
         case "Тотем":
            if (stack.method_7909() == class_1802.field_8288) {
               if (this.priorityEnchanted.getValue()) {
                  return TotemUtil.isEnchantedTotem(stack);
               }

               return true;
            }

            return false;
         case "Щит":
            return stack.method_7909() == class_1802.field_8255;
         case "Яблоко":
            return stack.method_7909() == class_1802.field_8463 || stack.method_7909() == class_1802.field_8367;
         case "Сфера":
            if (stack.method_7909() == class_1802.field_8575) {
               return true;
            }

            String stackName = stack.method_7964().getString().toLowerCase();
            return stackName.contains("сфер") || stackName.contains("шар") || stackName.contains("head");
         default:
            return false;
      }
   }

   private int findDoubleItemSlot(String name) {
      if (this.mc.field_1724 == null) {
         return -1;
      }

      for (int i = 0; i < 36; i++) {
         class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
         if (this.isDoubleItem(stack, name)) {
            return i;
         }
      }

      return -1;
   }

   private boolean swapItem(int slot) {
      return this.beginLegitSwap(slot);
   }

   private int findSlotForTripleTemplate(class_1799 template) {
      if (!template.method_7960() && this.mc.field_1724 != null) {
         for (int i = 0; i < 36; i++) {
            class_1799 inv = this.mc.field_1724.method_31548().method_5438(i);
            if (!inv.method_7960() && class_1799.method_31577(inv, template)) {
               return i;
            }
         }

         for (int var5 = 0; var5 < 36; var5++) {
            class_1799 inv = this.mc.field_1724.method_31548().method_5438(var5);
            if (!inv.method_7960() && inv.method_7909() == template.method_7909()) {
               return var5;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private void performTripleSwap(int choiceIndex) {
      if (choiceIndex >= 0 && choiceIndex <= 2) {
         class_1799 template = this.tripleSlots[choiceIndex];
         if (!template.method_7960()) {
            int slot = this.findSlotForTripleTemplate(template);
            if (slot != -1) {
               boolean started = this.swapItem(slot);
               if (started) {
                  Notifications.postMessage(
                     Hud.text("Свапнул на: ", "Swapped to: ") + LanguageManager.translateHudCooldownItemName(template.method_7909(), Hud.isEnglish())
                  );
               } else {
                  Notifications.postLocalized("Свап не выполнен", "Swap failed");
               }
            } else {
               Notifications.postLocalized("Предмет не найден в инвентаре!", "Item was not found in the inventory!");
            }
         }
      }
   }

   private boolean tripleSlotsFilled() {
      return !this.tripleSlots[0].method_7960() && !this.tripleSlots[1].method_7960() && !this.tripleSlots[2].method_7960();
   }

   private boolean isSwapKeyDown() {
      int v = this.swapKey.getValue();
      if (v == -1) {
         return false;
      } else {
         return BindSetting.shouldBlockKeyInput() ? false : BindSetting.isPressed(this.mc.method_22683().method_4490(), v);
      }
   }

   private void syncTripleMouseButtonStateFromGlfw() {
      if (this.mc.method_22683() != null) {
         long win = this.mc.method_22683().method_4490();
         this.wasLeftMouseDown = GLFW.glfwGetMouseButton(win, 0) == 1;
         this.wasRightMouseDown = GLFW.glfwGetMouseButton(win, 1) == 1;
      }
   }

   private void updatePickInventoryState() {
      if (this.mc.field_1755 == null) {
         this.triplePickInventoryClosing = false;
      }

      if (this.pendingPickSlotIndex >= 0) {
         if (this.mc.field_1755 instanceof class_490) {
            this.wasPickInventoryOpen = true;
         } else if (this.wasPickInventoryOpen && this.mc.field_1755 == null) {
            this.wasPickInventoryOpen = false;
            this.pendingPickSlotIndex = -1;
            this.tripleSetupActive = false;
            this.syncTripleMouseButtonStateFromGlfw();
         }
      } else if (!(this.mc.field_1755 instanceof class_490)) {
         this.wasPickInventoryOpen = false;
      }
   }

   private int hitTestTripleWheel(int mouseX, int mouseY) {
      int sw = this.mc.method_22683().method_4486();
      int sh = this.mc.method_22683().method_4502();
      if (sw > 0 && sh > 0) {
         double dx = mouseX - sw * 0.5;
         double dy = mouseY - sh * 0.5;
         if (Math.hypot(dx, dy) < 38.0) {
            return -1;
         }

         double angle = Math.toDegrees(Math.atan2(dy, dx));
         double shifted = (angle + 150.0) % 360.0;
         if (shifted < 0.0) {
            shifted += 360.0;
         }

         return class_3532.method_15340((int)Math.floor(shifted / 120.0), 0, 2);
      } else {
         return -1;
      }
   }

   private void updateTripleScaledPointerFromMouse() {
      if (this.mc.method_22683() == null) {
         this.tripleScaledPtrX = 0;
         this.tripleScaledPtrY = 0;
      } else {
         int sw = this.mc.method_22683().method_4486();
         int sh = this.mc.method_22683().method_4502();
         int windowWidth = this.mc.method_22683().method_4480();
         int windowHeight = this.mc.method_22683().method_4507();
         if (windowWidth > 0 && windowHeight > 0) {
            this.tripleScaledPtrX = (int)Math.round(this.mc.field_1729.method_1603() * sw / windowWidth);
            this.tripleScaledPtrY = (int)Math.round(this.mc.field_1729.method_1604() * sh / windowHeight);
         } else {
            this.tripleScaledPtrX = 0;
            this.tripleScaledPtrY = 0;
         }
      }
   }

   private int hoveredTripleChoiceIndex() {
      if (this.tripleSlotsFilled() && this.mc.field_1755 == null) {
         this.updateTripleScaledPointerFromMouse();
         return this.hitTestTripleWheel(this.tripleScaledPtrX, this.tripleScaledPtrY);
      } else {
         return -1;
      }
   }

   private int hoveredTripleCellIndex() {
      if (this.mc.field_1755 != null) {
         return -1;
      }

      this.updateTripleScaledPointerFromMouse();
      return this.hitTestTripleWheel(this.tripleScaledPtrX, this.tripleScaledPtrY);
   }

   private int tripleHitForOverlayClick(int mx, int my) {
      return !this.mc.field_1690.field_1842 && this.tripleLastHudHoveredSlot >= 0 && this.tripleLastHudHoveredSlot <= 2
         ? this.tripleLastHudHoveredSlot
         : this.hitTestTripleWheel(mx, my);
   }

   private void handleTripleOverlayMouse() {
      if (this.mc.field_1755 == null) {
         this.updateTripleScaledPointerFromMouse();
         int mx = this.tripleScaledPtrX;
         int my = this.tripleScaledPtrY;
         long win = this.mc.method_22683().method_4490();
         boolean leftDown = GLFW.glfwGetMouseButton(win, 0) == 1;
         boolean rightDown = GLFW.glfwGetMouseButton(win, 1) == 1;
         int hit;
         if (rightDown && !this.wasRightMouseDown && (hit = this.tripleHitForOverlayClick(mx, my)) >= 0 && !this.tripleSlots[hit].method_7960()) {
            this.tripleSlots[hit] = class_1799.field_8037;
            this.tripleSetupActive = true;
            this.tripleSuppressSwapUntilRelease = true;
            this.wasRightMouseDown = false;
            this.wasLeftMouseDown = leftDown;
         } else if (leftDown && !this.wasLeftMouseDown && (hit = this.tripleHitForOverlayClick(mx, my)) >= 0) {
            this.pendingPickSlotIndex = hit;
            this.wasPickInventoryOpen = false;
            this.tripleSetupActive = true;
            this.tripleSuppressSwapUntilRelease = true;
            this.tripleWheelOpen = false;
            this.tripleWheelClosing = false;
            this.tripleWheelAnim = 0.0F;
            this.mc.method_1507(new class_490(this.mc.field_1724));
            this.wasLeftMouseDown = false;
            this.wasRightMouseDown = rightDown;
         } else {
            this.wasLeftMouseDown = leftDown;
            this.wasRightMouseDown = rightDown;
         }
      }
   }

   @Override
   public void onTick() {
      if (HolyServerPolicy.isAutoSwapBlockedOnCurrentServer()) {
         if (this.isEnabled()) {
            this.setEnabledSilently(false);
            this.onDisable();
         } else {
            this.forceReleaseTripleOverlayCursor();
         }
      } else {
         try {
            if (this.mc.field_1724 == null) {
               return;
            }

            boolean packetSwapWasActive = this.pendingSwapSlot >= 0;
            this.tickPendingSwap();
            if (packetSwapWasActive) {
               return;
            }

            if (this.mc.field_1755 instanceof class_408) {
               return;
            }

            this.updatePickInventoryState();
            if (!this.isTripleMode()) {
               this.wasLeftMouseDown = false;
               this.wasRightMouseDown = false;
               this.tripleKeyWasDown = false;
               if (this.swapKey.getValue() == -1) {
                  this.wasPressed = false;
                  return;
               }

               boolean isPressed = BindSetting.isPressed(this.mc.method_22683().method_4490(), this.swapKey.getValue());
               if (isPressed && !this.wasPressed && !BindSetting.shouldBlockKeyInput()) {
                  this.performDoubleSwap();
               }

               this.wasPressed = isPressed;
               return;
            }

            if (this.swapKey.getValue() == -1) {
               this.tripleKeyWasDown = false;
               this.wasLeftMouseDown = false;
               this.wasRightMouseDown = false;
               return;
            }

            boolean keyDown = this.isSwapKeyDown();
            if (!keyDown && !this.tripleKeyWasDown) {
               this.tripleSuppressSwapUntilRelease = false;
            }

            if (keyDown && !this.tripleKeyWasDown && this.mc.field_1755 == null) {
               if (this.tripleWheelAnim < 0.002F) {
                  this.tripleWheelAnim = 0.0F;
               }

               this.tripleWheelOpen = true;
               this.tripleWheelClosing = false;
               this.tripleLastAnimMs = System.currentTimeMillis();
               this.mc.field_1729.method_1610();
               this.unlockedCursorForTripleOverlay = true;
               GLFW.glfwSetCursorPos(
                  this.mc.method_22683().method_4490(), this.mc.method_22683().method_4480() * 0.5, this.mc.method_22683().method_4507() * 0.5
               );
               this.syncTripleMouseButtonStateFromGlfw();
            }

            if (this.tripleSlotsFilled()) {
               this.tripleSetupActive = false;
            } else if (keyDown && !this.tripleKeyWasDown) {
               this.tripleSetupActive = true;
            }

            boolean overlayInteractive = keyDown && (this.tripleSetupActive && !this.tripleSlotsFilled() || this.tripleSlotsFilled());
            if (overlayInteractive) {
               this.syncTripleOverlayCursor();
               this.handleTripleOverlayMouse();
            } else {
               this.wasLeftMouseDown = false;
               this.wasRightMouseDown = false;
            }

            if (!keyDown && this.tripleKeyWasDown && this.mc.field_1755 == null) {
               int h;
               if (!this.tripleSuppressSwapUntilRelease && this.tripleSlotsFilled() && (h = this.hoveredTripleChoiceIndex()) >= 0) {
                  this.performTripleSwap(h);
               }

               this.tripleSuppressSwapUntilRelease = false;
               this.tripleWheelOpen = false;
               this.tripleWheelClosing = this.tripleWheelAnim > 0.002F;
            }

            this.tripleKeyWasDown = keyDown;
         } finally {
            this.syncTripleOverlayCursor();
         }

         return;
      }
   }

   @Override
   public void onHudRender(class_332 context) {
      this.tripleLastHudHoveredSlot = -1;
      if (this.isEnabled() && this.isTripleMode() && this.swapKey.getValue() != -1 && this.mc.field_1724 != null && !(this.mc.field_1755 instanceof class_408)) {
         if (this.mc.field_1755 == null && !this.triplePickInventoryClosing) {
            boolean keyDown = this.isSwapKeyDown();
            if (this.tripleWheelOpen && keyDown) {
               this.reassertTripleOverlayCursorUnlockedIfNeeded();
            }

            boolean showConfig = this.tripleSetupActive && !this.tripleSlotsFilled();
            boolean showSwap = this.tripleSlotsFilled();
            boolean opening = this.tripleWheelOpen && keyDown && (showConfig || showSwap);
            if (opening || this.tripleWheelClosing || !(this.tripleWheelAnim <= 0.002F)) {
               long now = System.currentTimeMillis();
               float dt = this.tripleLastAnimMs == 0L ? 0.016F : class_3532.method_15363((float)(now - this.tripleLastAnimMs) / 1000.0F, 0.001F, 0.05F);
               this.tripleLastAnimMs = now;
               this.tripleWheelAnim = approach(this.tripleWheelAnim, opening ? 1.0F : 0.0F, dt, opening ? 11.0F : 14.0F);
               if (!opening && this.tripleWheelAnim <= 0.002F) {
                  this.tripleWheelAnim = 0.0F;
                  this.tripleWheelClosing = false;
                  this.tripleLastAnimMs = 0L;
               } else {
                  float rawAnim = class_3532.method_15363(this.tripleWheelAnim, 0.0F, 1.0F);
                  float anim = opening ? easeOutCubic(rawAnim) : smoothStep(rawAnim);
                  float scale = opening ? 0.74F + 0.26F * anim : 0.08F + 0.92F * anim;
                  float visualAlpha = anim;
                  int sw = context.method_51421();
                  int sh = context.method_51443();
                  float cx = sw * 0.5F;
                  float cy = sh * 0.5F;
                  float outer = 112.0F * scale;
                  float inner = 38.0F * scale;
                  float iconRing = 75.0F * scale;
                  int hovered;
                  this.tripleLastHudHoveredSlot = hovered = opening ? (showSwap ? this.hoveredTripleChoiceIndex() : this.hoveredTripleCellIndex()) : -1;
                  context.method_25294(0, 0, sw, sh, withAlpha(0, Math.round(72.0F * visualAlpha)));
                  MirageGlassPipeline.captureFrame();
                  MirageGlassPipeline.drawBlurAt(context, cx - outer, cy - outer, outer * 2.0F, outer * 2.0F, outer, 20.0F, visualAlpha * 0.9F);

                  for (int i = 0; i < 3; i++) {
                     float target = hovered == i ? 1.0F : 0.0F;
                     this.tripleSlotHover[i] = approach(this.tripleSlotHover[i], target, dt, 15.0F);
                     float start = -150.0F + i * 120.0F;
                     double centerAngle = Math.toRadians(-90.0 + i * 120.0);
                     int sectorColor = lerpColor(592397, 2237739, this.tripleSlotHover[i]);
                     RoundedRenderer.drawArc(
                        context,
                        cx,
                        cy,
                        inner,
                        outer,
                        start,
                        120.0F,
                        withAlpha(sectorColor, Math.round((228.0F + 15.0F * this.tripleSlotHover[i]) * visualAlpha))
                     );
                     double edgeAngle = Math.toRadians(start);
                     drawLine(
                        context,
                        cx + (float)Math.cos(edgeAngle) * (inner + 1.0F),
                        cy + (float)Math.sin(edgeAngle) * (inner + 1.0F),
                        cx + (float)Math.cos(edgeAngle) * (outer - 1.0F),
                        cy + (float)Math.sin(edgeAngle) * (outer - 1.0F),
                        0.72F,
                        withAlpha(6909043, Math.round(78.0F * visualAlpha))
                     );
                     int iconX = Math.round(cx + (float)Math.cos(centerAngle) * iconRing);
                     int iconY = Math.round(cy + (float)Math.sin(centerAngle) * iconRing);
                     class_1799 stack = this.tripleSlots[i];
                     if (stack.method_7960()) {
                        float plusHalf = (7.0F + this.tripleSlotHover[i] * 1.5F) * scale;
                        int plusColor = withAlpha(15001065, Math.round(235.0F * visualAlpha));
                        drawLine(context, iconX - plusHalf, iconY, iconX + plusHalf, iconY, 1.65F, plusColor);
                        drawLine(context, iconX, iconY - plusHalf, iconX, iconY + plusHalf, 1.65F, plusColor);
                     } else {
                        float iconVisibility = opening ? 1.0F : smoothStep(rawAnim);
                        float itemScale = (1.65F + this.tripleSlotHover[i] * 0.16F) * scale * iconVisibility;
                        float drawn = 16.0F * itemScale;
                        context.method_51448().pushMatrix();
                        context.method_51448().translate(iconX - drawn * 0.5F, iconY - drawn * 0.5F);
                        context.method_51448().scale(itemScale, itemScale);
                        context.method_51427(stack, 0, 0);
                        context.method_51431(this.mc.field_1772, stack, 0, 0);
                        context.method_51448().popMatrix();
                     }
                  }

                  RenderUtil.drawCircle(context, cx, cy, inner - 1.0F, withAlpha(395018, Math.round(247.0F * visualAlpha)));
                  RoundedRenderer.drawArc(context, cx, cy, inner - 1.65F, inner - 0.35F, 0.0F, 360.0F, withAlpha(6448752, Math.round(92.0F * visualAlpha)));
                  float crossHalf = 5.5F * scale;
                  int crossColor = withAlpha(hovered < 0 ? 14211550 : 7830147, Math.round(215.0F * visualAlpha));
                  drawLine(context, cx - crossHalf, cy - crossHalf, cx + crossHalf, cy + crossHalf, 1.35F, crossColor);
                  drawLine(context, cx + crossHalf, cy - crossHalf, cx - crossHalf, cy + crossHalf, 1.35F, crossColor);
               }
            }
         } else {
            this.tripleWheelOpen = false;
            this.tripleWheelClosing = false;
            this.tripleWheelAnim = 0.0F;
            this.tripleLastAnimMs = 0L;
         }
      }
   }

   private static void drawLine(class_332 context, float x1, float y1, float x2, float y2, float thickness, int color) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float length = Math.max(0.001F, (float)Math.sqrt(dx * dx + dy * dy));
      float nx = -dy / length * thickness * 0.5F;
      float ny = dx / length * thickness * 0.5F;
      Gui.color(context).quad(x1 + nx, y1 + ny, x2 + nx, y2 + ny, x2 - nx, y2 - ny, x1 - nx, y1 - ny, color).submit(context);
   }

   private static float approach(float current, float target, float dt, float speed) {
      float factor = 1.0F - (float)Math.exp(-speed * dt);
      return current + (target - current) * factor;
   }

   private static float easeOutCubic(float value) {
      float inverse = 1.0F - value;
      return 1.0F - inverse * inverse * inverse;
   }

   private static float smoothStep(float value) {
      float t = class_3532.method_15363(value, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   private static int withAlpha(int rgb, int alpha) {
      return class_3532.method_15340(alpha, 0, 255) << 24 | rgb & 16777215;
   }

   private static int lerpColor(int from, int to, float progress) {
      float t = class_3532.method_15363(progress, 0.0F, 1.0F);
      int fr = from >> 16 & 0xFF;
      int fg = from >> 8 & 0xFF;
      int fb = from & 0xFF;
      int tr = to >> 16 & 0xFF;
      int tg = to >> 8 & 0xFF;
      int tb = to & 0xFF;
      int r = Math.round(fr + (tr - fr) * t);
      int g = Math.round(fg + (tg - fg) * t);
      int b = Math.round(fb + (tb - fb) * t);
      return r << 16 | g << 8 | b;
   }

   static {
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         AutoSwap m = ModuleManager.INSTANCE.getModule(AutoSwap.class);
         if (m != null && m.isEnabled() && m.isTripleMode()) {
            m.reassertTripleOverlayCursorUnlockedIfNeeded();
         }
      });
   }
}
