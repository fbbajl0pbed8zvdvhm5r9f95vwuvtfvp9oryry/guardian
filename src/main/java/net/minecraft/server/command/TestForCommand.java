package net.minecraft.server.command;

import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;

public class TestForCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "testfor";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.testfor.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length != 1) {
            throw new IncorrectUsageException("commands.testfor.usage");
        }

        if (!(var1 instanceof CommandBlockBlockEntity)) {
            throw new CommandException("commands.testfor.failed");
        }

        getPlayer(var1, var2[0]);
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

