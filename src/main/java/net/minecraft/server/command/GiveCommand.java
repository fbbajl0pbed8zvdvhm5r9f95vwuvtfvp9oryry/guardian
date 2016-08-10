package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

public class GiveCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "give";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.give.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.give.usage");
        }

        PlayerEntity playerEntity = parsePlayer(minecraftServer, commandSource, strings[0]);
        Item item = parseItem(commandSource, strings[1]);
        int i = strings.length >= 3 ? parseInt(strings[2], 1, 64) : 1;
        int j = strings.length >= 4 ? parseInt(strings[3]) : 0;
        ItemStack itemStack = new ItemStack(item, i, j);
        if (strings.length >= 5) {
            String string = parseText(commandSource, strings, 4).getString();

            try {
                itemStack.setNbt(SnbtParser.parse(string));
            } catch (NbtException nbtException) {
                throw new CommandException("commands.give.tagError", nbtException.getMessage());
            }
        }

        boolean bl = playerEntity.inventory.addItem(itemStack);
        if (bl) {
            playerEntity.world
                .playSound(
                    null,
                    playerEntity.x,
                    playerEntity.y,
                    playerEntity.z,
                    SoundEvents.ENTITY_ITEM_PICKUP,
                    SoundCategory.PLAYERS,
                    0.2F,
                    ((playerEntity.getRandom().nextFloat() - playerEntity.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
                );
            playerEntity.playerMenu.updateListeners();
        }

        if (bl && itemStack.isEmpty()) {
            itemStack.setSize(1);
            commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, i);
            ItemEntity itemEntity2 = playerEntity.dropItem(itemStack, false);
            if (itemEntity2 != null) {
                itemEntity2.makeFakeItem();
            }
        } else {
            commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, i - itemStack.getSize());
            ItemEntity itemEntity = playerEntity.dropItem(itemStack, false);
            if (itemEntity != null) {
                itemEntity.setNoPickUpDelay();
                itemEntity.setOwner(playerEntity.getName());
            }
        }

        sendSuccess(commandSource, this, "commands.give.success", itemStack.getDisplayName(), i, playerEntity.getName());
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

