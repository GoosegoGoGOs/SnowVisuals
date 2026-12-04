package com.example.snowvisuals.theme;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_310;

public class ThemeManager {
   public static final ThemeManager INSTANCE = new ThemeManager();
   private static final String SELECTED_THEME_FILE = "selected_theme.json";
   private final List<Theme> themes = new ArrayList<>();
   private Theme currentTheme;
   private final File themeDir = new File(class_310.method_1551().field_1697, "SnowVisuals/themes");
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

   public ThemeManager() {
      if (!this.themeDir.exists()) {
         this.themeDir.mkdirs();
      }
   }

   public void init() {
      this.themes.clear();
      Theme defaultTheme = new Theme("Default", false);
      this.themes.add(defaultTheme);
      this.registerBuiltInThemes();
      this.loadCustomThemes();
      Theme defaultNewTheme = this.themes.stream().filter(t -> t.getName().equals("Новая тема")).findFirst().orElse(null);
      this.currentTheme = defaultNewTheme != null ? defaultNewTheme : defaultTheme;
      if (defaultNewTheme == null) {
         boolean hasCustomThemes = this.themes.stream().anyMatch(t -> t.isMutable() && !t.isBuiltIn());
         if (!hasCustomThemes) {
            this.themes.stream().filter(t -> t.getName().equals("Snow")).findFirst().ifPresent(theme -> this.currentTheme = theme);
         }
      }

      this.loadPersistedSelectedTheme();
   }

   public void loadPersistedSelectedTheme() {
      File f = new File(this.themeDir, "selected_theme.json");
      if (f.isFile()) {
         try {
            try (FileReader reader = new FileReader(f)) {
               JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
               if (!json.has("name") || !json.get("name").isJsonPrimitive()) {
                  return;
               }

               String name = json.get("name").getAsString();

               for (Theme theme : this.themes) {
                  if (theme.getName().equals(name)) {
                     this.currentTheme = theme;
                     return;
                  }
               }
            }

            return;
         } catch (Exception var9) {
            var9.printStackTrace();
         }
      }
   }

   private void savePersistedSelectedTheme() {
      if (this.currentTheme != null) {
         File f = new File(this.themeDir, "selected_theme.json");

         try (FileWriter writer = new FileWriter(f)) {
            JsonObject json = new JsonObject();
            json.addProperty("name", this.currentTheme.getName());
            this.gson.toJson(json, writer);
         } catch (IOException var7) {
            var7.printStackTrace();
         }
      }
   }

   private void registerBuiltInThemes() {
      Theme snow = this.builtInTheme("Snow");
      snow.setGuiIconColor(-4199937);
      snow.setHudIconColor(-1);
      snow.setCategoryNameColor(-6502168);
      snow.setEnabledModuleNameColor(-1);
      snow.setDisabledModuleNameColor(-9535598);
      snow.setHudTextColor(-1);
      snow.setHudListTextColor(-6310199);
      snow.setHudTitleColor(-4199937);
      snow.setSliderColor(-7350017);
      snow.setSliderKnobColor(-1);
      snow.setTooltipTextColor(-2627342);
      snow.setTooltipBackgroundColor(-435548136);
      snow.setHudBackgroundColor(-267776230);
      snow.setButtonsColor(-2145105298);
      snow.setEnabledModuleButtonColor(-869372258);
      snow.setDisabledModuleButtonColor(1712990776);
      snow.setPanelColor(-435482080);
      snow.setSectionBackgroundColor(-15721942);
      snow.setVisualModulesColor(-8399617);
      Theme rainbow = this.builtInTheme("Rainbow");
      rainbow.setGuiIconColor(-22816);
      rainbow.setHudIconColor(-1);
      rainbow.setCategoryNameColor(-4809473);
      rainbow.setEnabledModuleNameColor(-8585238);
      rainbow.setDisabledModuleNameColor(-7439706);
      rainbow.setHudTextColor(-1);
      rainbow.setHudListTextColor(-2570256);
      rainbow.setHudTitleColor(-8585238);
      rainbow.setSliderColor(-37177);
      rainbow.setSliderKnobColor(-1);
      rainbow.setTooltipTextColor(-858369);
      rainbow.setTooltipBackgroundColor(-435025380);
      rainbow.setHudBackgroundColor(-267581674);
      rainbow.setButtonsColor(-2143478948);
      rainbow.setEnabledModuleButtonColor(-865194338);
      rainbow.setDisabledModuleButtonColor(1714035256);
      rainbow.setPanelColor(-435025380);
      rainbow.setSectionBackgroundColor(-15004118);
      rainbow.setVisualModulesColor(-34087);
      Theme midnight = this.builtInTheme("Midnight");
      midnight.setGuiIconColor(-6309633);
      midnight.setHudIconColor(-1);
      midnight.setCategoryNameColor(-8479528);
      midnight.setEnabledModuleNameColor(-1);
      midnight.setDisabledModuleNameColor(-10523515);
      midnight.setHudTextColor(-1);
      midnight.setHudListTextColor(-6443313);
      midnight.setHudTitleColor(-6309633);
      midnight.setSliderColor(-11698945);
      midnight.setSliderKnobColor(-1);
      midnight.setTooltipTextColor(-2629390);
      midnight.setTooltipBackgroundColor(-435746024);
      midnight.setHudBackgroundColor(-268105710);
      midnight.setButtonsColor(-2145374116);
      midnight.setEnabledModuleButtonColor(-869380450);
      midnight.setDisabledModuleButtonColor(1712658984);
      midnight.setPanelColor(-435746024);
      midnight.setSectionBackgroundColor(-16051676);
      midnight.setVisualModulesColor(-10646273);
      Theme frost = this.builtInTheme("Frost");
      frost.setGuiIconColor(-1508097);
      frost.setHudIconColor(-1);
      frost.setCategoryNameColor(-4661786);
      frost.setEnabledModuleNameColor(-1);
      frost.setDisabledModuleNameColor(-9468532);
      frost.setHudTextColor(-1);
      frost.setHudListTextColor(-5257010);
      frost.setHudTitleColor(-1508097);
      frost.setSliderColor(-4655873);
      frost.setSliderKnobColor(-1);
      frost.setTooltipTextColor(-2231563);
      frost.setTooltipBackgroundColor(-435350504);
      frost.setHudBackgroundColor(-267907052);
      frost.setButtonsColor(-2144318894);
      frost.setEnabledModuleButtonColor(-868320630);
      frost.setDisabledModuleButtonColor(1712990254);
      frost.setPanelColor(-435350504);
      frost.setSectionBackgroundColor(-15721438);
      frost.setVisualModulesColor(-7542529);
   }

