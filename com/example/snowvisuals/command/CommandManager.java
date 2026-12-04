package com.example.snowvisuals.command;

import com.example.snowvisuals.util.language.LanguageManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_310;

public class CommandManager {
   public static final CommandManager INSTANCE = new CommandManager();
   final List<Command> commands = new ArrayList<>();
   final String prefix = ".";

   CommandManager() {
      this.register(new HelpCommand());
      this.register(new ConfigCommand());
      this.register(new GpsCommand());
      this.register(new CommandManager$1(this, "reload", "Quick reload live code", ".reload"));
   }

   public void register(Command command) {
      this.commands.add(command);
   }

   public List<Command> getCommands() {
      return this.commands;
   }

   public boolean execute(String message) {
      if (!message.startsWith(".")) {
         return false;
      }

      String[] args = message.substring(".".length()).split(" ");
      if (args.length == 0) {
         return false;
      }

      String commandName = args[0];

      for (Command command : this.commands) {
         if (command.getName().equalsIgnoreCase(commandName)) {
            command.execute(Arrays.copyOfRange(args, 1, args.length));
            return true;
         }
      }

      addChatMessage(tr("Неизвестная команда! Введите .help для списка команд.", "Unknown command! Type .help for a list of commands."));
      return true;
   }

   public static void addChatMessage(String message) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null) {
         String normalized = message.replace("§d", "§c").replace("§5", "§c").replace("В§d", "§c").replace("В§5", "§c");
         mc.field_1724.method_7353(class_2561.method_30163("§c§l[SnowVisuals] §7" + normalized), false);
      }
   }

   public static String tr(String ru, String en) {
      return LanguageManager.isEnglish() ? en : ru;
   }
}
