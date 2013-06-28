package net.minecraft.server.dedicated.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

public class SaveOnCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "save-on";
    }

    @Override
    public int getPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.save-on.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        MinecraftServer var3 = MinecraftServer.getServer();
        boolean var4 = false;

        for (int var5 = 0; var5 < var3.worlds.length; var5++) {
            if (var3.worlds[var5] != null) {
                ServerWorld var6 = var3.worlds[var5];
                if (var6.savingDisabled) {
                    var6.savingDisabled = false;
                    var4 = true;
                }
            }
        }

        if (var4) {
            method_2890(var1, "commands.save.enabled");
        } else {
            throw new CommandException("commands.save-on.alreadyOn");
        }
    }
}

