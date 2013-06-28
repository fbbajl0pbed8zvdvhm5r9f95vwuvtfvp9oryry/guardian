package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;
import net.minecraft.world.World;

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
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.seed.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        World var3 = var1 instanceof PlayerEntity ? ((PlayerEntity)var1).world : MinecraftServer.getServer().getWorld(0);
        var1.method_5505(ChatMessage.createTranslateMessage("commands.seed.success", var3.getSeed()));
    }
}

