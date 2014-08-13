package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class EntityDataCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "entitydata";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.entitydata.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.entitydata.usage");
        }

        Entity var3 = parseEntity(var1, var2[0]);
        if (var3 instanceof PlayerEntity) {
            throw new CommandException("commands.entitydata.noPlayers", var3.getDisplayName());
        }

        NbtCompound var4 = new NbtCompound();
        var3.writeNbtIfNotMount(var4);
        NbtCompound var5 = (NbtCompound)var4.copy();

        NbtCompound var6;
        try {
            var6 = SnbtParser.parse(parseText(var1, var2, 1).getString());
        } catch (NbtException var8) {
            throw new CommandException("commands.entitydata.tagError", var8.getMessage());
        }

        var6.remove("UUIDMost");
        var6.remove("UUIDLeast");
        var4.merge(var6);
        if (var4.equals(var5)) {
            throw new CommandException("commands.entitydata.failed", var4.toString());
        }

        var3.readNbt(var4);
        sendSuccess(var1, this, "commands.entitydata.success", var4.toString());
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

