package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class ParticleArgument implements ArgumentType<ParticleOptions> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "particle with options");
    public static final DynamicCommandExceptionType UNKNOWN_PARTICLE_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("particle.notFound", object)
    );

    public static ParticleArgument particle() {
        return new ParticleArgument();
    }

    public static ParticleOptions getParticle(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, ParticleOptions.class);
    }

    public ParticleOptions parse(StringReader stringReader) throws CommandSyntaxException {
        return parseParticle(stringReader);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static ParticleOptions parseParticle(StringReader stringReader) throws CommandSyntaxException {
        Identifier identifier = Identifier.parse(stringReader);
        ParticleType<?> particleType = Registry.PARTICLE_TYPE.getOrDefault(identifier);
        if (particleType == null) {
            throw UNKNOWN_PARTICLE_EXCEPTION.create(identifier);
        } else {
            return parseParticle(stringReader, (ParticleType<ParticleOptions>)particleType);
        }
    }

    private static <T extends ParticleOptions> T parseParticle(StringReader stringReader, ParticleType<T> particleType) throws CommandSyntaxException {
        return particleType.getDeserializer().fromCommand(particleType, stringReader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(Registry.PARTICLE_TYPE.keySet(), suggestionsBuilder);
    }
}

