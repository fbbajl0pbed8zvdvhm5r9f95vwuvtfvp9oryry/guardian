package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class KillCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "kill";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.kill.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 0) {
            ServerPlayerEntity var4 = getAsPlayer(var1);
            var4.kill();
            run(var1, this, "commands.kill.successful", var4.getName());
        } else {
            Entity var3 = getEntity(var1, var2[0]);
            var3.kill();
            run(var1, this, "commands.kill.successful", var3.getName());
        }
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

