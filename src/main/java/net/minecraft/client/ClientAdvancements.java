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
import net.minecraft.client.gui.toast.AdvancementToast;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.SeenAdvancementsC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateAdvancementsS2CPacket;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientAdvancements {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final Advancements advancements = new Advancements();
    private final Map<Advancement, AdvancementProgress> progress = Maps.newHashMap();
    @Nullable
    private ClientAdvancements.Listener listener;
    @Nullable
    private Advancement selectedTab;

    public ClientAdvancements(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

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
                AdvancementProgress advancementProgress = entry.getValue();
                advancementProgress.set(advancement.getCriteria(), advancement.getRequirements());
                this.progress.put(advancement, advancementProgress);
                if (this.listener != null) {
                    this.listener.onUpdateAdvancementProgress(advancement, advancementProgress);
                }

                if (!updateAdvancementsS2CPacket.shouldReset()
                    && advancementProgress.isComplete()
                    && advancement.getInfo() != null
                    && advancement.getInfo().showInToast()) {
                    this.minecraft.getToasts().add(new AdvancementToast(advancement));
                }
            } else {
                LOGGER.warn("Server informed client about progress for unknown advancement {}", entry.getKey());
            }
        }
    }

    public Advancements getAdvancements() {
        return this.advancements;
    }

    public void setSelectedTab(@Nullable Advancement advancement, boolean bl) {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.minecraft.getNetworkHandler();
        if (clientPlayNetworkHandler != null && advancement != null && bl) {
            clientPlayNetworkHandler.sendPacket(SeenAdvancementsC2SPacket.openedTab(advancement));
        }

        if (this.selectedTab != advancement) {
            this.selectedTab = advancement;
            if (this.listener != null) {
                this.listener.onSelectedTabChanged(advancement);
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

            listener.onSelectedTabChanged(this.selectedTab);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Listener extends Advancements.Listener {
        void onUpdateAdvancementProgress(Advancement advancement, AdvancementProgress advancementProgress);

        void onSelectedTabChanged(@Nullable Advancement advancement);
    }
}

