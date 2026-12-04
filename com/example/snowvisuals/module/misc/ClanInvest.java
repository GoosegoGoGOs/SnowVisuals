package com.example.snowvisuals.module.misc;

import com.example.snowvisuals.module.Category;
import com.example.snowvisuals.module.Module;
import com.example.snowvisuals.setting.StringSetting;
import com.example.snowvisuals.util.server.FunTimeUtil;

public class ClanInvest extends Module {
   private final StringSetting threshold = new StringSetting("Порог монет", "1кк");
   private final StringSetting amount = new StringSetting("Сумма вложения", "500к");
   private long lastInvestCheckTime = 0L;

   public ClanInvest() {
      super("ClanInvest", "Автоматически инвест монет", Category.MISC);
      this.addSettings(this.threshold, this.amount);
   }

   @Override
   public void onDisable() {
      this.lastInvestCheckTime = 0L;
   }

   @Override
   public void onTick() {
      if (this.mc.field_1724 != null
         && this.mc.field_1687 != null
         && this.mc.method_1562() != null
         && FunTimeUtil.isFunTimeServer(this.mc)
         && System.currentTimeMillis() - this.lastInvestCheckTime >= 5000L) {
         double balance = FunTimeUtil.getPlayerBalance(this.mc);
         long investAmount;
         if (balance != -1.0
            && balance > FunTimeUtil.parseSuffixedValue(this.threshold.getValue())
            && (investAmount = FunTimeUtil.parseSuffixedValue(this.amount.getValue())) > 0L) {
            this.mc.method_1562().method_45730("clan invest " + investAmount);
         }

         this.lastInvestCheckTime = System.currentTimeMillis();
      }
   }
}
