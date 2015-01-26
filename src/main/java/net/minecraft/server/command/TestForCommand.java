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
    public String getUsage(CommandSource commandSource) {
        return "commands.testfor.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.testfor.usage");
        }

        Entity entity = parseEntity(commandSource, strings[0]);
        NbtCompound nbtCompound = null;
        if (strings.length >= 2) {
            try {
                nbtCompound = SnbtParser.parse(parseString(strings, 1));
            } catch (NbtException nbtException) {
                throw new CommandException("commands.testfor.tagError", nbtException.getMessage());
            }
        }

        if (nbtCompound != null) {
            NbtCompound nbtCompound2 = new NbtCompound();
            entity.writeNbtWithoutId(nbtCompound2);
            if (!NbtUtils.matches(nbtCompound, nbtCompound2, true)) {
                throw new CommandException("commands.testfor.failure", entity.getName());
            }
        }

        sendSuccess(commandSource, this, "commands.testfor.success", entity.getName());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}

