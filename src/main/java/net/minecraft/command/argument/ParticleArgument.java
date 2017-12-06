package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;

public class ParticleArgument implements ArgumentType<ParticleOptions> {
    public static final ParameterizedCommandExceptionType UNKNOWN_PARTICLE_EXCEPTION = new ParameterizedCommandExceptionType(
        "particle.notFound", "Unknown particle: ${value}", "value"
    );

    public static ParticleArgument particle() {
        return new ParticleArgument();
    }

    public static ParticleOptions getParticle(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, ParticleOptions.class);
    }

    public <S> ParticleOptions parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        return parseParticle(stringReader);
    }

    public static ParticleOptions parseParticle(StringReader stringReader) throws CommandSyntaxException {
        Identifier identifier = Identifier.parse(stringReader);
        ParticleType<?> particleType = ParticleType.BY_ID.get(identifier);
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
        return SuggestionProvider.suggestResource(ParticleType.BY_ID.m_64981899(), suggestionsBuilder);
    }
}

