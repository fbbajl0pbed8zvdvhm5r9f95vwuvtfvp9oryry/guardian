package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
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

        for (int var4 = 0; var4 < var3.worlds.length; var4++) {
            if (var3.worlds[var4] != null) {
                ServerWorld var5 = var3.worlds[var4];
                var5.savingDisabled = true;
            }
        }

        sendSuccess(var1, "commands.save.disabled");
    }
}

