package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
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
        if (var2.length > 0) {
            Difficulty var3 = this.method_6540(var1, var2[0]);
            MinecraftServer.getServer().setDifficulty(var3);
            method_2890(var1, "commands.difficulty.success", new TranslatableText(var3.getName()));
        } else {
            throw new IncorrectUsageException("commands.difficulty.usage");
        }
    }

    protected Difficulty method_6540(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase("peaceful") || var2.equalsIgnoreCase("p")) {
            return Difficulty.PEACEFUL;
        } else if (var2.equalsIgnoreCase("easy") || var2.equalsIgnoreCase("e")) {
            return Difficulty.EASY;
        } else if (var2.equalsIgnoreCase("normal") || var2.equalsIgnoreCase("n")) {
            return Difficulty.NORMAL;
        } else {
            return !var2.equalsIgnoreCase("hard") && !var2.equalsIgnoreCase("h") ? Difficulty.byOrdinal(getClampedInt(var1, var2, 0, 3)) : Difficulty.HARD;
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, "peaceful", "easy", "normal", "hard") : null;
    }
}

