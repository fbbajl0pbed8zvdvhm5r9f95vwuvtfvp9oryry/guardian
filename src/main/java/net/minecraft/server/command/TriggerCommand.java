package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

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
    public String getUsage(CommandSource commandSource) {
        return "commands.trigger.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 3) {
            throw new IncorrectUsageException("commands.trigger.usage");
        }

        ServerPlayerEntity serverPlayerEntity;
        if (commandSource instanceof ServerPlayerEntity) {
            serverPlayerEntity = (ServerPlayerEntity)commandSource;
        } else {
            Entity entity = commandSource.asEntity();
            if (!(entity instanceof ServerPlayerEntity)) {
                throw new CommandException("commands.trigger.invalidPlayer");
            }

            serverPlayerEntity = (ServerPlayerEntity)entity;
        }

        Scoreboard scoreboard = minecraftServer.getWorld(0).getScoreboard();
        ScoreboardObjective scoreboardObjective = scoreboard.getObjective(strings[0]);
        if (scoreboardObjective != null && scoreboardObjective.getCriterion() == ScoreboardCriterion.TRIGGER) {
            int i = parseInt(strings[2]);
            if (!scoreboard.hasScore(serverPlayerEntity.getName(), scoreboardObjective)) {
                throw new CommandException("commands.trigger.invalidObjective", strings[0]);
            }

            ScoreboardScore scoreboardScore = scoreboard.getScore(serverPlayerEntity.getName(), scoreboardObjective);
            if (scoreboardScore.isLocked()) {
                throw new CommandException("commands.trigger.disabled", strings[0]);
            }

            if ("set".equals(strings[1])) {
                scoreboardScore.set(i);
            } else {
                if (!"add".equals(strings[1])) {
                    throw new CommandException("commands.trigger.invalidMode", strings[1]);
                }

                scoreboardScore.increase(i);
            }

            scoreboardScore.setLocked(true);
            if (serverPlayerEntity.interactionManager.isCreative()) {
                sendSuccess(commandSource, this, "commands.trigger.success", strings[0], strings[1], strings[2]);
            }
        } else {
            throw new CommandException("commands.trigger.invalidObjective", strings[0]);
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            Scoreboard scoreboard = minecraftServer.getWorld(0).getScoreboard();
            List<String> list = Lists.newArrayList();

            for (ScoreboardObjective scoreboardObjective : scoreboard.getObjectives()) {
                if (scoreboardObjective.getCriterion() == ScoreboardCriterion.TRIGGER) {
                    list.add(scoreboardObjective.getName());
                }
            }

            return suggestMatching(strings, list.toArray(new String[list.size()]));
        } else {
            return strings.length == 2 ? suggestMatching(strings, "add", "set") : Collections.emptyList();
        }
    }
}

