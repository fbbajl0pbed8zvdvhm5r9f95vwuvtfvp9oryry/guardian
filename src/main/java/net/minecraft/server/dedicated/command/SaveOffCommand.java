package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;

public class SaveOffCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "save-off";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.save-off.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        MinecraftServer var3 = MinecraftServer.getInstance();
        boolean var4 = false;

        for (int var5 = 0; var5 < var3.worlds.length; var5++) {
            if (var3.worlds[var5] != null) {
                ServerWorld var6 = var3.worlds[var5];
                if (!var6.savingDisabled) {
                    var6.savingDisabled = true;
                    var4 = true;
                }
            }
        }

        if (var4) {
            sendSuccess(var1, "commands.save.disabled");
        } else {
            throw new CommandException("commands.save-off.alreadyOff");
        }
    }
}

