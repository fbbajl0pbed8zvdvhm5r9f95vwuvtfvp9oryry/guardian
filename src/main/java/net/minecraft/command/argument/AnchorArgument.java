package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Vec3d;

public class AnchorArgument implements ArgumentType<AnchorArgument.Anchor> {
    private static final Collection<String> EXAMPLES = Arrays.asList("eyes", "feet");
    private static final DynamicCommandExceptionType INVALID_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.anchor.invalid", object)
    );

    public static AnchorArgument.Anchor getAnchor(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, AnchorArgument.Anchor.class);
    }

    public static AnchorArgument anchor() {
        return new AnchorArgument();
    }

    public AnchorArgument.Anchor parse(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        String string = stringReader.readUnquotedString();
        AnchorArgument.Anchor anchor = AnchorArgument.Anchor.byName(string);
        if (anchor == null) {
            stringReader.setCursor(i);
            throw INVALID_EXCEPTION.createWithContext(stringReader, string);
        } else {
            return anchor;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestMatching(AnchorArgument.Anchor.BY_NAME.keySet(), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public enum Anchor {
        FEET("feet", (vec3d, entity) -> vec3d),
        EYES("eyes", (vec3d, entity) -> new Vec3d(vec3d.x, vec3d.y + entity.getEyeHeight(), vec3d.z));

        private static final Map<String, AnchorArgument.Anchor> BY_NAME = Utils.make(Maps.newHashMap(), hashMap -> {
            for (AnchorArgument.Anchor anchor : values()) {
                hashMap.put(anchor.name, anchor);
            }
        });
        private final String name;
        private final BiFunction<Vec3d, Entity, Vec3d> transform;

        Anchor(String string, BiFunction<Vec3d, Entity, Vec3d> biFunction) {
            this.name = string;
            this.transform = biFunction;
        }

        @Nullable
        public static AnchorArgument.Anchor byName(String string) {
            return BY_NAME.get(string);
        }

        public Vec3d apply(Entity entity) {
            return this.transform.apply(new Vec3d(entity.x, entity.y, entity.z), entity);
        }

        public Vec3d apply(CommandSourceStack commandSourceStack) {
            Entity entity = commandSourceStack.getEntity();
            return entity == null ? commandSourceStack.getPos() : this.transform.apply(commandSourceStack.getPos(), entity);
        }
    }
}

