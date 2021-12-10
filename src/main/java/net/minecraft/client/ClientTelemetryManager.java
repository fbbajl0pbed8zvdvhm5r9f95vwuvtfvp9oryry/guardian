package net.minecraft.client;

import com.mojang.authlib.minecraft.TelemetryEvent;
import com.mojang.authlib.minecraft.TelemetryPropertyContainer;
import com.mojang.authlib.minecraft.TelemetrySession;
import com.mojang.authlib.minecraft.UserApiService;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.WorldVersion;
import net.minecraft.util.TelemetryConstants;
import net.minecraft.world.level.GameType;

@Environment(EnvType.CLIENT)
public class ClientTelemetryManager {
    private static final AtomicInteger THREAD_COUNT = new AtomicInteger(1);
    private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task);
        thread.setName("Telemetry-Sender-#" + THREAD_COUNT.getAndIncrement());
        return thread;
    });
    private final Minecraft minecraft;
    private final TelemetrySession telemetrySession;
    private boolean worldLoadEventSent;
    @Nullable
    private ClientTelemetryManager.PlayerInfo playerInfo;
    @Nullable
    private String serverBrand;

    public ClientTelemetryManager(Minecraft minecraft, UserApiService service, Optional<String> userId, Optional<String> clientId, UUID deviceSessionId) {
        this.minecraft = minecraft;
        if (!SharedConstants.IS_RUNNING_IN_IDE) {
            this.telemetrySession = service.newTelemetrySession(EXECUTOR);
            TelemetryPropertyContainer telemetryPropertyContainer = this.telemetrySession.globalProperties();
            addOptionalProperty("UserId", userId, telemetryPropertyContainer);
            addOptionalProperty("ClientId", clientId, telemetryPropertyContainer);
            telemetryPropertyContainer.addProperty("deviceSessionId", deviceSessionId.toString());
            telemetryPropertyContainer.addProperty("WorldSessionId", UUID.randomUUID().toString());
            this.telemetrySession
                .eventSetupFunction(container -> container.addProperty("eventTimestampUtc", TelemetryConstants.TIMESTAMP_FORMATTER.format(Instant.now())));
        } else {
            this.telemetrySession = TelemetrySession.DISABLED;
        }
    }

    private static void addOptionalProperty(String id, Optional<String> valueOpt, TelemetryPropertyContainer container) {
        valueOpt.ifPresentOrElse(value -> container.addProperty(id, value), () -> container.addNullProperty(id));
    }

    public void onPlayerInfoReceived(GameType gameType, boolean hardcore) {
        this.playerInfo = new ClientTelemetryManager.PlayerInfo(gameType, hardcore);
        if (this.serverBrand != null) {
            this.sendWorldLoadEvent(this.playerInfo);
        }
    }

    public void onServerBrandReceived(String serverBrand) {
        this.serverBrand = serverBrand;
        if (this.playerInfo != null) {
            this.sendWorldLoadEvent(this.playerInfo);
        }
    }

    private void sendWorldLoadEvent(ClientTelemetryManager.PlayerInfo info) {
        if (!this.worldLoadEventSent) {
            this.worldLoadEventSent = true;
            if (this.telemetrySession.isEnabled()) {
                TelemetryEvent telemetryEvent = this.telemetrySession.createNewEvent("WorldLoaded");
                WorldVersion worldVersion = SharedConstants.getCurrentVersion();
                telemetryEvent.addProperty("build_display_name", worldVersion.getId());
                telemetryEvent.addProperty("clientModded", Minecraft.checkModStatus().shouldReportAsModified());
                if (this.serverBrand != null) {
                    telemetryEvent.addProperty("serverModded", !this.serverBrand.equals("vanilla"));
                } else {
                    telemetryEvent.addNullProperty("serverModded");
                }

                telemetryEvent.addProperty("server_type", this.getServerType());
                telemetryEvent.addProperty("BuildPlat", Util.getPlatform().telemetryName());
                telemetryEvent.addProperty("Plat", System.getProperty("os.name"));
                telemetryEvent.addProperty("javaVersion", System.getProperty("java.version"));
                telemetryEvent.addProperty("PlayerGameMode", info.getGameModeId());
                telemetryEvent.send();
            }
        }
    }

    private String getServerType() {
        if (this.minecraft.isConnectedToRealms()) {
            return "realm";
        } else {
            return this.minecraft.hasSingleplayerServer() ? "local" : "server";
        }
    }

    public void onDisconnect() {
        if (this.playerInfo != null) {
            this.sendWorldLoadEvent(this.playerInfo);
        }
    }

    @Environment(EnvType.CLIENT)
    record PlayerInfo(GameType gameType, boolean hardcore) {
        public int getGameModeId() {
            if (this.hardcore && this.gameType == GameType.SURVIVAL) {
                return 99;
            }

            return switch (this.gameType) {
                case SURVIVAL -> 0;
                case CREATIVE -> 1;
                case ADVENTURE -> 2;
                case SPECTATOR -> 6;
            };
        }
    }
}

