package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

public class WhitelistCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "whitelist";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.whitelist.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1) {
            MinecraftServer var3 = MinecraftServer.getServer();
            if (var2[0].equals("on")) {
                var3.getPlayerManager().setWhitelistEnabled(true);
                run(var1, this, "commands.whitelist.enabled");
                return;
            }

            if (var2[0].equals("off")) {
                var3.getPlayerManager().setWhitelistEnabled(false);
                run(var1, this, "commands.whitelist.disabled");
                return;
            }

            if (var2[0].equals("list")) {
                var1.sendMessage(
                    new TranslatableText(
                        "commands.whitelist.list", var3.getPlayerManager().getWhitelistedNames().length, var3.getPlayerManager().getSavedPlayerIds().length
                    )
                );
                String[] var6 = var3.getPlayerManager().getWhitelistedNames();
                var1.sendMessage(new LiteralText(concat(var6)));
                return;
            }

            if (var2[0].equals("add")) {
                if (var2.length < 2) {
                    throw new IncorrectUsageException("commands.whitelist.add.usage");
                }

                GameProfile var5 = var3.getUserCache().findByName(var2[1]);
                if (var5 == null) {
                    throw new CommandException("commands.whitelist.add.failed", var2[1]);
                }

                var3.getPlayerManager().whitelist(var5);
                run(var1, this, "commands.whitelist.add.success", var2[1]);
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

                var3.getPlayerManager().unWhitelist(var4);
                run(var1, this, "commands.whitelist.remove.success", var2[1]);
                return;
            }

            if (var2[0].equals("reload")) {
                var3.getPlayerManager().reloadWhitelist();
                run(var1, this, "commands.whitelist.reloaded");
                return;
            }
        }

        throw new IncorrectUsageException("commands.whitelist.usage");
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, "on", "off", "list", "add", "remove", "reload");
        }

        if (var2.length == 2) {
            if (var2[0].equals("remove")) {
                return method_2894(var2, MinecraftServer.getServer().getPlayerManager().getWhitelistedNames());
            }

            if (var2[0].equals("add")) {
                return method_2894(var2, MinecraftServer.getServer().getUserCache().getNames());
            }
        }

        return null;
    }
}

