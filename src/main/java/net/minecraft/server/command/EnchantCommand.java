package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.argument.EnchantmentArgument;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class EnchantCommand {
    private static final DynamicCommandExceptionType NO_LIVING_ENTITY_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.enchant.failed.entity", object)
    );
    private static final DynamicCommandExceptionType NO_ITEM_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.enchant.failed.itemless", object)
    );
    private static final DynamicCommandExceptionType INCOMPATIBLE_ITEM_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.enchant.failed.incompatible", object)
    );
    private static final Dynamic2CommandExceptionType LEVEL_TOO_HIGH_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.enchant.failed.level", object, object2)
    );
    private static final SimpleCommandExceptionType NOTHING_HAPPENED_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.enchant.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("enchant")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.entities())
                        .then(
                            CommandManager.argument("enchantment", EnchantmentArgument.enchantment())
                                .executes(
                                    commandContext -> enchant(
                                        commandContext.getSource(),
                                        EntityArgument.getEntities(commandContext, "targets"),
                                        EnchantmentArgument.getEnchantment(commandContext, "enchantment"),
                                        1
                                    )
                                )
                                .then(
                                    CommandManager.argument("level", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> enchant(
                                                commandContext.getSource(),
                                                EntityArgument.getEntities(commandContext, "targets"),
                                                EnchantmentArgument.getEnchantment(commandContext, "enchantment"),
                                                IntegerArgumentType.getInteger(commandContext, "level")
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int enchant(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, Enchantment enchantment, int i) throws CommandSyntaxException {
        if (i > enchantment.getMaxLevel()) {
            throw LEVEL_TOO_HIGH_EXCEPTION.create(i, enchantment.getMaxLevel());
        }

        int j = 0;

        for (Entity entity : collection) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)entity;
                ItemStack itemStack = livingEntity.getItemInMainHand();
                if (!itemStack.isEmpty()) {
                    if (enchantment.canEnchant(itemStack)
                        && EnchantmentHelper.areCompatible(EnchantmentHelper.getEnchantments(itemStack).keySet(), enchantment)) {
                        itemStack.addEnchantment(enchantment, i);
                        j++;
                    } else if (collection.size() == 1) {
                        throw INCOMPATIBLE_ITEM_EXCEPTION.create(itemStack.getItem().getName(itemStack).getString());
                    }
                } else if (collection.size() == 1) {
                    throw NO_ITEM_EXCEPTION.create(livingEntity.getName().getString());
                }
            } else if (collection.size() == 1) {
                throw NO_LIVING_ENTITY_EXCEPTION.create(entity.getName().getString());
            }
        }

        if (j == 0) {
            throw NOTHING_HAPPENED_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.enchant.success.single", enchantment.getName(i), collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.enchant.success.multiple", enchantment.getName(i), collection.size()), true);
        }

        return j;
    }
}

