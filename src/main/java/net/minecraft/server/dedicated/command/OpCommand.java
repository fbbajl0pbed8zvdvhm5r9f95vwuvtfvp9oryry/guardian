package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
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
        return "commands.op.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer var3 = MinecraftServer.getServer();
            GameProfile var4 = var3.getUserCache().findByName(var2[0]);
            if (var4 == null) {
                throw new CommandException("commands.op.failed", var2[0]);
            }

            var3.getPlayerManager().op(var4);
            run(var1, this, "commands.op.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.op.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            String var3 = var2[var2.length - 1];
            ArrayList var4 = new ArrayList();

            for (GameProfile var8 : MinecraftServer.getServer().getProfiles()) {
                if (!MinecraftServer.getServer().getPlayerManager().isOperator(var8) && method_2883(var3, var8.getName())) {
                    var4.add(var8.getName());
                }
            }

            return var4;
        } else {
            return null;
        }
    }
}

