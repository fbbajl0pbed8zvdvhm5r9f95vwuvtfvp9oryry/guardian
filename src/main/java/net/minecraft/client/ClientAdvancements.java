package net.minecraft.client;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.Advancements;
import net.minecraft.network.packet.s2c.play.UpdateAdvancementsS2CPacket;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientAdvancements {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Advancements advancements = new Advancements();
    private final Map<Advancement, AdvancementProgress> progress = Maps.newHashMap();
    private ClientAdvancements.Listener listener;

    public void update(UpdateAdvancementsS2CPacket updateAdvancementsS2CPacket) {
        if (updateAdvancementsS2CPacket.shouldReset()) {
            this.advancements.clear();
            this.progress.clear();
        }

        this.advancements.remove(updateAdvancementsS2CPacket.getRemoved());
        this.advancements.add(updateAdvancementsS2CPacket.getAdded());

        for (Entry<Identifier, AdvancementProgress> entry : updateAdvancementsS2CPacket.getProgress().entrySet()) {
            Advancement advancement = this.advancements.get(entry.getKey());
            if (advancement != null) {
                this.progress.put(advancement, entry.getValue());
                if (this.listener != null) {
                    this.listener.onUpdateAdvancementProgress(advancement, entry.getValue());
                }
            } else {
                LOGGER.warn("Server informed client about progress for unknown advancement " + entry.getKey());
            }
        }
    }

    public void setListener(@Nullable ClientAdvancements.Listener listener) {
        this.listener = listener;
        this.advancements.setListener(listener);
        if (listener != null) {
            for (Entry<Advancement, AdvancementProgress> entry : this.progress.entrySet()) {
                listener.onUpdateAdvancementProgress(entry.getKey(), entry.getValue());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Listener extends Advancements.Listener {
        void onUpdateAdvancementProgress(Advancement advancement, AdvancementProgress advancementProgress);
    }
}

