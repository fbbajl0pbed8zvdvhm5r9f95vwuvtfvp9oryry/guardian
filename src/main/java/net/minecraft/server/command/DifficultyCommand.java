package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.CommonI18n;

public class DifficultyCommand extends AbstractCommand {
    private static final String[] field_4971 = new String[]{
        "options.difficulty.peaceful", "options.difficulty.easy", "options.difficulty.normal", "options.difficulty.hard"
    };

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
        return var1.translate("commands.difficulty.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            int var3 = this.method_4118(var1, var2[0]);
            MinecraftServer.getServer().method_3016(var3);
            String var4 = CommonI18n.translate(field_4971[var3]);
            method_2886(var1, 1, "commands.difficulty.success", var4);
        } else {
            throw new IncorrectUsageException("commands.difficulty.usage");
        }
    }

    protected int method_4118(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase("peaceful") || var2.equalsIgnoreCase("p")) {
            return 0;
        } else if (var2.equalsIgnoreCase("easy") || var2.equalsIgnoreCase("e")) {
            return 1;
        } else if (var2.equalsIgnoreCase("normal") || var2.equalsIgnoreCase("n")) {
            return 2;
        } else {
            return !var2.equalsIgnoreCase("hard") && !var2.equalsIgnoreCase("h") ? getClampedInt(var1, var2, 0, 3) : 3;
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, "peaceful", "easy", "normal", "hard") : null;
    }
}

