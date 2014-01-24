package net.minecraft.server.command;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.World;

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
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.seed.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        World var3 = var1 instanceof PlayerEntity ? ((PlayerEntity)var1).world : MinecraftServer.getInstance().getWorld(0);
        var1.sendMessage(new TranslatableText("commands.seed.success", var3.getSeed()));
    }
}

