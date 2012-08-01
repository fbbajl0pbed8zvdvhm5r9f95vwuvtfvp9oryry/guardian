package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

public class ExperienceCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "xp";
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.xp.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            int var4 = parseInt(var1, var2[0], 0, 5000);
            PlayerEntity var3;
            if (var2.length > 1) {
                var3 = this.getPlayer(var2[1]);
            } else {
                var3 = asPlayer(var1);
            }

            var3.increaseXp(var4);
            sendSuccess(var1, "commands.xp.success", var4, var3.getName());
        } else {
            throw new IncorrectUsageException("commands.xp.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 2 ? suggestMatching(var2, this.getPlayerNames()) : null;
    }

    protected PlayerEntity getPlayer(String var1) {
        ServerPlayerEntity var2 = MinecraftServer.getInstance().getPlayerManager().get(var1);
        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }
}

