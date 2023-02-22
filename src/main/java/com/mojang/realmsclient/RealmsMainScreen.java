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
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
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
import net.minecraft.network.chat.FormattedText;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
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
    static final List<Component> TRIAL_MESSAGE_LINES = ImmutableList.of(Component.translatable("mco.trial.message.line1"), Component.translatable("mco.trial.message.line2"));
    static final Component SERVER_UNITIALIZED_TEXT = Component.translatable("mco.selectServer.uninitialized");
    static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredList");
    private static final Component SUBSCRIPTION_RENEW_TEXT = Component.translatable("mco.selectServer.expiredRenew");
    static final Component TRIAL_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredTrial");
    static final Component SELECT_MINIGAME_PREFIX;
    private static final Component POPUP_TEXT;
    private static final Component PLAY_TEXT;
    private static final Component LEAVE_SERVER_TEXT;
    private static final Component CONFIGURE_SERVER_TEXT;
    private static final Component SERVER_EXPIRED_TOOLTIP;
    private static final Component SERVER_EXPIRES_SOON_TOOLTIP;
    private static final Component SERVER_EXPIRES_IN_DAY_TOOLTIP;
    private static final Component SERVER_OPEN_TOOLTIP;
    private static final Component SERVER_CLOSED_TOOLTIP;
    private static final Component NEWS_TOOLTIP;
    static final Component UNITIALIZED_WORLD_NARRATION;
    static final Component TRIAL_TEXT;
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_TOP_ROW_WIDTH = 308;
    private static final int BUTTON_BOTTOM_ROW_WIDTH = 204;
    private static final int FOOTER_HEIGHT = 64;
    private static List<ResourceLocation> teaserImages;
    @Nullable
    private DataFetcher.Subscription dataSubscription;
    private RealmsServerList serverList;
    private final Set<UUID> handledSeenNotifications = new HashSet();
    private static boolean overrideConfigure;
    private static int lastScrollYPosition;
    static volatile boolean hasParentalConsent;
    static volatile boolean checkedParentalConsent;
    static volatile boolean checkedClientCompatability;
    @Nullable
    static Screen realmsGenericErrorScreen;
    private static boolean regionsPinged;
    private final RateLimiter inviteNarrationLimiter;
    private boolean dontSetConnectedToRealms;
    final Screen lastScreen;
    RealmSelectionList realmSelectionList;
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
    private MultiLineLabel formattedPopup;
    private final List<RealmsNotification> notifications;
    private Button showPopupButton;
    private PendingInvitesButton pendingInvitesButton;
    private Button newsButton;
    private Button createTrialButton;
    private Button buyARealmButton;
    private Button closeButton;

    public RealmsMainScreen(Screen screen) {
        super(GameNarrator.NO_TITLE);
        this.formattedPopup = MultiLineLabel.EMPTY;
        this.notifications = new ArrayList();
        this.lastScreen = screen;
        this.inviteNarrationLimiter = RateLimiter.create(0.01666666753590107);
    }

    private boolean shouldShowMessageInList() {
        if (hasParentalConsent() && this.hasFetchedServers) {
            if (this.trialsAvailable && !this.createdTrial) {
                return true;
            } else {
                Iterator var1 = this.realmsServers.iterator();

                RealmsServer realmsServer;
                do {
                    if (!var1.hasNext()) {
                        return true;
                    }

                    realmsServer = (RealmsServer)var1.next();
                } while(!realmsServer.ownerUUID.equals(this.minecraft.getUser().getUuid()));

                return false;
            }
        } else {
            return false;
        }
    }

    public boolean shouldShowPopup() {
        if (hasParentalConsent() && this.hasFetchedServers) {
            return this.popupOpenedByUser ? true : this.realmsServers.isEmpty();
        } else {
            return false;
        }
    }

    public void init() {
        this.keyCombos = Lists.newArrayList((Object[])(new KeyCombo(new char[]{'3', '2', '1', '4', '5', '6'}, () -> {
            overrideConfigure = !overrideConfigure;
        }), new KeyCombo(new char[]{'9', '8', '7', '1', '2', '3'}, () -> {
            if (RealmsClient.currentEnvironment == RealmsClient.Environment.STAGE) {
                this.switchToProd();
            } else {
                this.switchToStage();
            }

        }), new KeyCombo(new char[]{'9', '8', '7', '4', '5', '6'}, () -> {
            if (RealmsClient.currentEnvironment == RealmsClient.Environment.LOCAL) {
                this.switchToProd();
            } else {
                this.switchToLocal();
            }

        })));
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
            this.realmSelectionList = new RealmSelectionList();
            if (lastScrollYPosition != -1) {
                this.realmSelectionList.setScrollAmount((double)lastScrollYPosition);
            }

            this.addWidget(this.realmSelectionList);
            this.realmsSelectionListAdded = true;
            this.setInitialFocus(this.realmSelectionList);
            this.addMiddleButtons();
            this.addFooterButtons();
            this.addTopButtons();
            this.updateButtonStates((RealmsServer)null);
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
        this.pendingInvitesButton = (PendingInvitesButton)this.addRenderableWidget(new PendingInvitesButton());
        this.newsButton = (Button)this.addRenderableWidget(new NewsButton());
        this.showPopupButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable("mco.selectServer.purchase"), (button) -> {
            this.popupOpenedByUser = !this.popupOpenedByUser;
        }).bounds(this.width - 90, 6, 80, 20).build());
    }

    public void addMiddleButtons() {
        this.createTrialButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable("mco.selectServer.trial"), (button) -> {
            if (this.trialsAvailable && !this.createdTrial) {
                Util.getPlatform().openUri("https://aka.ms/startjavarealmstrial");
                this.minecraft.setScreen(this.lastScreen);
            }
        }).bounds(this.width / 2 + 52, this.popupY0() + 137 - 20, 98, 20).build());
        this.buyARealmButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable("mco.selectServer.buy"), (button) -> {
            Util.getPlatform().openUri("https://aka.ms/BuyJavaRealms");
        }).bounds(this.width / 2 + 52, this.popupY0() + 160 - 20, 98, 20).build());
        this.closeButton = (Button)this.addRenderableWidget(new CloseButton());
    }

    public void addFooterButtons() {
        this.playButton = Button.builder(PLAY_TEXT, (button) -> {
            this.play(this.getSelectedServer(), this);
        }).width(100).build();
        this.configureButton = Button.builder(CONFIGURE_SERVER_TEXT, (button) -> {
            this.configureClicked(this.getSelectedServer());
        }).width(100).build();
        this.renewButton = Button.builder(SUBSCRIPTION_RENEW_TEXT, (button) -> {
            this.onRenew(this.getSelectedServer());
        }).width(100).build();
        this.leaveButton = Button.builder(LEAVE_SERVER_TEXT, (button) -> {
            this.leaveClicked(this.getSelectedServer());
        }).width(100).build();
        this.backButton = Button.builder(CommonComponents.GUI_BACK, (button) -> {
            if (!this.justClosedPopup) {
                this.minecraft.setScreen(this.lastScreen);
            }

        }).width(100).build();
        GridLayout gridLayout = new GridLayout();
        GridLayout.RowHelper rowHelper = gridLayout.createRowHelper(1);
        LinearLayout linearLayout = (LinearLayout)rowHelper.addChild(new LinearLayout(308, 20, LinearLayout.Orientation.HORIZONTAL), rowHelper.newCellSettings().paddingBottom(4));
        linearLayout.addChild(this.playButton);
        linearLayout.addChild(this.configureButton);
        linearLayout.addChild(this.renewButton);
        LinearLayout linearLayout2 = (LinearLayout)rowHelper.addChild(new LinearLayout(204, 20, LinearLayout.Orientation.HORIZONTAL), rowHelper.newCellSettings().alignHorizontallyCenter());
        linearLayout2.addChild(this.leaveButton);
        linearLayout2.addChild(this.backButton);
        gridLayout.visitWidgets((guiEventListener) -> {
            AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(guiEventListener);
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
            hideWidgets(new AbstractWidget[]{this.playButton, this.renewButton, this.configureButton, this.createTrialButton, this.buyARealmButton, this.closeButton, this.newsButton, this.pendingInvitesButton, this.showPopupButton, this.leaveButton});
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

    public void tick() {
        super.tick();
        if (this.pendingInvitesButton != null) {
            this.pendingInvitesButton.tick();
        }

        this.justClosedPopup = false;
        ++this.animTick;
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
            ++this.carouselTick;
        }

        if (this.showPopupButton != null) {
            this.showPopupButton.visible = this.shouldShowPopupButton();
            this.showPopupButton.active = this.showPopupButton.visible;
        }

    }

    private DataFetcher.Subscription initDataFetcher(RealmsDataFetcher realmsDataFetcher) {
        DataFetcher.Subscription subscription = realmsDataFetcher.dataFetcher.createSubscription();
        subscription.subscribe(realmsDataFetcher.serverListUpdateTask, (list) -> {
            List<RealmsServer> list2 = this.serverList.updateServersList(list);
            boolean bl = false;
            Iterator var4 = list2.iterator();

            while(var4.hasNext()) {
                RealmsServer realmsServer = (RealmsServer)var4.next();
                if (this.isSelfOwnedNonExpiredServer(realmsServer)) {
                    bl = true;
                }
            }

            this.realmsServers = list2;
            this.refreshRealmsSelectionList();
            if (!regionsPinged && bl) {
                regionsPinged = true;
                this.pingRegions();
            }

        });
        callRealmsClient(RealmsClient::getNotifications, (list) -> {
            this.notifications.clear();
            this.notifications.addAll(list);
            this.refreshRealmsSelectionList();
        });
        subscription.subscribe(realmsDataFetcher.pendingInvitesTask, (integer) -> {
            this.numberOfPendingInvites = integer;
            if (this.numberOfPendingInvites > 0 && this.inviteNarrationLimiter.tryAcquire(1)) {
                this.minecraft.getNarrator().sayNow((Component)Component.translatable("mco.configure.world.invite.narration", this.numberOfPendingInvites));
            }

        });
        subscription.subscribe(realmsDataFetcher.trialAvailabilityTask, (boolean_) -> {
            if (!this.createdTrial) {
                if (boolean_ != this.trialsAvailable && this.shouldShowPopup()) {
                    this.trialsAvailable = boolean_;
                    this.showingPopup = false;
                } else {
                    this.trialsAvailable = boolean_;
                }

            }
        });
        subscription.subscribe(realmsDataFetcher.liveStatsTask, (realmsServerPlayerLists) -> {
            Iterator var2 = realmsServerPlayerLists.servers.iterator();

            while(true) {
                while(var2.hasNext()) {
                    RealmsServerPlayerList realmsServerPlayerList = (RealmsServerPlayerList)var2.next();
                    Iterator var4 = this.realmsServers.iterator();

                    while(var4.hasNext()) {
                        RealmsServer realmsServer = (RealmsServer)var4.next();
                        if (realmsServer.id == realmsServerPlayerList.serverId) {
                            realmsServer.updateServerPing(realmsServerPlayerList);
                            break;
                        }
                    }
                }

                return;
            }
        });
        subscription.subscribe(realmsDataFetcher.newsTask, (realmsNews) -> {
            realmsDataFetcher.newsManager.updateUnreadNews(realmsNews);
            this.hasUnreadNews = realmsDataFetcher.newsManager.hasUnreadNews();
            this.newsLink = realmsDataFetcher.newsManager.newsLink();
            this.updateButtonStates((RealmsServer)null);
        });
        return subscription;
    }

    private static <T> void callRealmsClient(RealmsCall<T> realmsCall, Consumer<T> consumer) {
        Minecraft minecraft = Minecraft.getInstance();
        CompletableFuture.supplyAsync(() -> {
            try {
                return realmsCall.request(RealmsClient.create(minecraft));
            } catch (RealmsServiceException var3) {
                throw new RuntimeException(var3);
            }
        }).thenAcceptAsync(consumer, minecraft).exceptionally((throwable) -> {
            LOGGER.error("Failed to execute call to Realms Service", throwable);
            return null;
        });
    }

    private void refreshRealmsSelectionList() {
        boolean bl = !this.hasFetchedServers;
        if (bl) {
            this.hasFetchedServers = true;
        }

        this.realmSelectionList.clear();
        List<UUID> list = new ArrayList();
        Iterator var3 = this.notifications.iterator();

        while(var3.hasNext()) {
            RealmsNotification realmsNotification = (RealmsNotification)var3.next();
            this.addEntriesForNotification(this.realmSelectionList, realmsNotification);
            if (!realmsNotification.seen() && !this.handledSeenNotifications.contains(realmsNotification.uuid())) {
                list.add(realmsNotification.uuid());
            }
        }

        if (!list.isEmpty()) {
            callRealmsClient((realmsClient) -> {
                realmsClient.notificationsSeen(list);
                return null;
            }, (object) -> {
                this.handledSeenNotifications.addAll(list);
            });
        }

        if (this.shouldShowMessageInList()) {
            this.realmSelectionList.addEntry(new TrialEntry());
        }

        Entry entry = null;
        RealmsServer realmsServer = this.getSelectedServer();
        Iterator var5 = this.realmsServers.iterator();

        while(var5.hasNext()) {
            RealmsServer realmsServer2 = (RealmsServer)var5.next();
            ServerEntry serverEntry = new ServerEntry(realmsServer2);
            this.realmSelectionList.addEntry(serverEntry);
            if (realmsServer != null && realmsServer.id == realmsServer2.id) {
                entry = serverEntry;
            }
        }

        if (bl) {
            this.updateButtonStates((RealmsServer)null);
        } else {
            this.realmSelectionList.setSelected((Entry)entry);
        }

    }

    private void addEntriesForNotification(RealmSelectionList realmSelectionList, RealmsNotification realmsNotification) {
        if (realmsNotification instanceof RealmsNotification.VisitUrl visitUrl) {
            realmSelectionList.addEntry(new NotificationMessageEntry(visitUrl.getMessage(), visitUrl));
            realmSelectionList.addEntry(new ButtonEntry(visitUrl.buildOpenLinkButton(this)));
        }

    }

    void refreshFetcher() {
        if (this.dataSubscription != null) {
            this.dataSubscription.reset();
        }

    }

    private void pingRegions() {
        (new Thread(() -> {
            List<RegionPingResult> list = Ping.pingAllRegions();
            RealmsClient realmsClient = RealmsClient.create();
            PingResult pingResult = new PingResult();
            pingResult.pingResults = list;
            pingResult.worldIds = this.getOwnedNonExpiredWorldIds();

            try {
                realmsClient.sendPingResults(pingResult);
            } catch (Throwable var5) {
                LOGGER.warn("Could not send ping result to Realms: ", var5);
            }

        })).start();
    }

    private List<Long> getOwnedNonExpiredWorldIds() {
        List<Long> list = Lists.newArrayList();
        Iterator var2 = this.realmsServers.iterator();

        while(var2.hasNext()) {
            RealmsServer realmsServer = (RealmsServer)var2.next();
            if (this.isSelfOwnedNonExpiredServer(realmsServer)) {
                list.add(realmsServer.id);
            }
        }

        return list;
    }

    public void setCreatedTrial(boolean bl) {
        this.createdTrial = bl;
    }

    private void onRenew(@Nullable RealmsServer realmsServer) {
        if (realmsServer != null) {
            String var10000 = realmsServer.remoteSubscriptionId;
            String string = "https://aka.ms/ExtendJavaRealms?subscriptionId=" + var10000 + "&profileId=" + this.minecraft.getUser().getUuid() + "&ref=" + (realmsServer.expiredTrial ? "expiredTrial" : "expiredRealm");
            this.minecraft.keyboardHandler.setClipboard(string);
            Util.getPlatform().openUri(string);
        }

    }

    private void checkClientCompatability() {
        if (!checkedClientCompatability) {
            checkedClientCompatability = true;
            (new Thread("MCO Compatability Checker #1") {
                public void run() {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        RealmsClient.CompatibleVersionResponse compatibleVersionResponse = realmsClient.clientCompatible();
                        if (compatibleVersionResponse != RealmsClient.CompatibleVersionResponse.COMPATIBLE) {
                            RealmsMainScreen.realmsGenericErrorScreen = new RealmsClientOutdatedScreen(RealmsMainScreen.this.lastScreen);
                            RealmsMainScreen.this.minecraft.execute(() -> {
                                RealmsMainScreen.this.minecraft.setScreen(RealmsMainScreen.realmsGenericErrorScreen);
                            });
                            return;
                        }

                        RealmsMainScreen.this.checkParentalConsent();
                    } catch (RealmsServiceException var3) {
                        RealmsMainScreen.checkedClientCompatability = false;
                        RealmsMainScreen.LOGGER.error((String)"Couldn't connect to realms", (Throwable)var3);
                        if (var3.httpResultCode == 401) {
                            RealmsMainScreen.realmsGenericErrorScreen = new RealmsGenericErrorScreen(Component.translatable("mco.error.invalid.session.title"), Component.translatable("mco.error.invalid.session.message"), RealmsMainScreen.this.lastScreen);
                            RealmsMainScreen.this.minecraft.execute(() -> {
                                RealmsMainScreen.this.minecraft.setScreen(RealmsMainScreen.realmsGenericErrorScreen);
                            });
                        } else {
                            RealmsMainScreen.this.minecraft.execute(() -> {
                                RealmsMainScreen.this.minecraft.setScreen(new RealmsGenericErrorScreen(var3, RealmsMainScreen.this.lastScreen));
                            });
                        }
                    }

                }
            }).start();
        }

    }

    void checkParentalConsent() {
        (new Thread("MCO Compatability Checker #1") {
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
                        RealmsMainScreen.this.minecraft.execute(() -> {
                            RealmsMainScreen.this.minecraft.setScreen(new RealmsParentalConsentScreen(RealmsMainScreen.this.lastScreen));
                        });
                    }

                    RealmsMainScreen.checkedParentalConsent = true;
                } catch (RealmsServiceException var3) {
                    RealmsMainScreen.LOGGER.error((String)"Couldn't connect to realms", (Throwable)var3);
                    RealmsMainScreen.this.minecraft.execute(() -> {
                        RealmsMainScreen.this.minecraft.setScreen(new RealmsGenericErrorScreen(var3, RealmsMainScreen.this.lastScreen));
                    });
                }

            }
        }).start();
    }

    private void switchToStage() {
        if (RealmsClient.currentEnvironment != RealmsClient.Environment.STAGE) {
            (new Thread("MCO Stage Availability Checker #1") {
                public void run() {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        Boolean boolean_ = realmsClient.stageAvailable();
                        if (boolean_) {
                            RealmsClient.switchToStage();
                            RealmsMainScreen.LOGGER.info("Switched to stage");
                            RealmsMainScreen.this.refreshFetcher();
                        }
                    } catch (RealmsServiceException var3) {
                        RealmsMainScreen.LOGGER.error((String)"Couldn't connect to Realms: {}", (Object)var3.toString());
                    }

                }
            }).start();
        }

    }

    private void switchToLocal() {
        if (RealmsClient.currentEnvironment != RealmsClient.Environment.LOCAL) {
            (new Thread("MCO Local Availability Checker #1") {
                public void run() {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        Boolean boolean_ = realmsClient.stageAvailable();
                        if (boolean_) {
                            RealmsClient.switchToLocal();
                            RealmsMainScreen.LOGGER.info("Switched to local");
                            RealmsMainScreen.this.refreshFetcher();
                        }
                    } catch (RealmsServiceException var3) {
                        RealmsMainScreen.LOGGER.error((String)"Couldn't connect to Realms: {}", (Object)var3.toString());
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
            this.minecraft.setScreen(new RealmsLongConfirmationScreen((bl) -> {
                this.leaveServer(bl, realmsServer);
            }, RealmsLongConfirmationScreen.Type.Info, component, component2, true));
        }

    }

    private void saveListScrollPosition() {
        lastScrollYPosition = (int)this.realmSelectionList.getScrollAmount();
    }

    @Nullable
    private RealmsServer getSelectedServer() {
        if (this.realmSelectionList == null) {
            return null;
        } else {
            Entry entry = (Entry)this.realmSelectionList.getSelected();
            return entry != null ? entry.getServer() : null;
        }
    }

    private void leaveServer(boolean bl, final RealmsServer realmsServer) {
        if (bl) {
            (new Thread("Realms-leave-server") {
                public void run() {
                    try {
                        RealmsClient realmsClient = RealmsClient.create();
                        realmsClient.uninviteMyselfFrom(realmsServer.id);
                        RealmsMainScreen.this.minecraft.execute(() -> {
                            RealmsMainScreen.this.removeServer(realmsServer);
                        });
                    } catch (RealmsServiceException var2) {
                        RealmsMainScreen.LOGGER.error("Couldn't configure world");
                        RealmsMainScreen.this.minecraft.execute(() -> {
                            RealmsMainScreen.this.minecraft.setScreen(new RealmsGenericErrorScreen(var2, RealmsMainScreen.this));
                        });
                    }

                }
            }).start();
        }

        this.minecraft.setScreen(this);
    }

    void removeServer(RealmsServer realmsServer) {
        this.realmsServers = this.serverList.removeItem(realmsServer);
        this.realmSelectionList.children().removeIf((entry) -> {
            RealmsServer realmsServer2 = entry.getServer();
            return realmsServer2 != null && realmsServer2.id == realmsServer.id;
        });
        this.realmSelectionList.setSelected((Entry)null);
        this.updateButtonStates((RealmsServer)null);
        this.playButton.active = false;
    }

    void dismissNotification(UUID uUID) {
        callRealmsClient((realmsClient) -> {
            realmsClient.notificationsDismiss(List.of(uUID));
            return null;
        }, (object) -> {
            this.notifications.removeIf((realmsNotification) -> {
                return realmsNotification.dismissable() && uUID.equals(realmsNotification.uuid());
            });
            this.refreshRealmsSelectionList();
        });
    }

    public void resetScreen() {
        if (this.realmSelectionList != null) {
            this.realmSelectionList.setSelected((Entry)null);
        }

    }

    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.keyCombos.forEach(KeyCombo::reset);
            this.onClosePopup();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    void onClosePopup() {
        if (this.shouldShowPopup() && this.popupOpenedByUser) {
            this.popupOpenedByUser = false;
        } else {
            this.minecraft.setScreen(this.lastScreen);
        }

    }

    public boolean charTyped(char c, int i) {
        this.keyCombos.forEach((keyCombo) -> {
            keyCombo.keyPressed(c);
        });
        return true;
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        this.realmSelectionList.render(poseStack, i, j, f);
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
                this.updateButtonStates((RealmsServer)null);
                if (!this.realmsSelectionListAdded) {
                    this.addWidget(this.realmSelectionList);
                    this.realmsSelectionListAdded = true;
                }

                this.playButton.active = this.shouldPlayButtonBeActive(this.getSelectedServer());
            }

            this.showingPopup = false;
        }

        super.render(poseStack, i, j, f);
        if (this.trialsAvailable && !this.createdTrial && this.shouldShowPopup()) {
            RenderSystem.setShaderTexture(0, TRIAL_ICON_LOCATION);
            int k = true;
            int l = true;
            int m = 0;
            if ((Util.getMillis() / 800L & 1L) == 1L) {
                m = 8;
            }

            GuiComponent.blit(poseStack, this.createTrialButton.getX() + this.createTrialButton.getWidth() - 8 - 4, this.createTrialButton.getY() + this.createTrialButton.getHeight() / 2 - 4, 0.0F, (float)m, 8, 8, 8, 16);
        }

    }

    private void drawRealmsLogo(PoseStack poseStack, int i, int j) {
        RenderSystem.setShaderTexture(0, LOGO_LOCATION);
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        GuiComponent.blit(poseStack, i * 2, j * 2 - 5, 0.0F, 0.0F, 200, 50, 200, 50);
        poseStack.popPose();
    }

    public boolean mouseClicked(double d, double e, int i) {
        if (this.isOutsidePopup(d, e) && this.popupOpenedByUser) {
            this.popupOpenedByUser = false;
            this.justClosedPopup = true;
            return true;
        } else {
            return super.mouseClicked(d, e, i);
        }
    }

    private boolean isOutsidePopup(double d, double e) {
        int i = this.popupX0();
        int j = this.popupY0();
        return d < (double)(i - 5) || d > (double)(i + 315) || e < (double)(j - 5) || e > (double)(j + 171);
    }

    private void drawPopup(PoseStack poseStack) {
        int i = this.popupX0();
        int j = this.popupY0();
        if (!this.showingPopup) {
            this.carouselIndex = 0;
            this.carouselTick = 0;
            this.hasSwitchedCarouselImage = true;
            this.updateButtonStates((RealmsServer)null);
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
        int k = false;
        int l = true;
        GuiComponent.blit(poseStack, 0, 32, 0.0F, 0.0F, this.width, this.height - 40 - 32, 310, 166);
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, POPUP_LOCATION);
        GuiComponent.blit(poseStack, i, j, 0.0F, 0.0F, 310, 166, 310, 166);
        if (!teaserImages.isEmpty()) {
            RenderSystem.setShaderTexture(0, (ResourceLocation)teaserImages.get(this.carouselIndex));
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

    void drawInvitationPendingIcon(PoseStack poseStack, int i, int j, int k, int l, boolean bl, boolean bl2) {
        int m = this.numberOfPendingInvites;
        boolean bl3 = this.inPendingInvitationArea((double)i, (double)j);
        boolean bl4 = bl2 && bl;
        int u;
        int t;
        if (bl4) {
            float f = 0.25F + (1.0F + Mth.sin((float)this.animTick * 0.5F)) * 0.25F;
            int n = -16777216 | (int)(f * 64.0F) << 16 | (int)(f * 64.0F) << 8 | (int)(f * 64.0F) << 0;
            int o = k - 2;
            u = k + 16;
            t = l + 1;
            int r = l + 16;
            fillGradient(poseStack, o, t, u, r, n, n);
            n = -16777216 | (int)(f * 255.0F) << 16 | (int)(f * 255.0F) << 8 | (int)(f * 255.0F) << 0;
            fillGradient(poseStack, o, l, u, l + 1, n, n);
            fillGradient(poseStack, o - 1, l, o, r + 1, n, n);
            fillGradient(poseStack, u, l, u + 1, r, n, n);
            fillGradient(poseStack, o, r, u + 1, r + 1, n, n);
        }

        RenderSystem.setShaderTexture(0, INVITE_ICON_LOCATION);
        boolean bl5 = bl2 && bl;
        float g = bl5 ? 16.0F : 0.0F;
        GuiComponent.blit(poseStack, k, l - 6, g, 0.0F, 15, 25, 31, 25);
        boolean bl6 = bl2 && m != 0;
        if (bl6) {
            u = (Math.min(m, 6) - 1) * 8;
            t = (int)(Math.max(0.0F, Math.max(Mth.sin((float)(10 + this.animTick) * 0.57F), Mth.cos((float)this.animTick * 0.35F))) * -6.0F);
            RenderSystem.setShaderTexture(0, INVITATION_ICONS_LOCATION);
            float h = bl3 ? 8.0F : 0.0F;
            GuiComponent.blit(poseStack, k + 4, l + 4 + t, (float)u, h, 8, 8, 48, 16);
        }

        u = i + 12;
        boolean bl7 = bl2 && bl3;
        if (bl7) {
            Component component = m == 0 ? NO_PENDING_INVITES_TEXT : PENDING_INVITES_TEXT;
            int w = this.font.width((FormattedText)component);
            fillGradient(poseStack, u - 3, j - 3, u + w + 3, j + 8 + 3, -1073741824, -1073741824);
            this.font.drawShadow(poseStack, (Component)component, (float)u, (float)j, -1);
        }

    }

    private boolean inPendingInvitationArea(double d, double e) {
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

        return (double)i <= d && d <= (double)j && (double)k <= e && e <= (double)l;
    }

    public void play(@Nullable RealmsServer realmsServer, Screen screen) {
        if (realmsServer != null) {
            try {
                if (!this.connectLock.tryLock(1L, TimeUnit.SECONDS)) {
                    return;
                }

                if (this.connectLock.getHoldCount() > 1) {
                    return;
                }
            } catch (InterruptedException var4) {
                return;
            }

            this.dontSetConnectedToRealms = true;
            this.minecraft.setScreen(new RealmsLongRunningMcoTaskScreen(screen, new GetServerDetailsTask(this, screen, realmsServer, this.connectLock)));
        }

    }

    boolean isSelfOwnedServer(RealmsServer realmsServer) {
        return realmsServer.ownerUUID != null && realmsServer.ownerUUID.equals(this.minecraft.getUser().getUuid());
    }

    private boolean isSelfOwnedNonExpiredServer(RealmsServer realmsServer) {
        return this.isSelfOwnedServer(realmsServer) && !realmsServer.expired;
    }

    void drawExpired(PoseStack poseStack, int i, int j, int k, int l) {
        RenderSystem.setShaderTexture(0, EXPIRED_ICON_LOCATION);
        GuiComponent.blit(poseStack, i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height - 40 && l > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_EXPIRED_TOOLTIP);
        }

    }

    void drawExpiring(PoseStack poseStack, int i, int j, int k, int l, int m) {
        RenderSystem.setShaderTexture(0, EXPIRES_SOON_ICON_LOCATION);
        if (this.animTick % 20 < 10) {
            GuiComponent.blit(poseStack, i, j, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            GuiComponent.blit(poseStack, i, j, 10.0F, 0.0F, 10, 28, 20, 28);
        }

        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height - 40 && l > 32 && !this.shouldShowPopup()) {
            if (m <= 0) {
                this.setTooltipForNextRenderPass(SERVER_EXPIRES_SOON_TOOLTIP);
            } else if (m == 1) {
                this.setTooltipForNextRenderPass(SERVER_EXPIRES_IN_DAY_TOOLTIP);
            } else {
                this.setTooltipForNextRenderPass(Component.translatable("mco.selectServer.expires.days", m));
            }
        }

    }

    void drawOpen(PoseStack poseStack, int i, int j, int k, int l) {
        RenderSystem.setShaderTexture(0, ON_ICON_LOCATION);
        GuiComponent.blit(poseStack, i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height - 40 && l > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_OPEN_TOOLTIP);
        }

    }

    void drawClose(PoseStack poseStack, int i, int j, int k, int l) {
        RenderSystem.setShaderTexture(0, OFF_ICON_LOCATION);
        GuiComponent.blit(poseStack, i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27 && l < this.height - 40 && l > 32 && !this.shouldShowPopup()) {
            this.setTooltipForNextRenderPass(SERVER_CLOSED_TOOLTIP);
        }

    }

    void renderNews(PoseStack poseStack, int i, int j, boolean bl, int k, int l, boolean bl2, boolean bl3) {
        boolean bl4 = false;
        if (i >= k && i <= k + 20 && j >= l && j <= l + 20) {
            bl4 = true;
        }

        RenderSystem.setShaderTexture(0, NEWS_LOCATION);
        if (!bl3) {
            RenderSystem.setShaderColor(0.5F, 0.5F, 0.5F, 1.0F);
        }

        boolean bl5 = bl3 && bl2;
        float f = bl5 ? 20.0F : 0.0F;
        GuiComponent.blit(poseStack, k, l, f, 0.0F, 20, 20, 40, 20);
        if (bl4 && bl3) {
            this.setTooltipForNextRenderPass(NEWS_TOOLTIP);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (bl && bl3) {
            int m = bl4 ? 0 : (int)(Math.max(0.0F, Math.max(Mth.sin((float)(10 + this.animTick) * 0.57F), Mth.cos((float)this.animTick * 0.35F))) * -6.0F);
            RenderSystem.setShaderTexture(0, INVITATION_ICONS_LOCATION);
            GuiComponent.blit(poseStack, k + 10, l + 2 + m, 40.0F, 0.0F, 8, 8, 48, 16);
        }

    }

    private void renderLocal(PoseStack poseStack) {
        String string = "LOCAL!";
        poseStack.pushPose();
        poseStack.translate((float)(this.width / 2 - 25), 20.0F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-20.0F));
        poseStack.scale(1.5F, 1.5F, 1.5F);
        this.font.draw(poseStack, "LOCAL!", 0.0F, 0.0F, 8388479);
        poseStack.popPose();
    }

    private void renderStage(PoseStack poseStack) {
        String string = "STAGE!";
        poseStack.pushPose();
        poseStack.translate((float)(this.width / 2 - 25), 20.0F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-20.0F));
        poseStack.scale(1.5F, 1.5F, 1.5F);
        this.font.draw(poseStack, (String)"STAGE!", 0.0F, 0.0F, -256);
        poseStack.popPose();
    }

    public RealmsMainScreen newScreen() {
        RealmsMainScreen realmsMainScreen = new RealmsMainScreen(this.lastScreen);
        realmsMainScreen.init(this.minecraft, this.width, this.height);
        return realmsMainScreen;
    }

    public static void updateTeaserImages(ResourceManager resourceManager) {
        Collection<ResourceLocation> collection = resourceManager.listResources("textures/gui/images", (resourceLocation) -> {
            return resourceLocation.getPath().endsWith(".png");
        }).keySet();
        teaserImages = collection.stream().filter((resourceLocation) -> {
            return resourceLocation.getNamespace().equals("realms");
        }).toList();
    }

    private void pendingButtonPress(Button button) {
        this.minecraft.setScreen(new RealmsPendingInvitesScreen(this.lastScreen));
    }

    static {
        SELECT_MINIGAME_PREFIX = Component.translatable("mco.selectServer.minigame").append(CommonComponents.SPACE);
        POPUP_TEXT = Component.translatable("mco.selectServer.popup");
        PLAY_TEXT = Component.translatable("mco.selectServer.play");
        LEAVE_SERVER_TEXT = Component.translatable("mco.selectServer.leave");
        CONFIGURE_SERVER_TEXT = Component.translatable("mco.selectServer.configure");
        SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
        SERVER_EXPIRES_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
        SERVER_EXPIRES_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
        SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
        SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
        NEWS_TOOLTIP = Component.translatable("mco.news");
        UNITIALIZED_WORLD_NARRATION = Component.translatable("gui.narrate.button", SERVER_UNITIALIZED_TEXT);
        TRIAL_TEXT = CommonComponents.joinLines((Collection)TRIAL_MESSAGE_LINES);
        teaserImages = ImmutableList.of();
        lastScrollYPosition = -1;
    }

    @Environment(EnvType.CLIENT)
    class RealmSelectionList extends RealmsObjectSelectionList<Entry> {
        public RealmSelectionList() {
            super(RealmsMainScreen.this.width, RealmsMainScreen.this.height, 32, RealmsMainScreen.this.height - 64, 36);
        }

        public boolean keyPressed(int i, int j, int k) {
            if (i == 257 || i == 32 || i == 335) {
                Entry entry = (Entry)this.getSelected();
                if (entry == null) {
                    return super.keyPressed(i, j, k);
                }

                entry.keyPressed(i, j, k);
            }

            return super.keyPressed(i, j, k);
        }

        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0 && d < (double)this.getScrollbarPosition() && e >= (double)this.y0 && e <= (double)this.y1) {
                int j = RealmsMainScreen.this.realmSelectionList.getRowLeft();
                int k = this.getScrollbarPosition();
                int l = (int)Math.floor(e - (double)this.y0) - this.headerHeight + (int)this.getScrollAmount() - 4;
                int m = l / this.itemHeight;
                if (d >= (double)j && d <= (double)k && m >= 0 && l >= 0 && m < this.getItemCount()) {
                    this.itemClicked(l, m, d, e, this.width, i);
                    this.selectItem(m);
                }

                return true;
            } else {
                return super.mouseClicked(d, e, i);
            }
        }

        public void setSelected(@Nullable Entry entry) {
            super.setSelected(entry);
            if (entry != null) {
                RealmsMainScreen.this.updateButtonStates(entry.getServer());
            } else {
                RealmsMainScreen.this.updateButtonStates((RealmsServer)null);
            }

        }

        public void itemClicked(int i, int j, double d, double e, int k, int l) {
            Entry entry = (Entry)this.getEntry(j);
            if (!entry.mouseClicked(d, e, l)) {
                if (entry instanceof TrialEntry) {
                    RealmsMainScreen.this.popupOpenedByUser = true;
                } else {
                    RealmsServer realmsServer = entry.getServer();
                    if (realmsServer != null) {
                        if (realmsServer.state == RealmsServer.State.UNINITIALIZED) {
                            Minecraft.getInstance().setScreen(new RealmsCreateRealmScreen(realmsServer, RealmsMainScreen.this));
                        } else {
                            if (RealmsMainScreen.this.shouldPlayButtonBeActive(realmsServer)) {
                                if (Util.getMillis() - RealmsMainScreen.this.lastClickTime < 250L && this.isSelectedItem(j)) {
                                    RealmsMainScreen.this.play(realmsServer, RealmsMainScreen.this);
                                }

                                RealmsMainScreen.this.lastClickTime = Util.getMillis();
                            }

                        }
                    }
                }
            }
        }

        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        public int getRowWidth() {
            return 300;
        }
    }

    @Environment(EnvType.CLIENT)
    class PendingInvitesButton extends Button {
        public PendingInvitesButton() {
            super(RealmsMainScreen.this.width / 2 + 50, 6, 22, 22, CommonComponents.EMPTY, RealmsMainScreen.this::pendingButtonPress, DEFAULT_NARRATION);
        }

        public void tick() {
            this.setMessage(RealmsMainScreen.this.numberOfPendingInvites == 0 ? RealmsMainScreen.NO_PENDING_INVITES_TEXT : RealmsMainScreen.PENDING_INVITES_TEXT);
        }

        public void renderWidget(PoseStack poseStack, int i, int j, float f) {
            RealmsMainScreen.this.drawInvitationPendingIcon(poseStack, i, j, this.getX(), this.getY(), this.isHoveredOrFocused(), this.active);
        }
    }

    @Environment(EnvType.CLIENT)
    private class NewsButton extends Button {
        public NewsButton() {
            super(RealmsMainScreen.this.width - 115, 6, 20, 20, Component.translatable("mco.news"), (button) -> {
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

        public void renderWidget(PoseStack poseStack, int i, int j, float f) {
            RealmsMainScreen.this.renderNews(poseStack, i, j, RealmsMainScreen.this.hasUnreadNews, this.getX(), this.getY(), this.isHoveredOrFocused(), this.active);
        }
    }

    @Environment(EnvType.CLIENT)
    class CloseButton extends CrossButton {
        public CloseButton() {
            super(RealmsMainScreen.this.popupX0() + 4, RealmsMainScreen.this.popupY0() + 4, (button) -> {
                RealmsMainScreen.this.onClosePopup();
            }, Component.translatable("mco.selectServer.close"));
        }
    }

    @Environment(EnvType.CLIENT)
    interface RealmsCall<T> {
        T request(RealmsClient var1) throws RealmsServiceException;
    }

    @Environment(EnvType.CLIENT)
    private class TrialEntry extends Entry {
        TrialEntry() {
            super();
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.renderTrialItem(poseStack, i, k, j, n, o);
        }

        public boolean mouseClicked(double d, double e, int i) {
            RealmsMainScreen.this.popupOpenedByUser = true;
            return true;
        }

        private void renderTrialItem(PoseStack poseStack, int i, int j, int k, int l, int m) {
            int n = k + 8;
            int o = 0;
            boolean bl = false;
            if (j <= l && l <= (int)RealmsMainScreen.this.realmSelectionList.getScrollAmount() && k <= m && m <= k + 32) {
                bl = true;
            }

            int p = 8388479;
            if (bl && !RealmsMainScreen.this.shouldShowPopup()) {
                p = 6077788;
            }

            for(Iterator var11 = RealmsMainScreen.TRIAL_MESSAGE_LINES.iterator(); var11.hasNext(); o += 10) {
                Component component = (Component)var11.next();
                GuiComponent.drawCenteredString(poseStack, RealmsMainScreen.this.font, component, RealmsMainScreen.this.width / 2, n + o, p);
            }

        }

        public Component getNarration() {
            return RealmsMainScreen.TRIAL_TEXT;
        }
    }

    @Environment(EnvType.CLIENT)
    private class ServerEntry extends Entry {
        private static final int SKIN_HEAD_LARGE_WIDTH = 36;
        private final RealmsServer serverData;

        public ServerEntry(RealmsServer realmsServer) {
            super();
            this.serverData = realmsServer;
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.renderMcoServerItem(this.serverData, poseStack, k, j, n, o);
        }

        public boolean mouseClicked(double d, double e, int i) {
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                RealmsMainScreen.this.minecraft.setScreen(new RealmsCreateRealmScreen(this.serverData, RealmsMainScreen.this));
            }

            return true;
        }

        private void renderMcoServerItem(RealmsServer realmsServer, PoseStack poseStack, int i, int j, int k, int l) {
            this.renderLegacy(realmsServer, poseStack, i + 36, j, k, l);
        }

        private void renderLegacy(RealmsServer realmsServer, PoseStack poseStack, int i, int j, int k, int l) {
            if (realmsServer.state == RealmsServer.State.UNINITIALIZED) {
                RenderSystem.setShaderTexture(0, RealmsMainScreen.WORLDICON_LOCATION);
                GuiComponent.blit(poseStack, i + 10, j + 6, 0.0F, 0.0F, 40, 20, 40, 20);
                float f = 0.5F + (1.0F + Mth.sin((float)RealmsMainScreen.this.animTick * 0.25F)) * 0.25F;
                int m = -16777216 | (int)(127.0F * f) << 16 | (int)(255.0F * f) << 8 | (int)(127.0F * f);
                GuiComponent.drawCenteredString(poseStack, RealmsMainScreen.this.font, RealmsMainScreen.SERVER_UNITIALIZED_TEXT, i + 10 + 40 + 75, j + 12, m);
            } else {
                int n = true;
                int o = true;
                this.renderStatusLights(realmsServer, poseStack, i, j, k, l, 225, 2);
                if (!"0".equals(realmsServer.serverPing.nrOfPlayers)) {
                    String string = ChatFormatting.GRAY + realmsServer.serverPing.nrOfPlayers;
                    RealmsMainScreen.this.font.draw(poseStack, string, (float)(i + 207 - RealmsMainScreen.this.font.width(string)), (float)(j + 3), 8421504);
                    if (k >= i + 207 - RealmsMainScreen.this.font.width(string) && k <= i + 207 && l >= j + 1 && l <= j + 10 && l < RealmsMainScreen.this.height - 40 && l > 32 && !RealmsMainScreen.this.shouldShowPopup()) {
                        RealmsMainScreen.this.setTooltipForNextRenderPass(Component.literal(realmsServer.serverPing.playerList));
                    }
                }

                int r;
                if (RealmsMainScreen.this.isSelfOwnedServer(realmsServer) && realmsServer.expired) {
                    Component component = realmsServer.expiredTrial ? RealmsMainScreen.TRIAL_EXPIRED_TEXT : RealmsMainScreen.SUBSCRIPTION_EXPIRED_TEXT;
                    r = j + 11 + 5;
                    RealmsMainScreen.this.font.draw(poseStack, component, (float)(i + 2), (float)(r + 1), 15553363);
                } else {
                    if (realmsServer.worldType == RealmsServer.WorldType.MINIGAME) {
                        int q = 13413468;
                        r = RealmsMainScreen.this.font.width((FormattedText)RealmsMainScreen.SELECT_MINIGAME_PREFIX);
                        RealmsMainScreen.this.font.draw(poseStack, RealmsMainScreen.SELECT_MINIGAME_PREFIX, (float)(i + 2), (float)(j + 12), 13413468);
                        RealmsMainScreen.this.font.draw(poseStack, realmsServer.getMinigameName(), (float)(i + 2 + r), (float)(j + 12), 7105644);
                    } else {
                        RealmsMainScreen.this.font.draw(poseStack, realmsServer.getDescription(), (float)(i + 2), (float)(j + 12), 7105644);
                    }

                    if (!RealmsMainScreen.this.isSelfOwnedServer(realmsServer)) {
                        RealmsMainScreen.this.font.draw(poseStack, realmsServer.owner, (float)(i + 2), (float)(j + 12 + 11), 5000268);
                    }
                }

                RealmsMainScreen.this.font.draw(poseStack, realmsServer.getName(), (float)(i + 2), (float)(j + 1), 16777215);
                RealmsUtil.renderPlayerFace(poseStack, i - 36, j, 32, realmsServer.ownerUUID);
            }
        }

        private void renderStatusLights(RealmsServer realmsServer, PoseStack poseStack, int i, int j, int k, int l, int m, int n) {
            int o = i + m + 22;
            if (realmsServer.expired) {
                RealmsMainScreen.this.drawExpired(poseStack, o, j + n, k, l);
            } else if (realmsServer.state == RealmsServer.State.CLOSED) {
                RealmsMainScreen.this.drawClose(poseStack, o, j + n, k, l);
            } else if (RealmsMainScreen.this.isSelfOwnedServer(realmsServer) && realmsServer.daysLeft < 7) {
                RealmsMainScreen.this.drawExpiring(poseStack, o, j + n, k, l, realmsServer.daysLeft);
            } else if (realmsServer.state == RealmsServer.State.OPEN) {
                RealmsMainScreen.this.drawOpen(poseStack, o, j + n, k, l);
            }

        }

        public Component getNarration() {
            return (Component)(this.serverData.state == RealmsServer.State.UNINITIALIZED ? RealmsMainScreen.UNITIALIZED_WORLD_NARRATION : Component.translatable("narrator.select", this.serverData.name));
        }

        @Nullable
        public RealmsServer getServer() {
            return this.serverData;
        }
    }

    @Environment(EnvType.CLIENT)
    private abstract class Entry extends ObjectSelectionList.Entry<Entry> {
        Entry() {
        }

        @Nullable
        public RealmsServer getServer() {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    class NotificationMessageEntry extends Entry {
        private static final int SIDE_MARGINS = 40;
        private static final int ITEM_HEIGHT = 36;
        private static final int OUTLINE_COLOR = -12303292;
        private final Component text;
        private final List<AbstractWidget> children = new ArrayList();
        @Nullable
        private final CrossButton dismissButton;
        private final MultiLineTextWidget textWidget;
        private final GridLayout gridLayout;
        private final FrameLayout textFrame;
        private int lastEntryWidth = -1;

        public NotificationMessageEntry(Component component, RealmsNotification realmsNotification) {
            super();
            this.text = component;
            this.gridLayout = new GridLayout();
            int i = true;
            this.gridLayout.addChild(new ImageWidget(20, 20, RealmsMainScreen.INFO_ICON_LOCATION), 0, 0, this.gridLayout.newCellSettings().padding(7, 7, 0, 0));
            this.gridLayout.addChild(SpacerElement.width(40), 0, 0);
            GridLayout var10001 = this.gridLayout;
            Objects.requireNonNull(RealmsMainScreen.this.font);
            this.textFrame = (FrameLayout)var10001.addChild(new FrameLayout(0, 9 * 3), 0, 1, this.gridLayout.newCellSettings().paddingTop(7));
            this.textWidget = (MultiLineTextWidget)this.textFrame.addChild((new MultiLineTextWidget(component, RealmsMainScreen.this.font)).setCentered(true).setMaxRows(3), this.textFrame.newChildLayoutSettings().alignHorizontallyCenter().alignVerticallyTop());
            this.gridLayout.addChild(SpacerElement.width(40), 0, 2);
            if (realmsNotification.dismissable()) {
                this.dismissButton = (CrossButton)this.gridLayout.addChild(new CrossButton((button) -> {
                    RealmsMainScreen.this.dismissNotification(realmsNotification.uuid());
                }, Component.translatable("mco.notification.dismiss")), 0, 2, this.gridLayout.newCellSettings().alignHorizontallyRight().padding(0, 7, 7, 0));
            } else {
                this.dismissButton = null;
            }

            GridLayout var10000 = this.gridLayout;
            List var5 = this.children;
            Objects.requireNonNull(var5);
            var10000.visitWidgets(var5::add);
        }

        public boolean keyPressed(int i, int j, int k) {
            return this.dismissButton != null && this.dismissButton.keyPressed(i, j, k) ? true : super.keyPressed(i, j, k);
        }

        private void updateEntryWidth(int i) {
            if (this.lastEntryWidth != i) {
                this.refreshLayout(i);
                this.lastEntryWidth = i;
            }

        }

        private void refreshLayout(int i) {
            int j = i - 80;
            this.textFrame.setMinWidth(j);
            this.textWidget.setMaxWidth(j);
            this.gridLayout.arrangeElements();
        }

        public void renderBack(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            super.renderBack(poseStack, i, j, k, l, m, n, o, bl, f);
            GuiComponent.renderOutline(poseStack, k - 2, j - 2, l, 70, -12303292);
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.gridLayout.setPosition(k, j);
            this.updateEntryWidth(l - 4);
            this.children.forEach((abstractWidget) -> {
                abstractWidget.render(poseStack, n, o, f);
            });
        }

        public boolean mouseClicked(double d, double e, int i) {
            return this.dismissButton != null && this.dismissButton.mouseClicked(d, e, i) ? true : super.mouseClicked(d, e, i);
        }

        public Component getNarration() {
            return this.text;
        }
    }

    @Environment(EnvType.CLIENT)
    class ButtonEntry extends Entry {
        private final Button button;
        private final int xPos;

        public ButtonEntry(Button button) {
            super();
            this.xPos = RealmsMainScreen.this.width / 2 - 75;
            this.button = button;
        }

        public boolean mouseClicked(double d, double e, int i) {
            return this.button.isMouseOver(d, e) ? this.button.mouseClicked(d, e, i) : false;
        }

        public boolean keyPressed(int i, int j, int k) {
            return this.button.keyPressed(i, j, k) ? true : super.keyPressed(i, j, k);
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.button.setPosition(this.xPos, j + 4);
            this.button.render(poseStack, n, o, f);
        }

        public Component getNarration() {
            return this.button.getMessage();
        }
    }

    @Environment(EnvType.CLIENT)
    private static class CrossButton extends Button {
        protected CrossButton(Button.OnPress onPress, Component component) {
            this(0, 0, onPress, component);
        }

        protected CrossButton(int i, int j, Button.OnPress onPress, Component component) {
            super(i, j, 14, 14, component, onPress, DEFAULT_NARRATION);
            this.setTooltip(Tooltip.create(component));
        }

        public void renderWidget(PoseStack poseStack, int i, int j, float f) {
            RenderSystem.setShaderTexture(0, RealmsMainScreen.CROSS_ICON_LOCATION);
            float g = this.isHoveredOrFocused() ? 14.0F : 0.0F;
            blit(poseStack, this.getX(), this.getY(), 0.0F, g, 14, 14, 14, 28);
        }
    }
}

