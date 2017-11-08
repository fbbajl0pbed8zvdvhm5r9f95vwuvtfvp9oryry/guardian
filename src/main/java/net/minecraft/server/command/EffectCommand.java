package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.StatusEffectArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class EffectCommand {
    private static final SimpleCommandExceptionType COULD_NOT_GIVE_EXCEPTION = new SimpleCommandExceptionType(
        "commands.effect.give.failed", "Unable to apply this effect (target is either immune to effects, or has something stronger)"
    );
    private static final SimpleCommandExceptionType COULD_NOT_CLEAR_EVERYTHING_EXCEPTION = new SimpleCommandExceptionType(
        "commands.effect.clear.everything.failed", "Target has no effects to remove"
    );
    private static final SimpleCommandExceptionType COULD_NOT_CLEAR_SPECIFIC_EXCEPTION = new SimpleCommandExceptionType(
        "commands.effect.clear.specific.failed", "Target doesn't have the requested effect"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("effect")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("clear")
                        .then(
                            CommandManager.argument("targets", EntityArgument.entities())
                                .executes(commandContext -> clearAll(commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets")))
                                .then(
                                    CommandManager.argument("effect", StatusEffectArgument.effect())
                                        .executes(
                                            commandContext -> clear(
                                                commandContext.getSource(),
                                                EntityArgument.getEntities(commandContext, "targets"),
                                                IdentifierArgument.m_69164869(commandContext, "effect")
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("give")
                        .then(
                            CommandManager.argument("targets", EntityArgument.entities())
                                .then(
                                    CommandManager.argument("effect", StatusEffectArgument.effect())
                                        .executes(
                                            commandContext -> give(
                                                commandContext.getSource(),
                                                EntityArgument.getEntities(commandContext, "targets"),
                                                IdentifierArgument.m_69164869(commandContext, "effect"),
                                                30,
                                                0,
                                                true
                                            )
                                        )
                                        .then(
                                            CommandManager.argument("seconds", IntegerArgumentType.integer(1, 1000000))
                                                .executes(
                                                    commandContext -> give(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                        IdentifierArgument.m_69164869(commandContext, "effect"),
                                                        IntegerArgumentType.getInteger(commandContext, "seconds"),
                                                        0,
                                                        true
                                                    )
                                                )
                                                .then(
                                                    CommandManager.argument("amplifier", IntegerArgumentType.integer(0, 255))
                                                        .executes(
                                                            commandContext -> give(
                                                                commandContext.getSource(),
                                                                EntityArgument.getEntities(commandContext, "targets"),
                                                                IdentifierArgument.m_69164869(commandContext, "effect"),
                                                                IntegerArgumentType.getInteger(commandContext, "seconds"),
                                                                IntegerArgumentType.getInteger(commandContext, "amplifier"),
                                                                true
                                                            )
                                                        )
                                                        .then(
                                                            CommandManager.argument("hideParticles", BoolArgumentType.bool())
                                                                .executes(
                                                                    commandContext -> give(
                                                                        commandContext.getSource(),
                                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                                        IdentifierArgument.m_69164869(commandContext, "effect"),
                                                                        IntegerArgumentType.getInteger(commandContext, "seconds"),
                                                                        IntegerArgumentType.getInteger(commandContext, "amplifier"),
                                                                        !BoolArgumentType.getBool(commandContext, "hideParticles")
                                                                    )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int give(
        CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, StatusEffect statusEffect, @Nullable Integer integer, int i, boolean bl
    ) throws CommandSyntaxException {
        int j = 0;
        int k;
        if (integer != null) {
            if (statusEffect.isInstant()) {
                k = integer;
            } else {
                k = integer * 20;
            }
        } else if (statusEffect.isInstant()) {
            k = 1;
        } else {
            k = 600;
        }

        for (Entity entity : collection) {
            if (entity instanceof LivingEntity) {
                StatusEffectInstance statusEffectInstance = new StatusEffectInstance(statusEffect, k, i, false, bl);
                if (((LivingEntity)entity).addStatusEffect(statusEffectInstance)) {
                    j++;
                }
            }
        }

        if (j == 0) {
            throw COULD_NOT_GIVE_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.effect.give.success.single", statusEffect.getName(), collection.iterator().next().getDisplayName(), k / 20),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.effect.give.success.multiple", statusEffect.getName(), collection.size(), k / 20), true
            );
        }

        return j;
    }

    private static int clearAll(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection) throws CommandSyntaxException {
        int i = 0;

        for (Entity entity : collection) {
            if (entity instanceof LivingEntity && ((LivingEntity)entity).clearStatusEffects()) {
                i++;
            }
        }

        if (i == 0) {
            throw COULD_NOT_CLEAR_EVERYTHING_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.effect.clear.everything.success.single", collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.effect.clear.everything.success.multiple", collection.size()), true);
        }

        return i;
    }

    private static int clear(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, StatusEffect statusEffect) throws CommandSyntaxException {
        int i = 0;

        for (Entity entity : collection) {
            if (entity instanceof LivingEntity && ((LivingEntity)entity).removeStatusEffect(statusEffect)) {
                i++;
            }
        }

        if (i == 0) {
            throw COULD_NOT_CLEAR_SPECIFIC_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.effect.clear.specific.success.single", statusEffect.getName(), collection.iterator().next().getDisplayName()),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.effect.clear.specific.success.multiple", statusEffect.getName(), collection.size()), true
            );
        }

        return i;
    }
}

