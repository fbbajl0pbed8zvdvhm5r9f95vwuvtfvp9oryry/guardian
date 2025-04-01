package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerUnlock;

public record UnlockPredicate(List<Holder<PlayerUnlock>> unlocked, List<Holder<PlayerUnlock>> locked) implements Predicate<ServerPlayer> {
    public static final Codec<UnlockPredicate> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                PlayerUnlock.CODEC.listOf().fieldOf("unlocked").forGetter(UnlockPredicate::unlocked),
                PlayerUnlock.CODEC.listOf().fieldOf("locked").forGetter(UnlockPredicate::locked)
            )
            .apply(instance, UnlockPredicate::new)
    );
    public static final UnlockPredicate ANY = UnlockPredicate.Builder.unlocks().build();

    public boolean test(ServerPlayer serverPlayer) {
        return this.unlocked.stream().anyMatch(holder -> !serverPlayer.isActive((Holder<PlayerUnlock>)holder))
            ? false
            : !this.locked.stream().anyMatch(serverPlayer::isActive);
    }

    public static class Builder {
        private final List<Holder<PlayerUnlock>> unlocked = new ArrayList<>();
        private final List<Holder<PlayerUnlock>> locked = new ArrayList<>();

        public static UnlockPredicate.Builder unlocks() {
            return new UnlockPredicate.Builder();
        }

        @SafeVarargs
        public final UnlockPredicate.Builder isUnlocked(Holder<PlayerUnlock>... holders) {
            this.unlocked.addAll(Arrays.asList(holders));
            return this;
        }

        public UnlockPredicate.Builder isLocked(Holder<PlayerUnlock> holder) {
            this.locked.add(holder);
            return this;
        }

        public UnlockPredicate build() {
            return new UnlockPredicate(List.copyOf(this.unlocked), List.copyOf(this.locked));
        }
    }
}

