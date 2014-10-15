package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class KillCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "kill";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.kill.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 0) {
            ServerPlayerEntity var4 = asPlayer(var1);
            var4.discard();
            sendSuccess(var1, this, "commands.kill.successful", var4.getDisplayName());
        } else {
            Entity var3 = parseEntity(var1, var2[0]);
            var3.discard();
            sendSuccess(var1, this, "commands.kill.successful", var3.getDisplayName());
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}

