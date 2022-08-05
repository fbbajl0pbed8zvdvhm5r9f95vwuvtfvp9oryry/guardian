package net.minecraft.client.multiplayer.chat;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Collection;
import java.util.Objects;
import java.util.Spliterators;
import java.util.PrimitiveIterator.OfInt;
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

    void push(LoggedChatEvent event);

    @Nullable
    LoggedChatEvent lookup(int id);

    @Nullable
    default ChatLog.Entry<LoggedChatEvent> lookupEntry(int id) {
        LoggedChatEvent loggedChatEvent = this.lookup(id);
        return loggedChatEvent != null ? new ChatLog.Entry<>(id, loggedChatEvent) : null;
    }

    default boolean contains(int id) {
        return this.lookup(id) != null;
    }

    int offset(int id, int offset);

    default int before(int id) {
        return this.offset(id, -1);
    }

    default int after(int id) {
        return this.offset(id, 1);
    }

    int newest();

    int oldest();

    default ChatLog.Selection selectAll() {
        return this.selectAfter(this.oldest());
    }

    default ChatLog.Selection selectAllDescending() {
        return this.selectBefore(this.newest());
    }

    default ChatLog.Selection selectAfter(int id) {
        return this.selectSequence(id, this::after);
    }

    default ChatLog.Selection selectBefore(int id) {
        return this.selectSequence(id, this::before);
    }

    default ChatLog.Selection selectBetween(int startId, int endId) {
        return this.contains(startId) && this.contains(endId) ? this.selectSequence(startId, j -> j == endId ? -1 : this.after(j)) : this.selectNone();
    }

    default ChatLog.Selection selectSequence(final int id, final IntUnaryOperator nextIdSelector) {
        return !this.contains(id) ? this.selectNone() : new ChatLog.Selection(this, new OfInt() {
            private int nextId = id;

            @Override
            public int nextInt() {
                int i = this.nextId;
                this.nextId = nextIdSelector.applyAsInt(i);
                return i;
            }

            @Override
            public boolean hasNext() {
                return this.nextId != -1;
            }
        });
    }

    private ChatLog.Selection selectNone() {
        return new ChatLog.Selection(this, IntList.of().iterator());
    }

    @Environment(EnvType.CLIENT)
    record Entry<T extends LoggedChatEvent>(int id, T event) {
        @Nullable
        public <U extends LoggedChatEvent> ChatLog.Entry<U> tryCast(Class<U> class_) {
            return class_.isInstance(this.event) ? new ChatLog.Entry<>(this.id, class_.cast(this.event)) : null;
        }
    }

    @Environment(EnvType.CLIENT)
    class Selection {
        private static final int CHARACTERISTICS = 1041;
        private final ChatLog log;
        private final OfInt ids;

        Selection(ChatLog log, OfInt ids) {
            this.log = log;
            this.ids = ids;
        }

        public IntStream ids() {
            return StreamSupport.intStream(Spliterators.spliteratorUnknownSize(this.ids, 1041), false);
        }

        public Stream<LoggedChatEvent> events() {
            return this.ids().mapToObj(this.log::lookup).filter(Objects::nonNull);
        }

        public Collection<GameProfile> reportableGameProfiles() {
            return this.events()
                .map(
                    loggedChatEvent -> loggedChatEvent instanceof LoggedChatMessage.Player player && player.canReport(player.profile().getId())
                        ? player.profile()
                        : null
                )
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        }

        public Stream<ChatLog.Entry<LoggedChatEvent>> entries() {
            return this.ids().mapToObj(this.log::lookupEntry).filter(Objects::nonNull);
        }
    }
}

