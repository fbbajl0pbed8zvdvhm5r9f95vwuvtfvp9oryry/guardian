package net.minecraft.util.worldupdate;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;

public class UpgradeStatusTranslator {
    private final Map<DataFixTypes, UpgradeStatusTranslator.Messages> messages = Util.make(
        new EnumMap<>(DataFixTypes.class),
        map -> {
            map.put(
                DataFixTypes.CHUNK,
                new UpgradeStatusTranslator.Messages(
                    Component.translatable("optimizeWorld.stage.upgrading.chunks"), Component.translatable("optimizeWorld.stage.finished.chunks")
                )
            );
            map.put(
                DataFixTypes.ENTITY_CHUNK,
                new UpgradeStatusTranslator.Messages(
                    Component.translatable("optimizeWorld.stage.upgrading.entities"), Component.translatable("optimizeWorld.stage.finished.entities")
                )
            );
            map.put(
                DataFixTypes.POI_CHUNK,
                new UpgradeStatusTranslator.Messages(
                    Component.translatable("optimizeWorld.stage.upgrading.poi"), Component.translatable("optimizeWorld.stage.finished.poi")
                )
            );
        }
    );

    public Component translate(final UpgradeProgress upgradeProgress) {
        UpgradeProgress.Status status = upgradeProgress.getStatus();
        if (status == UpgradeProgress.Status.FAILED) {
            return Component.translatable("optimizeWorld.stage.failed");
        }

        if (status == UpgradeProgress.Status.COUNTING) {
            return Component.translatable("optimizeWorld.stage.counting");
        }

        DataFixTypes dataFixType = upgradeProgress.getDataFixType();
        if (dataFixType == null) {
            return Component.translatable("optimizeWorld.stage.counting");
        }

        UpgradeStatusTranslator.Messages typeMessages = this.messages.get(dataFixType);
        return typeMessages == null ? Component.translatable("optimizeWorld.stage.upgrading") : typeMessages.forStatus(status);
    }

    public record Messages(Component upgrading, Component finished) {
        public Component forStatus(final UpgradeProgress.Status status) {
            return switch (status) {
                case UPGRADING -> this.upgrading;
                case FINISHED -> this.finished;
                default -> throw new IllegalStateException("Invalid Status received: " + status);
            };
        }
    }
}

