package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11751;
import net.minecraft.class_11752;
import net.minecraft.class_11777;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.dialog.DialogNetworkAccess;
import net.minecraft.client.resource.ClientDataPackManager;
import net.minecraft.client.world.ClientChunkLoadProgress;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.listener.ClientConfigurationPacketListener;
import net.minecraft.network.listener.TickablePacketListener;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.c2s.config.ReadyC2SPacket;
import net.minecraft.network.packet.c2s.config.SelectKnownPacksC2SPacket;
import net.minecraft.network.packet.s2c.common.SynchronizeTagsS2CPacket;
import net.minecraft.network.packet.s2c.config.DynamicRegistriesS2CPacket;
import net.minecraft.network.packet.s2c.config.FeaturesS2CPacket;
import net.minecraft.network.packet.s2c.config.ReadyS2CPacket;
import net.minecraft.network.packet.s2c.config.ResetChatS2CPacket;
import net.minecraft.network.packet.s2c.config.SelectKnownPacksS2CPacket;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.VersionedIdentifier;
import net.minecraft.resource.LifecycledResourceManager;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.text.Text;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientConfigurationNetworkHandler extends ClientCommonNetworkHandler implements ClientConfigurationPacketListener, TickablePacketListener {
    static final Logger LOGGER = LogUtils.getLogger();
    private final ClientChunkLoadProgress chunkLoadProgress;
    private final GameProfile profile;
    private FeatureSet enabledFeatures;
    private final DynamicRegistryManager.Immutable registryManager;
    private final ClientRegistries clientRegistries = new ClientRegistries();
    @Nullable
    private ClientDataPackManager dataPackManager;
    @Nullable
    protected ChatHud.ChatState chatState;

    public ClientConfigurationNetworkHandler(MinecraftClient minecraftClient, ClientConnection clientConnection, ClientConnectionState clientConnectionState) {
        super(minecraftClient, clientConnection, clientConnectionState);
        this.chunkLoadProgress = clientConnectionState.chunkLoadProgress();
        this.profile = clientConnectionState.localGameProfile();
        this.registryManager = clientConnectionState.receivedRegistries();
        this.enabledFeatures = clientConnectionState.enabledFeatures();
        this.chatState = clientConnectionState.chatState();
    }

    @Override
    public boolean isConnectionOpen() {
        return this.connection.isOpen();
    }

    @Override
    protected void onCustomPayload(CustomPayload payload) {
        this.handleCustomPayload(payload);
    }

    private void handleCustomPayload(CustomPayload payload) {
        LOGGER.warn("Unknown custom packet payload: {}", payload.getId().id());
    }

    @Override
    public void onDynamicRegistries(DynamicRegistriesS2CPacket packet) {
        NetworkThreadUtils.forceMainThread(packet, this, this.client);
        this.clientRegistries.putDynamicRegistry(packet.registry(), packet.entries());
    }

    @Override
    public void onSynchronizeTags(SynchronizeTagsS2CPacket packet) {
        NetworkThreadUtils.forceMainThread(packet, this, this.client);
        this.clientRegistries.putTags(packet.getGroups());
    }

    @Override
    public void onFeatures(FeaturesS2CPacket packet) {
        this.enabledFeatures = FeatureFlags.FEATURE_MANAGER.featureSetOf(packet.features());
    }

    @Override
    public void onSelectKnownPacks(SelectKnownPacksS2CPacket packet) {
        NetworkThreadUtils.forceMainThread(packet, this, this.client);
        if (this.dataPackManager == null) {
            this.dataPackManager = new ClientDataPackManager();
        }

        List<VersionedIdentifier> list = this.dataPackManager.getCommonKnownPacks(packet.knownPacks());
        this.sendPacket(new SelectKnownPacksC2SPacket(list));
    }

    @Override
    public void onResetChat(ResetChatS2CPacket packet) {
        this.chatState = null;
    }

    private <T> T openClientDataPack(Function<ResourceFactory, T> opener) {
        if (this.dataPackManager == null) {
            return opener.apply(ResourceFactory.MISSING);
        }

        try (LifecycledResourceManager lifecycledResourceManager = this.dataPackManager.createResourceManager()) {
            return opener.apply(lifecycledResourceManager);
        }
    }

    @Override
    public void method_73257(class_11751 record) {
        String string = record.codeOfConduct();
        if (this.serverInfo != null && this.serverInfo.method_73472(string)) {
            this.sendPacket(class_11752.field_62060);
        } else {
            Screen screen = this.client.currentScreen;
            this.client.execute(() -> this.client.setScreen(new class_11777(this.serverInfo, string, bl -> {
                if (bl) {
                    this.sendPacket(class_11752.field_62060);
                    this.client.setScreen(screen);
                } else {
                    this.client.method_73360(Text.translatable("multiplayer.disconnect.code_of_conduct"));
                }
            })));
        }
    }

    @Override
    public void onReady(ReadyS2CPacket packet) {
        NetworkThreadUtils.forceMainThread(packet, this, this.client);
        DynamicRegistryManager.Immutable immutable = this.openClientDataPack(
            factory -> this.clientRegistries.createRegistryManager(factory, this.registryManager, this.connection.isLocal())
        );
        this.connection
            .transitionInbound(
                PlayStateFactories.S2C.bind(RegistryByteBuf.makeFactory(immutable)),
                new ClientPlayNetworkHandler(
                    this.client,
                    this.connection,
                    new ClientConnectionState(
                        this.chunkLoadProgress,
                        this.profile,
                        this.worldSession,
                        immutable,
                        this.enabledFeatures,
                        this.brand,
                        this.serverInfo,
                        this.postDisconnectScreen,
                        this.serverCookies,
                        this.chatState,
                        this.customReportDetails,
                        this.getServerLinks(),
                        this.seenPlayers,
                        this.seenInsecureChatWarning
                    )
                )
            );
        this.connection.send(ReadyC2SPacket.INSTANCE);
        this.connection
            .transitionOutbound(PlayStateFactories.C2S.bind(RegistryByteBuf.makeFactory(immutable), new PlayStateFactories.PacketCodecModifierContext() {
                @Override
                public boolean isInCreativeMode() {
                    return true;
                }
            }));
    }

    @Override
    public void tick() {
        this.sendQueuedPackets();
    }

    @Override
    public void onDisconnected(DisconnectionInfo info) {
        super.onDisconnected(info);
        this.client.onDisconnected();
    }

    @Override
    protected DialogNetworkAccess createDialogNetworkAccess() {
        return new ClientCommonNetworkHandler.CommonDialogNetworkAccess() {
            @Override
            public void runClickEventCommand(String command, @Nullable Screen afterActionScreen) {
                ClientConfigurationNetworkHandler.LOGGER.warn("Commands are not supported in configuration phase, trying to run '{}'", command);
            }
        };
    }
}

