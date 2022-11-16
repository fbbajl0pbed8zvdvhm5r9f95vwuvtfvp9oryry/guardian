package net.minecraft.client.telemetry.events;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.TelemetryPropertyMap;
import net.minecraft.world.level.GameType;

@Environment(EnvType.CLIENT)
public class WorldLoadEvent implements TelemetryEventProducer {
    private final WorldLoadEventCallbacks callbacks;
    private boolean eventSent;
    @Nullable
    private TelemetryProperty.GameMode gameMode = null;
    @Nullable
    private String serverBrand;

    public WorldLoadEvent(WorldLoadEventCallbacks worldLoadEventCallbacks) {
        this.callbacks = worldLoadEventCallbacks;
    }

    public void addProperties(TelemetryPropertyMap.Builder builder) {
        if (this.serverBrand != null) {
            builder.put(TelemetryProperty.SERVER_MODDED, !this.serverBrand.equals("vanilla"));
        }

        builder.put(TelemetryProperty.SERVER_TYPE, this.getServerType());
    }

    private TelemetryProperty.ServerType getServerType() {
        if (Minecraft.getInstance().isConnectedToRealms()) {
            return TelemetryProperty.ServerType.REALM;
        } else {
            return Minecraft.getInstance().hasSingleplayerServer() ? TelemetryProperty.ServerType.LOCAL : TelemetryProperty.ServerType.OTHER;
        }
    }

    public void send(TelemetryEventSender telemetryEventSender) {
        if (!this.eventSent && this.gameMode != null) {
            this.eventSent = true;
            this.callbacks.onWorldLoadSent();
            telemetryEventSender.send(TelemetryEventType.WORLD_LOADED, (builder) -> {
                builder.put(TelemetryProperty.GAME_MODE, this.gameMode);
            });
        }
    }

    public void setGameMode(GameType gameType, boolean bl) {
        TelemetryProperty.GameMode var10001;
        switch (gameType) {
            case SURVIVAL:
                var10001 = bl ? TelemetryProperty.GameMode.HARDCORE : TelemetryProperty.GameMode.SURVIVAL;
                break;
            case CREATIVE:
                var10001 = TelemetryProperty.GameMode.CREATIVE;
                break;
            case ADVENTURE:
                var10001 = TelemetryProperty.GameMode.ADVENTURE;
                break;
            case SPECTATOR:
                var10001 = TelemetryProperty.GameMode.SPECTATOR;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        this.gameMode = var10001;
    }

    public void setServerBrand(String string) {
        this.serverBrand = string;
    }

    @Nullable
    public String getServerBrand() {
        return this.serverBrand;
    }

    @Environment(EnvType.CLIENT)
    public interface WorldLoadEventCallbacks {
        void onWorldLoadSent();
    }
}

