package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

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
                MinecraftServer.getServer().getPlayerManager().method_2008().method_22390()
                    || MinecraftServer.getServer().getPlayerManager().method_8233().method_22390()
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
            var1.sendMessage(new TranslatableText("commands.banlist.ips", MinecraftServer.getServer().getPlayerManager().method_2008().method_22393().size()));
            var1.sendMessage(new LiteralText(concat(MinecraftServer.getServer().getPlayerManager().method_2008().method_22393().keySet().toArray())));
        } else {
            var1.sendMessage(
                new TranslatableText("commands.banlist.players", MinecraftServer.getServer().getPlayerManager().method_8233().method_22393().size())
            );
            var1.sendMessage(new LiteralText(concat(MinecraftServer.getServer().getPlayerManager().method_8233().method_22393().keySet().toArray())));
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, "players", "ips") : null;
    }
}

