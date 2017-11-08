package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import net.minecraft.advancement.Advancement;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.Entities;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.source.CommandSourceStack;

public class IdentifierArgument implements ArgumentType<Identifier> {
    public static final ParameterizedCommandExceptionType UNKNOWN_ID_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.id.unknown", "Unknown ID: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_ADVANCEMENT_EXCEPTION = new ParameterizedCommandExceptionType(
        "advancement.advancementNotFound", "Unknown advancement: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType f_73655243 = new ParameterizedCommandExceptionType(
        "effect.effectNotFound", "Unknown effect: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType f_24177055 = new ParameterizedCommandExceptionType(
        "enchant.notFound", "Unknown enchantment: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType f_68647912 = new ParameterizedCommandExceptionType(
        "function.notFound", "Unknown function: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_RECIPE_EXCEPTION = new ParameterizedCommandExceptionType(
        "recipe.notFound", "Unknown recipe: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_ENTITY_EXCEPTION = new ParameterizedCommandExceptionType(
        "entity.notFound", "Unknown entity: ${value}", "value"
    );

    public static Advancement getAdvancement(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Identifier identifier = commandContext.getArgument(string, Identifier.class);
        Advancement advancement = commandContext.getSource().getServer().getAdvancements().get(identifier);
        if (advancement == null) {
            throw UNKNOWN_ADVANCEMENT_EXCEPTION.create(identifier);
        } else {
            return advancement;
        }
    }

    public static Recipe getRecipe(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Identifier identifier = commandContext.getArgument(string, Identifier.class);
        Recipe recipe = CraftingManager.getRecipe(identifier);
        if (recipe == null) {
            throw UNKNOWN_RECIPE_EXCEPTION.create(identifier);
        } else {
            return recipe;
        }
    }

    public static Identifier getEntityType(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Identifier identifier = commandContext.getArgument(string, Identifier.class);
        if (!Entities.REGISTRY.containsKey(identifier)) {
            throw UNKNOWN_ENTITY_EXCEPTION.create(identifier);
        } else {
            return identifier;
        }
    }

    public static StatusEffect m_69164869(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Identifier identifier = commandContext.getArgument(string, Identifier.class);
        StatusEffect statusEffect = StatusEffect.REGISTRY.get(identifier);
        if (statusEffect == null) {
            throw f_73655243.create(identifier);
        } else {
            return statusEffect;
        }
    }

    public static CommandFunction m_44499310(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Identifier identifier = commandContext.getArgument(string, Identifier.class);
        CommandFunction commandFunction = commandContext.getSource().getServer().getFunctions().get(identifier);
        if (commandFunction == null) {
            throw f_68647912.create(identifier);
        } else {
            return commandFunction;
        }
    }

    public static Identifier getId(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, Identifier.class);
    }

    public <S> Identifier parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        return Identifier.parse(stringReader);
    }
}

