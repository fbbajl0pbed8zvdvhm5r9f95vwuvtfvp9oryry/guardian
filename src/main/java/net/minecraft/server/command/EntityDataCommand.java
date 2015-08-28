package net.minecraft.server.command;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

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
    public String getUsage(CommandSource commandSource) {
        return "commands.entitydata.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.entitydata.usage");
        }

        Entity entity = parseEntity(minecraftServer, commandSource, strings[0]);
        if (entity instanceof PlayerEntity) {
            throw new CommandException("commands.entitydata.noPlayers", entity.getDisplayName());
        }

        NbtCompound nbtCompound = getEntityNbt(entity);
        NbtCompound nbtCompound2 = (NbtCompound)nbtCompound.copy();

        NbtCompound nbtCompound3;
        try {
            nbtCompound3 = SnbtParser.parse(parseText(commandSource, strings, 1).getString());
        } catch (NbtException nbtException) {
            throw new CommandException("commands.entitydata.tagError", nbtException.getMessage());
        }

        UUID uUID = entity.getUuid();
        nbtCompound.merge(nbtCompound3);
        entity.setUuid(uUID);
        if (nbtCompound.equals(nbtCompound2)) {
            throw new CommandException("commands.entitydata.failed", nbtCompound.toString());
        }

        entity.readNbt(nbtCompound);
        sendSuccess(commandSource, this, "commands.entitydata.success", nbtCompound.toString());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

