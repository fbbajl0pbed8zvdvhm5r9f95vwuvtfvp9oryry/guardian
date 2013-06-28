package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;
import net.minecraft.world.GameRuleManager;

public class GameRuleCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "gamerule";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.gamerule.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 2) {
            String var7 = var2[0];
            String var8 = var2[1];
            GameRuleManager var9 = this.method_4124();
            if (var9.contains(var7)) {
                var9.setGameRule(var7, var8);
                method_2890(var1, "commands.gamerule.success");
            } else {
                method_2890(var1, "commands.gamerule.norule", var7);
            }
        } else if (var2.length == 1) {
            String var6 = var2[0];
            GameRuleManager var4 = this.method_4124();
            if (var4.contains(var6)) {
                String var5 = var4.getString(var6);
                var1.method_5505(ChatMessage.createTextMessage(var6).addText(" = ").addText(var5));
            } else {
                method_2890(var1, "commands.gamerule.norule", var6);
            }
        } else if (var2.length == 0) {
            GameRuleManager var3 = this.method_4124();
            var1.method_5505(ChatMessage.createTextMessage(concat(var3.method_4670())));
        } else {
            throw new IncorrectUsageException("commands.gamerule.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_4124().method_4670());
        } else {
            return var2.length == 2 ? method_2894(var2, "true", "false") : null;
        }
    }

    private GameRuleManager method_4124() {
        return MinecraftServer.getServer().getWorld(0).getGameRules();
    }
}

