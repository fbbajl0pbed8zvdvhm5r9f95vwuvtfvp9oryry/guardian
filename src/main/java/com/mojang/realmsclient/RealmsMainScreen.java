package com.mojang.realmsclient;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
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
    private static final ResourceLocation INVITATION_ICONS_LOCATION = new ResourceLocation("realms", "textures/gui/realms/invitation_icons.png");
    private static final ResourceLocation INVITE_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/invite_icon.png");
    static final ResourceLocation WORLDICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/world_icon.png");
    private static final ResourceLocation LOGO_LOCATION = new ResourceLocation("realms", "textures/gui/title/realms.png");
    private static final ResourceLocation NEWS_LOCATION = new ResourceLocation("realms", "textures/gui/realms/news_icon.png");
    private static final ResourceLocation POPUP_LOCATION = new ResourceLocation("realms", "textures/gui/realms/popup.png");
    private static final ResourceLocation DARKEN_LOCATION = new ResourceLocation("realms", "textures/gui/realms/darken.png");
    static final ResourceLocation CROSS_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/cross_icon.png");
    private static final ResourceLocation TRIAL_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/trial_icon.png");
    static final ResourceLocation INFO_ICON_LOCATION = new ResourceLocation("minecraft", "textures/gui/info_icon.png");
    static final Component NO_PENDING_INVITES_TEXT = Component.translatable("mco.invites.nopending");
    static final Component PENDING_INVITES_TEXT = Component.translatable("mco.invites.pending");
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
                .bounds(this.width - 90, 6, 80, 20)
                .build()
        );
    }

    public void addMiddleButtons() {
        this.createTrialButton = this.addRenderableWidget(Button.builder(Component.translatable("mco.selectServer.trial"), button -> {
            if (this.trialsAvailable && !this.createdTrial) {
                Util.getPlatform().openUri("https://aka.ms/startjavarealmstrial");
                this.minecraft.setScreen(this.lastScreen);
            }
        }).bounds(this.width / 2 + 52, this.popupY0() + 137 - 20, 98, 20).build());
        this.buyARealmButton = this.addRenderableWidget(
            Button.builder(Component.translatable("mco.selectServer.buy"), button -> Util.getPlatform().openUri("https://aka.ms/BuyJavaRealms"))
                .bounds(this.width / 2 + 52, this.popupY0() + 160 - 20, 98, 20)
                .build()
        );
        this.closeButton = this.addRenderableWidget(new RealmsMainScreen.CloseButton());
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
            this.closeButton.visible = this.shouldShowPopup() && this.popupOpenedByUser;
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
                        bl -> this.leaveServer(bl, realmsServer), RealmsLongConfirmationScreen.Type.Info, component, component2, true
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

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        this.keyCombos.forEach(keyCombo -> keyCombo.keyPressed(codePoint));
        return true;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        this.realmSelectionList.render(poseStack, mouseX, mouseY, partialTick);
        this.drawRealmsLogo(poseStack, this.width / 2 - 50, 7);
        if (RealmsClient.currentEnvironment == RealmsClient.Environment.STAGE) {
            this.renderStage(poseStack);
        }

        if (RealmsClient.currentEnvironment == RealmsClient.Environment.LOCAL) {
            this.renderLocal(poseStack);
        }

        if (this.shouldShowPopup()) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 100.0F);
            this.drawPopup(poseStack);
            poseStack.popPose();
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

        super.render(poseStack, mouseX, mouseY, partialTick);
        if (this.trialsAvailable && !this.createdTrial && this.shouldShowPopup()) {
            RenderSystem.setShaderTexture(0, TRIAL_ICON_LOCATION);
            int i = 8;
            int j = 8;
            int k = 0;
            if ((Util.getMillis() / 800L & 1L) == 1L) {
                k = 8;
            }

            GuiComponent.blit(
                poseStack,
                this.createTrialButton.getX() + this.createTrialButton.getWidth() - 8 - 4,
                this.createTrialButton.getY() + this.createTrialButton.getHeight() / 2 - 4,
                0.0F,
                k,
                8,
                8,
                8,
                16
            );
        }
    }

    private void drawRealmsLogo(PoseStack poseStack, int x, int y) {
        RenderSystem.setShaderTexture(0, LOGO_LOCATION);
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        GuiComponent.blit(poseStack, x * 2, y * 2 - 5, 0.0F, 0.0F, 200, 50, 200, 50);
        poseStack.popPose();
    }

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

    private void drawPopup(PoseStack poseStack) {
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

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.7F);
        RenderSystem.enableBlend();
        RenderSystem.setShaderTexture(0, DARKEN_LOCATION);
        int k = 0;
        int l = 32;
        GuiComponent.blit(poseStack, 0, 32, 0.0F, 0.0F, this.width, this.height - 40 - 32, 310, 166);
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, POPUP_LOCATION);
        GuiComponent.blit(poseStack, i, j, 0.0F, 0.0F, 310, 166, 310, 166);
        if (!teaserImages.isEmpty()) {
            RenderSystem.setShaderTexture(0, teaserImages.get(this.carouselIndex));
            GuiComponent.blit(poseStack, i + 7, j + 7, 0.0F, 0.0F, 195, 152, 195, 152);
            if (this.carouselTick % 95 < 5) {
                if (!this.hasSwitchedCarouselImage) {
                    this.carouselIndex = (this.carouselIndex + 1) % teaserImages.size();
                    this.hasSwitchedCarouselImage = true;
                }
            } else {
                this.hasSwitchedCarouselImage = false;
            }
        }

        this.formattedPopup.renderLeftAlignedNoShadow(poseStack, this.width / 2 + 52, j + 7, 10, 16777215);
    }

    int popupX0() {
        return (this.width - 310) / 2;
    }

    int popupY0() {
        return this.height / 2 - 80;
    }

    void drawInvitationPendingIcon(PoseStack poseStack, int mouseX, int mouseY, int x, int y, boolean isHoveredOrFocused, boolean active) {
        int i = this.numberOfPendingInvites;
        boolean bl = this.inPendingInvitationArea(mouseX, mouseY);
        boolean bl2 = active && isHoveredOrFocused;
        if (bl2) {
            float f = 0.25F + (1.0F + Mth.sin(this.animTick * 0.5F)) * 0.25F;
            int j = 0xFF000000 | (int)(f * 64.0F) << 16 | (int)(f * 64.0F) << 8 | (int)(f * 64.0F) << 0;
            int k = x - 2;
            int l = x + 16;
            int m = y + 1;
            int n = y + 16;
            fillGradient(poseStack, k, m, l, n, j, j);
            j = 0xFF000000 | (int)(f * 255.0F) << 16 | (int)(f * 255.0F) << 8 | (int)(f * 255.0F) << 0;
            fillGradient(poseStack, k, y, l, y + 1, j, j);
            fillGradient(poseStack, k - 1, y, k, n + 1, j, j);
            fillGradient(poseStack, l, y, l + 1, n, j, j);
            fillGradient(poseStack, k, n, l + 1, n + 1, j, j);
        }

        RenderSystem.setShaderTexture(0, INVITE_ICON_LOCATION);
        boolean bl3 = active && isHoveredOrFocused;
        float g = bl3 ? 16.0F : 0.0F;
        GuiComponent.blit(poseStack, x, y - 6, g, 0.0F, 15, 25, 31, 25);
        boolean bl4 = active && i != 0;
        if (bl4) {
            int o = (Math.min(i, 6) - 1) * 8;
            int p = (int)(Math.max(0.0F, Math.max(Mth.sin((10 + this.animTick) * 0.57F), Mth.cos(this.animTick * 0.35F))) * -6.0F);
            RenderSystem.setShaderTexture(0, INVITATION_ICONS_LOCATION);
            float h = bl ? 8.0F : 0.0F;
            GuiComponent.blit(poseStack, x + 4, y + 4 + p, o, h, 8, 8, 48, 16);
        }

        int q = mouseX + 12;
        int r = mouseY;
        boolean bl5 = active && bl;
        if (bl5) {
            Component component = i == 0 ? NO_PENDING_INVITES_TEXT : PENDING_INVITES_TEXT;
            int s = this.font.width(component);
            fillGradient(poseStack, q - 3, r - 3, q + s + 3, r + 8 + 3, -1073741824, -1073741824);
            this.font.drawShadow(poseStack, component, q, r, -1);
        }
    }

    private boolean inPendingInvitationArea(double mouseX, double mouseY) {
        int i = this.width / 2 + 50;
        int j = this.width / 2 + 66;
        int k = 11;
        int l = 23;
        if (this.numberOfPendingInvites != 0) {
            i -= 3;
            j += 3;
            k -= 5;
            l += 5;
        }

        return i <= mouseX && mouseX <= j && k <= mouseY && mouseY <= l;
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

    void drawExpired(PoseStack poseStack, int x, int y, int mouseX, int mouseY) {
        RenderSystem.setShaderTexture(0, EXPIRED_ICON_LOCATION);
        GuiComponent.blit(poseStack, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < this.height - 40 && mouseY > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_EXPIRED_TOOLTIP);
        }
    }

    void drawExpiring(PoseStack poseStack, int x, int y, int mouseX, int mouseY, int daysLeft) {
        RenderSystem.setShaderTexture(0, EXPIRES_SOON_ICON_LOCATION);
        if (this.animTick % 20 < 10) {
            GuiComponent.blit(poseStack, x, y, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            GuiComponent.blit(poseStack, x, y, 10.0F, 0.0F, 10, 28, 20, 28);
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

    void drawOpen(PoseStack poseStack, int x, int y, int mouseX, int mouseY) {
        RenderSystem.setShaderTexture(0, ON_ICON_LOCATION);
        GuiComponent.blit(poseStack, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < this.height - 40 && mouseY > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_OPEN_TOOLTIP);
        }
    }

    void drawClose(PoseStack poseStack, int x, int y, int mouseX, int mouseY) {
        RenderSystem.setShaderTexture(0, OFF_ICON_LOCATION);
        GuiComponent.blit(poseStack, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < this.height - 40 && mouseY > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_CLOSED_TOOLTIP);
        }
    }

    void renderNews(PoseStack poseStack, int mouseX, int mouseY, boolean hasUnreadNews, int x, int y, boolean isHoveredOrFocused, boolean active) {
        boolean bl = false;
        if (mouseX >= x && mouseX <= x + 20 && mouseY >= y && mouseY <= y + 20) {
            bl = true;
        }

        RenderSystem.setShaderTexture(0, NEWS_LOCATION);
        if (!active) {
            RenderSystem.setShaderColor(0.5F, 0.5F, 0.5F, 1.0F);
        }

        boolean bl2 = active && isHoveredOrFocused;
        float f = bl2 ? 20.0F : 0.0F;
        GuiComponent.blit(poseStack, x, y, f, 0.0F, 20, 20, 40, 20);
        if (bl && active) {
            this.setTooltipForNextRenderPass(NEWS_TOOLTIP);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (hasUnreadNews && active) {
            int i = bl ? 0 : (int)(Math.max(0.0F, Math.max(Mth.sin((10 + this.animTick) * 0.57F), Mth.cos(this.animTick * 0.35F))) * -6.0F);
            RenderSystem.setShaderTexture(0, INVITATION_ICONS_LOCATION);
            GuiComponent.blit(poseStack, x + 10, y + 2 + i, 40.0F, 0.0F, 8, 8, 48, 16);
        }
    }

    private void renderLocal(PoseStack poseStack) {
        String string = "LOCAL!";
        poseStack.pushPose();
        poseStack.translate(this.width / 2 - 25, 20.0F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-20.0F));
        poseStack.scale(1.5F, 1.5F, 1.5F);
        this.font.draw(poseStack, "LOCAL!", 0.0F, 0.0F, 8388479);
        poseStack.popPose();
    }

    private void renderStage(PoseStack poseStack) {
        String string = "STAGE!";
        poseStack.pushPose();
        poseStack.translate(this.width / 2 - 25, 20.0F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-20.0F));
        poseStack.scale(1.5F, 1.5F, 1.5F);
        this.font.draw(poseStack, "STAGE!", 0.0F, 0.0F, -256);
        poseStack.popPose();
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

    private void pendingButtonPress(Button button) {
        this.minecraft.setScreen(new RealmsPendingInvitesScreen(this.lastScreen));
    }

    @Environment(EnvType.CLIENT)
    class ButtonEntry extends RealmsMainScreen.Entry {
        private final Button button;
        private final int xPos = RealmsMainScreen.this.width / 2 - 75;

        public ButtonEntry(Button button) {
            this.button = button;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return this.button.isMouseOver(mouseX, mouseY) ? this.button.mouseClicked(mouseX, mouseY, button) : false;
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            return this.button.keyPressed(keyCode, scanCode, modifiers) ? true : super.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public void render(
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            this.button.setPosition(this.xPos, top + 4);
            this.button.render(poseStack, mouseX, mouseY, partialTick);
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
        public void renderWidget(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
            RenderSystem.setShaderTexture(0, RealmsMainScreen.CROSS_ICON_LOCATION);
            float f = this.isHoveredOrFocused() ? 14.0F : 0.0F;
            blit(poseStack, this.getX(), this.getY(), 0.0F, f, 14, 14, 14, 28);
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
        public NewsButton() {
            super(RealmsMainScreen.this.width - 115, 6, 20, 20, Component.translatable("mco.news"), button -> {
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
        public void renderWidget(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
            RealmsMainScreen.this.renderNews(
                poseStack, mouseX, mouseY, RealmsMainScreen.this.hasUnreadNews, this.getX(), this.getY(), this.isHoveredOrFocused(), this.active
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
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            super.renderBack(poseStack, index, top, left, width, height, mouseX, mouseY, isMouseOver, partialTick);
            GuiComponent.renderOutline(poseStack, left - 2, top - 2, width, 70, -12303292);
        }

        @Override
        public void render(
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            this.gridLayout.setPosition(left, top);
            this.updateEntryWidth(width - 4);
            this.children.forEach(abstractWidget -> abstractWidget.render(poseStack, mouseX, mouseY, partialTick));
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return this.dismissButton != null && this.dismissButton.mouseClicked(mouseX, mouseY, button) ? true : super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public Component getNarration() {
            return this.text;
        }
    }

    @Environment(EnvType.CLIENT)
    class PendingInvitesButton extends Button {
        public PendingInvitesButton() {
            super(RealmsMainScreen.this.width / 2 + 50, 6, 22, 22, CommonComponents.EMPTY, RealmsMainScreen.this::pendingButtonPress, DEFAULT_NARRATION);
        }

        public void tick() {
            this.setMessage(
                RealmsMainScreen.this.numberOfPendingInvites == 0 ? RealmsMainScreen.NO_PENDING_INVITES_TEXT : RealmsMainScreen.PENDING_INVITES_TEXT
            );
        }

        @Override
        public void renderWidget(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
            RealmsMainScreen.this.drawInvitationPendingIcon(poseStack, mouseX, mouseY, this.getX(), this.getY(), this.isHoveredOrFocused(), this.active);
        }
    }

    @Environment(EnvType.CLIENT)
    class RealmSelectionList extends RealmsObjectSelectionList<RealmsMainScreen.Entry> {
        public RealmSelectionList() {
            super(RealmsMainScreen.this.width, RealmsMainScreen.this.height, 32, RealmsMainScreen.this.height - 64, 36);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (keyCode == 257 || keyCode == 32 || keyCode == 335) {
                RealmsMainScreen.Entry entry = this.getSelected();
                if (entry == null) {
                    return super.keyPressed(keyCode, scanCode, modifiers);
                }

                entry.keyPressed(keyCode, scanCode, modifiers);
            }

            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0 && mouseX < this.getScrollbarPosition() && mouseY >= this.y0 && mouseY <= this.y1) {
                int i = RealmsMainScreen.this.realmSelectionList.getRowLeft();
                int j = this.getScrollbarPosition();
                int k = (int)Math.floor(mouseY - this.y0) - this.headerHeight + (int)this.getScrollAmount() - 4;
                int l = k / this.itemHeight;
                if (mouseX >= i && mouseX <= j && l >= 0 && k >= 0 && l < this.getItemCount()) {
                    this.itemClicked(k, l, mouseX, mouseY, this.width, button);
                    this.selectItem(l);
                }

                return true;
            } else {
                return super.mouseClicked(mouseX, mouseY, button);
            }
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
        public void itemClicked(int i, int index, double mouseX, double mouseY, int j, int button) {
            RealmsMainScreen.Entry entry = this.getEntry(index);
            if (!entry.mouseClicked(mouseX, mouseY, button)) {
                if (entry instanceof RealmsMainScreen.TrialEntry) {
                    RealmsMainScreen.this.popupOpenedByUser = true;
                } else {
                    RealmsServer realmsServer = entry.getServer();
                    if (realmsServer != null) {
                        if (realmsServer.state == RealmsServer.State.UNINITIALIZED) {
                            Minecraft.getInstance().setScreen(new RealmsCreateRealmScreen(realmsServer, RealmsMainScreen.this));
                        } else {
                            if (RealmsMainScreen.this.shouldPlayButtonBeActive(realmsServer)) {
                                if (Util.getMillis() - RealmsMainScreen.this.lastClickTime < 250L && this.isSelectedItem(index)) {
                                    RealmsMainScreen.this.play(realmsServer, RealmsMainScreen.this);
                                }

                                RealmsMainScreen.this.lastClickTime = Util.getMillis();
                            }
                        }
                    }
                }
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
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            this.renderMcoServerItem(this.serverData, poseStack, left, top, mouseX, mouseY);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                RealmsMainScreen.this.minecraft.setScreen(new RealmsCreateRealmScreen(this.serverData, RealmsMainScreen.this));
            }

            return true;
        }

        private void renderMcoServerItem(RealmsServer realmsServer, PoseStack poseStack, int x, int y, int mouseX, int mouseY) {
            this.renderLegacy(realmsServer, poseStack, x + 36, y, mouseX, mouseY);
        }

        private void renderLegacy(RealmsServer realmsServer, PoseStack poseStack, int x, int y, int mouseX, int mouseY) {
            if (realmsServer.state == RealmsServer.State.UNINITIALIZED) {
                RenderSystem.setShaderTexture(0, RealmsMainScreen.WORLDICON_LOCATION);
                GuiComponent.blit(poseStack, x + 10, y + 6, 0.0F, 0.0F, 40, 20, 40, 20);
                float f = 0.5F + (1.0F + Mth.sin(RealmsMainScreen.this.animTick * 0.25F)) * 0.25F;
                int i = 0xFF000000 | (int)(127.0F * f) << 16 | (int)(255.0F * f) << 8 | (int)(127.0F * f);
                GuiComponent.drawCenteredString(poseStack, RealmsMainScreen.this.font, RealmsMainScreen.SERVER_UNITIALIZED_TEXT, x + 10 + 40 + 75, y + 12, i);
            } else {
                int j = 225;
                int k = 2;
                this.renderStatusLights(realmsServer, poseStack, x, y, mouseX, mouseY, 225, 2);
                if (!"0".equals(realmsServer.serverPing.nrOfPlayers)) {
                    String string = ChatFormatting.GRAY + realmsServer.serverPing.nrOfPlayers;
                    RealmsMainScreen.this.font.draw(poseStack, string, x + 207 - RealmsMainScreen.this.font.width(string), y + 3, 8421504);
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
                    RealmsMainScreen.this.font.draw(poseStack, component, x + 2, l + 1, 15553363);
                } else {
                    if (realmsServer.worldType == RealmsServer.WorldType.MINIGAME) {
                        int m = 13413468;
                        int n = RealmsMainScreen.this.font.width(RealmsMainScreen.SELECT_MINIGAME_PREFIX);
                        RealmsMainScreen.this.font.draw(poseStack, RealmsMainScreen.SELECT_MINIGAME_PREFIX, x + 2, y + 12, 13413468);
                        RealmsMainScreen.this.font.draw(poseStack, realmsServer.getMinigameName(), x + 2 + n, y + 12, 7105644);
                    } else {
                        RealmsMainScreen.this.font.draw(poseStack, realmsServer.getDescription(), x + 2, y + 12, 7105644);
                    }

                    if (!RealmsMainScreen.this.isSelfOwnedServer(realmsServer)) {
                        RealmsMainScreen.this.font.draw(poseStack, realmsServer.owner, x + 2, y + 12 + 11, 5000268);
                    }
                }

                RealmsMainScreen.this.font.draw(poseStack, realmsServer.getName(), x + 2, y + 1, 16777215);
                RealmsUtil.renderPlayerFace(poseStack, x - 36, y, 32, realmsServer.ownerUUID);
            }
        }

        private void renderStatusLights(RealmsServer server, PoseStack poseStack, int x, int y, int mouseX, int mouseY, int i, int j) {
            int k = x + i + 22;
            if (server.expired) {
                RealmsMainScreen.this.drawExpired(poseStack, k, y + j, mouseX, mouseY);
            } else if (server.state == RealmsServer.State.CLOSED) {
                RealmsMainScreen.this.drawClose(poseStack, k, y + j, mouseX, mouseY);
            } else if (RealmsMainScreen.this.isSelfOwnedServer(server) && server.daysLeft < 7) {
                RealmsMainScreen.this.drawExpiring(poseStack, k, y + j, mouseX, mouseY, server.daysLeft);
            } else if (server.state == RealmsServer.State.OPEN) {
                RealmsMainScreen.this.drawOpen(poseStack, k, y + j, mouseX, mouseY);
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
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            this.renderTrialItem(poseStack, index, left, top, mouseX, mouseY);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            RealmsMainScreen.this.popupOpenedByUser = true;
            return true;
        }

        private void renderTrialItem(PoseStack poseStack, int index, int left, int top, int mouseX, int mouseY) {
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
                GuiComponent.drawCenteredString(poseStack, RealmsMainScreen.this.font, component, RealmsMainScreen.this.width / 2, i + j, k);
                j += 10;
            }
        }

        @Override
        public Component getNarration() {
            return RealmsMainScreen.TRIAL_TEXT;
        }
    }
}

