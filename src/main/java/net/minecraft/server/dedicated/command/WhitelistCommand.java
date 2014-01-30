package net.minecraft.server.dedicated.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

public class WhitelistCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "whitelist";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.whitelist.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 1) {
            if (var2[0].equals("on")) {
                MinecraftServer.getInstance().getPlayerManager().setEnforceWhitelist(true);
                sendSuccess(var1, this, "commands.whitelist.enabled");
                return;
            }

            if (var2[0].equals("off")) {
                MinecraftServer.getInstance().getPlayerManager().setEnforceWhitelist(false);
                sendSuccess(var1, this, "commands.whitelist.disabled");
                return;
            }

            if (var2[0].equals("list")) {
                var1.sendMessage(
                    new TranslatableText(
                        "commands.whitelist.list",
                        MinecraftServer.getInstance().getPlayerManager().getWhitelist().size(),
                        MinecraftServer.getInstance().getPlayerManager().getSavedIds().length
                    )
                );
                Set var3 = MinecraftServer.getInstance().getPlayerManager().getWhitelist();
                var1.sendMessage(new LiteralText(listArgs(var3.toArray(new String[var3.size()]))));
                return;
            }

            if (var2[0].equals("add")) {
                if (var2.length < 2) {
                    throw new IncorrectUsageException("commands.whitelist.add.usage");
                }

                MinecraftServer.getInstance().getPlayerManager().addToWhitelist(var2[1]);
                sendSuccess(var1, this, "commands.whitelist.add.success", var2[1]);
                return;
            }

            if (var2[0].equals("remove")) {
                if (var2.length < 2) {
                    throw new IncorrectUsageException("commands.whitelist.remove.usage");
                }

                MinecraftServer.getInstance().getPlayerManager().removeFromWhitelist(var2[1]);
                sendSuccess(var1, this, "commands.whitelist.remove.success", var2[1]);
                return;
            }

            if (var2[0].equals("reload")) {
                MinecraftServer.getInstance().getPlayerManager().reloadWhitelist();
                sendSuccess(var1, this, "commands.whitelist.reloaded");
                return;
            }
        }

        throw new IncorrectUsageException("commands.whitelist.usage");
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, "on", "off", "list", "add", "remove", "reload");
        }

        if (var2.length == 2) {
            if (var2[0].equals("add")) {
                String[] var3 = MinecraftServer.getInstance().getPlayerManager().getSavedIds();
                ArrayList var4 = Lists.newArrayList();
                String var5 = var2[var2.length - 1];

                for (String var9 : var3) {
                    if (doesStringStartWith(var5, var9) && !MinecraftServer.getInstance().getPlayerManager().getWhitelist().contains(var9)) {
                        var4.add(var9);
                    }
                }

                return var4;
            }

            if (var2[0].equals("remove")) {
                return suggestMatching(var2, MinecraftServer.getInstance().getPlayerManager().getWhitelist());
            }
        }

        return null;
    }
}

