package net.minecraft.server.command;

import java.util.List;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.living.player.PlayerEntity;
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
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.enchant.usage");
        }

        PlayerEntity playerEntity = parsePlayer(commandSource, strings[0]);
        commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, 0);

        int i;
        try {
            i = parseInt(strings[1], 0);
        } catch (InvalidNumberException invalidNumberException) {
            Enchantment enchantment = Enchantment.byKey(strings[1]);
            if (enchantment == null) {
                throw invalidNumberException;
            }

            i = enchantment.id;
        }

        int j = 1;
        ItemStack itemStack = playerEntity.getItemInHand();
        if (itemStack == null) {
            throw new CommandException("commands.enchant.noItem");
        }

        Enchantment enchantment2 = Enchantment.byId(i);
        if (enchantment2 == null) {
            throw new InvalidNumberException("commands.enchant.notFound", i);
        }

        if (!enchantment2.canEnchant(itemStack)) {
            throw new CommandException("commands.enchant.cantEnchant");
        }

        if (strings.length >= 3) {
            j = parseInt(strings[2], enchantment2.getMinLevel(), enchantment2.getMaxLevel());
        }

        if (itemStack.hasNbt()) {
            NbtList nbtList = itemStack.getEnchantments();
            if (nbtList != null) {
                for (int k = 0; k < nbtList.size(); k++) {
                    int l = nbtList.getCompound(k).getShort("id");
                    if (Enchantment.byId(l) != null) {
                        Enchantment enchantment3 = Enchantment.byId(l);
                        if (!enchantment3.isCompatible(enchantment2)) {
                            throw new CommandException(
                                "commands.enchant.cantCombine", enchantment2.getName(j), enchantment3.getName(nbtList.getCompound(k).getShort("lvl"))
                            );
                        }
                    }
                }
            }
        }

        itemStack.addEnchantment(enchantment2, j);
        sendSuccess(commandSource, this, "commands.enchant.success");
        commandSource.addResult(CommandResults.Type.AFFECTED_ITEMS, 1);
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, this.getPlayerNames());
        } else {
            return strings.length == 2 ? suggestMatching(strings, Enchantment.getKeys()) : null;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

