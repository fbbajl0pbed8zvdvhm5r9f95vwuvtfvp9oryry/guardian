package net.minecraft.server.integrated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.world.WorldSettings__GameMode;

public class PublishCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "publish";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.publish.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        String var3 = MinecraftServer.getInstance().publish(WorldSettings__GameMode.SURVIVAL, false);
        if (var3 != null) {
            sendSuccess(var1, "commands.publish.started", var3);
        } else {
            sendSuccess(var1, "commands.publish.failed");
        }
    }
}

