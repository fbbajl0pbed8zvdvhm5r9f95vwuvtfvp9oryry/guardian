package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;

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
        return var1.translate("commands.enchant.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.enchant.usage");
        }

        ServerPlayerEntity var3 = getPlayer(var1, var2[0]);
        int var4 = getClampedInt(var1, var2[1], 0, Enchantment.ALL_ENCHANTMENTS.length - 1);
        int var5 = 1;
        ItemStack var6 = var3.getMainHandStack();
        if (var6 == null) {
            method_2890(var1, "commands.enchant.noItem");
        } else {
            Enchantment var7 = Enchantment.ALL_ENCHANTMENTS[var4];
            if (var7 == null) {
                throw new InvalidNumberException("commands.enchant.notFound", var4);
            }

            if (!var7.isAcceptableItem(var6)) {
                method_2890(var1, "commands.enchant.cantEnchant");
            } else {
                if (var2.length >= 3) {
                    var5 = getClampedInt(var1, var2[2], var7.getMinimumLevel(), var7.getMaximumLevel());
                }

                if (var6.hasNbt()) {
                    NbtList var8 = var6.getEnchantments();
                    if (var8 != null) {
                        for (int var9 = 0; var9 < var8.size(); var9++) {
                            short var10 = ((NbtCompound)var8.getItem(var9)).getShort("id");
                            if (Enchantment.ALL_ENCHANTMENTS[var10] != null) {
                                Enchantment var11 = Enchantment.ALL_ENCHANTMENTS[var10];
                                if (!var11.differs(var7)) {
                                    method_2890(
                                        var1,
                                        "commands.enchant.cantCombine",
                                        var7.getTranslatedName(var5),
                                        var11.getTranslatedName(((NbtCompound)var8.getItem(var9)).getShort("lvl"))
                                    );
                                    return;
                                }
                            }
                        }
                    }
                }

                var6.addEnchantment(var7, var5);
                method_2890(var1, "commands.enchant.success");
            }
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, this.method_4113()) : null;
    }

    protected String[] method_4113() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

