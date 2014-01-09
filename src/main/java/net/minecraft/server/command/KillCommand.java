package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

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
        if (var2.length == 1) {
            Entity var3 = parseEntity(var1, var2[0]);
            var3.takeDamage(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
            sendSuccess(var1, "commands.kill.successful", var3.getDisplayName());
        } else {
            ServerPlayerEntity var4 = asPlayer(var1);
            var4.takeDamage(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
            sendSuccess(var1, "commands.kill.successful", var4.getDisplayName());
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

