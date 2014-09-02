package net.minecraft.server.dedicated.command;

import java.util.List;
import java.util.regex.Matcher;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.SyntaxException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class PardonIpCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "pardon-ip";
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
        return "commands.unbanip.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 1) {
            Matcher var3 = BanIpCommand.field_2725.matcher(var2[0]);
            if (var3.matches()) {
                MinecraftServer.getServer().getPlayerManager().getIpBanList().remove(var2[0]);
                run(var1, this, "commands.unbanip.success", var2[0]);
            } else {
                throw new SyntaxException("commands.unbanip.invalid");
            }
        } else {
            throw new IncorrectUsageException("commands.unbanip.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerManager().getIpBanList().getNames()) : null;
    }
}

