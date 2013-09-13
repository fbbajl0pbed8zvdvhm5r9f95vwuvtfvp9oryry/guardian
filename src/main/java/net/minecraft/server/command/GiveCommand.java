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
import net.minecraft.server.command.exception.InvalidNumberException;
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
        Item var4 = Item.byKey(var2[1]);
        int var5 = 1;
        int var6 = 0;
        if (var4 == null) {
            throw new InvalidNumberException("commands.give.notFound", var2[1]);
        }

        if (var2.length >= 3) {
            var5 = parseInt(var1, var2[2], 1, 64);
        }

        if (var2.length >= 4) {
            var6 = parseInt(var1, var2[3]);
        }

        ItemStack var7 = new ItemStack(var4, var5, var6);
        if (var2.length >= 5) {
            String var8 = parseText(var1, var2, 4).getString();

            try {
                NbtElement var9 = SnbtParser.parse(var8);
                if (!(var9 instanceof NbtCompound)) {
                    sendSuccess(var1, "commands.give.tagError", "Not a valid tag");
                    return;
                }

                NbtCompound var10 = (NbtCompound)var9;
                if (var10.getName() == null || "".equals(var10.getName())) {
                    var10.setName("tag");
                }

                var7.setNbt(var10);
            } catch (NbtException var11) {
                sendSuccess(var1, "commands.give.tagError", var11.getMessage());
                return;
            }
        }

        ItemEntity var12 = var3.dropItem(var7);
        var12.pickUpDelay = 0;
        var12.setOwner(var3.getName());
        sendSuccess(var1, "commands.give.success", var7.getDisplayName(), var5, var3.getName());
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