   private Theme builtInTheme(String name) {
      Theme theme = new Theme(name, true, true);
      this.themes.add(theme);
      return theme;
   }

   public List<Theme> getThemes() {
      return this.themes;
   }

   public List<Theme> getSavedCustomThemes() {
      return this.themes;
   }

   public Theme getCurrentTheme() {
      if (this.currentTheme == null && !this.themes.isEmpty()) {
         this.currentTheme = this.themes.get(0);
      }

      return this.currentTheme;
   }

   public Theme getDefaultTheme() {
      return this.themes.stream().filter(t -> t.getName().equals("Default")).findFirst().orElse(null);
   }

   public int getPrimaryColor() {
      return this.getCurrentTheme().getPrimaryColor();
   }

   public void setTheme(Theme theme) {
      if (theme != null) {
         this.currentTheme = theme;
         this.savePersistedSelectedTheme();
      }
   }

   public void setCurrentThemeByName(String name) {
      for (Theme theme : this.themes) {
         if (theme.getName().equalsIgnoreCase(name)) {
            this.currentTheme = theme;
            this.savePersistedSelectedTheme();
            return;
         }
      }
   }

   public Theme createTheme(String name, Theme base, boolean mutable) {
      Theme newTheme = new Theme(name, mutable);
      if (base != null) {
         newTheme.setGuiIconColor(base.getGuiIconColor());
         newTheme.setHudIconColor(base.getHudIconColor());
         newTheme.setCategoryNameColor(base.getCategoryNameColor());
         newTheme.setEnabledModuleNameColor(base.getEnabledModuleNameColor());
         newTheme.setDisabledModuleNameColor(base.getDisabledModuleNameColor());
         newTheme.setHudTextColor(base.getHudTextColor());
         newTheme.setHudListTextColor(base.getHudListTextColor());
         newTheme.setHudTitleColor(base.getHudTitleColor());
         newTheme.setSliderColor(base.getSliderColor());
         newTheme.setSliderKnobColor(base.getSliderKnobColor());
         newTheme.setTooltipTextColor(base.getTooltipTextColor());
         newTheme.setTooltipBackgroundColor(base.getTooltipBackgroundColor());
         newTheme.setHudBackgroundColor(base.getHudBackgroundColor());
         newTheme.setButtonsColor(base.getButtonsColor());
         newTheme.setEnabledModuleButtonColor(base.getEnabledModuleButtonColor());
         newTheme.setDisabledModuleButtonColor(base.getDisabledModuleButtonColor());
         newTheme.setPanelColor(base.getPanelColor());
         newTheme.setSectionBackgroundColor(base.getSectionBackgroundColor());
         newTheme.setVisualModulesColor(base.getVisualModulesColor());
      }

      this.themes.add(newTheme);
      return newTheme;
   }

