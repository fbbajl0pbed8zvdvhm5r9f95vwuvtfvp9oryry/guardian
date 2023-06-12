package com.mojang.realmsclient;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import com.mojang.realmsclient.client.Ping;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerList;
import com.mojang.realmsclient.dto.RegionPingResult;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.RealmsNewsManager;
import com.mojang.realmsclient.gui.RealmsServerList;
import com.mojang.realmsclient.gui.screens.RealmsClientOutdatedScreen;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongConfirmationScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsParentalConsentScreen;
import com.mojang.realmsclient.gui.screens.RealmsPendingInvitesScreen;
import com.mojang.realmsclient.gui.task.DataFetcher;
import com.mojang.realmsclient.util.RealmsPersistence;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsMainScreen extends RealmsScreen {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation ON_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/on_icon.png");
    private static final ResourceLocation OFF_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/off_icon.png");
    private static final ResourceLocation EXPIRED_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/expired_icon.png");
    private static final ResourceLocation EXPIRES_SOON_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/expires_soon_icon.png");
    static final ResourceLocation INVITATION_ICONS_LOCATION = new ResourceLocation("realms", "textures/gui/realms/invitation_icons.png");
    static final ResourceLocation INVITE_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/invite_icon.png");
    static final ResourceLocation WORLDICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/world_icon.png");
    private static final ResourceLocation LOGO_LOCATION = new ResourceLocation("realms", "textures/gui/title/realms.png");
    private static final ResourceLocation NEWS_LOCATION = new ResourceLocation("realms", "textures/gui/realms/news_icon.png");
    private static final ResourceLocation POPUP_LOCATION = new ResourceLocation("realms", "textures/gui/realms/popup.png");
    private static final ResourceLocation DARKEN_LOCATION = new ResourceLocation("realms", "textures/gui/realms/darken.png");
    static final ResourceLocation CROSS_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/cross_icon.png");
    private static final ResourceLocation TRIAL_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/trial_icon.png");
    static final ResourceLocation INFO_ICON_LOCATION = new ResourceLocation("minecraft", "textures/gui/info_icon.png");
    static final List<Component> TRIAL_MESSAGE_LINES = ImmutableList.of(
        Component.translatable("mco.trial.message.line1"), Component.translatable("mco.trial.message.line2")
    );
    static final Component SERVER_UNITIALIZED_TEXT = Component.translatable("mco.selectServer.uninitialized");
    static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredList");
    private static final Component SUBSCRIPTION_RENEW_TEXT = Component.translatable("mco.selectServer.expiredRenew");
    static final Component TRIAL_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredTrial");
    static final Component SELECT_MINIGAME_PREFIX = Component.translatable("mco.selectServer.minigame").append(CommonComponents.SPACE);
    private static final Component POPUP_TEXT = Component.translatable("mco.selectServer.popup");
    private static final Component PLAY_TEXT = Component.translatable("mco.selectServer.play");
    private static final Component LEAVE_SERVER_TEXT = Component.translatable("mco.selectServer.leave");
    private static final Component CONFIGURE_SERVER_TEXT = Component.translatable("mco.selectServer.configure");
    private static final Component SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
    private static final Component SERVER_EXPIRES_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
    private static final Component SERVER_EXPIRES_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
    private static final Component SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
    private static final Component SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
    private static final Component NEWS_TOOLTIP = Component.translatable("mco.news");
    static final Component UNITIALIZED_WORLD_NARRATION = Component.translatable("gui.narrate.button", SERVER_UNITIALIZED_TEXT);
    static final Component TRIAL_TEXT = CommonComponents.joinLines(TRIAL_MESSAGE_LINES);
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_TOP_ROW_WIDTH = 308;
    private static final int BUTTON_BOTTOM_ROW_WIDTH = 204;
    private static final int FOOTER_HEIGHT = 64;
    private static final int LOGO_WIDTH = 128;
    private static final int LOGO_HEIGHT = 34;
    private static final int LOGO_TEXTURE_WIDTH = 128;
    private static final int LOGO_TEXTURE_HEIGHT = 64;
    private static final int LOGO_PADDING = 5;
    private static final int HEADER_HEIGHT = 44;
    private static List<ResourceLocation> teaserImages = ImmutableList.of();
    @Nullable
    private DataFetcher.Subscription dataSubscription;
    private RealmsServerList serverList;
    private final Set<UUID> handledSeenNotifications = new HashSet<>();
    private static boolean overrideConfigure;
    private static int lastScrollYPosition = -1;
    static volatile boolean hasParentalConsent;
    static volatile boolean checkedParentalConsent;
    static volatile boolean checkedClientCompatability;
    @Nullable
    static Screen realmsGenericErrorScreen;
    private static boolean regionsPinged;
    private final RateLimiter inviteNarrationLimiter;
    private boolean dontSetConnectedToRealms;
    final Screen lastScreen;
    RealmsMainScreen.RealmSelectionList realmSelectionList;
    private boolean realmsSelectionListAdded;
    private Button playButton;
    private Button backButton;
    private Button renewButton;
    private Button configureButton;
    private Button leaveButton;
    private List<RealmsServer> realmsServers = ImmutableList.of();
    volatile int numberOfPendingInvites;
    int animTick;
    private boolean hasFetchedServers;
    boolean popupOpenedByUser;
    private boolean justClosedPopup;
    private volatile boolean trialsAvailable;
    private volatile boolean createdTrial;
    private volatile boolean showingPopup;
    volatile boolean hasUnreadNews;
    @Nullable
    volatile String newsLink;
    private int carouselIndex;
    private int carouselTick;
    private boolean hasSwitchedCarouselImage;
    private List<KeyCombo> keyCombos;
    long lastClickTime;
    private ReentrantLock connectLock = new ReentrantLock();
    private MultiLineLabel formattedPopup = MultiLineLabel.EMPTY;
    private final List<RealmsNotification> notifications = new ArrayList<>();
    private Button showPopupButton;
    private RealmsMainScreen.PendingInvitesButton pendingInvitesButton;
    private Button newsButton;
    private Button createTrialButton;
    private Button buyARealmButton;
    private Button closeButton;

    public RealmsMainScreen(Screen lastScreen) {
        super(GameNarrator.NO_TITLE);
        this.lastScreen = lastScreen;
        this.inviteNarrationLimiter = RateLimiter.create(0.016666668F);
    }

    private boolean shouldShowMessageInList() {
        if (hasParentalConsent() && this.hasFetchedServers) {
            if (this.trialsAvailable && !this.createdTrial) {
                return true;
            }

            for (RealmsServer realmsServer : this.realmsServers) {
                if (realmsServer.ownerUUID.equals(this.minecraft.getUser().getUuid())) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean shouldShowPopup() {
        if (!hasParentalConsent() || !this.hasFetchedServers) {
            return false;
        } else {
            return this.popupOpenedByUser ? true : this.realmsServers.isEmpty();
        }
    }

    @Override
    public void init() {
        this.keyCombos = Lists.newArrayList(
            new KeyCombo(new char[]{'3', '2', '1', '4', '5', '6'}, () -> overrideConfigure = !overrideConfigure),
            new KeyCombo(new char[]{'9', '8', '7', '1', '2', '3'}, () -> {
                if (RealmsClient.currentEnvironment == RealmsClient.Environment.STAGE) {
                    this.switchToProd();
                } else {
                    this.switchToStage();
                }
            }),
            new KeyCombo(new char[]{'9', '8', '7', '4', '5', '6'}, () -> {
                if (RealmsClient.currentEnvironment == RealmsClient.Environment.LOCAL) {
                    this.switchToProd();
                } else {
                    this.switchToLocal();
                }
            })
        );
        if (realmsGenericErrorScreen != null) {
            this.minecraft.setScreen(realmsGenericErrorScreen);
        } else {
            this.connectLock = new ReentrantLock();
            if (checkedClientCompatability && !hasParentalConsent()) {
                this.checkParentalConsent();
            }

            this.checkClientCompatability();
            if (!this.dontSetConnectedToRealms) {
                this.minecraft.setConnectedToRealms(false);
            }

            this.showingPopup = false;
            this.realmSelectionList = new RealmsMainScreen.RealmSelectionList();
            if (lastScrollYPosition != -1) {
                this.realmSelectionList.setScrollAmount(lastScrollYPosition);
            }

            this.addWidget(this.realmSelectionList);
            this.realmsSelectionListAdded = true;
            this.setInitialFocus(this.realmSelectionList);
            this.addMiddleButtons();
            this.addFooterButtons();
            this.addTopButtons();
            this.updateButtonStates(null);
            this.formattedPopup = MultiLineLabel.create(this.font, POPUP_TEXT, 100);
            RealmsNewsManager realmsNewsManager = this.minecraft.realmsDataFetcher().newsManager;
            this.hasUnreadNews = realmsNewsManager.hasUnreadNews();
            this.newsLink = realmsNewsManager.newsLink();
            if (this.serverList == null) {
                this.serverList = new RealmsServerList(this.minecraft);
            }

            if (this.dataSubscription != null) {
                this.dataSubscription.forceUpdate();
            }
        }
    }

    private static boolean hasParentalConsent() {
        return checkedParentalConsent && hasParentalConsent;
    }

    public void addTopButtons() {
        this.pendingInvitesButton = this.addRenderableWidget(new RealmsMainScreen.PendingInvitesButton());
        this.newsButton = this.addRenderableWidget(new RealmsMainScreen.NewsButton());
        this.showPopupButton = this.addRenderableWidget(
            Button.builder(Component.translatable("mco.selectServer.purchase"), button -> this.popupOpenedByUser = !this.popupOpenedByUser)
                .bounds(this.width - 90, 12, 80, 20)
                .build()
        );
    }

    public void addMiddleButtons() {
        this.createTrialButton = this.addWidget(Button.builder(Component.translatable("mco.selectServer.trial"), button -> {
            if (this.trialsAvailable && !this.createdTrial) {
                Util.getPlatform().openUri("https://aka.ms/startjavarealmstrial");
                this.minecraft.setScreen(this.lastScreen);
            }
        }).bounds(this.width / 2 + 52, this.popupY0() + 137 - 20, 98, 20).build());
        this.buyARealmButton = this.addWidget(
            Button.builder(Component.translatable("mco.selectServer.buy"), button -> Util.getPlatform().openUri("https://aka.ms/BuyJavaRealms"))
                .bounds(this.width / 2 + 52, this.popupY0() + 160 - 20, 98, 20)
                .build()
        );
        this.closeButton = this.addWidget(new RealmsMainScreen.CloseButton());
    }

    public void addFooterButtons() {
        this.playButton = Button.builder(PLAY_TEXT, button -> this.play(this.getSelectedServer(), this)).width(100).build();
        this.configureButton = Button.builder(CONFIGURE_SERVER_TEXT, button -> this.configureClicked(this.getSelectedServer())).width(100).build();
        this.renewButton = Button.builder(SUBSCRIPTION_RENEW_TEXT, button -> this.onRenew(this.getSelectedServer())).width(100).build();
        this.leaveButton = Button.builder(LEAVE_SERVER_TEXT, button -> this.leaveClicked(this.getSelectedServer())).width(100).build();
        this.backButton = Button.builder(CommonComponents.GUI_BACK, button -> {
            if (!this.justClosedPopup) {
                this.minecraft.setScreen(this.lastScreen);
            }
        }).width(100).build();
        GridLayout gridLayout = new GridLayout();
        GridLayout.RowHelper rowHelper = gridLayout.createRowHelper(1);
        LinearLayout linearLayout = rowHelper.addChild(
            new LinearLayout(308, 20, LinearLayout.Orientation.HORIZONTAL), rowHelper.newCellSettings().paddingBottom(4)
        );
        linearLayout.addChild(this.playButton);
        linearLayout.addChild(this.configureButton);
        linearLayout.addChild(this.renewButton);
        LinearLayout linearLayout2 = rowHelper.addChild(
            new LinearLayout(204, 20, LinearLayout.Orientation.HORIZONTAL), rowHelper.newCellSettings().alignHorizontallyCenter()
        );
        linearLayout2.addChild(this.leaveButton);
        linearLayout2.addChild(this.backButton);
        gridLayout.visitWidgets(guiEventListener -> {
            AbstractWidget var10000 = this.addRenderableWidget(guiEventListener);
        });
        gridLayout.arrangeElements();
        FrameLayout.centerInRectangle(gridLayout, 0, this.height - 64, this.width, 64);
    }

    void updateButtonStates(@Nullable RealmsServer realmsServer) {
        this.backButton.active = true;
        if (hasParentalConsent() && this.hasFetchedServers) {
            boolean bl = this.shouldShowPopup() && this.trialsAvailable && !this.createdTrial;
            this.createTrialButton.visible = bl;
            this.createTrialButton.active = bl;
            this.buyARealmButton.visible = this.shouldShowPopup();
            this.closeButton.visible = this.shouldShowPopup();
            this.newsButton.active = true;
            this.newsButton.visible = this.newsLink != null;
            this.pendingInvitesButton.active = true;
            this.pendingInvitesButton.visible = true;
            this.showPopupButton.active = !this.shouldShowPopup();
            this.playButton.visible = !this.shouldShowPopup();
            this.renewButton.visible = !this.shouldShowPopup();
            this.leaveButton.visible = !this.shouldShowPopup();
            this.configureButton.visible = !this.shouldShowPopup();
            this.backButton.visible = !this.shouldShowPopup();
            this.playButton.active = this.shouldPlayButtonBeActive(realmsServer);
            this.renewButton.active = this.shouldRenewButtonBeActive(realmsServer);
            this.leaveButton.active = this.shouldLeaveButtonBeActive(realmsServer);
            this.configureButton.active = this.shouldConfigureButtonBeActive(realmsServer);
        } else {
            hideWidgets(
                this.playButton,
                this.renewButton,
                this.configureButton,
                this.createTrialButton,
                this.buyARealmButton,
                this.closeButton,
                this.newsButton,
                this.pendingInvitesButton,
                this.showPopupButton,
                this.leaveButton
            );
        }
    }

    private boolean shouldShowPopupButton() {
        return (!this.shouldShowPopup() || this.popupOpenedByUser) && hasParentalConsent() && this.hasFetchedServers;
    }

    boolean shouldPlayButtonBeActive(@Nullable RealmsServer realmsServer) {
        return realmsServer != null && !realmsServer.expired && realmsServer.state == RealmsServer.State.OPEN;
    }

    private boolean shouldRenewButtonBeActive(@Nullable RealmsServer realmsServer) {
        return realmsServer != null && realmsServer.expired && this.isSelfOwnedServer(realmsServer);
    }

    private boolean shouldConfigureButtonBeActive(@Nullable RealmsServer realmsServer) {
        return realmsServer != null && this.isSelfOwnedServer(realmsServer);
    }

    private boolean shouldLeaveButtonBeActive(@Nullable RealmsServer realmsServer) {
        return realmsServer != null && !this.isSelfOwnedServer(realmsServer);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.pendingInvitesButton != null) {
            this.pendingInvitesButton.tick();
        }

        this.justClosedPopup = false;
        this.animTick++;
        boolean bl = hasParentalConsent();
        if (this.dataSubscription == null && bl) {
            this.dataSubscription = this.initDataFetcher(this.minecraft.realmsDataFetcher());
        } else if (this.dataSubscription != null && !bl) {
            this.dataSubscription = null;
        }

        if (this.dataSubscription != null) {
            this.dataSubscription.tick();
        }

        if (this.shouldShowPopup()) {
            this.carouselTick++;
        }

        if (this.showPopupButton != null) {
            this.showPopupButton.visible = this.shouldShowPopupButton();
            this.showPopupButton.active = this.showPopupButton.visible;
        }
    }

    private DataFetcher.Subscription initDataFetcher(RealmsDataFetcher dataFetcher) {
        DataFetcher.Subscription subscription = dataFetcher.dataFetcher.createSubscription();
        subscription.subscribe(dataFetcher.serverListUpdateTask, list -> {
            List<RealmsServer> list2 = this.serverList.updateServersList(list);
            boolean bl = false;

            for (RealmsServer realmsServer : list2) {
                if (this.isSelfOwnedNonExpiredServer(realmsServer)) {
                    bl = true;
                }
            }

            this.realmsServers = list2;
            this.hasFetchedServers = true;
            this.refreshRealmsSelectionList();
            if (!regionsPinged && bl) {
                regionsPinged = true;
                this.pingRegions();
            }
        });
        callRealmsClient(RealmsClient::getNotifications, list -> {
            this.notifications.clear();
            this.notifications.addAll(list);
            this.refreshRealmsSelectionList();
        });
        subscription.subscribe(dataFetcher.pendingInvitesTask, integer -> {
            this.numberOfPendingInvites = integer;
            if (this.numberOfPendingInvites > 0 && this.inviteNarrationLimiter.tryAcquire(1)) {
                this.minecraft.getNarrator().sayNow(Component.translatable("mco.configure.world.invite.narration", this.numberOfPendingInvites));
            }
        });
        subscription.subscribe(dataFetcher.trialAvailabilityTask, boolean_ -> {
            if (!this.createdTrial) {
                if (boolean_ != this.trialsAvailable && this.shouldShowPopup()) {
                    this.trialsAvailable = boolean_;
                    this.showingPopup = false;
                } else {
                    this.trialsAvailable = boolean_;
                }
            }
        });
        subscription.subscribe(dataFetcher.liveStatsTask, realmsServerPlayerLists -> {
            for (RealmsServerPlayerList realmsServerPlayerList : realmsServerPlayerLists.servers) {
                for (RealmsServer realmsServer : this.realmsServers) {
                    if (realmsServer.id == realmsServerPlayerList.serverId) {
                        realmsServer.updateServerPing(realmsServerPlayerList);
                        break;
                    }
                }
            }
        });
        subscription.subscribe(dataFetcher.newsTask, realmsNews -> {
            dataFetcher.newsManager.updateUnreadNews(realmsNews);
            this.hasUnreadNews = dataFetcher.newsManager.hasUnreadNews();
            this.newsLink = dataFetcher.newsManager.newsLink();
            this.updateButtonStates(null);
        });
        return subscription;
    }

    private static <T> void callRealmsClient(RealmsMainScreen.RealmsCall<T> call, Consumer<T> onFinish) {
        Minecraft minecraft = Minecraft.getInstance();
        CompletableFuture.<T>supplyAsync(() -> {
            try {
                return call.request(RealmsClient.create(minecraft));
            } catch (RealmsServiceException realmsServiceException) {
                throw new RuntimeException(realmsServiceException);
            }
        }).thenAcceptAsync(onFinish, minecraft).exceptionally(throwable -> {
            LOGGER.error("Failed to execute call to Realms Service", throwable);
            return null;
        });
    }

    private void refreshRealmsSelectionList() {
        boolean bl = !this.hasFetchedServers;
        this.realmSelectionList.clear();
        List<UUID> list = new ArrayList<>();

        for (RealmsNotification realmsNotification : this.notifications) {
            this.addEntriesForNotification(this.realmSelectionList, realmsNotification);
            if (!realmsNotification.seen() && !this.handledSeenNotifications.contains(realmsNotification.uuid())) {
                list.add(realmsNotification.uuid());
            }
        }

        if (!list.isEmpty()) {
            callRealmsClient(realmsClient -> {
                realmsClient.notificationsSeen(list);
                return null;
            }, object -> this.handledSeenNotifications.addAll(list));
        }

        if (this.shouldShowMessageInList()) {
            this.realmSelectionList.addEntry(new RealmsMainScreen.TrialEntry());
        }

        RealmsMainScreen.Entry entry = null;
        RealmsServer realmsServer = this.getSelectedServer();

        for (RealmsServer realmsServer2 : this.realmsServers) {
            RealmsMainScreen.ServerEntry serverEntry = new RealmsMainScreen.ServerEntry(realmsServer2);
            this.realmSelectionList.addEntry(serverEntry);
            if (realmsServer != null && realmsServer.id == realmsServer2.id) {
                entry = serverEntry;
            }
        }

        if (bl) {
            this.updateButtonStates(null);
        } else {
            this.realmSelectionList.setSelected(entry);
        }
    }

    private void addEntriesForNotification(RealmsMainScreen.RealmSelectionList selectionList, RealmsNotification notification) {
        if (notification instanceof RealmsNotification.VisitUrl visitUrl) {
            selectionList.addEntry(new RealmsMainScreen.NotificationMessageEntry(visitUrl.getMessage(), visitUrl));
            selectionList.addEntry(new RealmsMainScreen.ButtonEntry(visitUrl.buildOpenLinkButton(this)));
        }
    }

    void refreshFetcher() {
        if (this.dataSubscription != null) {
            this.dataSubscription.reset();
        }
    }

    private void pingRegions() {
        new Thread(() -> {
            List<RegionPingResult> list = Ping.pingAllRegions();
            RealmsClient realmsClient = RealmsClient.create();
            PingResult pingResult = new PingResult();
            pingResult.pingResults = list;
            pingResult.worldIds = this.getOwnedNonExpiredWorldIds();

            try {
                realmsClient.sendPingResults(pingResult);
            } catch (Throwable throwable) {
                LOGGER.warn("Could not send ping result to Realms: ", throwable);
            }
        }).start();
    }

    private List<Long> getOwnedNonExpiredWorldIds() {
        List<Long> list = Lists.newArrayList();

        for (RealmsServer realmsServer : this.realmsServers) {
            if (this.isSelfOwnedNonExpiredServer(realmsServer)) {
                list.add(realmsServer.id);
            }
        }

        return list;
    }

    public void setCreatedTrial(boolean createdTrial) {
        this.createdTrial = createdTrial;
    }

    private void onRenew(@Nullable RealmsServer realmsServer) {
        if (realmsServer != null) {
            String string = CommonLinks.extendRealms(realmsServer.remoteSubscriptionId, this.minecraft.getUser().getUuid(), realmsServer.expiredTrial);
            this.minecraft.keyboardHandler.setClipboard(string);
            Util.getPlatform().openUri(string);
        }
    }

    private void checkClientCompatability() {
        if (!checkedClientCompatability) {
            checkedClientCompatability = true;
            (new Thread("MCO Compatability Checker #1") {
                    @Override
                    public void run() {
                        RealmsClient realmsClient = RealmsClient.create();

                        try {
                            RealmsClient.CompatibleVersionResponse compatibleVersionResponse = realmsClient.clientCompatible();
                            if (compatibleVersionResponse != RealmsClient.CompatibleVersionResponse.COMPATIBLE) {
                                RealmsMainScreen.realmsGenericErrorScreen = new RealmsClientOutdatedScreen(RealmsMainScreen.this.lastScreen);
                                RealmsMainScreen.this.minecraft
                                    .execute(() -> RealmsMainScreen.this.minecraft.setScreen(RealmsMainScreen.realmsGenericErrorScreen));
                                return;
                            }

                            RealmsMainScreen.this.checkParentalConsent();
                        } catch (RealmsServiceException realmsServiceException) {
                            RealmsMainScreen.checkedClientCompatability = false;
                            RealmsMainScreen.LOGGER.error("Couldn't connect to realms", realmsServiceException);
                            if (realmsServiceException.httpResultCode == 401) {
                                RealmsMainScreen.realmsGenericErrorScreen = new RealmsGenericErrorScreen(
                                    Component.translatable("mco.error.invalid.session.title"),
                                    Component.translatable("mco.error.invalid.session.message"),
                                    RealmsMainScreen.this.lastScreen
                                );
                                RealmsMainScreen.this.minecraft
                                    .execute(() -> RealmsMainScreen.this.minecraft.setScreen(RealmsMainScreen.realmsGenericErrorScreen));
                            } else {
                                RealmsMainScreen.this.minecraft
                                    .execute(
                                        () -> RealmsMainScreen.this.minecraft
                                            .setScreen(new RealmsGenericErrorScreen(realmsServiceException, RealmsMainScreen.this.lastScreen))
                                    );
                            }
                        }
                    }
                })
                .start();
        }
    }

    void checkParentalConsent() {
        (new Thread("MCO Compatability Checker #1") {
                @Override
                public void run() {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        Boolean boolean_ = realmsClient.mcoEnabled();
                        if (boolean_) {
                            RealmsMainScreen.LOGGER.info("Realms is available for this user");
                            RealmsMainScreen.hasParentalConsent = true;
                        } else {
                            RealmsMainScreen.LOGGER.info("Realms is not available for this user");
                            RealmsMainScreen.hasParentalConsent = false;
                            RealmsMainScreen.this.minecraft
                                .execute(() -> RealmsMainScreen.this.minecraft.setScreen(new RealmsParentalConsentScreen(RealmsMainScreen.this.lastScreen)));
                        }

                        RealmsMainScreen.checkedParentalConsent = true;
                    } catch (RealmsServiceException realmsServiceException) {
                        RealmsMainScreen.LOGGER.error("Couldn't connect to realms", realmsServiceException);
                        RealmsMainScreen.this.minecraft
                            .execute(
                                () -> RealmsMainScreen.this.minecraft
                                    .setScreen(new RealmsGenericErrorScreen(realmsServiceException, RealmsMainScreen.this.lastScreen))
                            );
                    }
                }
            })
            .start();
    }

    private void switchToStage() {
        if (RealmsClient.currentEnvironment != RealmsClient.Environment.STAGE) {
            (new Thread("MCO Stage Availability Checker #1") {
                @Override
                public void run() {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        Boolean boolean_ = realmsClient.stageAvailable();
                        if (boolean_) {
                            RealmsClient.switchToStage();
                            RealmsMainScreen.LOGGER.info("Switched to stage");
                            RealmsMainScreen.this.refreshFetcher();
                        }
                    } catch (RealmsServiceException realmsServiceException) {
                        RealmsMainScreen.LOGGER.error("Couldn't connect to Realms: {}", realmsServiceException.toString());
                    }
                }
            }).start();
        }
    }

    private void switchToLocal() {
        if (RealmsClient.currentEnvironment != RealmsClient.Environment.LOCAL) {
            (new Thread("MCO Local Availability Checker #1") {
                @Override
                public void run() {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        Boolean boolean_ = realmsClient.stageAvailable();
                        if (boolean_) {
                            RealmsClient.switchToLocal();
                            RealmsMainScreen.LOGGER.info("Switched to local");
                            RealmsMainScreen.this.refreshFetcher();
                        }
                    } catch (RealmsServiceException realmsServiceException) {
                        RealmsMainScreen.LOGGER.error("Couldn't connect to Realms: {}", realmsServiceException.toString());
                    }
                }
            }).start();
        }
    }

    private void switchToProd() {
        RealmsClient.switchToProd();
        this.refreshFetcher();
    }

    private void configureClicked(@Nullable RealmsServer realmsServer) {
        if (realmsServer != null && (this.minecraft.getUser().getUuid().equals(realmsServer.ownerUUID) || overrideConfigure)) {
            this.saveListScrollPosition();
            this.minecraft.setScreen(new RealmsConfigureWorldScreen(this, realmsServer.id));
        }
    }

    private void leaveClicked(@Nullable RealmsServer realmsServer) {
        if (realmsServer != null && !this.minecraft.getUser().getUuid().equals(realmsServer.ownerUUID)) {
            this.saveListScrollPosition();
            Component component = Component.translatable("mco.configure.world.leave.question.line1");
            Component component2 = Component.translatable("mco.configure.world.leave.question.line2");
            this.minecraft
                .setScreen(
                    new RealmsLongConfirmationScreen(
                        bl -> this.leaveServer(bl, realmsServer), RealmsLongConfirmationScreen.Type.INFO, component, component2, true
                    )
                );
        }
    }

    private void saveListScrollPosition() {
        lastScrollYPosition = (int)this.realmSelectionList.getScrollAmount();
    }

    @Nullable
    private RealmsServer getSelectedServer() {
        if (this.realmSelectionList == null) {
            return null;
        }

        RealmsMainScreen.Entry entry = this.realmSelectionList.getSelected();
        return entry != null ? entry.getServer() : null;
    }

    private void leaveServer(boolean confirmed, final RealmsServer server) {
        if (confirmed) {
            (new Thread("Realms-leave-server") {
                    @Override
                    public void run() {
                        try {
                            RealmsClient realmsClient = RealmsClient.create();
                            realmsClient.uninviteMyselfFrom(server.id);
                            RealmsMainScreen.this.minecraft.execute(() -> RealmsMainScreen.this.removeServer(server));
                        } catch (RealmsServiceException realmsServiceException) {
                            RealmsMainScreen.LOGGER.error("Couldn't configure world");
                            RealmsMainScreen.this.minecraft
                                .execute(
                                    () -> RealmsMainScreen.this.minecraft
                                        .setScreen(new RealmsGenericErrorScreen(realmsServiceException, RealmsMainScreen.this))
                                );
                        }
                    }
                })
                .start();
        }

        this.minecraft.setScreen(this);
    }

    void removeServer(RealmsServer server) {
        this.realmsServers = this.serverList.removeItem(server);
        this.realmSelectionList.children().removeIf(entry -> {
            RealmsServer realmsServer2 = entry.getServer();
            return realmsServer2 != null && realmsServer2.id == server.id;
        });
        this.realmSelectionList.setSelected((RealmsMainScreen.Entry)null);
        this.updateButtonStates(null);
        this.playButton.active = false;
    }

    void dismissNotification(UUID uuid) {
        callRealmsClient(realmsClient -> {
            realmsClient.notificationsDismiss(List.of(uuid));
            return null;
        }, object -> {
            this.notifications.removeIf(realmsNotification -> realmsNotification.dismissable() && uuid.equals(realmsNotification.uuid()));
            this.refreshRealmsSelectionList();
        });
    }

    public void resetScreen() {
        if (this.realmSelectionList != null) {
            this.realmSelectionList.setSelected((RealmsMainScreen.Entry)null);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.keyCombos.forEach(KeyCombo::reset);
            this.onClosePopup();
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    void onClosePopup() {
        if (this.shouldShowPopup() && this.popupOpenedByUser) {
            this.popupOpenedByUser = false;
        } else {
            this.minecraft.setScreen(this.lastScreen);
        }
    }

    /**
     * Called when a character is typed within the GUI element.
     * <p>
     * @return {@code true} if the event is consumed, {@code false} otherwise.
     * 
     * @param codePoint the code point of the typed character.
     * @param modifiers the keyboard modifiers.
     */
    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        this.keyCombos.forEach(keyCombo -> keyCombo.keyPressed(codePoint));
        return true;
    }

    /**
     * Renders the graphical user interface (GUI) element.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param mouseX the x-coordinate of the mouse cursor.
     * @param mouseY the y-coordinate of the mouse cursor.
     * @param partialTick the partial tick time.
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        this.realmSelectionList.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(LOGO_LOCATION, this.width / 2 - 64, 5, 0.0F, 0.0F, 128, 34, 128, 64);
        if (RealmsClient.currentEnvironment == RealmsClient.Environment.STAGE) {
            this.renderStage(guiGraphics);
        }

        if (RealmsClient.currentEnvironment == RealmsClient.Environment.LOCAL) {
            this.renderLocal(guiGraphics);
        }

        if (this.shouldShowPopup()) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
            this.drawPopup(guiGraphics, mouseX, mouseY, partialTick);
            guiGraphics.pose().popPose();
        } else {
            if (this.showingPopup) {
                this.updateButtonStates(null);
                if (!this.realmsSelectionListAdded) {
                    this.addWidget(this.realmSelectionList);
                    this.realmsSelectionListAdded = true;
                }

                this.playButton.active = this.shouldPlayButtonBeActive(this.getSelectedServer());
            }

            this.showingPopup = false;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (this.trialsAvailable && !this.createdTrial && this.shouldShowPopup()) {
            int i = 8;
            int j = 8;
            int k = 0;
            if ((Util.getMillis() / 800L & 1L) == 1L) {
                k = 8;
            }

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 110.0F);
            guiGraphics.blit(
                TRIAL_ICON_LOCATION,
                this.createTrialButton.getX() + this.createTrialButton.getWidth() - 8 - 4,
                this.createTrialButton.getY() + this.createTrialButton.getHeight() / 2 - 4,
                0.0F,
                k,
                8,
                8,
                8,
                16
            );
            guiGraphics.pose().popPose();
        }
    }

    /**
     * Called when a mouse button is clicked within the GUI element.
     * <p>
     * @return {@code true} if the event is consumed, {@code false} otherwise.
     * 
     * @param mouseX the X coordinate of the mouse.
     * @param mouseY the Y coordinate of the mouse.
     * @param button the button that was clicked.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.isOutsidePopup(mouseX, mouseY) && this.popupOpenedByUser) {
            this.popupOpenedByUser = false;
            this.justClosedPopup = true;
            return true;
        } else {
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }

    private boolean isOutsidePopup(double mouseX, double mouseY) {
        int i = this.popupX0();
        int j = this.popupY0();
        return mouseX < i - 5 || mouseX > i + 315 || mouseY < j - 5 || mouseY > j + 171;
    }

    private void drawPopup(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int i = this.popupX0();
        int j = this.popupY0();
        if (!this.showingPopup) {
            this.carouselIndex = 0;
            this.carouselTick = 0;
            this.hasSwitchedCarouselImage = true;
            this.updateButtonStates(null);
            if (this.realmsSelectionListAdded) {
                this.removeWidget(this.realmSelectionList);
                this.realmsSelectionListAdded = false;
            }

            this.minecraft.getNarrator().sayNow(POPUP_TEXT);
        }

        if (this.hasFetchedServers) {
            this.showingPopup = true;
        }

        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 0.7F);
        RenderSystem.enableBlend();
        guiGraphics.blit(DARKEN_LOCATION, 0, 44, 0.0F, 0.0F, this.width, this.height - 44, 310, 166);
        RenderSystem.disableBlend();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(POPUP_LOCATION, i, j, 0.0F, 0.0F, 310, 166, 310, 166);
        if (!teaserImages.isEmpty()) {
            guiGraphics.blit(teaserImages.get(this.carouselIndex), i + 7, j + 7, 0.0F, 0.0F, 195, 152, 195, 152);
            if (this.carouselTick % 95 < 5) {
                if (!this.hasSwitchedCarouselImage) {
                    this.carouselIndex = (this.carouselIndex + 1) % teaserImages.size();
                    this.hasSwitchedCarouselImage = true;
                }
            } else {
                this.hasSwitchedCarouselImage = false;
            }
        }

        this.formattedPopup.renderLeftAlignedNoShadow(guiGraphics, this.width / 2 + 52, j + 7, 10, 16777215);
        this.createTrialButton.render(guiGraphics, mouseX, mouseY, partialTick);
        this.buyARealmButton.render(guiGraphics, mouseX, mouseY, partialTick);
        this.closeButton.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    int popupX0() {
        return (this.width - 310) / 2;
    }

    int popupY0() {
        return this.height / 2 - 80;
    }

    public void play(@Nullable RealmsServer realmsServer, Screen lastScreen) {
        if (realmsServer != null) {
            try {
                if (!this.connectLock.tryLock(1L, TimeUnit.SECONDS)) {
                    return;
                }

                if (this.connectLock.getHoldCount() > 1) {
                    return;
                }
            } catch (InterruptedException interruptedException) {
                return;
            }

            this.dontSetConnectedToRealms = true;
            this.minecraft
                .setScreen(new RealmsLongRunningMcoTaskScreen(lastScreen, new GetServerDetailsTask(this, lastScreen, realmsServer, this.connectLock)));
        }
    }

    boolean isSelfOwnedServer(RealmsServer server) {
        return server.ownerUUID != null && server.ownerUUID.equals(this.minecraft.getUser().getUuid());
    }

    private boolean isSelfOwnedNonExpiredServer(RealmsServer server) {
        return this.isSelfOwnedServer(server) && !server.expired;
    }

    void drawExpired(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        guiGraphics.blit(EXPIRED_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < this.height - 40 && mouseY > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_EXPIRED_TOOLTIP);
        }
    }

    void drawExpiring(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, int daysLeft) {
        if (this.animTick % 20 < 10) {
            guiGraphics.blit(EXPIRES_SOON_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            guiGraphics.blit(EXPIRES_SOON_ICON_LOCATION, x, y, 10.0F, 0.0F, 10, 28, 20, 28);
        }

        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < this.height - 40 && mouseY > 32 && !this.shouldShowPopup()) {
            if (daysLeft <= 0) {
                this.setTooltipForNextRenderPass(SERVER_EXPIRES_SOON_TOOLTIP);
            } else if (daysLeft == 1) {
                this.setTooltipForNextRenderPass(SERVER_EXPIRES_IN_DAY_TOOLTIP);
            } else {
                this.setTooltipForNextRenderPass(Component.translatable("mco.selectServer.expires.days", daysLeft));
            }
        }
    }

    void drawOpen(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        guiGraphics.blit(ON_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < this.height - 40 && mouseY > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_OPEN_TOOLTIP);
        }
    }

    void drawClose(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        guiGraphics.blit(OFF_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < this.height - 40 && mouseY > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_CLOSED_TOOLTIP);
        }
    }

    void renderNews(GuiGraphics guiGraphics, int mouseX, int mouseY, boolean hasUnreadNews, int x, int y, boolean isHoveredOrFocused, boolean active) {
        boolean bl = false;
        if (mouseX >= x && mouseX <= x + 20 && mouseY >= y && mouseY <= y + 20) {
            bl = true;
        }

        if (!active) {
            guiGraphics.setColor(0.5F, 0.5F, 0.5F, 1.0F);
        }

        boolean bl2 = active && isHoveredOrFocused;
        float f = bl2 ? 20.0F : 0.0F;
        guiGraphics.blit(NEWS_LOCATION, x, y, f, 0.0F, 20, 20, 40, 20);
        if (bl && active) {
            this.setTooltipForNextRenderPass(NEWS_TOOLTIP);
        }

        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (hasUnreadNews && active) {
            int i = bl ? 0 : (int)(Math.max(0.0F, Math.max(Mth.sin((10 + this.animTick) * 0.57F), Mth.cos(this.animTick * 0.35F))) * -6.0F);
            guiGraphics.blit(INVITATION_ICONS_LOCATION, x + 10, y + 2 + i, 40.0F, 0.0F, 8, 8, 48, 16);
        }
    }

    private void renderLocal(GuiGraphics guiGraphics) {
        String string = "LOCAL!";
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(this.width / 2 - 25, 20.0F, 0.0F);
        guiGraphics.pose().mulPose(Axis.ZP.rotationDegrees(-20.0F));
        guiGraphics.pose().scale(1.5F, 1.5F, 1.5F);
        guiGraphics.drawString(this.font, "LOCAL!", 0, 0, 8388479, false);
        guiGraphics.pose().popPose();
    }

    private void renderStage(GuiGraphics guiGraphics) {
        String string = "STAGE!";
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(this.width / 2 - 25, 20.0F, 0.0F);
        guiGraphics.pose().mulPose(Axis.ZP.rotationDegrees(-20.0F));
        guiGraphics.pose().scale(1.5F, 1.5F, 1.5F);
        guiGraphics.drawString(this.font, "STAGE!", 0, 0, -256, false);
        guiGraphics.pose().popPose();
    }

    public RealmsMainScreen newScreen() {
        RealmsMainScreen realmsMainScreen = new RealmsMainScreen(this.lastScreen);
        realmsMainScreen.init(this.minecraft, this.width, this.height);
        return realmsMainScreen;
    }

    public static void updateTeaserImages(ResourceManager resourceManager) {
        Collection<ResourceLocation> collection = resourceManager.listResources(
                "textures/gui/images", resourceLocation -> resourceLocation.getPath().endsWith(".png")
            )
            .keySet();
        teaserImages = collection.stream().filter(resourceLocation -> resourceLocation.getNamespace().equals("realms")).toList();
    }

    @Environment(EnvType.CLIENT)
    class ButtonEntry extends RealmsMainScreen.Entry {
        private final Button button;
        private final int xPos = RealmsMainScreen.this.width / 2 - 75;

        public ButtonEntry(Button button) {
            this.button = button;
        }

        /**
         * Called when a mouse button is clicked within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param mouseX the X coordinate of the mouse.
         * @param mouseY the Y coordinate of the mouse.
         * @param button the button that was clicked.
         */
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            this.button.mouseClicked(mouseX, mouseY, button);
            return true;
        }

        /**
         * Called when a keyboard key is pressed within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param keyCode the key code of the pressed key.
         * @param scanCode the scan code of the pressed key.
         * @param modifiers the keyboard modifiers.
         */
        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            return this.button.keyPressed(keyCode, scanCode, modifiers) ? true : super.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
            this.button.setPosition(this.xPos, top + 4);
            this.button.render(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        public Component getNarration() {
            return this.button.getMessage();
        }
    }

    @Environment(EnvType.CLIENT)
    class CloseButton extends RealmsMainScreen.CrossButton {
        public CloseButton() {
            super(
                RealmsMainScreen.this.popupX0() + 4,
                RealmsMainScreen.this.popupY0() + 4,
                button -> RealmsMainScreen.this.onClosePopup(),
                Component.translatable("mco.selectServer.close")
            );
        }
    }

    @Environment(EnvType.CLIENT)
    static class CrossButton extends Button {
        protected CrossButton(Button.OnPress onPress, Component message) {
            this(0, 0, onPress, message);
        }

        protected CrossButton(int x, int y, Button.OnPress onPress, Component message) {
            super(x, y, 14, 14, message, onPress, DEFAULT_NARRATION);
            this.setTooltip(Tooltip.create(message));
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            float f = this.isHoveredOrFocused() ? 14.0F : 0.0F;
            guiGraphics.blit(RealmsMainScreen.CROSS_ICON_LOCATION, this.getX(), this.getY(), 0.0F, f, 14, 14, 14, 28);
        }
    }

    @Environment(EnvType.CLIENT)
    abstract class Entry extends ObjectSelectionList.Entry<RealmsMainScreen.Entry> {
        @Nullable
        public RealmsServer getServer() {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    class NewsButton extends Button {
        private static final int SIDE = 20;

        public NewsButton() {
            super(RealmsMainScreen.this.width - 115, 12, 20, 20, Component.translatable("mco.news"), button -> {
                if (RealmsMainScreen.this.newsLink != null) {
                    ConfirmLinkScreen.confirmLinkNow(RealmsMainScreen.this.newsLink, RealmsMainScreen.this, true);
                    if (RealmsMainScreen.this.hasUnreadNews) {
                        RealmsPersistence.RealmsPersistenceData realmsPersistenceData = RealmsPersistence.readFile();
                        realmsPersistenceData.hasUnreadNews = false;
                        RealmsMainScreen.this.hasUnreadNews = false;
                        RealmsPersistence.writeFile(realmsPersistenceData);
                    }
                }
            }, DEFAULT_NARRATION);
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            RealmsMainScreen.this.renderNews(
                guiGraphics, mouseX, mouseY, RealmsMainScreen.this.hasUnreadNews, this.getX(), this.getY(), this.isHoveredOrFocused(), this.active
            );
        }
    }

    @Environment(EnvType.CLIENT)
    class NotificationMessageEntry extends RealmsMainScreen.Entry {
        private static final int SIDE_MARGINS = 40;
        private static final int ITEM_HEIGHT = 36;
        private static final int OUTLINE_COLOR = -12303292;
        private final Component text;
        private final List<AbstractWidget> children = new ArrayList<>();
        @Nullable
        private final RealmsMainScreen.CrossButton dismissButton;
        private final MultiLineTextWidget textWidget;
        private final GridLayout gridLayout;
        private final FrameLayout textFrame;
        private int lastEntryWidth = -1;

        public NotificationMessageEntry(Component text, RealmsNotification notification) {
            this.text = text;
            this.gridLayout = new GridLayout();
            int i = 7;
            this.gridLayout.addChild(new ImageWidget(20, 20, RealmsMainScreen.INFO_ICON_LOCATION), 0, 0, this.gridLayout.newCellSettings().padding(7, 7, 0, 0));
            this.gridLayout.addChild(SpacerElement.width(40), 0, 0);
            this.textFrame = this.gridLayout.addChild(new FrameLayout(0, 9 * 3), 0, 1, this.gridLayout.newCellSettings().paddingTop(7));
            this.textWidget = this.textFrame
                .addChild(
                    new MultiLineTextWidget(text, RealmsMainScreen.this.font).setCentered(true).setMaxRows(3),
                    this.textFrame.newChildLayoutSettings().alignHorizontallyCenter().alignVerticallyTop()
                );
            this.gridLayout.addChild(SpacerElement.width(40), 0, 2);
            if (notification.dismissable()) {
                this.dismissButton = this.gridLayout
                    .addChild(
                        new RealmsMainScreen.CrossButton(
                            button -> RealmsMainScreen.this.dismissNotification(notification.uuid()), Component.translatable("mco.notification.dismiss")
                        ),
                        0,
                        2,
                        this.gridLayout.newCellSettings().alignHorizontallyRight().padding(0, 7, 7, 0)
                    );
            } else {
                this.dismissButton = null;
            }

            this.gridLayout.visitWidgets(this.children::add);
        }

        /**
         * Called when a keyboard key is pressed within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param keyCode the key code of the pressed key.
         * @param scanCode the scan code of the pressed key.
         * @param modifiers the keyboard modifiers.
         */
        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            return this.dismissButton != null && this.dismissButton.keyPressed(keyCode, scanCode, modifiers)
                ? true
                : super.keyPressed(keyCode, scanCode, modifiers);
        }

        private void updateEntryWidth(int entryWidth) {
            if (this.lastEntryWidth != entryWidth) {
                this.refreshLayout(entryWidth);
                this.lastEntryWidth = entryWidth;
            }
        }

        private void refreshLayout(int width) {
            int i = width - 80;
            this.textFrame.setMinWidth(i);
            this.textWidget.setMaxWidth(i);
            this.gridLayout.arrangeElements();
        }

        @Override
        public void renderBack(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            super.renderBack(guiGraphics, index, top, left, width, height, mouseX, mouseY, isMouseOver, partialTick);
            guiGraphics.renderOutline(left - 2, top - 2, width, 70, -12303292);
        }

        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
            this.gridLayout.setPosition(left, top);
            this.updateEntryWidth(width - 4);
            this.children.forEach(abstractWidget -> abstractWidget.render(guiGraphics, mouseX, mouseY, partialTick));
        }

        /**
         * Called when a mouse button is clicked within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param mouseX the X coordinate of the mouse.
         * @param mouseY the Y coordinate of the mouse.
         * @param button the button that was clicked.
         */
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.dismissButton != null) {
                this.dismissButton.mouseClicked(mouseX, mouseY, button);
            }

            return true;
        }

        @Override
        public Component getNarration() {
            return this.text;
        }
    }

    @Environment(EnvType.CLIENT)
    class PendingInvitesButton extends ImageButton {
        private static final Component TITLE = Component.translatable("mco.invites.title");
        private static final Tooltip NO_PENDING_INVITES = Tooltip.create(Component.translatable("mco.invites.nopending"));
        private static final Tooltip PENDING_INVITES = Tooltip.create(Component.translatable("mco.invites.pending"));
        private static final int WIDTH = 18;
        private static final int HEIGHT = 15;
        private static final int X_OFFSET = 10;
        private static final int INVITES_WIDTH = 8;
        private static final int INVITES_HEIGHT = 8;
        private static final int INVITES_OFFSET = 11;

        public PendingInvitesButton() {
            super(
                RealmsMainScreen.this.width / 2 + 64 + 10,
                15,
                18,
                15,
                0,
                0,
                15,
                RealmsMainScreen.INVITE_ICON_LOCATION,
                18,
                30,
                button -> RealmsMainScreen.this.minecraft.setScreen(new RealmsPendingInvitesScreen(RealmsMainScreen.this.lastScreen, TITLE)),
                TITLE
            );
            this.setTooltip(NO_PENDING_INVITES);
        }

        public void tick() {
            this.setTooltip(RealmsMainScreen.this.numberOfPendingInvites == 0 ? NO_PENDING_INVITES : PENDING_INVITES);
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
            this.drawInvitations(guiGraphics);
        }

        private void drawInvitations(GuiGraphics guiGraphics) {
            boolean bl = this.active && RealmsMainScreen.this.numberOfPendingInvites != 0;
            if (bl) {
                int i = (Math.min(RealmsMainScreen.this.numberOfPendingInvites, 6) - 1) * 8;
                int j = (int)(
                    Math.max(0.0F, Math.max(Mth.sin((10 + RealmsMainScreen.this.animTick) * 0.57F), Mth.cos(RealmsMainScreen.this.animTick * 0.35F))) * -6.0F
                );
                float f = this.isHoveredOrFocused() ? 8.0F : 0.0F;
                guiGraphics.blit(RealmsMainScreen.INVITATION_ICONS_LOCATION, this.getX() + 11, this.getY() + j, i, f, 8, 8, 48, 16);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class RealmSelectionList extends RealmsObjectSelectionList<RealmsMainScreen.Entry> {
        public RealmSelectionList() {
            super(RealmsMainScreen.this.width, RealmsMainScreen.this.height, 44, RealmsMainScreen.this.height - 64, 36);
        }

        public void setSelected(@Nullable RealmsMainScreen.Entry entry) {
            super.setSelected(entry);
            if (entry != null) {
                RealmsMainScreen.this.updateButtonStates(entry.getServer());
            } else {
                RealmsMainScreen.this.updateButtonStates(null);
            }
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        @Override
        public int getRowWidth() {
            return 300;
        }
    }

    @Environment(EnvType.CLIENT)
    interface RealmsCall<T> {
        T request(RealmsClient realmsClient) throws RealmsServiceException;
    }

    @Environment(EnvType.CLIENT)
    class ServerEntry extends RealmsMainScreen.Entry {
        private static final int SKIN_HEAD_LARGE_WIDTH = 36;
        private final RealmsServer serverData;

        public ServerEntry(RealmsServer serverData) {
            this.serverData = serverData;
        }

        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
            this.renderMcoServerItem(this.serverData, guiGraphics, left, top, mouseX, mouseY);
        }

        /**
         * Called when a mouse button is clicked within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param mouseX the X coordinate of the mouse.
         * @param mouseY the Y coordinate of the mouse.
         * @param button the button that was clicked.
         */
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                RealmsMainScreen.this.minecraft.setScreen(new RealmsCreateRealmScreen(this.serverData, RealmsMainScreen.this));
            } else if (RealmsMainScreen.this.shouldPlayButtonBeActive(this.serverData)) {
                if (Util.getMillis() - RealmsMainScreen.this.lastClickTime < 250L && this.isFocused()) {
                    RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    RealmsMainScreen.this.play(this.serverData, RealmsMainScreen.this);
                }

                RealmsMainScreen.this.lastClickTime = Util.getMillis();
            }

            return true;
        }

        /**
         * Called when a keyboard key is pressed within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param keyCode the key code of the pressed key.
         * @param scanCode the scan code of the pressed key.
         * @param modifiers the keyboard modifiers.
         */
        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (CommonInputs.selected(keyCode) && RealmsMainScreen.this.shouldPlayButtonBeActive(this.serverData)) {
                RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                RealmsMainScreen.this.play(this.serverData, RealmsMainScreen.this);
                return true;
            } else {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }

        private void renderMcoServerItem(RealmsServer realmsServer, GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
            this.renderLegacy(realmsServer, guiGraphics, x + 36, y, mouseX, mouseY);
        }

        private void renderLegacy(RealmsServer realmsServer, GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
            if (realmsServer.state == RealmsServer.State.UNINITIALIZED) {
                guiGraphics.blit(RealmsMainScreen.WORLDICON_LOCATION, x + 10, y + 6, 0.0F, 0.0F, 40, 20, 40, 20);
                float f = 0.5F + (1.0F + Mth.sin(RealmsMainScreen.this.animTick * 0.25F)) * 0.25F;
                int i = 0xFF000000 | (int)(127.0F * f) << 16 | (int)(255.0F * f) << 8 | (int)(127.0F * f);
                guiGraphics.drawCenteredString(RealmsMainScreen.this.font, RealmsMainScreen.SERVER_UNITIALIZED_TEXT, x + 10 + 40 + 75, y + 12, i);
            } else {
                int j = 225;
                int k = 2;
                this.renderStatusLights(realmsServer, guiGraphics, x, y, mouseX, mouseY, 225, 2);
                if (!"0".equals(realmsServer.serverPing.nrOfPlayers)) {
                    String string = ChatFormatting.GRAY + realmsServer.serverPing.nrOfPlayers;
                    guiGraphics.drawString(RealmsMainScreen.this.font, string, x + 207 - RealmsMainScreen.this.font.width(string), y + 3, 8421504, false);
                    if (mouseX >= x + 207 - RealmsMainScreen.this.font.width(string)
                        && mouseX <= x + 207
                        && mouseY >= y + 1
                        && mouseY <= y + 10
                        && mouseY < RealmsMainScreen.this.height - 40
                        && mouseY > 32
                        && !RealmsMainScreen.this.shouldShowPopup()) {
                        RealmsMainScreen.this.setTooltipForNextRenderPass(Component.literal(realmsServer.serverPing.playerList));
                    }
                }

                if (RealmsMainScreen.this.isSelfOwnedServer(realmsServer) && realmsServer.expired) {
                    Component component = realmsServer.expiredTrial ? RealmsMainScreen.TRIAL_EXPIRED_TEXT : RealmsMainScreen.SUBSCRIPTION_EXPIRED_TEXT;
                    int l = y + 11 + 5;
                    guiGraphics.drawString(RealmsMainScreen.this.font, component, x + 2, l + 1, 15553363, false);
                } else {
                    if (realmsServer.worldType == RealmsServer.WorldType.MINIGAME) {
                        int m = 13413468;
                        int n = RealmsMainScreen.this.font.width(RealmsMainScreen.SELECT_MINIGAME_PREFIX);
                        guiGraphics.drawString(RealmsMainScreen.this.font, RealmsMainScreen.SELECT_MINIGAME_PREFIX, x + 2, y + 12, 13413468, false);
                        guiGraphics.drawString(RealmsMainScreen.this.font, realmsServer.getMinigameName(), x + 2 + n, y + 12, 7105644, false);
                    } else {
                        guiGraphics.drawString(RealmsMainScreen.this.font, realmsServer.getDescription(), x + 2, y + 12, 7105644, false);
                    }

                    if (!RealmsMainScreen.this.isSelfOwnedServer(realmsServer)) {
                        guiGraphics.drawString(RealmsMainScreen.this.font, realmsServer.owner, x + 2, y + 12 + 11, 5000268, false);
                    }
                }

                guiGraphics.drawString(RealmsMainScreen.this.font, realmsServer.getName(), x + 2, y + 1, 16777215, false);
                RealmsUtil.renderPlayerFace(guiGraphics, x - 36, y, 32, realmsServer.ownerUUID);
            }
        }

        private void renderStatusLights(RealmsServer realmsServer, GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, int width, int height) {
            int i = x + width + 22;
            if (realmsServer.expired) {
                RealmsMainScreen.this.drawExpired(guiGraphics, i, y + height, mouseX, mouseY);
            } else if (realmsServer.state == RealmsServer.State.CLOSED) {
                RealmsMainScreen.this.drawClose(guiGraphics, i, y + height, mouseX, mouseY);
            } else if (RealmsMainScreen.this.isSelfOwnedServer(realmsServer) && realmsServer.daysLeft < 7) {
                RealmsMainScreen.this.drawExpiring(guiGraphics, i, y + height, mouseX, mouseY, realmsServer.daysLeft);
            } else if (realmsServer.state == RealmsServer.State.OPEN) {
                RealmsMainScreen.this.drawOpen(guiGraphics, i, y + height, mouseX, mouseY);
            }
        }

        @Override
        public Component getNarration() {
            return this.serverData.state == RealmsServer.State.UNINITIALIZED
                ? RealmsMainScreen.UNITIALIZED_WORLD_NARRATION
                : Component.translatable("narrator.select", this.serverData.name);
        }

        @Nullable
        @Override
        public RealmsServer getServer() {
            return this.serverData;
        }
    }

    @Environment(EnvType.CLIENT)
    class TrialEntry extends RealmsMainScreen.Entry {
        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
            this.renderTrialItem(guiGraphics, index, left, top, mouseX, mouseY);
        }

        /**
         * Called when a mouse button is clicked within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param mouseX the X coordinate of the mouse.
         * @param mouseY the Y coordinate of the mouse.
         * @param button the button that was clicked.
         */
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            RealmsMainScreen.this.popupOpenedByUser = true;
            return true;
        }

        private void renderTrialItem(GuiGraphics guiGraphics, int index, int left, int top, int mouseX, int mouseY) {
            int i = top + 8;
            int j = 0;
            boolean bl = false;
            if (left <= mouseX && mouseX <= (int)RealmsMainScreen.this.realmSelectionList.getScrollAmount() && top <= mouseY && mouseY <= top + 32) {
                bl = true;
            }

            int k = 8388479;
            if (bl && !RealmsMainScreen.this.shouldShowPopup()) {
                k = 6077788;
            }

            for (Component component : RealmsMainScreen.TRIAL_MESSAGE_LINES) {
                guiGraphics.drawCenteredString(RealmsMainScreen.this.font, component, RealmsMainScreen.this.width / 2, i + j, k);
                j += 10;
            }
        }

        @Override
        public Component getNarration() {
            return RealmsMainScreen.TRIAL_TEXT;
        }
    }
}

