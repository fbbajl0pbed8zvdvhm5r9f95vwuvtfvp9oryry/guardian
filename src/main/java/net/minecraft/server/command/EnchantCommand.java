package net.minecraft.server.command;

import java.util.List;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class EnchantCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "enchant";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.enchant.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.enchant.usage");
        }

        ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
        var1.addResult(CommandResults__Type.AFFECTED_ITEMS, 0);

        int var4;
        try {
            var4 = parseInt(var2[1], 0);
        } catch (InvalidNumberException var12) {
            Enchantment var6 = Enchantment.byKey(var2[1]);
            if (var6 == null) {
                throw var12;
            }

            var4 = var6.id;
        }

        int var5 = 1;
        ItemStack var13 = var3.getItemInHand();
        if (var13 == null) {
            throw new CommandException("commands.enchant.noItem");
        }

        Enchantment var7 = Enchantment.byId(var4);
        if (var7 == null) {
            throw new InvalidNumberException("commands.enchant.notFound", var4);
        }

        if (!var7.canEnchant(var13)) {
            throw new CommandException("commands.enchant.cantEnchant");
        }

        if (var2.length >= 3) {
            var5 = parseInt(var2[2], var7.getMinLevel(), var7.getMaxLevel());
        }

        if (var13.hasNbt()) {
            NbtList var8 = var13.getEnchantments();
            if (var8 != null) {
                for (int var9 = 0; var9 < var8.size(); var9++) {
                    short var10 = var8.getCompound(var9).getShort("id");
                    if (Enchantment.byId(var10) != null) {
                        Enchantment var11 = Enchantment.byId(var10);
                        if (!var11.isCompatible(var7)) {
                            throw new CommandException(
                                "commands.enchant.cantCombine", var7.getName(var5), var11.getName(var8.getCompound(var9).getShort("lvl"))
                            );
                        }
                    }
                }
            }
        }

        var13.addEnchantment(var7, var5);
        sendSuccess(var1, this, "commands.enchant.success");
        var1.addResult(CommandResults__Type.AFFECTED_ITEMS, 1);
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, this.getPlayerNames());
        } else {
            return var2.length == 2 ? suggestMatching(var2, Enchantment.getKeys()) : null;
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

