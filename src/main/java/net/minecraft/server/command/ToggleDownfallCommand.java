package net.minecraft.server.command;

import net.minecraft.server.MinecraftServer;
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
    public String getUsage(CommandSource var1) {
        return "commands.downfall.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        this.toggleDownfall();
        sendSuccess(var1, this, "commands.downfall.success");
    }

    protected void toggleDownfall() {
        WorldData var1 = MinecraftServer.getInstance().worlds[0].getData();
        var1.setRaining(!var1.isRaining());
    }
}

