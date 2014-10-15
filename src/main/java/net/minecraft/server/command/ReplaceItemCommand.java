package net.minecraft.server.command;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2599;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ReplaceItemCommand extends AbstractCommand {
    private static final Map field_10417 = Maps.newHashMap();

    @Override
    public String getCommandName() {
        return "replaceitem";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.replaceitem.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.replaceitem.usage");
        }

        boolean var3;
        if (var2[0].equals("entity")) {
            var3 = false;
        } else {
            if (!var2[0].equals("block")) {
                throw new IncorrectUsageException("commands.replaceitem.usage");
            }

            var3 = true;
        }

        int var4;
        if (var3) {
            if (var2.length < 6) {
                throw new IncorrectUsageException("commands.replaceitem.block.usage");
            }

            var4 = 4;
        } else {
            if (var2.length < 4) {
                throw new IncorrectUsageException("commands.replaceitem.entity.usage");
            }

            var4 = 2;
        }

        int var5 = this.method_9549(var2[var4++]);

        Item var6;
        try {
            var6 = getItem(var1, var2[var4]);
        } catch (InvalidNumberException var15) {
            if (Block.get(var2[var4]) != Blocks.AIR) {
                throw var15;
            }

            var6 = null;
        }

        int var7 = var2.length > ++var4 ? parseClampedInt(var2[var4++], 1, 64) : 1;
        int var8 = var2.length > var4 ? parseInt(var2[var4++]) : 0;
        ItemStack var9 = new ItemStack(var6, var7, var8);
        if (var2.length > var4) {
            String var10 = method_4635(var1, var2, var4).asUnformattedString();

            try {
                var9.setNbt(StringNbtReader.parse(var10));
            } catch (NbtException var14) {
                throw new CommandException("commands.replaceitem.tagError", var14.getMessage());
            }
        }

        if (var9.getItem() == null) {
            var9 = null;
        }

        if (var3) {
            var1.method_10786(class_2599.AFFECTED_ITEMS, 0);
            BlockPos var18 = getBlockPos(var1, var2, 1, false);
            World var11 = var1.getWorld();
            BlockEntity var12 = var11.getBlockEntity(var18);
            if (var12 == null || !(var12 instanceof Inventory)) {
                throw new CommandException("commands.replaceitem.noContainer", var18.getX(), var18.getY(), var18.getZ());
            }

            Inventory var13 = (Inventory)var12;
            if (var5 >= 0 && var5 < var13.getInvSize()) {
                var13.setInvStack(var5, var9);
            }
        } else {
            Entity var19 = getEntity(var1, var2[1]);
            var1.method_10786(class_2599.AFFECTED_ITEMS, 0);
            if (var19 instanceof PlayerEntity) {
                ((PlayerEntity)var19).playerScreenHandler.sendContentUpdates();
            }

            if (!var19.equip(var5, var9)) {
                throw new CommandException("commands.replaceitem.failed", var5, var7, var9 == null ? "Air" : var9.toHoverableText());
            }

            if (var19 instanceof PlayerEntity) {
                ((PlayerEntity)var19).playerScreenHandler.sendContentUpdates();
            }
        }

        var1.method_10786(class_2599.AFFECTED_ITEMS, var7);
        run(var1, this, "commands.replaceitem.success", var5, var7, var9 == null ? "Air" : var9.toHoverableText());
    }

    private int method_9549(String var1) {
        if (!field_10417.containsKey(var1)) {
            throw new CommandException("commands.generic.parameter.invalid", var1);
        } else {
            return (Integer)field_10417.get(var1);
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, "entity", "block");
        } else if (var2.length == 2 && var2[0].equals("entity")) {
            return method_2894(var2, this.method_9548());
        } else if (var2.length >= 2 && var2.length <= 4 && var2[0].equals("block")) {
            return method_10707(var2, 1, var3);
        } else if ((var2.length != 3 || !var2[0].equals("entity")) && (var2.length != 5 || !var2[0].equals("block"))) {
            return (var2.length != 4 || !var2[0].equals("entity")) && (var2.length != 6 || !var2[0].equals("block"))
                ? null
                : method_10708(var2, Item.REGISTRY.keySet());
        } else {
            return method_10708(var2, field_10417.keySet());
        }
    }

    protected String[] method_9548() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var1.length > 0 && var1[0].equals("entity") && var2 == 1;
    }

    static {
        for (int var0 = 0; var0 < 54; var0++) {
            field_10417.put("slot.container." + var0, var0);
        }

        for (int var1 = 0; var1 < 9; var1++) {
            field_10417.put("slot.hotbar." + var1, var1);
        }

        for (int var2 = 0; var2 < 27; var2++) {
            field_10417.put("slot.inventory." + var2, 9 + var2);
        }

        for (int var3 = 0; var3 < 27; var3++) {
            field_10417.put("slot.enderchest." + var3, 200 + var3);
        }

        for (int var4 = 0; var4 < 8; var4++) {
            field_10417.put("slot.villager." + var4, 300 + var4);
        }

        for (int var5 = 0; var5 < 15; var5++) {
            field_10417.put("slot.horse." + var5, 500 + var5);
        }

        field_10417.put("slot.weapon", 99);
        field_10417.put("slot.armor.head", 103);
        field_10417.put("slot.armor.chest", 102);
        field_10417.put("slot.armor.legs", 101);
        field_10417.put("slot.armor.feet", 100);
        field_10417.put("slot.horse.saddle", 400);
        field_10417.put("slot.horse.armor", 401);
        field_10417.put("slot.horse.chest", 499);
    }
}

