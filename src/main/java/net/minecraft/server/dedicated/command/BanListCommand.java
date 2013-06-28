package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;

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
        return "commands.banlist.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].equalsIgnoreCase("ips")) {
            var1.method_5505(
                ChatMessage.createTranslateMessage("commands.banlist.ips", MinecraftServer.getServer().getPlayerManager().getIpBanList().getEntries().size())
            );
            var1.method_5505(
                ChatMessage.createTextMessage(concat(MinecraftServer.getServer().getPlayerManager().getIpBanList().getEntries().keySet().toArray()))
            );
        } else {
            var1.method_5505(
                ChatMessage.createTranslateMessage(
                    "commands.banlist.players", MinecraftServer.getServer().getPlayerManager().getBannedIps().getEntries().size()
                )
            );
            var1.method_5505(
                ChatMessage.createTextMessage(concat(MinecraftServer.getServer().getPlayerManager().getBannedIps().getEntries().keySet().toArray()))
            );
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, "players", "ips") : null;
    }
}

