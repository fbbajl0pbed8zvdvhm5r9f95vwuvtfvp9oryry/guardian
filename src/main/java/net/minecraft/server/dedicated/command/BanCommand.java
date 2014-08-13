package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerBanEntry;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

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
        return "commands.ban.usage";
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return MinecraftServer.getInstance().getPlayerManager().getBans().isEnabled() && super.canUse(var1);
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 0) {
            MinecraftServer var3 = MinecraftServer.getInstance();
            GameProfile var4 = var3.getGameProfileCache().get(var2[0]);
            if (var4 == null) {
                throw new CommandException("commands.ban.failed", var2[0]);
            }

            String var5 = null;
            if (var2.length >= 2) {
                var5 = parseText(var1, var2, 1).getString();
            }

            PlayerBanEntry var6 = new PlayerBanEntry(var4, null, var1.getName(), null, var5);
            var3.getPlayerManager().getBans().add(var6);
            ServerPlayerEntity var7 = var3.getPlayerManager().get(var2[0]);
            if (var7 != null) {
                var7.networkHandler.disconnect("You are banned from this server.");
            }

            sendSuccess(var1, this, "commands.ban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.ban.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length >= 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}

