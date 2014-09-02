package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class GiveCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "give";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.give.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.give.usage");
        }

        ServerPlayerEntity var3 = getPlayer(var1, var2[0]);
        Item var4 = getItem(var1, var2[1]);
        int var5 = var2.length >= 3 ? parseClampedInt(var2[2], 1, 64) : 1;
        int var6 = var2.length >= 4 ? parseInt(var2[3]) : 0;
        ItemStack var7 = new ItemStack(var4, var5, var6);
        if (var2.length >= 5) {
            String var8 = method_4635(var1, var2, 4).asUnformattedString();

            try {
                var7.setNbt(StringNbtReader.parse(var8));
            } catch (NbtException var10) {
                throw new CommandException("commands.give.tagError", var10.getMessage());
            }
        }

        boolean var11 = var3.inventory.insertStack(var7);
        if (var11) {
            var3.world.playSound(var3, "random.pop", 0.2F, ((var3.getRandom().nextFloat() - var3.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
            var3.playerScreenHandler.sendContentUpdates();
        }

        if (var11 && var7.count <= 0) {
            var7.count = 1;
            var1.method_10786(class_2599.AFFECTED_ITEMS, var5);
            ItemEntity var12 = var3.dropItem(var7, false);
            if (var12 != null) {
                var12.setDespawnImmediately();
            }
        } else {
            var1.method_10786(class_2599.AFFECTED_ITEMS, var5 - var7.count);
            ItemEntity var9 = var3.dropItem(var7, false);
            if (var9 != null) {
                var9.resetPickupDelay();
                var9.setOwner(var3.getTranslationKey());
            }
        }

        run(var1, this, "commands.give.success", var7.toHoverableText(), var5, var3.getTranslationKey());
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_3786());
        } else {
            return var2.length == 2 ? method_10708(var2, Item.REGISTRY.keySet()) : null;
        }
    }

    protected String[] method_3786() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

