package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;

public class SeedCommand extends AbstractCommand {
    @Override
    public boolean isAccessible(CommandSource var1) {
        return MinecraftServer.getServer().isSinglePlayer() || super.isAccessible(var1);
    }

    @Override
    public String getCommandName() {
        return "seed";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        PlayerEntity var3 = method_2895(var1);
        var1.method_3331("Seed: " + var3.world.getSeed());
    }
}

