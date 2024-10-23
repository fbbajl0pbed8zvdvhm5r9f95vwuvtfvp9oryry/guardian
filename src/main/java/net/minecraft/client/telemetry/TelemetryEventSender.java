package net.minecraft.client.telemetry;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface TelemetryEventSender {
    TelemetryEventSender DISABLED = (telemetryEventType, consumer) -> {};

    default TelemetryEventSender decorate(Consumer<TelemetryPropertyMap.Builder> propertyAdder) {
        return (telemetryEventType, consumer2) -> this.send(telemetryEventType, builder -> {
            consumer2.accept(builder);
            propertyAdder.accept(builder);
        });
    }

    void send(TelemetryEventType eventType, Consumer<TelemetryPropertyMap.Builder> propertyAdder);
}

