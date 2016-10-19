package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.enchant.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.enchant.usage");
        }

        LivingEntity livingEntity = parseEntity(minecraftServer, commandSource, strings[0], LivingEntity.class);
        commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, 0);

        Enchantment enchantment;
        try {
            enchantment = Enchantment.byId(parseInt(strings[1], 0));
        } catch (InvalidNumberException invalidNumberException) {
            enchantment = Enchantment.byKey(strings[1]);
        }

        if (enchantment == null) {
            throw new InvalidNumberException("commands.enchant.notFound", Enchantment.getId(enchantment));
        }

        int i = 1;
        ItemStack itemStack = livingEntity.getItemInMainHand();
        if (itemStack.isEmpty()) {
            throw new CommandException("commands.enchant.noItem");
        }

        if (!enchantment.canEnchant(itemStack)) {
            throw new CommandException("commands.enchant.cantEnchant");
        }

        if (strings.length >= 3) {
            i = parseInt(strings[2], enchantment.getMinLevel(), enchantment.getMaxLevel());
        }

        if (itemStack.hasNbt()) {
            NbtList nbtList = itemStack.getEnchantments();
            if (nbtList != null) {
                for (int j = 0; j < nbtList.size(); j++) {
                    int k = nbtList.getCompound(j).getShort("id");
                    if (Enchantment.byId(k) != null) {
                        Enchantment enchantment3 = Enchantment.byId(k);
                        if (!enchantment.isCompatible(enchantment3)) {
                            throw new CommandException(
                                "commands.enchant.cantCombine", enchantment.getName(i), enchantment3.getName(nbtList.getCompound(j).getShort("lvl"))
                            );
                        }
                    }
                }
            }
        }

        itemStack.addEnchantment(enchantment, i);
        sendSuccess(commandSource, this, "commands.enchant.success");
        commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, 1);
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else {
            return strings.length == 2 ? suggestMatching(strings, Enchantment.REGISTRY.keySet()) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

