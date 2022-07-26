package net.minecraft.client.multiplayer.chat;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Collection;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.Spliterators;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ChatLog {
    int NO_MESSAGE = -1;

    void push(LoggedChatEvent var1);

    @Nullable
    LoggedChatEvent lookup(int var1);

    @Nullable
    default Entry<LoggedChatEvent> lookupEntry(int i) {
        LoggedChatEvent loggedChatEvent = this.lookup(i);
        return loggedChatEvent != null ? new Entry(i, loggedChatEvent) : null;
    }

    default boolean contains(int i) {
        return this.lookup(i) != null;
    }

    int offset(int var1, int var2);

    default int before(int i) {
        return this.offset(i, -1);
    }

    default int after(int i) {
        return this.offset(i, 1);
    }

    int newest();

    int oldest();

    default Selection selectAll() {
        return this.selectAfter(this.oldest());
    }

    default Selection selectAllDescending() {
        return this.selectBefore(this.newest());
    }

    default Selection selectAfter(int i) {
        return this.selectSequence(i, this::after);
    }

    default Selection selectBefore(int i) {
        return this.selectSequence(i, this::before);
    }

    default Selection selectBetween(int i, int j) {
        return this.contains(i) && this.contains(j) ? this.selectSequence(i, (jx) -> {
            return jx == j ? -1 : this.after(jx);
        }) : this.selectNone();
    }

    default Selection selectSequence(final int i, final IntUnaryOperator intUnaryOperator) {
        return !this.contains(i) ? this.selectNone() : new Selection(this, new PrimitiveIterator.OfInt() {
            private int nextId = i;

            public int nextInt() {
                int ix = this.nextId;
                this.nextId = intUnaryOperator.applyAsInt(ix);
                return ix;
            }

            public boolean hasNext() {
                return this.nextId != -1;
            }
        });
    }

    private Selection selectNone() {
        return new Selection(this, IntList.of().iterator());
    }

    @Environment(EnvType.CLIENT)
    public static record Entry<T extends LoggedChatEvent>(int id, T event) {
        public Entry(int i, T loggedChatEvent) {
            this.id = i;
            this.event = loggedChatEvent;
        }

        @Nullable
        public <U extends LoggedChatEvent> Entry<U> tryCast(Class<U> class_) {
            return class_.isInstance(this.event) ? new Entry(this.id, (LoggedChatEvent)class_.cast(this.event)) : null;
        }

        public int id() {
            return this.id;
        }

        public T event() {
            return this.event;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Selection {
        private static final int CHARACTERISTICS = 1041;
        private final ChatLog log;
        private final PrimitiveIterator.OfInt ids;

        Selection(ChatLog chatLog, PrimitiveIterator.OfInt ofInt) {
            this.log = chatLog;
            this.ids = ofInt;
        }

        public IntStream ids() {
            return StreamSupport.intStream(Spliterators.spliteratorUnknownSize(this.ids, 1041), false);
        }

        public Stream<LoggedChatEvent> events() {
            IntStream var10000 = this.ids();
            ChatLog var10001 = this.log;
            Objects.requireNonNull(var10001);
            return var10000.mapToObj(var10001::lookup).filter(Objects::nonNull);
        }

        public Collection<GameProfile> reportableGameProfiles() {
            return this.events().map((loggedChatEvent) -> {
                if (loggedChatEvent instanceof LoggedChatMessage.Player player) {
                    if (player.canReport(player.profile().getId())) {
                        return player.profile();
                    }
                }

                return null;
            }).filter(Objects::nonNull).distinct().toList();
        }

        public Stream<Entry<LoggedChatEvent>> entries() {
            IntStream var10000 = this.ids();
            ChatLog var10001 = this.log;
            Objects.requireNonNull(var10001);
            return var10000.mapToObj(var10001::lookupEntry).filter(Objects::nonNull);
        }
    }
}

