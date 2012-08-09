package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.world.GameRules;

public class GameRuleCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "gamerule";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.gamerule.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 2) {
            String var6 = var2[0];
            String var7 = var2[1];
            GameRules var8 = this.getGameRules();
            if (var8.contains(var6)) {
                var8.set(var6, var7);
                sendSuccess(var1, "commands.gamerule.success");
            } else {
                sendSuccess(var1, "commands.gamerule.norule", var6);
            }
        } else if (var2.length == 1) {
            String var3 = var2[0];
            GameRules var4 = this.getGameRules();
            if (var4.contains(var3)) {
                String var5 = var4.get(var3);
                var1.sendMessage(var3 + " = " + var5);
            } else {
                sendSuccess(var1, "commands.gamerule.norule", var3);
            }
        } else {
            throw new IncorrectUsageException("commands.gamerule.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, this.getGameRules().getAll());
        } else {
            return var2.length == 2 ? suggestMatching(var2, "true", "false") : null;
        }
    }

    private GameRules getGameRules() {
        return MinecraftServer.getInstance().getWorld(0).getGameRules();
    }
}

