package net.minecraft.server.dedicated.command;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;

public class OpCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "op";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.op.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.getServer().getPlayerManager().addAdmin(var2[0]);
            method_2890(var1, "commands.op.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.op.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            String var3 = var2[var2.length - 1];
            ArrayList var4 = new ArrayList();

            for (String var8 : MinecraftServer.getServer().getPlayerNames()) {
                if (!MinecraftServer.getServer().getPlayerManager().canCheat(var8) && method_2883(var3, var8)) {
                    var4.add(var8);
                }
            }

            return var4;
        } else {
            return null;
        }
    }
}

