package com.example.snowvisuals.command;

import com.example.snowvisuals.config.ConfigManager;
import java.util.List;
import net.minecraft.class_310;

public class ConfigCommand extends Command {
   public ConfigCommand() {
      super("cfg", "Управляет конфигами", "Manage configs", ".cfg <save/load/getcode/loadcode/list/remove> [name]");
   }

   @Override
   public void execute(String[] args) {
      if (args.length == 0) {
         CommandManager.addChatMessage(CommandManager.tr("Использование: ", "Usage: ") + this.getSyntax());
      } else {
         String action = args[0].toLowerCase();
         class_310 mc = class_310.method_1551();
         switch (action) {
            case "save":
               if (args.length < 2) {
                  CommandManager.addChatMessage(CommandManager.tr("Использование: .cfg save <имя>", "Usage: .cfg save <name>"));
                  return;
               }

               String name = args[1];
               ConfigManager.INSTANCE.saveConfig(name);
               CommandManager.addChatMessage(CommandManager.tr("§a[SnowVisuals] §fКонфиг сохранен: §e", "§a[SnowVisuals] §fConfig saved: §e") + name);
               break;
            case "load":
               if (args.length < 2) {
                  CommandManager.addChatMessage(CommandManager.tr("Использование: .cfg load <имя>", "Usage: .cfg load <name>"));
                  return;
               }

               String loadName = args[1];
               ConfigManager.INSTANCE.loadConfig(loadName);
               CommandManager.addChatMessage(CommandManager.tr("§a[SnowVisuals] §fКонфиг загружен: §e", "§a[SnowVisuals] §fConfig loaded: §e") + loadName);
               break;
            case "getcode":
            case "share":
            case "code":
               String codeName = args.length >= 2 ? args[1] : null;
               String code = codeName != null ? ConfigManager.INSTANCE.exportConfigToCode(codeName) : ConfigManager.INSTANCE.exportToCode();
               if (mc != null && mc.field_1774 != null) {
                  mc.field_1774.method_1455(code);
               }

               CommandManager.addChatMessage(
                  CommandManager.tr("§a[SnowVisuals] §fКод конфига скопирован в буфер обмена!", "§a[SnowVisuals] §fConfig share code copied to clipboard!")
               );
               break;
            case "loadcode":
            case "paste":
            case "import":
               String codeToLoad = null;
               if (args.length >= 2) {
                  codeToLoad = args[1];
               } else if (mc != null && mc.field_1774 != null) {
                  codeToLoad = mc.field_1774.method_1460();
               }

               if (codeToLoad == null || codeToLoad.isBlank()) {
                  CommandManager.addChatMessage(
                     CommandManager.tr(
                        "§c[SnowVisuals] Код конфига не указан и буфер обмена пуст!", "§c[SnowVisuals] No config code specified and clipboard is empty!"
                     )
                  );
                  return;
               }

               if (ConfigManager.INSTANCE.importFromCode(codeToLoad)) {
                  CommandManager.addChatMessage(
                     CommandManager.tr(
                        "§a[SnowVisuals] §fКонфиг успешно загружен и применён по коду!", "§a[SnowVisuals] §fConfig successfully loaded and applied from code!"
                     )
                  );
               } else {
                  CommandManager.addChatMessage(
                     CommandManager.tr("§c[SnowVisuals] Ошибка: Неверный формат кода конфига!", "§c[SnowVisuals] Error: Invalid config code format!")
                  );
               }
               break;
            case "list":
               List<String> configs = ConfigManager.INSTANCE.listConfigs();
               if (configs.isEmpty()) {
                  CommandManager.addChatMessage(CommandManager.tr("Конфиги не найдены.", "No configs found."));
               } else {
                  CommandManager.addChatMessage(CommandManager.tr("§a[SnowVisuals] §fСписок сохраненных конфигов:", "§a[SnowVisuals] §fSaved configs:"));

                  for (String config : configs) {
                     CommandManager.addChatMessage("§7- §f" + config);
                  }
               }
               break;
            case "remove":
            case "del":
            case "delete":
               if (args.length < 2) {
                  CommandManager.addChatMessage(CommandManager.tr("Использование: .cfg remove <имя>", "Usage: .cfg remove <codeName>"));
                  return;
               }

               String deleteName = args[1];
               if (ConfigManager.INSTANCE.deleteConfig(deleteName)) {
                  CommandManager.addChatMessage(CommandManager.tr("§a[SnowVisuals] §fКонфиг удален: §e", "§a[SnowVisuals] §fConfig removed: §e") + deleteName);
               } else {
                  CommandManager.addChatMessage(CommandManager.tr("§c[SnowVisuals] Конфиг не найден: ", "§c[SnowVisuals] Config not found: ") + deleteName);
               }
               break;
            default:
               CommandManager.addChatMessage(CommandManager.tr("Неизвестное действие. Использование: ", "Unknown action. Usage: ") + this.getSyntax());
         }
      }
   }
}
