package net.minecraft.server.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.world.WorldData;

public class ToggleDownfallCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "toggledownfall";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.downfall.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        this.toggleDownfall(minecraftServer);
        sendSuccess(commandSource, this, "commands.downfall.success");
    }

    protected void toggleDownfall(MinecraftServer minecraftServer) {
        WorldData worldData = minecraftServer.worlds[0].getData();
        worldData.setRaining(!worldData.isRaining());
    }
}

