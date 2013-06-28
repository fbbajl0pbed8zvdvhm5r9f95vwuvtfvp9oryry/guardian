package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.text.ChatMessage;

public class KillCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "kill";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.kill.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = getAsPlayer(var1);
        var3.damage(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
        var1.method_5505(ChatMessage.createTranslateMessage("commands.kill.success"));
    }
}

