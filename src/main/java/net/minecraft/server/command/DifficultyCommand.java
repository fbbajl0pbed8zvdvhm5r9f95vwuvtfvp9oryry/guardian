package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;

public class DifficultyCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "difficulty";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.difficulty.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length <= 0) {
            throw new IncorrectUsageException("commands.difficulty.usage");
        }

        Difficulty difficulty = this.parseDifficulty(strings[0]);
        minecraftServer.setDifficulty(difficulty);
        sendSuccess(commandSource, this, "commands.difficulty.success", new TranslatableText(difficulty.getKey()));
    }

    protected Difficulty parseDifficulty(String string) throws InvalidNumberException {
        if (string.equalsIgnoreCase("peaceful") || string.equalsIgnoreCase("p")) {
            return Difficulty.PEACEFUL;
        } else if (string.equalsIgnoreCase("easy") || string.equalsIgnoreCase("e")) {
            return Difficulty.EASY;
        } else if (string.equalsIgnoreCase("normal") || string.equalsIgnoreCase("n")) {
            return Difficulty.NORMAL;
        } else {
            return !string.equalsIgnoreCase("hard") && !string.equalsIgnoreCase("h") ? Difficulty.byId(parseInt(string, 0, 3)) : Difficulty.HARD;
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, "peaceful", "easy", "normal", "hard") : Collections.emptyList();
    }
}

