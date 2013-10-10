package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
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
    public String getUsage(CommandSource var1) {
        return "commands.difficulty.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            Difficulty var3 = this.parseDifficulty(var1, var2[0]);
            MinecraftServer.getInstance().setDifficulty(var3);
            sendSuccess(var1, "commands.difficulty.success", new TranslatableText(var3.getKey()));
        } else {
            throw new IncorrectUsageException("commands.difficulty.usage");
        }
    }

    protected Difficulty parseDifficulty(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase("peaceful") || var2.equalsIgnoreCase("p")) {
            return Difficulty.PEACEFUL;
        } else if (var2.equalsIgnoreCase("easy") || var2.equalsIgnoreCase("e")) {
            return Difficulty.EASY;
        } else if (var2.equalsIgnoreCase("normal") || var2.equalsIgnoreCase("n")) {
            return Difficulty.NORMAL;
        } else {
            return !var2.equalsIgnoreCase("hard") && !var2.equalsIgnoreCase("h") ? Difficulty.byId(parseInt(var1, var2, 0, 3)) : Difficulty.HARD;
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, "peaceful", "easy", "normal", "hard") : null;
    }
}

