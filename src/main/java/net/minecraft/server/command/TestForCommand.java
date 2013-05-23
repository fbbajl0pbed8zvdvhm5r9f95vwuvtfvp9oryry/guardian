package net.minecraft.server.command;

import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class TestForCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "testfor";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.testfor.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length != 1) {
            throw new IncorrectUsageException("commands.testfor.usage");
        }

        if (!(var1 instanceof CommandBlockBlockEntity)) {
            throw new CommandException("commands.testfor.failed");
        }

        parsePlayer(var1, var2[0]);
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

