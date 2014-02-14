package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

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
    public String getUsage(CommandSource var1) {
        return "commands.give.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.give.usage");
        }

        ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
        Item var4 = parseItem(var1, var2[1]);
        int var5 = 1;
        int var6 = 0;
        if (var2.length >= 3) {
            var5 = parseInt(var2[2], 1, 64);
        }

        if (var2.length >= 4) {
            var6 = parseInt(var2[3]);
        }

        ItemStack var7 = new ItemStack(var4, var5, var6);
        if (var2.length >= 5) {
            String var8 = parseText(var1, var2, 4).getString();

            try {
                NbtElement var9 = SnbtParser.parse(var8);
                if (!(var9 instanceof NbtCompound)) {
                    sendSuccess(var1, this, "commands.give.tagError", "Not a valid tag");
                    return;
                }

                var7.setNbt((NbtCompound)var9);
            } catch (NbtException var10) {
                sendSuccess(var1, this, "commands.give.tagError", var10.getMessage());
                return;
            }
        }

        boolean var11 = var3.inventory.addItem(var7);
        if (var11) {
            var3.world.playSound(var3, "random.pop", 0.2F, ((var3.getRandom().nextFloat() - var3.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }

        if (var11 && var7.size <= 0) {
            var7.size = 1;
            ItemEntity var13 = var3.dropItem(var7, false);
            var13.makeFakeItem();
        } else {
            ItemEntity var12 = var3.dropItem(var7, false);
            var12.setNoPickUpDelay();
            var12.setOwner(var3.getName());
        }

        sendSuccess(var1, this, "commands.give.success", var7.getDisplayName(), var5, var3.getName());
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, this.getPlayerNames());
        } else {
            return var2.length == 2 ? suggestMatching(var2, Item.REGISTRY.keySet()) : null;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

