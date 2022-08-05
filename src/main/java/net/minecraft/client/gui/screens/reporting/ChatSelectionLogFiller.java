package net.minecraft.client.gui.screens.reporting;

import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class ChatSelectionLogFiller<T extends LoggedChatMessage> {
    private static final int CONTEXT_FOLDED_SIZE = 4;
    private final ChatLog log;
    private final Predicate<T> canReport;
    private int nextMessageId;
    final Class<T> tClass;

    public ChatSelectionLogFiller(ChatLog log, Predicate<T> canReport, Class<T> tClass) {
        this.log = log;
        this.canReport = canReport;
        this.nextMessageId = log.newest();
        this.tClass = tClass;
    }

    public void fillNextPage(int maxVisibleEntries, ChatSelectionLogFiller.Output<T> output) {
        int i = 0;

        while (i < maxVisibleEntries) {
            ChatLogSegmenter.Results<T> results = this.nextSegment();
            if (results == null) {
                break;
            }

            if (results.type().foldable()) {
                i += this.addFoldedMessagesTo(results.messages(), output);
            } else {
                output.acceptMessages(results.messages());
                i += results.messages().size();
            }
        }
    }

    private int addFoldedMessagesTo(List<ChatLog.Entry<T>> entries, ChatSelectionLogFiller.Output<T> output) {
        int i = 8;
        if (entries.size() > 8) {
            int j = entries.size() - 8;
            output.acceptMessages(entries.subList(0, 4));
            output.acceptDivider(Component.translatable("gui.chatSelection.fold", j));
            output.acceptMessages(entries.subList(entries.size() - 4, entries.size()));
            return 9;
        } else {
            output.acceptMessages(entries);
            return entries.size();
        }
    }

    @Nullable
    private ChatLogSegmenter.Results<T> nextSegment() {
        ChatLogSegmenter<T> chatLogSegmenter = new ChatLogSegmenter<>(entry -> this.getMessageType(entry.event()));
        OptionalInt optionalInt = this.log
            .selectBefore(this.nextMessageId)
            .entries()
            .map(entry -> entry.tryCast(this.tClass))
            .filter(Objects::nonNull)
            .takeWhile(chatLogSegmenter::accept)
            .mapToInt(ChatLog.Entry::id)
            .reduce((i, j) -> j);
        if (optionalInt.isPresent()) {
            this.nextMessageId = this.log.before(optionalInt.getAsInt());
        }

        return chatLogSegmenter.build();
    }

    private ChatLogSegmenter.MessageType getMessageType(T loggedChatMessage) {
        return this.canReport.test(loggedChatMessage) ? ChatLogSegmenter.MessageType.REPORTABLE : ChatLogSegmenter.MessageType.CONTEXT;
    }

    @Environment(EnvType.CLIENT)
    public interface Output<T extends LoggedChatMessage> {
        default void acceptMessages(Iterable<ChatLog.Entry<T>> entries) {
            for (ChatLog.Entry<T> entry : entries) {
                this.acceptMessage(entry.id(), entry.event());
            }
        }

        void acceptMessage(int chatId, T loggedChatMessage);

        void acceptDivider(Component text);
    }
}

