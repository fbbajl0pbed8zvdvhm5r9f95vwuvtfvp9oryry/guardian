package net.minecraft.server.command;

import java.util.List;
import net.minecraft.locale.I18n;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class DifficultyCommand extends AbstractCommand {
    private static final String[] DIFFICULTY_NAMES = new String[]{
        "options.difficulty.peaceful", "options.difficulty.easy", "options.difficulty.normal", "options.difficulty.hard"
    };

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
        return var1.sendMessage("commands.difficulty.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            int var3 = this.parseDifficulty(var1, var2[0]);
            MinecraftServer.getInstance().setDifficulty(var3);
            String var4 = I18n.translate(DIFFICULTY_NAMES[var3]);
            sendSuccess(var1, "commands.difficulty.success", var4);
        } else {
            throw new IncorrectUsageException("commands.difficulty.usage");
        }
    }

    protected int parseDifficulty(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase("peaceful") || var2.equalsIgnoreCase("p")) {
            return 0;
        } else if (var2.equalsIgnoreCase("easy") || var2.equalsIgnoreCase("e")) {
            return 1;
        } else if (var2.equalsIgnoreCase("normal") || var2.equalsIgnoreCase("n")) {
            return 2;
        } else {
            return !var2.equalsIgnoreCase("hard") && !var2.equalsIgnoreCase("h") ? parseInt(var1, var2, 0, 3) : 3;
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, "peaceful", "easy", "normal", "hard") : null;
    }
}

