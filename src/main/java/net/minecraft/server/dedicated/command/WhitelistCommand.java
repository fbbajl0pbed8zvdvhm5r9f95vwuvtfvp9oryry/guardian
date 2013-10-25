package net.minecraft.server.dedicated.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.command.AbstractCommand;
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
            if (var2[0].equals("on")) {
                MinecraftServer.getServer().getPlayerManager().setWhitelistEnabled(true);
                method_2890(var1, "commands.whitelist.enabled");
                return;
            }

            if (var2[0].equals("off")) {
                MinecraftServer.getServer().getPlayerManager().setWhitelistEnabled(false);
                method_2890(var1, "commands.whitelist.disabled");
                return;
            }

            if (var2[0].equals("list")) {
                var1.sendMessage(
                    new TranslatableText(
                        "commands.whitelist.list",
                        MinecraftServer.getServer().getPlayerManager().method_8234().size(),
                        MinecraftServer.getServer().getPlayerManager().getSavedPlayerIds().length
                    )
                );
                Set var3 = MinecraftServer.getServer().getPlayerManager().method_8234();
                var1.sendMessage(new LiteralText(concat(var3.toArray(new String[var3.size()]))));
                return;
            }

            if (var2[0].equals("add")) {
                if (var2.length < 2) {
                    throw new IncorrectUsageException("commands.whitelist.add.usage");
                }

                MinecraftServer.getServer().getPlayerManager().method_8228(var2[1]);
                method_2890(var1, "commands.whitelist.add.success", var2[1]);
                return;
            }

            if (var2[0].equals("remove")) {
                if (var2.length < 2) {
                    throw new IncorrectUsageException("commands.whitelist.remove.usage");
                }

                MinecraftServer.getServer().getPlayerManager().method_8227(var2[1]);
                method_2890(var1, "commands.whitelist.remove.success", var2[1]);
                return;
            }

            if (var2[0].equals("reload")) {
                MinecraftServer.getServer().getPlayerManager().reloadWhitelist();
                method_2890(var1, "commands.whitelist.reloaded");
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
            if (var2[0].equals("add")) {
                String[] var3 = MinecraftServer.getServer().getPlayerManager().getSavedPlayerIds();
                ArrayList var4 = new ArrayList();
                String var5 = var2[var2.length - 1];

                for (String var9 : var3) {
                    if (method_2883(var5, var9) && !MinecraftServer.getServer().getPlayerManager().method_8234().contains(var9)) {
                        var4.add(var9);
                    }
                }

                return var4;
            }

            if (var2[0].equals("remove")) {
                return method_2893(var2, MinecraftServer.getServer().getPlayerManager().method_8234());
            }
        }

        return null;
    }
}

