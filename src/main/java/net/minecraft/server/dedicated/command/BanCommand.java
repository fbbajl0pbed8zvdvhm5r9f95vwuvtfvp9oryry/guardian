package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.class_5089;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class BanCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "ban";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.ban.usage";
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return MinecraftServer.getServer().getPlayerManager().method_8233().method_22390() && super.isAccessible(var1);
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 0) {
            ServerPlayerEntity var3 = MinecraftServer.getServer().getPlayerManager().getPlayer(var2[0]);
            class_5089 var4 = new class_5089(var2[0]);
            var4.method_22376(var1.getTranslationKey());
            if (var2.length >= 2) {
                var4.method_22379(method_4635(var1, var2, 1).asUnformattedString());
            }

            MinecraftServer.getServer().getPlayerManager().method_8233().method_22388(var4);
            if (var3 != null) {
                var3.networkHandler.disconnect("You are banned from this server.");
            }

            method_2890(var1, "commands.ban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.ban.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length >= 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

