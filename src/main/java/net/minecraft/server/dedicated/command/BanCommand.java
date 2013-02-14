package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.server.BanEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

public class BanCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "ban";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.ban.usage");
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return MinecraftServer.getInstance().getPlayerManager().getBans().isEnabled() && super.canUse(var1);
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 0) {
            ServerPlayerEntity var3 = MinecraftServer.getInstance().getPlayerManager().get(var2[0]);
            BanEntry var4 = new BanEntry(var2[0]);
            var4.setSource(var1.getCommandSourceName());
            if (var2.length >= 2) {
                var4.setReason(parseText(var1, var2, 1));
            }

            MinecraftServer.getInstance().getPlayerManager().getBans().add(var4);
            if (var3 != null) {
                var3.networkHandler.disconnect("You are banned from this server.");
            }

            sendSuccess(var1, "commands.ban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.ban.usage");
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
        return var2.length >= 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}

