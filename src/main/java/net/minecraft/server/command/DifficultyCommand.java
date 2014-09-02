package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;

public class DifficultyCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "difficulty";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.difficulty.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.difficulty.usage");
        }

        Difficulty var3 = this.method_6540(var2[0]);
        MinecraftServer.getServer().setDifficulty(var3);
        run(var1, this, "commands.difficulty.success", new TranslatableText(var3.getName()));
    }

    protected Difficulty method_6540(String var1) {
        if (var1.equalsIgnoreCase("peaceful") || var1.equalsIgnoreCase("p")) {
            return Difficulty.PEACEFUL;
        } else if (var1.equalsIgnoreCase("easy") || var1.equalsIgnoreCase("e")) {
            return Difficulty.EASY;
        } else if (var1.equalsIgnoreCase("normal") || var1.equalsIgnoreCase("n")) {
            return Difficulty.NORMAL;
        } else {
            return !var1.equalsIgnoreCase("hard") && !var1.equalsIgnoreCase("h") ? Difficulty.byOrdinal(parseClampedInt(var1, 0, 3)) : Difficulty.HARD;
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, "peaceful", "easy", "normal", "hard") : null;
    }
}

