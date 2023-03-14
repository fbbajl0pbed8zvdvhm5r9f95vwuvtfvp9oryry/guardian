package net.minecraft.client.multiplayer.chat.report;

import com.google.common.collect.Lists;
import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.minecraft.report.ReportChatMessage;
import com.mojang.authlib.minecraft.report.ReportEvidence;
import com.mojang.authlib.minecraft.report.ReportedEntity;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Optionull;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageLink;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class ChatReportBuilder {
    private final ChatReportBuilder.ChatReport report;
    private final AbuseReportLimits limits;

    public ChatReportBuilder(ChatReportBuilder.ChatReport report, AbuseReportLimits limits) {
        this.report = report;
        this.limits = limits;
    }

    public ChatReportBuilder(UUID reportedProfileId, AbuseReportLimits limits) {
        this.report = new ChatReportBuilder.ChatReport(UUID.randomUUID(), Instant.now(), reportedProfileId);
        this.limits = limits;
    }

    public ChatReportBuilder.ChatReport report() {
        return this.report;
    }

    public UUID reportedProfileId() {
        return this.report.reportedProfileId;
    }

    public IntSet reportedMessages() {
        return this.report.reportedMessages;
    }

    public String comments() {
        return this.report.comments;
    }

    public void setComments(String comments) {
        this.report.comments = comments;
    }

    @Nullable
    public ReportReason reason() {
        return this.report.reason;
    }

    public void setReason(ReportReason reason) {
        this.report.reason = reason;
    }

    public void toggleReported(int id) {
        this.report.toggleReported(id, this.limits);
    }

    public boolean isReported(int id) {
        return this.report.reportedMessages.contains(id);
    }

    public boolean hasContent() {
        return StringUtils.isNotEmpty(this.comments()) || !this.reportedMessages().isEmpty() || this.reason() != null;
    }

    @Nullable
    public ChatReportBuilder.CannotBuildReason checkBuildable() {
        if (this.report.reportedMessages.isEmpty()) {
            return ChatReportBuilder.CannotBuildReason.NO_REPORTED_MESSAGES;
        } else if (this.report.reportedMessages.size() > this.limits.maxReportedMessageCount()) {
            return ChatReportBuilder.CannotBuildReason.TOO_MANY_MESSAGES;
        } else if (this.report.reason == null) {
            return ChatReportBuilder.CannotBuildReason.NO_REASON;
        } else {
            return this.report.comments.length() > this.limits.maxOpinionCommentsLength() ? ChatReportBuilder.CannotBuildReason.COMMENTS_TOO_LONG : null;
        }
    }

    public Either<ChatReportBuilder.Result, ChatReportBuilder.CannotBuildReason> build(ReportingContext context) {
        ChatReportBuilder.CannotBuildReason cannotBuildReason = this.checkBuildable();
        if (cannotBuildReason != null) {
            return Either.right(cannotBuildReason);
        }

        String string = Objects.requireNonNull(this.report.reason).backendName();
        ReportEvidence reportEvidence = this.buildEvidence(context.chatLog());
        ReportedEntity reportedEntity = new ReportedEntity(this.report.reportedProfileId);
        AbuseReport abuseReport = new AbuseReport(this.report.comments, string, reportEvidence, reportedEntity, this.report.createdAt);
        return Either.left(new ChatReportBuilder.Result(this.report.reportId, abuseReport));
    }

    private ReportEvidence buildEvidence(ChatLog chatLog) {
        List<ReportChatMessage> list = new ArrayList<>();
        ChatReportContextBuilder chatReportContextBuilder = new ChatReportContextBuilder(this.limits.leadingContextMessageCount());
        chatReportContextBuilder.collectAllContext(
            chatLog, this.report.reportedMessages, (eventIndex, player) -> list.add(this.buildReportedChatMessage(player, this.isReported(eventIndex)))
        );
        return new ReportEvidence(Lists.reverse(list));
    }

    private ReportChatMessage buildReportedChatMessage(LoggedChatMessage.Player player, boolean messageReported) {
        SignedMessageLink signedMessageLink = player.message().link();
        SignedMessageBody signedMessageBody = player.message().signedBody();
        List<ByteBuffer> list = signedMessageBody.lastSeen().entries().stream().map(MessageSignature::asByteBuffer).toList();
        ByteBuffer byteBuffer = Optionull.map(player.message().signature(), MessageSignature::asByteBuffer);
        return new ReportChatMessage(
            signedMessageLink.index(),
            signedMessageLink.sender(),
            signedMessageLink.sessionId(),
            signedMessageBody.timeStamp(),
            signedMessageBody.salt(),
            list,
            signedMessageBody.content(),
            byteBuffer,
            messageReported
        );
    }

    public ChatReportBuilder copy() {
        return new ChatReportBuilder(this.report.copy(), this.limits);
    }

    @Environment(EnvType.CLIENT)
    public record CannotBuildReason(Component message) {
        public static final ChatReportBuilder.CannotBuildReason NO_REASON = new ChatReportBuilder.CannotBuildReason(
            Component.translatable("gui.chatReport.send.no_reason")
        );
        public static final ChatReportBuilder.CannotBuildReason NO_REPORTED_MESSAGES = new ChatReportBuilder.CannotBuildReason(
            Component.translatable("gui.chatReport.send.no_reported_messages")
        );
        public static final ChatReportBuilder.CannotBuildReason TOO_MANY_MESSAGES = new ChatReportBuilder.CannotBuildReason(
            Component.translatable("gui.chatReport.send.too_many_messages")
        );
        public static final ChatReportBuilder.CannotBuildReason COMMENTS_TOO_LONG = new ChatReportBuilder.CannotBuildReason(
            Component.translatable("gui.chatReport.send.comments_too_long")
        );
    }

    @Environment(EnvType.CLIENT)
    public class ChatReport {
        final UUID reportId;
        final Instant createdAt;
        final UUID reportedProfileId;
        final IntSet reportedMessages = new IntOpenHashSet();
        String comments = "";
        @Nullable
        ReportReason reason;

        ChatReport(UUID reportId, Instant createdAt, UUID reportedProfileId) {
            this.reportId = reportId;
            this.createdAt = createdAt;
            this.reportedProfileId = reportedProfileId;
        }

        public void toggleReported(int chatId, AbuseReportLimits reportLimits) {
            if (this.reportedMessages.contains(chatId)) {
                this.reportedMessages.remove(chatId);
            } else if (this.reportedMessages.size() < reportLimits.maxReportedMessageCount()) {
                this.reportedMessages.add(chatId);
            }
        }

        public ChatReportBuilder.ChatReport copy() {
            ChatReportBuilder.ChatReport chatReport = ChatReportBuilder.this.new ChatReport(this.reportId, this.createdAt, this.reportedProfileId);
            chatReport.reportedMessages.addAll(this.reportedMessages);
            chatReport.comments = this.comments;
            chatReport.reason = this.reason;
            return chatReport;
        }

        public boolean isReportedPlayer(UUID uuid) {
            return uuid.equals(this.reportedProfileId);
        }
    }

    @Environment(EnvType.CLIENT)
    public record Result(UUID id, AbuseReport report) {
    }
}

