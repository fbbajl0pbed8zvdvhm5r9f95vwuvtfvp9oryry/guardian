package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;

public class KillCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "kill";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        PlayerEntity var3 = method_2895(var1);
        var3.damage(DamageSource.OUT_OF_WORLD, 1000);
        var1.method_3331("Ouch. That look like it hurt.");
    }
}

