package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameMode;

public class PublishCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "publish";
    }

    @Override
    public int getPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.publish.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        String var3 = MinecraftServer.getServer().openToLAN(GameMode.SURVIVAL, false);
        if (var3 != null) {
            method_2890(var1, "commands.publish.started", var3);
        } else {
            method_2890(var1, "commands.publish.failed");
        }
    }
}

