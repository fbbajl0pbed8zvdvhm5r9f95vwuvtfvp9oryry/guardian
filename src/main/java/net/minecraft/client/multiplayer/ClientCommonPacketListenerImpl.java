package net.minecraft.client.multiplayer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPacket;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagNetworkSerialization;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class ClientCommonPacketListenerImpl implements ClientCommonPacketListener {
    private static final Component GENERIC_DISCONNECT_MESSAGE = Component.translatable("disconnect.lost");
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final Minecraft minecraft;
    protected final Connection connection;
    @Nullable
    protected final ServerData serverData;
    @Nullable
    protected String serverBrand;
    protected final WorldSessionTelemetryManager telemetryManager;
    @Nullable
    protected final Screen postDisconnectScreen;
    private final List<ClientCommonPacketListenerImpl.DeferredPacket> deferredPackets = new ArrayList<>();

    protected ClientCommonPacketListenerImpl(Minecraft minecraft, Connection connection, CommonListenerCookie commonListenerCookie) {
        this.minecraft = minecraft;
        this.connection = connection;
        this.serverData = commonListenerCookie.serverData();
        this.serverBrand = commonListenerCookie.serverBrand();
        this.telemetryManager = commonListenerCookie.telemetryManager();
        this.postDisconnectScreen = commonListenerCookie.postDisconnectScreen();
    }

    @Override
    public void handleKeepAlive(ClientboundKeepAlivePacket packet) {
        this.sendWhen(new ServerboundKeepAlivePacket(packet.getId()), () -> !RenderSystem.isFrozenAtPollEvents(), Duration.ofMinutes(1L));
    }

    @Override
    public void handlePing(ClientboundPingPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        this.send(new ServerboundPongPacket(packet.getId()));
    }

    @Override
    public void handleCustomPayload(ClientboundCustomPayloadPacket packet) {
        CustomPacketPayload customPacketPayload = packet.payload();
        if (!(customPacketPayload instanceof DiscardedPayload)) {
            PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
            if (customPacketPayload instanceof BrandPayload brandPayload) {
                this.serverBrand = brandPayload.brand();
                this.telemetryManager.onServerBrandReceived(brandPayload.brand());
            } else {
                this.handleCustomPayload(customPacketPayload);
            }
        }
    }

    protected abstract void handleCustomPayload(CustomPacketPayload payload);

    protected abstract RegistryAccess.Frozen registryAccess();

    @Override
    public void handleResourcePack(ClientboundResourcePackPacket packet) {
        URL uRL = parseResourcePackUrl(packet.getUrl());
        if (uRL == null) {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
        } else {
            String string = packet.getHash();
            boolean bl = packet.isRequired();
            if (this.serverData != null && this.serverData.getResourcePackStatus() == ServerData.ServerPackStatus.ENABLED) {
                this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                this.packApplicationCallback(this.minecraft.getDownloadedPackSource().downloadAndSelectResourcePack(uRL, string, true));
            } else if (this.serverData != null
                && this.serverData.getResourcePackStatus() != ServerData.ServerPackStatus.PROMPT
                && (!bl || this.serverData.getResourcePackStatus() != ServerData.ServerPackStatus.DISABLED)) {
                this.send(ServerboundResourcePackPacket.Action.DECLINED);
                if (bl) {
                    this.connection.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
                }
            } else {
                this.minecraft.execute(() -> this.showServerPackPrompt(uRL, string, bl, packet.getPrompt()));
            }
        }
    }

    private void showServerPackPrompt(URL resourcePackUrl, String hash, boolean required, @Nullable Component prompt) {
        Screen screen = this.minecraft.screen;
        this.minecraft
            .setScreen(
                new ConfirmScreen(
                    bl2 -> {
                        this.minecraft.setScreen(screen);
                        if (bl2) {
                            if (this.serverData != null) {
                                this.serverData.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
                            }

                            this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                            this.packApplicationCallback(this.minecraft.getDownloadedPackSource().downloadAndSelectResourcePack(resourcePackUrl, hash, true));
                        } else {
                            this.send(ServerboundResourcePackPacket.Action.DECLINED);
                            if (required) {
                                this.connection.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
                            } else if (this.serverData != null) {
                                this.serverData.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
                            }
                        }

                        if (this.serverData != null) {
                            ServerList.saveSingleServer(this.serverData);
                        }
                    },
                    required ? Component.translatable("multiplayer.requiredTexturePrompt.line1") : Component.translatable("multiplayer.texturePrompt.line1"),
                    preparePackPrompt(
                        required
                            ? Component.translatable("multiplayer.requiredTexturePrompt.line2").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD)
                            : Component.translatable("multiplayer.texturePrompt.line2"),
                        prompt
                    ),
                    required ? CommonComponents.GUI_PROCEED : CommonComponents.GUI_YES,
                    required ? Component.translatable("menu.disconnect") : CommonComponents.GUI_NO
                )
            );
    }

    private static Component preparePackPrompt(Component line1, @Nullable Component line2) {
        return line2 == null ? line1 : Component.translatable("multiplayer.texturePrompt.serverPrompt", line1, line2);
    }

    @Nullable
    private static URL parseResourcePackUrl(String url) {
        try {
            URL uRL = new URL(url);
            String string = uRL.getProtocol();
            return !"http".equals(string) && !"https".equals(string) ? null : uRL;
        } catch (MalformedURLException malformedURLException) {
            return null;
        }
    }

    private void packApplicationCallback(CompletableFuture<?> future) {
        future.thenRun(() -> this.send(ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED)).exceptionally(throwable -> {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
            return null;
        });
    }

    @Override
    public void handleUpdateTags(ClientboundUpdateTagsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft);
        packet.getTags().forEach(this::updateTagsForRegistry);
    }

    private <T> void updateTagsForRegistry(ResourceKey<? extends Registry<? extends T>> registryKey, TagNetworkSerialization.NetworkPayload networkPayload) {
        if (!networkPayload.isEmpty()) {
            Registry<T> registry = this.registryAccess().registry(registryKey).orElseThrow(() -> new IllegalStateException("Unknown registry " + registryKey));
            ResourceKey<? extends Registry<T>> resourceKey = (ResourceKey<? extends Registry<T>>)registryKey;
            Map<TagKey<T>, List<Holder<T>>> map = new HashMap<>();
            TagNetworkSerialization.deserializeTagsFromNetwork(resourceKey, registry, networkPayload, map::put);
            registry.bindTags(map);
        }
    }

    private void send(ServerboundResourcePackPacket.Action action) {
        this.connection.send(new ServerboundResourcePackPacket(action));
    }

    @Override
    public void handleDisconnect(ClientboundDisconnectPacket packet) {
        this.connection.disconnect(packet.getReason());
    }

    protected void sendDeferredPackets() {
        Iterator<ClientCommonPacketListenerImpl.DeferredPacket> iterator = this.deferredPackets.iterator();

        while (iterator.hasNext()) {
            ClientCommonPacketListenerImpl.DeferredPacket deferredPacket = iterator.next();
            if (deferredPacket.sendCondition().getAsBoolean()) {
                this.send(deferredPacket.packet);
                iterator.remove();
            } else if (deferredPacket.expirationTime() <= Util.getMillis()) {
                iterator.remove();
            }
        }
    }

    public void send(Packet<?> packet) {
        this.connection.send(packet);
    }

    /**
     * Invoked when disconnecting, the parameter is a Component describing the reason for termination
     */
    @Override
    public void onDisconnect(Component reason) {
        this.telemetryManager.onDisconnect();
        this.minecraft.disconnect(this.createDisconnectScreen(reason));
        LOGGER.warn("Client disconnected with reason: {}", reason.getString());
    }

    protected Screen createDisconnectScreen(Component reason) {
        Screen screen = Objects.requireNonNullElseGet(this.postDisconnectScreen, () -> new JoinMultiplayerScreen(new TitleScreen()));
        return this.serverData != null && this.serverData.isRealm()
            ? new DisconnectedRealmsScreen(screen, GENERIC_DISCONNECT_MESSAGE, reason)
            : new DisconnectedScreen(screen, GENERIC_DISCONNECT_MESSAGE, reason);
    }

    @Nullable
    public String serverBrand() {
        return this.serverBrand;
    }

    private void sendWhen(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier sendCondition, Duration expirationTime) {
        if (sendCondition.getAsBoolean()) {
            this.send(packet);
        } else {
            this.deferredPackets.add(new ClientCommonPacketListenerImpl.DeferredPacket(packet, sendCondition, Util.getMillis() + expirationTime.toMillis()));
        }
    }

    @Environment(EnvType.CLIENT)
    record DeferredPacket(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier sendCondition, long expirationTime) {
    }
}

