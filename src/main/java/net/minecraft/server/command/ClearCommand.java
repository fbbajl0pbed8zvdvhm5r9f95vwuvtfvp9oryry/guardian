package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class ClearCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "clear";
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.clear.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        ServerPlayerEntity serverPlayerEntity = strings.length == 0 ? asPlayer(commandSource) : parsePlayer(minecraftServer, commandSource, strings[0]);
        Item item = strings.length >= 2 ? parseItem(commandSource, strings[1]) : null;
        int i = strings.length >= 3 ? parseInt(strings[2], -1) : -1;
        int j = strings.length >= 4 ? parseInt(strings[3], -1) : -1;
        NbtCompound nbtCompound = null;
        if (strings.length >= 5) {
            try {
                nbtCompound = SnbtParser.parse(parseString(strings, 4));
            } catch (NbtException nbtException) {
                throw new CommandException("commands.clear.tagError", nbtException.getMessage());
            }
        }

        if (strings.length >= 2 && item == null) {
            throw new CommandException("commands.clear.failure", serverPlayerEntity.getName());
        }

        int k = serverPlayerEntity.inventory.removeAll(item, i, j, nbtCompound);
        serverPlayerEntity.playerMenu.updateListeners();
        if (!serverPlayerEntity.abilities.creativeMode) {
            serverPlayerEntity.use();
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, k);
        if (k == 0) {
            throw new CommandException("commands.clear.failure", serverPlayerEntity.getName());
        }

        if (j == 0) {
            commandSource.sendMessage(new TranslatableText("commands.clear.testing", serverPlayerEntity.getName(), k));
        } else {
            sendSuccess(commandSource, this, "commands.clear.success", serverPlayerEntity.getName(), k);
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else {
            return strings.length == 2 ? suggestMatching(strings, Item.REGISTRY.keySet()) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

