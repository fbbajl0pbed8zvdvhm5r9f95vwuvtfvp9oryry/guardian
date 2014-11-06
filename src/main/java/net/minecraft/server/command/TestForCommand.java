package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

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
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.testfor.usage");
        }

        Entity var3 = getEntity(var1, var2[0]);
        NbtCompound var4 = null;
        if (var2.length >= 2) {
            try {
                var4 = StringNbtReader.parse(method_10706(var2, 1));
            } catch (NbtException var6) {
                throw new CommandException("commands.testfor.tagError", var6.getMessage());
            }
        }

        if (var4 != null) {
            NbtCompound var5 = new NbtCompound();
            var3.writePlayerData(var5);
            if (!NbtHelper.matches(var4, var5, true)) {
                throw new CommandException("commands.testfor.failure", var3.getTranslationKey());
            }
        }

        run(var1, this, "commands.testfor.success", var3.getTranslationKey());
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