   public void removeTheme(Theme theme) {
      if (this.themes.contains(theme) && theme.isMutable() && !theme.isBuiltIn()) {
         this.themes.remove(theme);
         File file = new File(this.themeDir, theme.getName() + ".json");
         if (file.exists()) {
            file.delete();
         }

         if (this.currentTheme == theme) {
            this.currentTheme = this.getDefaultTheme();
            this.savePersistedSelectedTheme();
         }
      }
   }

   public void saveCustomTheme(Theme theme) {
      if (theme.isMutable() && !theme.isBuiltIn()) {
         File file = new File(this.themeDir, theme.getName() + ".json");

         try (FileWriter writer = new FileWriter(file)) {
            JsonObject json = new JsonObject();
            json.addProperty("name", theme.getName());
            json.addProperty("guiIconColor", theme.getGuiIconColor());
            json.addProperty("hudIconColor", theme.getHudIconColor());
            json.addProperty("categoryNameColor", theme.getCategoryNameColor());
            json.addProperty("enabledModuleNameColor", theme.getEnabledModuleNameColor());
            json.addProperty("disabledModuleNameColor", theme.getDisabledModuleNameColor());
            json.addProperty("hudTextColor", theme.getHudTextColor());
            json.addProperty("hudListTextColor", theme.getHudListTextColor());
            json.addProperty("hudTitleColor", theme.getHudTitleColor());
            json.addProperty("sliderColor", theme.getSliderColor());
            json.addProperty("sliderKnobColor", theme.getSliderKnobColor());
            json.addProperty("tooltipTextColor", theme.getTooltipTextColor());
            json.addProperty("tooltipBackgroundColor", theme.getTooltipBackgroundColor());
            json.addProperty("hudBackgroundColor", theme.getHudBackgroundColor());
            json.addProperty("buttonsColor", theme.getButtonsColor());
            json.addProperty("enabledModuleButtonColor", theme.getEnabledModuleButtonColor());
            json.addProperty("disabledModuleButtonColor", theme.getDisabledModuleButtonColor());
            json.addProperty("panelColor", theme.getPanelColor());
            json.addProperty("sectionBackgroundColor", theme.getSectionBackgroundColor());
            json.addProperty("visualModulesColor", theme.getVisualModulesColor());
            this.gson.toJson(json, writer);
         } catch (IOException var8) {
            var8.printStackTrace();
         }
      }
   }

   public void loadCustomThemes(List<Theme> loadedThemes) {
      if (loadedThemes != null) {
         for (Theme t : loadedThemes) {
            if (this.themes.stream().noneMatch(exist -> exist.getName().equals(t.getName()))) {
               this.themes.add(t);
            }
         }
      }
   }

