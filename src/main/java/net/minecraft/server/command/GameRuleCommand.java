package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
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
        return "commands.gamerule.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 2) {
            String var7 = var2[0];
            String var8 = var2[1];
            GameRules var9 = this.getGameRules();
            if (var9.contains(var7)) {
                var9.set(var7, var8);
                sendSuccess(var1, this, "commands.gamerule.success");
            } else {
                sendSuccess(var1, this, "commands.gamerule.norule", var7);
            }
        } else if (var2.length == 1) {
            String var6 = var2[0];
            GameRules var4 = this.getGameRules();
            if (var4.contains(var6)) {
                String var5 = var4.get(var6);
                var1.sendMessage(new LiteralText(var6).append(" = ").append(var5));
            } else {
                sendSuccess(var1, this, "commands.gamerule.norule", var6);
            }
        } else if (var2.length == 0) {
            GameRules var3 = this.getGameRules();
            var1.sendMessage(new LiteralText(listArgs(var3.getAll())));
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

