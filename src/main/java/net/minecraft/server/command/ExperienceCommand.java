package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class ExperienceCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "xp";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.xp.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            int var4 = getClampedInt(var1, var2[0], 0, 5000);
            PlayerEntity var3;
            if (var2.length > 1) {
                var3 = this.method_3484(var2[1]);
            } else {
                var3 = method_2895(var1);
            }

            var3.addExperience(var4);
            method_2890(var1, "commands.xp.success", var4, var3.getTranslationKey());
        } else {
            throw new IncorrectUsageException("commands.xp.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 2 ? method_2894(var2, this.method_3485()) : null;
    }

    protected PlayerEntity method_3484(String var1) {
        ServerPlayerEntity var2 = MinecraftServer.getServer().getPlayerManager().getPlayer(var1);
        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    protected String[] method_3485() {
        return MinecraftServer.getServer().getPlayerNames();
    }
}

