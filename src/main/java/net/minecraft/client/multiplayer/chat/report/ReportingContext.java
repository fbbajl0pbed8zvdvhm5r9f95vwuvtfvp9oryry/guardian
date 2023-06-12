package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.minecraft.UserApiService;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.ChatReportScreen;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public final class ReportingContext {
    private static final int LOG_CAPACITY = 1024;
    private final AbuseReportSender sender;
    private final ReportEnvironment environment;
    private final ChatLog chatLog;
    @Nullable
    private ChatReportBuilder.ChatReport chatReportDraft;

    public ReportingContext(AbuseReportSender sender, ReportEnvironment enviroment, ChatLog chatLog) {
        this.sender = sender;
        this.environment = enviroment;
        this.chatLog = chatLog;
    }

    public static ReportingContext create(ReportEnvironment environment, UserApiService userApiService) {
        ChatLog chatLog = new ChatLog(1024);
        AbuseReportSender abuseReportSender = AbuseReportSender.create(environment, userApiService);
        return new ReportingContext(abuseReportSender, environment, chatLog);
    }

    public void draftReportHandled(Minecraft minecraft, @Nullable Screen screen, Runnable quitter, boolean quitToTitle) {
        if (this.chatReportDraft != null) {
            ChatReportBuilder.ChatReport chatReport = this.chatReportDraft.copy();
            minecraft.setScreen(
                new ConfirmScreen(
                    confirmed -> {
                        this.setChatReportDraft(null);
                        if (confirmed) {
                            minecraft.setScreen(new ChatReportScreen(screen, this, chatReport));
                        } else {
                            quitter.run();
                        }
                    },
                    Component.translatable(quitToTitle ? "gui.chatReport.draft.quittotitle.title" : "gui.chatReport.draft.title"),
                    Component.translatable(quitToTitle ? "gui.chatReport.draft.quittotitle.content" : "gui.chatReport.draft.content"),
                    Component.translatable("gui.chatReport.draft.edit"),
                    Component.translatable("gui.chatReport.draft.discard")
                )
            );
        } else {
            quitter.run();
        }
    }

    public AbuseReportSender sender() {
        return this.sender;
    }

    public ChatLog chatLog() {
        return this.chatLog;
    }

    public boolean matches(ReportEnvironment environment) {
        return Objects.equals(this.environment, environment);
    }

    public void setChatReportDraft(@Nullable ChatReportBuilder.ChatReport chatReportDraft) {
        this.chatReportDraft = chatReportDraft;
    }

    public boolean hasDraftReport() {
        return this.chatReportDraft != null;
    }

    public boolean hasDraftReportFor(UUID uuid) {
        return this.hasDraftReport() && this.chatReportDraft.isReportedPlayer(uuid);
    }
}

