package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.BanEntry;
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
        return var1.translate("commands.ban.usage");
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return MinecraftServer.getServer().getPlayerManager().getBannedIps().isEnabled() && super.isAccessible(var1);
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 0) {
            ServerPlayerEntity var3 = MinecraftServer.getServer().getPlayerManager().getPlayer(var2[0]);
            BanEntry var4 = new BanEntry(var2[0]);
            var4.setSource(var1.getUsername());
            if (var2.length >= 2) {
                var4.setReason(method_4635(var1, var2, 1));
            }

            MinecraftServer.getServer().getPlayerManager().getBannedIps().add(var4);
            if (var3 != null) {
                var3.field_2823.disconnect("You are banned from this server.");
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

