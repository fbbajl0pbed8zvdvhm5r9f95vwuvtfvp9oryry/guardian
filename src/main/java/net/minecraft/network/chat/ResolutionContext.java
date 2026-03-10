package net.minecraft.network.chat;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

public interface ResolutionContext {
    @Nullable CommandSourceStack source();

    @Nullable Entity defaultScoreboardEntity();

    default @Nullable ObjectInfo validate(final ObjectInfo description) {
        return description;
    }

    static ResolutionContext create(final CommandSourceStack source) {
        return new ResolutionContext() {
            @Override
            public CommandSourceStack source() {
                return source;
            }

            @Override
            public @Nullable Entity defaultScoreboardEntity() {
                return source.getEntity();
            }
        };
    }

    static ResolutionContext createWithEntityOverride(final CommandSourceStack source, final Entity entity) {
        return new ResolutionContext() {
            @Override
            public CommandSourceStack source() {
                return source;
            }

            @Override
            public Entity defaultScoreboardEntity() {
                return entity;
            }
        };
    }

    static ResolutionContext createWithoutEntity(final CommandSourceStack source) {
        return new ResolutionContext() {
            @Override
            public CommandSourceStack source() {
                return source;
            }

            @Override
            public @Nullable Entity defaultScoreboardEntity() {
                return null;
            }
        };
    }
}

