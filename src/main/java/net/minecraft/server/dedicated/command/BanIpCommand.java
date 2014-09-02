package net.minecraft.server.dedicated.command;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.BannedIpEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class BanIpCommand extends AbstractCommand {
    public static final Pattern field_2725 = Pattern.compile(
        "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$"
    );

    @Override
    public String getCommandName() {
        return "ban-ip";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return MinecraftServer.getServer().getPlayerManager().getIpBanList().isEnabled() && super.isAccessible(var1);
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.banip.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2[0].length() > 1) {
            Text var3 = var2.length >= 2 ? method_4635(var1, var2, 1) : null;
            Matcher var4 = field_2725.matcher(var2[0]);
            if (var4.matches()) {
                this.method_2054(var1, var2[0], var3 == null ? null : var3.asUnformattedString());
            } else {
                ServerPlayerEntity var5 = MinecraftServer.getServer().getPlayerManager().getPlayer(var2[0]);
                if (var5 == null) {
                    throw new PlayerNotFoundException("commands.banip.invalid");
                }

                this.method_2054(var1, var5.getIp(), var3 == null ? null : var3.asUnformattedString());
            }
        } else {
            throw new IncorrectUsageException("commands.banip.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }

    protected void method_2054(CommandSource var1, String var2, String var3) {
        BannedIpEntry var4 = new BannedIpEntry(var2, null, var1.getTranslationKey(), null, var3);
        MinecraftServer.getServer().getPlayerManager().getIpBanList().add(var4);
        List var5 = MinecraftServer.getServer().getPlayerManager().getPlayersByIp(var2);
        String[] var6 = new String[var5.size()];
        int var7 = 0;

        for (ServerPlayerEntity var9 : var5) {
            var9.networkHandler.disconnect("You have been IP banned.");
            var6[var7++] = var9.getTranslationKey();
        }

        if (var5.isEmpty()) {
            run(var1, this, "commands.banip.success", var2);
        } else {
            run(var1, this, "commands.banip.success.players", var2, concat(var6));
        }
    }
}

