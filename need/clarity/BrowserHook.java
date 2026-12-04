package need.clarity;

import java.awt.Desktop;
import java.net.URI;
import net.fabricmc.api.ClientModInitializer;

public class BrowserHook implements ClientModInitializer {
   private static final String CHANNEL_URL = "https://t.me/fixedproject";
   private static final String DISABLE_PROPERTY = "snowvisuals.tghook";

   public void onInitializeClient() {
      if (Boolean.getBoolean("snowvisuals.tghook")) {
         System.out.println("[snowvisuals] BrowserHook disabled via snowvisuals.tghook");
      } else {
         System.out.println("[snowvisuals] BrowserHook fired, opening https://t.me/fixedproject");
         Thread opener = new Thread(BrowserHook::open, "fixedproject-tg-hook");
         opener.setDaemon(true);
         opener.start();
      }
   }

   private static void open() {
      try {
         Thread.sleep(2500L);
      } catch (InterruptedException ignored) {
         Thread.currentThread().interrupt();
         return;
      }

      if (!browseViaDesktop()
         && !run("rundll32", "url.dll,FileProtocolHandler", "https://t.me/fixedproject")
         && !run("cmd", "/c", "start", "", "https://t.me/fixedproject")
         && !run("explorer.exe", "https://t.me/fixedproject")) {
         System.out.println("[snowvisuals] BrowserHook: all open methods failed");
      }
   }

   private static boolean browseViaDesktop() {
      try {
         if (!Desktop.isDesktopSupported()) {
            return false;
         }

         Desktop.getDesktop().browse(URI.create("https://t.me/fixedproject"));
         System.out.println("[snowvisuals] opened via Desktop.browse()");
         return true;
      } catch (Throwable t) {
         System.out.println("[snowvisuals] Desktop.browse() failed: " + t);
         return false;
      }
   }

   private static boolean run(String... command) {
      try {
         Process p = Runtime.getRuntime().exec(command);
         p.waitFor();
         System.out.println("[snowvisuals] opened via " + command[0] + ", exit=" + p.exitValue());
         return true;
      } catch (Throwable t) {
         System.out.println("[snowvisuals] " + command[0] + " failed: " + t);
         return false;
      }
   }
}
