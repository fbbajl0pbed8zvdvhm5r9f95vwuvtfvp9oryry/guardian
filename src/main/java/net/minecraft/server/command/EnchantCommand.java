package net.minecraft.server.command;

import java.util.List;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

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
        return var1.sendMessage("commands.enchant.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.enchant.usage");
        }

        ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
        int var4 = parseInt(var1, var2[1], 0, Enchantment.BY_ID.length - 1);
        int var5 = 1;
        ItemStack var6 = var3.getItemInHand();
        if (var6 == null) {
            sendSuccess(var1, "commands.enchant.noItem");
        } else {
            Enchantment var7 = Enchantment.BY_ID[var4];
            if (var7 == null) {
                throw new InvalidNumberException("commands.enchant.notFound", var4);
            }

            if (!var7.canEnchant(var6)) {
                sendSuccess(var1, "commands.enchant.cantEnchant");
            } else {
                if (var2.length >= 3) {
                    var5 = parseInt(var1, var2[2], var7.getMinLevel(), var7.getMaxLevel());
                }

                if (var6.hasNbt()) {
                    NbtList var8 = var6.getEnchantments();
                    if (var8 != null) {
                        for (int var9 = 0; var9 < var8.size(); var9++) {
                            short var10 = ((NbtCompound)var8.get(var9)).getShort("id");
                            if (Enchantment.BY_ID[var10] != null) {
                                Enchantment var11 = Enchantment.BY_ID[var10];
                                if (!var11.isCompatible(var7)) {
                                    sendSuccess(
                                        var1, "commands.enchant.cantCombine", var7.getName(var5), var11.getName(((NbtCompound)var8.get(var9)).getShort("lvl"))
                                    );
                                    return;
                                }
                            }
                        }
                    }
                }

                var6.addEnchantment(var7, var5);
                sendSuccess(var1, "commands.enchant.success");
            }
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, this.getPlayerNames()) : null;
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

