package net.minecraft.server.command;

import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;

public class SeedCommand extends AbstractCommand {
    @Override
    public boolean canUse(CommandSource var1) {
        return MinecraftServer.getInstance().isSingleplayer() || super.canUse(var1);
    }

    @Override
    public String getName() {
        return "seed";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        PlayerEntity var3 = asPlayer(var1);
        var1.sendMessage("Seed: " + var3.world.getSeed());
    }
}

