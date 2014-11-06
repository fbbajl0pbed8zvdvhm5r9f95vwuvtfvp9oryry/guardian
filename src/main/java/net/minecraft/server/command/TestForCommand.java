package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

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
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.testfor.usage");
        }

        Entity var3 = parseEntity(var1, var2[0]);
        NbtCompound var4 = null;
        if (var2.length >= 2) {
            try {
                var4 = SnbtParser.parse(parseString(var2, 1));
            } catch (NbtException var6) {
                throw new CommandException("commands.testfor.tagError", var6.getMessage());
            }
        }

        if (var4 != null) {
            NbtCompound var5 = new NbtCompound();
            var3.writeNbtWithoutId(var5);
            if (!NbtUtils.matches(var4, var5, true)) {
                throw new CommandException("commands.testfor.failure", var3.getName());
            }
        }

        sendSuccess(var1, this, "commands.testfor.success", var3.getName());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}

