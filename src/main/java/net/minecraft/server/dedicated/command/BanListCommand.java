package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class BanListCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "banlist";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return (
                MinecraftServer.getInstance().getPlayerManager().getIpBans().isEnabled()
                    || MinecraftServer.getInstance().getPlayerManager().getBans().isEnabled()
            )
            && super.canUse(var1);
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.banlist.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].equalsIgnoreCase("ips")) {
            var1.sendMessage(new TranslatableText("commands.banlist.ips", MinecraftServer.getInstance().getPlayerManager().getIpBans().getNames().length));
            var1.sendMessage(new LiteralText(listArgs(MinecraftServer.getInstance().getPlayerManager().getIpBans().getNames())));
        } else {
            var1.sendMessage(new TranslatableText("commands.banlist.players", MinecraftServer.getInstance().getPlayerManager().getBans().getNames().length));
            var1.sendMessage(new LiteralText(listArgs(MinecraftServer.getInstance().getPlayerManager().getBans().getNames())));
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, "players", "ips") : null;
    }
}

