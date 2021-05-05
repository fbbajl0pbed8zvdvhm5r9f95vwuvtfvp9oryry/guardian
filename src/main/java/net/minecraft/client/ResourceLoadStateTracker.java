package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.server.packs.PackResources;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourceLoadStateTracker {
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable
    private ReloadState reloadState;
    private int reloadCount;

    public void startReload(ReloadReason reloadReason, List<PackResources> list) {
        ++this.reloadCount;
        if (this.reloadState != null && !this.reloadState.finished) {
            LOGGER.warn("Reload already ongoing, replacing");
        }

        this.reloadState = new ReloadState(reloadReason, (List)list.stream().map(PackResources::getName).collect(ImmutableList.toImmutableList()));
    }

    public void startRecovery(Throwable throwable) {
        if (this.reloadState == null) {
            LOGGER.warn("Trying to signal reload recovery, but nothing was started");
            this.reloadState = new ReloadState(ResourceLoadStateTracker.ReloadReason.UNKNOWN, ImmutableList.of());
        }

        this.reloadState.recoveryReloadInfo = new RecoveryInfo(throwable);
    }

    public void finishReload() {
        if (this.reloadState == null) {
            LOGGER.warn("Trying to finish reload, but nothing was started");
        } else {
            this.reloadState.finished = true;
        }

    }

    public void fillCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = crashReport.addCategory("Last reload");
        crashReportCategory.setDetail("Reload number", (Object)this.reloadCount);
        if (this.reloadState != null) {
            this.reloadState.fillCrashInfo(crashReportCategory);
        }

    }

    @Environment(EnvType.CLIENT)
    public static enum ReloadReason {
        INITIAL("initial"),
        MANUAL("manual"),
        UNKNOWN("unknown");

        private final String name;

        private ReloadReason(String string) {
            this.name = string;
        }
    }

    @Environment(EnvType.CLIENT)
    static class ReloadState {
        private final ReloadReason reloadReason;
        private final List<String> packs;
        @Nullable
        private RecoveryInfo recoveryReloadInfo;
        private boolean finished;

        private ReloadState(ReloadReason reloadReason, List<String> list) {
            this.reloadReason = reloadReason;
            this.packs = list;
        }

        public void fillCrashInfo(CrashReportCategory crashReportCategory) {
            crashReportCategory.setDetail("Reload reason", (Object)this.reloadReason.name);
            crashReportCategory.setDetail("Finished", (Object)(this.finished ? "Yes" : "No"));
            crashReportCategory.setDetail("Packs", () -> {
                return String.join(", ", this.packs);
            });
            if (this.recoveryReloadInfo != null) {
                this.recoveryReloadInfo.fillCrashInfo(crashReportCategory);
            }

        }
    }

    @Environment(EnvType.CLIENT)
    static class RecoveryInfo {
        private final Throwable error;

        private RecoveryInfo(Throwable throwable) {
            this.error = throwable;
        }

        public void fillCrashInfo(CrashReportCategory crashReportCategory) {
            crashReportCategory.setDetail("Recovery", (Object)"Yes");
            crashReportCategory.setDetail("Recovery reason", () -> {
                StringWriter stringWriter = new StringWriter();
                this.error.printStackTrace(new PrintWriter(stringWriter));
                return stringWriter.toString();
            });
        }
    }
}

