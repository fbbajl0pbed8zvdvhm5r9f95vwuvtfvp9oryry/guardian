package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class PardonCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "pardon";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.unban.usage";
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return MinecraftServer.getInstance().getPlayerManager().getBans().isEnabled() && super.canUse(var1);
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer var3 = MinecraftServer.getInstance();
            GameProfile var4 = var3.getPlayerManager().getBans().getProfile(var2[0]);
            if (var4 == null) {
                throw new CommandException("commands.unban.failed", var2[0]);
            }

            var3.getPlayerManager().getBans().remove(var4);
            sendSuccess(var1, this, "commands.unban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.unban.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerManager().getBans().getNames()) : null;
    }
}

