package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MobEffectArgument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class EffectCommands {
    private static final SimpleCommandExceptionType ERROR_GIVE_FAILED = new SimpleCommandExceptionType(new TranslatableComponent("commands.effect.give.failed", new Object[0]));
    private static final SimpleCommandExceptionType ERROR_CLEAR_EVERYTHING_FAILED = new SimpleCommandExceptionType(new TranslatableComponent("commands.effect.clear.everything.failed", new Object[0]));
    private static final SimpleCommandExceptionType ERROR_CLEAR_SPECIFIC_FAILED = new SimpleCommandExceptionType(new TranslatableComponent("commands.effect.clear.specific.failed", new Object[0]));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("effect").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(((LiteralArgumentBuilder)Commands.literal("clear").executes((commandContext) -> {
            return clearEffects((CommandSourceStack)commandContext.getSource(), ImmutableList.of(((CommandSourceStack)commandContext.getSource()).getEntityOrException()));
        })).then(((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.entities()).executes((commandContext) -> {
            return clearEffects((CommandSourceStack)commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"));
        })).then(Commands.argument("effect", MobEffectArgument.effect()).executes((commandContext) -> {
            return clearEffect((CommandSourceStack)commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), MobEffectArgument.getEffect(commandContext, "effect"));
        }))))).then(Commands.literal("give").then(Commands.argument("targets", EntityArgument.entities()).then(((RequiredArgumentBuilder)Commands.argument("effect", MobEffectArgument.effect()).executes((commandContext) -> {
            return giveEffect((CommandSourceStack)commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), MobEffectArgument.getEffect(commandContext, "effect"), (Integer)null, 0, true);
        })).then(((RequiredArgumentBuilder)Commands.argument("seconds", IntegerArgumentType.integer(1, 1000000)).executes((commandContext) -> {
            return giveEffect((CommandSourceStack)commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), MobEffectArgument.getEffect(commandContext, "effect"), IntegerArgumentType.getInteger(commandContext, "seconds"), 0, true);
        })).then(((RequiredArgumentBuilder)Commands.argument("amplifier", IntegerArgumentType.integer(0, 255)).executes((commandContext) -> {
            return giveEffect((CommandSourceStack)commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), MobEffectArgument.getEffect(commandContext, "effect"), IntegerArgumentType.getInteger(commandContext, "seconds"), IntegerArgumentType.getInteger(commandContext, "amplifier"), true);
        })).then(Commands.argument("hideParticles", BoolArgumentType.bool()).executes((commandContext) -> {
            return giveEffect((CommandSourceStack)commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), MobEffectArgument.getEffect(commandContext, "effect"), IntegerArgumentType.getInteger(commandContext, "seconds"), IntegerArgumentType.getInteger(commandContext, "amplifier"), !BoolArgumentType.getBool(commandContext, "hideParticles"));
        }))))))));
    }

    private static int giveEffect(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, MobEffect mobEffect, @Nullable Integer integer, int i, boolean bl) throws CommandSyntaxException {
        int j = 0;
        int n;
        if (integer != null) {
            if (mobEffect.isInstantenous()) {
                n = integer;
            } else {
                n = integer * 20;
            }
        } else if (mobEffect.isInstantenous()) {
            n = 1;
        } else {
            n = 600;
        }

        Iterator var8 = collection.iterator();

        while(var8.hasNext()) {
            Entity entity = (Entity)var8.next();
            if (entity instanceof LivingEntity) {
                MobEffectInstance mobEffectInstance = new MobEffectInstance(mobEffect, n, i, false, bl);
                if (((LivingEntity)entity).addEffect(mobEffectInstance)) {
                    ++j;
                }
            }
        }

        if (j == 0) {
            throw ERROR_GIVE_FAILED.create();
        } else {
            if (collection.size() == 1) {
                commandSourceStack.sendSuccess(new TranslatableComponent("commands.effect.give.success.single", new Object[]{mobEffect.getDisplayName(), ((Entity)collection.iterator().next()).getDisplayName(), n / 20}), true);
            } else {
                commandSourceStack.sendSuccess(new TranslatableComponent("commands.effect.give.success.multiple", new Object[]{mobEffect.getDisplayName(), collection.size(), n / 20}), true);
            }

            return j;
        }
    }

    private static int clearEffects(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection) throws CommandSyntaxException {
        int i = 0;
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            Entity entity = (Entity)var3.next();
            if (entity instanceof LivingEntity && ((LivingEntity)entity).removeAllEffects()) {
                ++i;
            }
        }

        if (i == 0) {
            throw ERROR_CLEAR_EVERYTHING_FAILED.create();
        } else {
            if (collection.size() == 1) {
                commandSourceStack.sendSuccess(new TranslatableComponent("commands.effect.clear.everything.success.single", new Object[]{((Entity)collection.iterator().next()).getDisplayName()}), true);
            } else {
                commandSourceStack.sendSuccess(new TranslatableComponent("commands.effect.clear.everything.success.multiple", new Object[]{collection.size()}), true);
            }

            return i;
        }
    }

    private static int clearEffect(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, MobEffect mobEffect) throws CommandSyntaxException {
        int i = 0;
        Iterator var4 = collection.iterator();

        while(var4.hasNext()) {
            Entity entity = (Entity)var4.next();
            if (entity instanceof LivingEntity && ((LivingEntity)entity).removeEffect(mobEffect)) {
                ++i;
            }
        }

        if (i == 0) {
            throw ERROR_CLEAR_SPECIFIC_FAILED.create();
        } else {
            if (collection.size() == 1) {
                commandSourceStack.sendSuccess(new TranslatableComponent("commands.effect.clear.specific.success.single", new Object[]{mobEffect.getDisplayName(), ((Entity)collection.iterator().next()).getDisplayName()}), true);
            } else {
                commandSourceStack.sendSuccess(new TranslatableComponent("commands.effect.clear.specific.success.multiple", new Object[]{mobEffect.getDisplayName(), collection.size()}), true);
            }

            return i;
        }
    }
}

