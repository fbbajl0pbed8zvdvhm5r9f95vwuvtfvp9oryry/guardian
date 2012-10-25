package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;

public class BanListCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "banlist";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return (
                MinecraftServer.getServer().getPlayerManager().getIpBanList().isEnabled()
                    || MinecraftServer.getServer().getPlayerManager().getBannedIps().isEnabled()
            )
            && super.isAccessible(var1);
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.banlist.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].equalsIgnoreCase("ips")) {
            var1.method_3331(var1.translate("commands.banlist.ips", MinecraftServer.getServer().getPlayerManager().getIpBanList().getEntries().size()));
            var1.method_3331(concat(MinecraftServer.getServer().getPlayerManager().getIpBanList().getEntries().keySet().toArray()));
        } else {
            var1.method_3331(var1.translate("commands.banlist.players", MinecraftServer.getServer().getPlayerManager().getBannedIps().getEntries().size()));
            var1.method_3331(concat(MinecraftServer.getServer().getPlayerManager().getBannedIps().getEntries().keySet().toArray()));
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, "players", "ips") : null;
    }
}

