package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class EntitySummonArgument implements ArgumentType<Identifier> {
    private static final Collection<String> EXAMPLES = Arrays.asList("minecraft:pig", "cow");
    public static final DynamicCommandExceptionType UNKNOWN_ENTITY_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("entity.notFound", object)
    );

    public static EntitySummonArgument entity() {
        return new EntitySummonArgument();
    }

    public static Identifier getEntity(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return verifyCanSummon(commandContext.getArgument(string, Identifier.class));
    }

    private static final Identifier verifyCanSummon(Identifier identifier) throws CommandSyntaxException {
        EntityType<?> entityType = Registry.ENTITY_TYPE.getOrDefault(identifier);
        if (entityType != null && entityType.isSummonable()) {
            return identifier;
        } else {
            throw UNKNOWN_ENTITY_EXCEPTION.create(identifier);
        }
    }

    public Identifier parse(StringReader stringReader) throws CommandSyntaxException {
        return verifyCanSummon(Identifier.parse(stringReader));
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

