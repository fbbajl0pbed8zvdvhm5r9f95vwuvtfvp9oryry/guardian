package net.minecraft.server.command;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.server.command.source.CommandSource;

public class KillCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "kill";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        PlayerEntity var3 = asPlayer(var1);
        var3.takeDamage(DamageSource.OUT_OF_WORLD, 1000);
        var1.sendMessage("Ouch. That look like it hurt.");
    }
}

