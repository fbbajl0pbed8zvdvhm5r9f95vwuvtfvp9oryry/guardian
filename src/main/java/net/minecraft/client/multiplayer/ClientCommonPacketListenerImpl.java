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
import net.minecraft.util.thread.BlockableEventLoop;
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
    private final List<DeferredPacket> deferredPackets = new ArrayList();

    protected ClientCommonPacketListenerImpl(Minecraft minecraft, Connection connection, CommonListenerCookie commonListenerCookie) {
        this.minecraft = minecraft;
        this.connection = connection;
        this.serverData = commonListenerCookie.serverData();
        this.serverBrand = commonListenerCookie.serverBrand();
        this.telemetryManager = commonListenerCookie.telemetryManager();
        this.postDisconnectScreen = commonListenerCookie.postDisconnectScreen();
    }

    public void handleKeepAlive(ClientboundKeepAlivePacket clientboundKeepAlivePacket) {
        this.sendWhen(new ServerboundKeepAlivePacket(clientboundKeepAlivePacket.getId()), () -> {
            return !RenderSystem.isFrozenAtPollEvents();
        }, Duration.ofMinutes(1L));
    }

    public void handlePing(ClientboundPingPacket clientboundPingPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundPingPacket, this, (BlockableEventLoop)this.minecraft);
        this.send((Packet)(new ServerboundPongPacket(clientboundPingPacket.getId())));
    }

    public void handleCustomPayload(ClientboundCustomPayloadPacket clientboundCustomPayloadPacket) {
        CustomPacketPayload customPacketPayload = clientboundCustomPayloadPacket.payload();
        if (!(customPacketPayload instanceof DiscardedPayload)) {
            PacketUtils.ensureRunningOnSameThread(clientboundCustomPayloadPacket, this, (BlockableEventLoop)this.minecraft);
            if (customPacketPayload instanceof BrandPayload) {
                BrandPayload brandPayload = (BrandPayload)customPacketPayload;
                this.serverBrand = brandPayload.brand();
                this.telemetryManager.onServerBrandReceived(brandPayload.brand());
            } else {
                this.handleCustomPayload(customPacketPayload);
            }

        }
    }

    protected abstract void handleCustomPayload(CustomPacketPayload var1);

    protected abstract RegistryAccess.Frozen registryAccess();

    public void handleResourcePack(ClientboundResourcePackPacket clientboundResourcePackPacket) {
        URL uRL = parseResourcePackUrl(clientboundResourcePackPacket.getUrl());
        if (uRL == null) {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
        } else {
            String string = clientboundResourcePackPacket.getHash();
            boolean bl = clientboundResourcePackPacket.isRequired();
            if (this.serverData != null && this.serverData.getResourcePackStatus() == ServerData.ServerPackStatus.ENABLED) {
                this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                this.packApplicationCallback(this.minecraft.getDownloadedPackSource().downloadAndSelectResourcePack(uRL, string, true));
            } else if (this.serverData == null || this.serverData.getResourcePackStatus() == ServerData.ServerPackStatus.PROMPT || bl && this.serverData.getResourcePackStatus() == ServerData.ServerPackStatus.DISABLED) {
                this.minecraft.execute(() -> {
                    this.showServerPackPrompt(uRL, string, bl, clientboundResourcePackPacket.getPrompt());
                });
            } else {
                this.send(ServerboundResourcePackPacket.Action.DECLINED);
                if (bl) {
                    this.connection.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
                }
            }

        }
    }

    private void showServerPackPrompt(URL uRL, String string, boolean bl, @Nullable Component component) {
        Screen screen = this.minecraft.screen;
        this.minecraft.setScreen(new ConfirmScreen((bl2) -> {
            this.minecraft.setScreen(screen);
            if (bl2) {
                if (this.serverData != null) {
                    this.serverData.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
                }

                this.send(ServerboundResourcePackPacket.Action.ACCEPTED);
                this.packApplicationCallback(this.minecraft.getDownloadedPackSource().downloadAndSelectResourcePack(uRL, string, true));
            } else {
                this.send(ServerboundResourcePackPacket.Action.DECLINED);
                if (bl) {
                    this.connection.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
                } else if (this.serverData != null) {
                    this.serverData.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
                }
            }

            if (this.serverData != null) {
                ServerList.saveSingleServer(this.serverData);
            }

        }, bl ? Component.translatable("multiplayer.requiredTexturePrompt.line1") : Component.translatable("multiplayer.texturePrompt.line1"), preparePackPrompt(bl ? Component.translatable("multiplayer.requiredTexturePrompt.line2").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD) : Component.translatable("multiplayer.texturePrompt.line2"), component), bl ? CommonComponents.GUI_PROCEED : CommonComponents.GUI_YES, (Component)(bl ? Component.translatable("menu.disconnect") : CommonComponents.GUI_NO)));
    }

    private static Component preparePackPrompt(Component component, @Nullable Component component2) {
        return (Component)(component2 == null ? component : Component.translatable("multiplayer.texturePrompt.serverPrompt", component, component2));
    }

    @Nullable
    private static URL parseResourcePackUrl(String string) {
        try {
            URL uRL = new URL(string);
            String string2 = uRL.getProtocol();
            return !"http".equals(string2) && !"https".equals(string2) ? null : uRL;
        } catch (MalformedURLException var3) {
            return null;
        }
    }

    private void packApplicationCallback(CompletableFuture<?> completableFuture) {
        completableFuture.thenRun(() -> {
            this.send(ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED);
        }).exceptionally((throwable) -> {
            this.send(ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD);
            return null;
        });
    }

    public void handleUpdateTags(ClientboundUpdateTagsPacket clientboundUpdateTagsPacket) {
        PacketUtils.ensureRunningOnSameThread(clientboundUpdateTagsPacket, this, (BlockableEventLoop)this.minecraft);
        clientboundUpdateTagsPacket.getTags().forEach(this::updateTagsForRegistry);
    }

    private <T> void updateTagsForRegistry(ResourceKey<? extends Registry<? extends T>> resourceKey, TagNetworkSerialization.NetworkPayload networkPayload) {
        if (!networkPayload.isEmpty()) {
            Registry<T> registry = (Registry)this.registryAccess().registry(resourceKey).orElseThrow(() -> {
                return new IllegalStateException("Unknown registry " + resourceKey);
            });
            Map<TagKey<T>, List<Holder<T>>> map = new HashMap();
            Objects.requireNonNull(map);
            TagNetworkSerialization.deserializeTagsFromNetwork(resourceKey, registry, networkPayload, map::put);
            registry.bindTags(map);
        }
    }

    private void send(ServerboundResourcePackPacket.Action action) {
        this.connection.send(new ServerboundResourcePackPacket(action));
    }

    public void handleDisconnect(ClientboundDisconnectPacket clientboundDisconnectPacket) {
        this.connection.disconnect(clientboundDisconnectPacket.getReason());
    }

    protected void sendDeferredPackets() {
        Iterator<DeferredPacket> iterator = this.deferredPackets.iterator();

        while(iterator.hasNext()) {
            DeferredPacket deferredPacket = (DeferredPacket)iterator.next();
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

    public void onDisconnect(Component component) {
        this.telemetryManager.onDisconnect();
        this.minecraft.disconnect(this.createDisconnectScreen(component));
        LOGGER.warn((String)"Client disconnected with reason: {}", (Object)component.getString());
    }

    protected Screen createDisconnectScreen(Component component) {
        Screen screen = (Screen)Objects.requireNonNullElseGet(this.postDisconnectScreen, () -> {
            return new JoinMultiplayerScreen(new TitleScreen());
        });
        return (Screen)(this.serverData != null && this.serverData.isRealm() ? new DisconnectedRealmsScreen(screen, GENERIC_DISCONNECT_MESSAGE, component) : new DisconnectedScreen(screen, GENERIC_DISCONNECT_MESSAGE, component));
    }

    @Nullable
    public String serverBrand() {
        return this.serverBrand;
    }

    private void sendWhen(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier booleanSupplier, Duration duration) {
        if (booleanSupplier.getAsBoolean()) {
            this.send(packet);
        } else {
            this.deferredPackets.add(new DeferredPacket(packet, booleanSupplier, Util.getMillis() + duration.toMillis()));
        }

    }

    @Environment(EnvType.CLIENT)
    private static record DeferredPacket(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier sendCondition, long expirationTime) {
        DeferredPacket(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier booleanSupplier, long l) {
            this.packet = packet;
            this.sendCondition = booleanSupplier;
            this.expirationTime = l;
        }

        public Packet<? extends ServerboundPacketListener> packet() {
            return this.packet;
        }

        public BooleanSupplier sendCondition() {
            return this.sendCondition;
        }

        public long expirationTime() {
            return this.expirationTime;
        }
    }
}

