package net.minecraft.server.command;

import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

public class ClearCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "clear";
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.clear.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = var2.length == 0 ? asPlayer(var1) : parsePlayer(var1, var2[0]);
        Item var4 = var2.length >= 2 ? parseItem(var1, var2[1]) : null;
        int var5 = var2.length >= 3 ? parseInt(var2[2], -1) : -1;
        int var6 = var2.length >= 4 ? parseInt(var2[3], -1) : -1;
        NbtCompound var7 = null;
        if (var2.length >= 5) {
            try {
                NbtElement var8 = SnbtParser.parse(parseString(var2, 4));
                if (!(var8 instanceof NbtCompound)) {
                    throw new CommandException("commands.clear.tagError", "Not a valid tag");
                }

                var7 = (NbtCompound)var8;
            } catch (NbtException var9) {
                throw new CommandException("commands.clear.tagError", var9.getMessage());
            }
        }

        if (var2.length >= 2 && var4 == null) {
            throw new CommandException("commands.clear.failure", var3.getName());
        }

        int var10 = var3.inventory.removeAll(var4, var5, var6, var7);
        var3.playerMenu.updateListeners();
        if (!var3.abilities.creativeMode) {
            var3.use();
        }

        if (var10 == 0) {
            throw new CommandException("commands.clear.failure", var3.getName());
        }

        if (var6 == 0) {
            var1.sendMessage(new TranslatableText("commands.clear.testing", var3.getName(), var10));
        } else {
            sendSuccess(var1, this, "commands.clear.success", var3.getName(), var10);
        }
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

