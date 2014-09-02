package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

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
        return MinecraftServer.getServer().getPlayerManager().getUserBanList().isEnabled() && super.isAccessible(var1);
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 0) {
            MinecraftServer var3 = MinecraftServer.getServer();
            GameProfile var4 = var3.getUserCache().findByName(var2[0]);
            if (var4 == null) {
                throw new CommandException("commands.ban.failed", var2[0]);
            }

            String var5 = null;
            if (var2.length >= 2) {
                var5 = method_4635(var1, var2, 1).asUnformattedString();
            }

            BannedPlayerEntry var6 = new BannedPlayerEntry(var4, null, var1.getTranslationKey(), null, var5);
            var3.getPlayerManager().getUserBanList().add(var6);
            ServerPlayerEntity var7 = var3.getPlayerManager().getPlayer(var2[0]);
            if (var7 != null) {
                var7.networkHandler.disconnect("You are banned from this server.");
            }

            run(var1, this, "commands.ban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.ban.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length >= 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

