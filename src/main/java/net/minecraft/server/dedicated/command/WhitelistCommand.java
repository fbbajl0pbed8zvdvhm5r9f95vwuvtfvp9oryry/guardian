package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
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
            MinecraftServer var3 = MinecraftServer.getInstance();
            if (var2[0].equals("on")) {
                var3.getPlayerManager().setEnforceWhitelist(true);
                sendSuccess(var1, this, "commands.whitelist.enabled");
                return;
            }

            if (var2[0].equals("off")) {
                var3.getPlayerManager().setEnforceWhitelist(false);
                sendSuccess(var1, this, "commands.whitelist.disabled");
                return;
            }

            if (var2[0].equals("list")) {
                var1.sendMessage(
                    new TranslatableText(
                        "commands.whitelist.list", var3.getPlayerManager().getWhitelistNames().length, var3.getPlayerManager().getSavedIds().length
                    )
                );
                String[] var6 = var3.getPlayerManager().getWhitelistNames();
                var1.sendMessage(new LiteralText(listArgs(var6)));
                return;
            }

            if (var2[0].equals("add")) {
                if (var2.length < 2) {
                    throw new IncorrectUsageException("commands.whitelist.add.usage");
                }

                GameProfile var5 = var3.getGameProfileCache().get(var2[1]);
                if (var5 == null) {
                    throw new CommandException("commands.whitelist.add.failed", var2[1]);
                }

                var3.getPlayerManager().addToWhitelist(var5);
                sendSuccess(var1, this, "commands.whitelist.add.success", var2[1]);
                return;
            }

            if (var2[0].equals("remove")) {
                if (var2.length < 2) {
                    throw new IncorrectUsageException("commands.whitelist.remove.usage");
                }

                GameProfile var4 = var3.getPlayerManager().getWhitelist().getProfile(var2[1]);
                if (var4 == null) {
                    throw new CommandException("commands.whitelist.remove.failed", var2[1]);
                }

                var3.getPlayerManager().removeFromWhitelist(var4);
                sendSuccess(var1, this, "commands.whitelist.remove.success", var2[1]);
                return;
            }

            if (var2[0].equals("reload")) {
                var3.getPlayerManager().reloadWhitelist();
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
            if (var2[0].equals("remove")) {
                return suggestMatching(var2, MinecraftServer.getInstance().getPlayerManager().getWhitelistNames());
            }

            if (var2[0].equals("add")) {
                return suggestMatching(var2, MinecraftServer.getInstance().getGameProfileCache().getNames());
            }
        }

        return null;
    }
}

