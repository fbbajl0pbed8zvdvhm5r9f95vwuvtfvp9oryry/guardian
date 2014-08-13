package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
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
    public String getUsage(CommandSource var1) {
        return "commands.difficulty.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.difficulty.usage");
        }

        Difficulty var3 = this.parseDifficulty(var2[0]);
        MinecraftServer.getInstance().setDifficulty(var3);
        sendSuccess(var1, this, "commands.difficulty.success", new TranslatableText(var3.getKey()));
    }

    protected Difficulty parseDifficulty(String var1) {
        if (var1.equalsIgnoreCase("peaceful") || var1.equalsIgnoreCase("p")) {
            return Difficulty.PEACEFUL;
        } else if (var1.equalsIgnoreCase("easy") || var1.equalsIgnoreCase("e")) {
            return Difficulty.EASY;
        } else if (var1.equalsIgnoreCase("normal") || var1.equalsIgnoreCase("n")) {
            return Difficulty.NORMAL;
        } else {
            return !var1.equalsIgnoreCase("hard") && !var1.equalsIgnoreCase("h") ? Difficulty.byId(parseInt(var1, 0, 3)) : Difficulty.HARD;
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, "peaceful", "easy", "normal", "hard") : null;
    }
}

