package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ParticleEffectArgumentType implements ArgumentType<ParticleEffect> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "particle{foo:bar}");
    public static final DynamicCommandExceptionType UNKNOWN_PARTICLE_EXCEPTION = new DynamicCommandExceptionType(
        id -> Text.stringifiedTranslatable("particle.notFound", id)
    );
    public static final DynamicCommandExceptionType INVALID_OPTIONS_EXCEPTION = new DynamicCommandExceptionType(
        error -> Text.stringifiedTranslatable("particle.invalidOptions", error)
    );
    private final RegistryWrapper.WrapperLookup registries;
    private static final StringNbtReader<Object> field_57832 = StringNbtReader.method_68662(JavaOps.INSTANCE);

    public ParticleEffectArgumentType(CommandRegistryAccess registryAccess) {
        this.registries = registryAccess;
    }

    public static ParticleEffectArgumentType particleEffect(CommandRegistryAccess registryAccess) {
        return new ParticleEffectArgumentType(registryAccess);
    }

    public static ParticleEffect getParticle(CommandContext<ServerCommandSource> context, String name) {
        return context.getArgument(name, ParticleEffect.class);
    }

    public ParticleEffect parse(StringReader stringReader) throws CommandSyntaxException {
        return readParameters(stringReader, this.registries);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static ParticleEffect readParameters(StringReader reader, RegistryWrapper.WrapperLookup registries) throws CommandSyntaxException {
        ParticleType<?> particleType = getType(reader, registries.getOrThrow(RegistryKeys.PARTICLE_TYPE));
        return readParameters(JavaOps.INSTANCE, field_57832, reader, (ParticleType<ParticleEffect>)particleType, registries);
    }

    private static ParticleType<?> getType(StringReader reader, RegistryWrapper<ParticleType<?>> registryWrapper) throws CommandSyntaxException {
        Identifier identifier = Identifier.fromCommandInput(reader);
        RegistryKey<ParticleType<?>> registryKey = RegistryKey.of(RegistryKeys.PARTICLE_TYPE, identifier);
        return registryWrapper.getOptional(registryKey).orElseThrow(() -> UNKNOWN_PARTICLE_EXCEPTION.createWithContext(reader, identifier)).value();
    }

    private static <T extends ParticleEffect, O> T readParameters(
        DynamicOps<O> dynamicOps,
        StringNbtReader<O> stringNbtReader,
        StringReader stringReader,
        ParticleType<T> particleType,
        RegistryWrapper.WrapperLookup wrapperLookup
    ) throws CommandSyntaxException {
        RegistryOps<O> registryOps = wrapperLookup.getOps(dynamicOps);
        O object;
        if (stringReader.canRead() && stringReader.peek() == '{') {
            object = stringNbtReader.readAsArgument(stringReader);
        } else {
            object = registryOps.emptyMap();
        }

        return particleType.getCodec().codec().parse(registryOps, object).getOrThrow(INVALID_OPTIONS_EXCEPTION::create);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        RegistryWrapper.Impl<ParticleType<?>> impl = this.registries.getOrThrow(RegistryKeys.PARTICLE_TYPE);
        return CommandSource.suggestIdentifiers(impl.streamKeys().map(RegistryKey::getValue), builder);
    }
}

