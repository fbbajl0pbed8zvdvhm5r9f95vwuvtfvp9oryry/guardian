package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class EnchantCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "enchant";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.enchant.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.enchant.usage");
        }

        ServerPlayerEntity var3 = getPlayer(var1, var2[0]);
        var1.method_10786(class_2599.AFFECTED_ITEMS, 0);

        int var4;
        try {
            var4 = parseClampedInt(var2[1], 0);
        } catch (InvalidNumberException var12) {
            Enchantment var6 = Enchantment.getByName(var2[1]);
            if (var6 == null) {
                throw var12;
            }

            var4 = var6.id;
        }

        int var5 = 1;
        ItemStack var13 = var3.getMainHandStack();
        if (var13 == null) {
            throw new CommandException("commands.enchant.noItem");
        }

        Enchantment var7 = Enchantment.byRawId(var4);
        if (var7 == null) {
            throw new InvalidNumberException("commands.enchant.notFound", var4);
        }

        if (!var7.isAcceptableItem(var13)) {
            throw new CommandException("commands.enchant.cantEnchant");
        }

        if (var2.length >= 3) {
            var5 = parseClampedInt(var2[2], var7.getMinimumLevel(), var7.getMaximumLevel());
        }

        if (var13.hasNbt()) {
            NbtList var8 = var13.getEnchantments();
            if (var8 != null) {
                for (int var9 = 0; var9 < var8.size(); var9++) {
                    short var10 = var8.getCompound(var9).getShort("id");
                    if (Enchantment.byRawId(var10) != null) {
                        Enchantment var11 = Enchantment.byRawId(var10);
                        if (!var11.differs(var7)) {
                            throw new CommandException(
                                "commands.enchant.cantCombine", var7.getTranslatedName(var5), var11.getTranslatedName(var8.getCompound(var9).getShort("lvl"))
                            );
                        }
                    }
                }
            }
        }

        var13.addEnchantment(var7, var5);
        run(var1, this, "commands.enchant.success");
        var1.method_10786(class_2599.AFFECTED_ITEMS, 1);
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_4113());
        } else {
            return var2.length == 2 ? method_2894(var2, Enchantment.method_8447()) : null;
        }
    }

    protected String[] method_4113() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

