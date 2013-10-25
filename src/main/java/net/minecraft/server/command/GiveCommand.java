package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;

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
        int var5 = 1;
        int var6 = 0;
        if (var2.length >= 3) {
            var5 = getClampedInt(var1, var2[2], 1, 64);
        }

        if (var2.length >= 4) {
            var6 = getInt(var1, var2[3]);
        }

        ItemStack var7 = new ItemStack(var4, var5, var6);
        if (var2.length >= 5) {
            String var8 = method_4635(var1, var2, 4).asUnformattedString();

            try {
                NbtElement var9 = StringNbtReader.method_7377(var8);
                if (!(var9 instanceof NbtCompound)) {
                    method_2890(var1, "commands.give.tagError", "Not a valid tag");
                    return;
                }

                var7.setNbt((NbtCompound)var9);
            } catch (NbtException var10) {
                method_2890(var1, "commands.give.tagError", var10.getMessage());
                return;
            }
        }

        ItemEntity var11 = var3.dropItem(var7, false);
        var11.pickupDelay = 0;
        var11.setOwner(var3.getTranslationKey());
        method_2890(var1, "commands.give.success", var7.toHoverableText(), var5, var3.getTranslationKey());
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_3786());
        } else {
            return var2.length == 2 ? method_2893(var2, Item.REGISTRY.keySet()) : null;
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

