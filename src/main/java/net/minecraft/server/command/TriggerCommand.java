package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class TriggerCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "trigger";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.trigger.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            throw new CommandException("commands.trigger.invalidPlayer");
        }

        if (var2.length >= 3) {
            Scoreboard var3 = MinecraftServer.getInstance().getWorld(0).getScoreboard();
            ScoreboardObjective var4 = var3.getObjective(var2[0]);
            if (var4 != null && var4.getCriterion() == ScoreboardCriterion.TRIGGER) {
                int var5 = parseInt(var2[2]);
                ServerPlayerEntity var6 = asPlayer(var1);
                if (!var3.hasScore(var6.getName(), var4)) {
                    throw new CommandException("commands.trigger.invalidObjective", var2[0]);
                }

                ScoreboardScore var7 = var3.getScore(var6.getName(), var4);
                if (var7.isLocked()) {
                    throw new CommandException("commands.trigger.disabled", var2[0]);
                }

                if ("set".equals(var2[1])) {
                    var7.set(var5);
                } else {
                    if (!"add".equals(var2[1])) {
                        throw new CommandException("commands.trigger.invalidMode", var2[1]);
                    }

                    var7.increase(var5);
                }

                var7.setLocked(true);
                if (var6.interactionManager.isCreative()) {
                    sendSuccess(var1, this, "commands.trigger.success", var2[0], var2[1], var2[2]);
                }
            } else {
                throw new CommandException("commands.trigger.invalidObjective", var2[0]);
            }
        } else {
            throw new IncorrectUsageException("commands.trigger.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            Scoreboard var3 = MinecraftServer.getInstance().getWorld(0).getScoreboard();
            ArrayList var4 = Lists.newArrayList();

            for (ScoreboardObjective var6 : var3.getObjectives()) {
                if (var6.getCriterion() == ScoreboardCriterion.TRIGGER) {
                    var4.add(var6.getName());
                }
            }

            return suggestMatching(var2, var4.toArray(new String[var4.size()]));
        } else {
            return var2.length == 2 ? suggestMatching(var2, "add", "set") : null;
        }
    }
}

