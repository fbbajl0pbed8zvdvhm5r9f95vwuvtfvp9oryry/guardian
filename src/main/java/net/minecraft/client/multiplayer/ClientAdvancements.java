package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientAdvancements {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Minecraft minecraft;
    private final WorldSessionTelemetryManager telemetryManager;
    private final AdvancementTree tree = new AdvancementTree();
    private final Map<AdvancementHolder, AdvancementProgress> progress = new Object2ObjectOpenHashMap<>();
    @Nullable
    private ClientAdvancements.Listener listener;
    @Nullable
    private AdvancementHolder selectedTab;

    public ClientAdvancements(Minecraft minecraft, WorldSessionTelemetryManager worldSessionTelemetryManager) {
        this.minecraft = minecraft;
        this.telemetryManager = worldSessionTelemetryManager;
    }

    public void update(ClientboundUpdateAdvancementsPacket clientboundUpdateAdvancementsPacket) {
        if (clientboundUpdateAdvancementsPacket.shouldReset()) {
            this.tree.clear();
            this.progress.clear();
        }

        this.tree.remove(clientboundUpdateAdvancementsPacket.getRemoved());
        this.tree.addAll(clientboundUpdateAdvancementsPacket.getAdded());

        for (Entry<ResourceLocation, AdvancementProgress> entry : clientboundUpdateAdvancementsPacket.getProgress().entrySet()) {
            AdvancementNode advancementNode = this.tree.get(entry.getKey());
            if (advancementNode != null) {
                AdvancementProgress advancementProgress = entry.getValue();
                advancementProgress.update(advancementNode.advancement().requirements());
                this.progress.put(advancementNode.holder(), advancementProgress);
                if (this.listener != null) {
                    this.listener.onUpdateAdvancementProgress(advancementNode, advancementProgress);
                }

                if (!clientboundUpdateAdvancementsPacket.shouldReset() && advancementProgress.isDone()) {
                    if (this.minecraft.level != null) {
                        this.telemetryManager.onAdvancementDone(this.minecraft.level, advancementNode.holder());
                    }

                    Optional<DisplayInfo> optional = advancementNode.advancement().display();
                    if (clientboundUpdateAdvancementsPacket.shouldShowAdvancements() && optional.isPresent() && optional.get().shouldShowToast()) {
                        this.minecraft.getToastManager().addToast(new AdvancementToast(advancementNode.holder()));
                    }
                }
            } else {
                LOGGER.warn("Server informed client about progress for unknown advancement {}", entry.getKey());
            }
        }
    }

    public AdvancementTree getTree() {
        return this.tree;
    }

    public void setSelectedTab(@Nullable AdvancementHolder advancementHolder, boolean bl) {
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null && advancementHolder != null && bl) {
            clientPacketListener.send(ServerboundSeenAdvancementsPacket.openedTab(advancementHolder));
        }

        if (this.selectedTab != advancementHolder) {
            this.selectedTab = advancementHolder;
            if (this.listener != null) {
                this.listener.onSelectedTabChanged(advancementHolder);
            }
        }
    }

    public void setListener(@Nullable ClientAdvancements.Listener listener) {
        this.listener = listener;
        this.tree.setListener(listener);
        if (listener != null) {
            this.progress.forEach((advancementHolder, advancementProgress) -> {
                AdvancementNode advancementNode = this.tree.get(advancementHolder);
                if (advancementNode != null) {
                    listener.onUpdateAdvancementProgress(advancementNode, advancementProgress);
                }
            });
            listener.onSelectedTabChanged(this.selectedTab);
        }
    }

    @Nullable
    public AdvancementHolder get(ResourceLocation param1) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        // java.lang.OutOfMemoryError: Java heap space
        //   at org.jetbrains.java.decompiler.util.collections.FastSparseSetFactory$FastSparseSet.getCopy
        //   at org.jetbrains.java.decompiler.util.collections.SFormsFastMapDirect.getCopy
        //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.VarMapHolder.ofNormal
        //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SFormsConstructor.ssaStatements
        //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SSAUConstructorSparseEx.splitVariables
        //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars
        //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava
        //
        // Bytecode:
        // 00: aload 0
        // 01: getfield net/minecraft/client/multiplayer/ClientAdvancements.tree Lnet/minecraft/advancements/AdvancementTree;
        // 04: aload 1
        // 05: invokevirtual net/minecraft/advancements/AdvancementTree.get (Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/advancements/AdvancementNode;
        // 08: astore 2
        // 09: aload 2
        // 0a: ifnull 14
        // 0d: aload 2
        // 0e: invokevirtual net/minecraft/advancements/AdvancementNode.holder ()Lnet/minecraft/advancements/AdvancementHolder;
        // 11: goto 15
        // 14: aconst_null
        // 15: areturn
    }

    @Environment(EnvType.CLIENT)
    public interface Listener extends AdvancementTree.Listener {
        void onUpdateAdvancementProgress(AdvancementNode advancementNode, AdvancementProgress advancementProgress);

        void onSelectedTabChanged(@Nullable AdvancementHolder advancementHolder);
    }
}

