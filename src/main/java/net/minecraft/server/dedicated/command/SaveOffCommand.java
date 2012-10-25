package net.minecraft.server.dedicated.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

public class SaveOffCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "save-off";
    }

    @Override
    public int getPermissionLevel() {
        return 4;
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        MinecraftServer var3 = MinecraftServer.getServer();

        for (int var4 = 0; var4 < var3.worlds.length; var4++) {
            if (var3.worlds[var4] != null) {
                ServerWorld var5 = var3.worlds[var4];
                var5.savingDisabled = true;
            }
        }

        method_2890(var1, "commands.save.disabled");
    }
}

