package net.minecraft.server.dedicated.command;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.BanEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;

public class BanIpCommand extends AbstractCommand {
    public static final Pattern REGEX_PATTERN = Pattern.compile(
        "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$"
    );

    @Override
    public String getName() {
        return "ban-ip";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return MinecraftServer.getInstance().getPlayerManager().getIpBans().isEnabled() && super.canUse(var1);
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.banip.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 1) {
            Matcher var3 = REGEX_PATTERN.matcher(var2[0]);
            Text var4 = null;
            if (var2.length >= 2) {
                var4 = parseText(var1, var2, 1);
            }

            if (var3.matches()) {
                this.banIp(var1, var2[0], var4 == null ? null : var4.getString());
            } else {
                ServerPlayerEntity var5 = MinecraftServer.getInstance().getPlayerManager().get(var2[0]);
                if (var5 == null) {
                    throw new PlayerNotFoundException("commands.banip.invalid");
                }

                this.banIp(var1, var5.getIp(), var4 == null ? null : var4.getString());
            }
        } else {
            throw new IncorrectUsageException("commands.banip.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }

    protected void banIp(CommandSource var1, String var2, String var3) {
        BanEntry var4 = new BanEntry(var2);
        var4.setSource(var1.getName());
        if (var3 != null) {
            var4.setReason(var3);
        }

        MinecraftServer.getInstance().getPlayerManager().getIpBans().add(var4);
        List var5 = MinecraftServer.getInstance().getPlayerManager().getAtIp(var2);
        String[] var6 = new String[var5.size()];
        int var7 = 0;

        for (ServerPlayerEntity var9 : var5) {
            var9.networkHandler.disconnect("You have been IP banned.");
            var6[var7++] = var9.getName();
        }

        if (var5.isEmpty()) {
            sendSuccess(var1, this, "commands.banip.success", var2);
        } else {
            sendSuccess(var1, this, "commands.banip.success.players", var2, listArgs(var6));
        }
    }
}

