package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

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
                    || MinecraftServer.getServer().getPlayerManager().getUserBanList().isEnabled()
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
            var1.sendMessage(new TranslatableText("commands.banlist.ips", MinecraftServer.getServer().getPlayerManager().getIpBanList().getNames().length));
            var1.sendMessage(new LiteralText(concat(MinecraftServer.getServer().getPlayerManager().getIpBanList().getNames())));
        } else {
            var1.sendMessage(
                new TranslatableText("commands.banlist.players", MinecraftServer.getServer().getPlayerManager().getUserBanList().getNames().length)
            );
            var1.sendMessage(new LiteralText(concat(MinecraftServer.getServer().getPlayerManager().getUserBanList().getNames())));
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, "players", "ips") : null;
    }
}