   public void loadCustomThemes() {
      File[] files = this.themeDir.listFiles((dir, namex) -> namex.endsWith(".json") && !"selected_theme.json".equals(namex));
      if (files != null) {
         for (File file : files) {
            try (FileReader reader = new FileReader(file)) {
               JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
               String name = json.get("name").getAsString();
               if (!this.themes.stream().anyMatch(t -> t.getName().equals(name))) {
                  Theme theme = new Theme(name, true);
                  if (json.has("guiIconColor")) {
                     theme.setGuiIconColor(json.get("guiIconColor").getAsInt());
                  }

                  if (json.has("hudIconColor")) {
                     theme.setHudIconColor(json.get("hudIconColor").getAsInt());
                  }

                  if (json.has("categoryNameColor")) {
                     theme.setCategoryNameColor(json.get("categoryNameColor").getAsInt());
                  }

                  if (json.has("enabledModuleNameColor")) {
                     theme.setEnabledModuleNameColor(json.get("enabledModuleNameColor").getAsInt());
                  }

                  if (json.has("disabledModuleNameColor")) {
                     theme.setDisabledModuleNameColor(json.get("disabledModuleNameColor").getAsInt());
                  }

                  if (!json.has("enabledModuleNameColor") && json.has("moduleNameColor")) {
                     int moduleNameColor = json.get("moduleNameColor").getAsInt();
                     theme.setEnabledModuleNameColor(moduleNameColor);
                     theme.setDisabledModuleNameColor(moduleNameColor);
                  }

                  if (json.has("hudTextColor")) {
                     theme.setHudTextColor(json.get("hudTextColor").getAsInt());
                  }

                  if (json.has("hudListTextColor")) {
                     theme.setHudListTextColor(json.get("hudListTextColor").getAsInt());
                  }

                  if (json.has("hudTitleColor")) {
                     theme.setHudTitleColor(json.get("hudTitleColor").getAsInt());
                  }

                  if (json.has("sliderColor")) {
                     theme.setSliderColor(json.get("sliderColor").getAsInt());
                  }

                  if (json.has("sliderKnobColor")) {
                     theme.setSliderKnobColor(json.get("sliderKnobColor").getAsInt());
                  }

                  if (json.has("tooltipTextColor")) {
                     theme.setTooltipTextColor(json.get("tooltipTextColor").getAsInt());
                  }

                  if (json.has("tooltipBackgroundColor")) {
                     theme.setTooltipBackgroundColor(json.get("tooltipBackgroundColor").getAsInt());
                  }

                  if (json.has("hudBackgroundColor")) {
                     theme.setHudBackgroundColor(json.get("hudBackgroundColor").getAsInt());
                  }

                  if (json.has("buttonsColor")) {
                     theme.setButtonsColor(json.get("buttonsColor").getAsInt());
                  }

                  if (!json.has("enabledModuleButtonColor")) {
                     theme.setEnabledModuleButtonColor(theme.getButtonsColor());
                  }

                  if (!json.has("disabledModuleButtonColor")) {
                     theme.setDisabledModuleButtonColor(theme.getButtonsColor());
                  }

                  if (json.has("enabledModuleButtonColor")) {
                     theme.setEnabledModuleButtonColor(json.get("enabledModuleButtonColor").getAsInt());
                  }

                  if (json.has("disabledModuleButtonColor")) {
                     theme.setDisabledModuleButtonColor(json.get("disabledModuleButtonColor").getAsInt());
                  }

                  if (json.has("panelColor")) {
                     theme.setPanelColor(json.get("panelColor").getAsInt());
                  }

                  if (json.has("gradientStartColor") && !json.has("panelColor")) {
                     theme.setPanelColor(json.get("gradientStartColor").getAsInt());
                  }

                  if (json.has("sectionBackgroundColor")) {
                     theme.setSectionBackgroundColor(json.get("sectionBackgroundColor").getAsInt());
                  } else {
                     theme.setSectionBackgroundColor(theme.getDisabledModuleButtonColor());
                  }

                  if (json.has("visualModulesColor")) {
                     theme.setVisualModulesColor(json.get("visualModulesColor").getAsInt());
                  }

                  this.themes.add(theme);
               }
            } catch (Exception var13) {
               var13.printStackTrace();
            }
         }
      }
   }

   public int getGuiIconColor() {
      return this.getCurrentTheme().getGuiIconColor();
   }

   public int getHudIconColor() {
      return this.getCurrentTheme().getHudIconColor();
   }

   public int getCategoryNameColor() {
      return this.getCurrentTheme().getCategoryNameColor();
   }

   public int getEnabledModuleNameColor() {
      return this.getCurrentTheme().getEnabledModuleNameColor();
   }

   public int getDisabledModuleNameColor() {
      return this.getCurrentTheme().getDisabledModuleNameColor();
   }

   public int getHudTextColor() {
      return this.getCurrentTheme().getHudTextColor();
   }

   public int getHudListTextColor() {
      return this.getCurrentTheme().getHudListTextColor();
   }

   public int getHudTitleColor() {
      return this.getCurrentTheme().getHudTitleColor();
   }

   public int getSliderColor() {
      return this.getCurrentTheme().getSliderColor();
   }

   public int getSliderKnobColor() {
      return this.getCurrentTheme().getSliderKnobColor();
   }

   public int getTooltipTextColor() {
      return this.getCurrentTheme().getTooltipTextColor();
   }

   public int getHudBackgroundColor() {
      return this.getCurrentTheme().getHudBackgroundColor();
   }

   public int getButtonsColor() {
      return this.getCurrentTheme().getButtonsColor();
   }

   public int getEnabledModuleButtonColor() {
      return this.getCurrentTheme().getEnabledModuleButtonColor();
   }

   public int getDisabledModuleButtonColor() {
      return this.getCurrentTheme().getDisabledModuleButtonColor();
   }

   public int getPanelColor() {
      return this.getCurrentTheme().getPanelColor();
   }

   public int getSectionBackgroundColor() {
      return this.getCurrentTheme().getSectionBackgroundColor();
   }

   public int getVisualModulesColor() {
      return this.getCurrentTheme().getVisualModulesColor();
   }

   public int getTestGuiSectionsColor() {
      return this.getCurrentTheme().getTestGuiSectionsColor();
   }
}
