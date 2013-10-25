package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.LevelProperties;

public class ToggleDownfallCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "toggledownfall";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.downfall.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        this.toggleDownfall();
        method_2890(var1, "commands.downfall.success");
    }

    protected void toggleDownfall() {
        LevelProperties var1 = MinecraftServer.getServer().worlds[0].getLevelProperties();
        var1.setRaining(!var1.isRaining());
    }
}

