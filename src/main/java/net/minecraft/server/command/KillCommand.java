package net.minecraft.server.command;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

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
    public String getUsage(CommandSource var1) {
        return "commands.kill.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = asPlayer(var1);
        var3.takeDamage(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
        var1.sendMessage(new TranslatableText("commands.kill.success"));
    }
}

