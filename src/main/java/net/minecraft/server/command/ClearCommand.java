package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class ClearCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "clear";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.clear.usage";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = var2.length == 0 ? getAsPlayer(var1) : getPlayer(var1, var2[0]);
        Item var4 = var2.length >= 2 ? getItem(var1, var2[1]) : null;
        int var5 = var2.length >= 3 ? parseClampedInt(var2[2], -1) : -1;
        int var6 = var2.length >= 4 ? parseClampedInt(var2[3], -1) : -1;
        NbtCompound var7 = null;
        if (var2.length >= 5) {
            try {
                var7 = StringNbtReader.parse(method_10706(var2, 4));
            } catch (NbtException var9) {
                throw new CommandException("commands.clear.tagError", var9.getMessage());
            }
        }

        if (var2.length >= 2 && var4 == null) {
            throw new CommandException("commands.clear.failure", var3.getTranslationKey());
        }

        int var8 = var3.inventory.method_11232(var4, var5, var6, var7);
        var3.playerScreenHandler.sendContentUpdates();
        if (!var3.abilities.creativeMode) {
            var3.method_2158();
        }

        var1.method_10786(class_2599.AFFECTED_ITEMS, var8);
        if (var8 == 0) {
            throw new CommandException("commands.clear.failure", var3.getTranslationKey());
        }

        if (var6 == 0) {
            var1.sendMessage(new TranslatableText("commands.clear.testing", var3.getTranslationKey(), var8));
        } else {
            run(var1, this, "commands.clear.success", var3.getTranslationKey(), var8);
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_4402());
        } else {
            return var2.length == 2 ? method_10708(var2, Item.REGISTRY.keySet()) : null;
        }
    }

    protected String[] method_4402() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

