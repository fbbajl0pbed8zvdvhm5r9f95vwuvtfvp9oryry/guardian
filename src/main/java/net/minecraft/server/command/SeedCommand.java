package net.minecraft.server.command;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.World;

public class SeedCommand extends AbstractCommand {
    @Override
    public boolean canUse(MinecraftServer minecraftServer, CommandSource commandSource) {
        return minecraftServer.isSingleplayer() || super.canUse(minecraftServer, commandSource);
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
    public String getUsage(CommandSource commandSource) {
        return "commands.seed.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        World world = commandSource instanceof PlayerEntity ? ((PlayerEntity)commandSource).world : minecraftServer.getWorld(0);
        commandSource.sendMessage(new TranslatableText("commands.seed.success", world.getSeed()));
    }
}

