package net.minecraft.server.command;

import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ReplaceItemCommand extends AbstractCommand {
    private static final Map<String, Integer> SLOTS_BY_ID = Maps.newHashMap();

    @Override
    public String getName() {
        return "replaceitem";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.replaceitem.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.replaceitem.usage");
        }

        boolean bl;
        if (strings[0].equals("entity")) {
            bl = false;
        } else {
            if (!strings[0].equals("block")) {
                throw new IncorrectUsageException("commands.replaceitem.usage");
            }

            bl = true;
        }

        int i;
        if (bl) {
            if (strings.length < 6) {
                throw new IncorrectUsageException("commands.replaceitem.block.usage");
            }

            i = 4;
        } else {
            if (strings.length < 4) {
                throw new IncorrectUsageException("commands.replaceitem.entity.usage");
            }

            i = 2;
        }

        String string = strings[i];
        int k = this.getSlot(strings[i++]);

        Item item;
        try {
            item = parseItem(commandSource, strings[i]);
        } catch (InvalidNumberException invalidNumberException) {
            if (Block.byKey(strings[i]) != Blocks.AIR) {
                throw invalidNumberException;
            }

            item = null;
        }

        int l = strings.length > ++i ? parseInt(strings[i++], 1, 64) : 1;
        int m = strings.length > i ? parseInt(strings[i++]) : 0;
        ItemStack itemStack = new ItemStack(item, l, m);
        if (strings.length > i) {
            String string2 = parseText(commandSource, strings, i).getString();

            try {
                itemStack.setNbt(SnbtParser.parse(string2));
            } catch (NbtException nbtException) {
                throw new CommandException("commands.replaceitem.tagError", nbtException.getMessage());
            }
        }

        if (itemStack.getItem() == null) {
            itemStack = null;
        }

        if (bl) {
            commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, 0);
            BlockPos blockPos = parseBlockPos(commandSource, strings, 1, false);
            World world = commandSource.getCommandSourceWorld();
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity == null || !(blockEntity instanceof Inventory)) {
                throw new CommandException("commands.replaceitem.noContainer", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            Inventory inventory = (Inventory)blockEntity;
            if (k >= 0 && k < inventory.getSize()) {
                inventory.setItem(k, itemStack);
            }
        } else {
            Entity entity = parseEntity(minecraftServer, commandSource, strings[1]);
            commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, 0);
            if (entity instanceof PlayerEntity) {
                ((PlayerEntity)entity).playerMenu.updateListeners();
            }

            if (!entity.replaceItem(k, itemStack)) {
                throw new CommandException("commands.replaceitem.failed", string, l, itemStack == null ? "Air" : itemStack.getDisplayName());
            }

            if (entity instanceof PlayerEntity) {
                ((PlayerEntity)entity).playerMenu.updateListeners();
            }
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, l);
        sendSuccess(commandSource, this, "commands.replaceitem.success", string, l, itemStack == null ? "Air" : itemStack.getDisplayName());
    }

    private int getSlot(String string) throws CommandException {
        if (!SLOTS_BY_ID.containsKey(string)) {
            throw new CommandException("commands.generic.parameter.invalid", string);
        } else {
            return SLOTS_BY_ID.get(string);
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "entity", "block");
        } else if (strings.length == 2 && strings[0].equals("entity")) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else if (strings.length >= 2 && strings.length <= 4 && strings[0].equals("block")) {
            return suggestCoordinate(strings, 1, blockPos);
        } else if ((strings.length != 3 || !strings[0].equals("entity")) && (strings.length != 5 || !strings[0].equals("block"))) {
            return (strings.length != 4 || !strings[0].equals("entity")) && (strings.length != 6 || !strings[0].equals("block"))
                ? Collections.emptyList()
                : suggestMatching(strings, Item.REGISTRY.keySet());
        } else {
            return suggestMatching(strings, SLOTS_BY_ID.keySet());
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return strings.length > 0 && strings[0].equals("entity") && i == 1;
    }

    static {
        for (int i = 0; i < 54; i++) {
            SLOTS_BY_ID.put("slot.container." + i, i);
        }

        for (int j = 0; j < 9; j++) {
            SLOTS_BY_ID.put("slot.hotbar." + j, j);
        }

        for (int k = 0; k < 27; k++) {
            SLOTS_BY_ID.put("slot.inventory." + k, 9 + k);
        }

        for (int l = 0; l < 27; l++) {
            SLOTS_BY_ID.put("slot.enderchest." + l, 200 + l);
        }

        for (int m = 0; m < 8; m++) {
            SLOTS_BY_ID.put("slot.villager." + m, 300 + m);
        }

        for (int n = 0; n < 15; n++) {
            SLOTS_BY_ID.put("slot.horse." + n, 500 + n);
        }

        SLOTS_BY_ID.put("slot.weapon", 98);
        SLOTS_BY_ID.put("slot.weapon.mainhand", 98);
        SLOTS_BY_ID.put("slot.weapon.offhand", 99);
        SLOTS_BY_ID.put("slot.armor.head", 100 + EquipmentSlot.HEAD.getId());
        SLOTS_BY_ID.put("slot.armor.chest", 100 + EquipmentSlot.CHEST.getId());
        SLOTS_BY_ID.put("slot.armor.legs", 100 + EquipmentSlot.LEGS.getId());
        SLOTS_BY_ID.put("slot.armor.feet", 100 + EquipmentSlot.FEET.getId());
        SLOTS_BY_ID.put("slot.horse.saddle", 400);
        SLOTS_BY_ID.put("slot.horse.armor", 401);
        SLOTS_BY_ID.put("slot.horse.chest", 499);
    }
}

