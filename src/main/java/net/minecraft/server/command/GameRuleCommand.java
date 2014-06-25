package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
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
        GameRules var3 = this.getGameRules();
        String var4 = var2.length > 0 ? var2[0] : "";
        String var5 = var2.length > 1 ? var2[1] : "";
        switch (var2.length) {
            case 0:
                var1.sendMessage(new LiteralText(listArgs(var3.getAll())));
                break;
            case 1:
                if (!var3.contains(var4)) {
                    throw new CommandException("commands.gamerule.norule", var4);
                }

                String var6 = var3.get(var4);
                var1.sendMessage(new LiteralText(var4).append(" = ").append(var6));
                break;
            case 2:
                if (!var3.contains(var4)) {
                    throw new CommandException("commands.gamerule.norule", var4);
                }

                var3.set(var4, var5);
                sendSuccess(var1, this, "commands.gamerule.success");
                break;
            default:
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

