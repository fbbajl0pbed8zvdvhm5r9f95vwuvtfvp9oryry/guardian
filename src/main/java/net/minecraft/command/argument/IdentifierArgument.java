package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.advancement.Advancement;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;

public class IdentifierArgument implements ArgumentType<Identifier> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012");
    public static final ParameterizedCommandExceptionType UNKNOWN_ID_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.id.unknown", "Unknown ID: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_ADVANCEMENT_EXCEPTION = new ParameterizedCommandExceptionType(
        "advancement.advancementNotFound", "Unknown advancement: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_RECIPE_EXCEPTION = new ParameterizedCommandExceptionType(
        "recipe.notFound", "Unknown recipe: ${value}", "value"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_ENTITY_EXCEPTION = new ParameterizedCommandExceptionType(
        "entity.notFound", "Unknown entity: ${value}", "value"
    );

    public static IdentifierArgument identifier() {
        return new IdentifierArgument();
    }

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
        Recipe recipe = commandContext.getSource().getServer().getCraftingManager().getRecipe(identifier);
        if (recipe == null) {
            throw UNKNOWN_RECIPE_EXCEPTION.create(identifier);
        } else {
            return recipe;
        }
    }

    public static Identifier getEntityType(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Identifier identifier = commandContext.getArgument(string, Identifier.class);
        EntityType<?> entityType = EntityType.REGISTRY.get(identifier);
        if (entityType != null && entityType.isSummonable()) {
            return identifier;
        } else {
            throw UNKNOWN_ENTITY_EXCEPTION.create(identifier);
        }
    }

    public static Identifier getId(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, Identifier.class);
    }

    public <S> Identifier parse(StringReader stringReader) throws CommandSyntaxException {
        return Identifier.parse(stringReader);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

