package net.minecraft.server.command;

import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

public class KillCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "kill";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = asPlayer(var1);
        var3.getDisplayItemInHand().setDamage(var3.getRandom().nextInt(1000));
        var1.sendMessage("Ouch. That looks like it hurt.");
    }
}

