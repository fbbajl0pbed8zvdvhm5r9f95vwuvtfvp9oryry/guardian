package com.mojang.realmsclient;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import com.mojang.realmsclient.client.Ping;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RegionPingResult;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.RealmsServerList;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongConfirmationScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsPendingInvitesScreen;
import com.mojang.realmsclient.gui.screens.RealmsPopupScreen;
import com.mojang.realmsclient.gui.task.DataFetcher;
import com.mojang.realmsclient.util.RealmsPersistence;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutSettings;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsMainScreen extends RealmsScreen {
    static final ResourceLocation INFO_SPRITE = new ResourceLocation("icon/info");
    static final ResourceLocation NEW_REALM_SPRITE = new ResourceLocation("icon/new_realm");
    static final ResourceLocation EXPIRED_SPRITE = new ResourceLocation("realm_status/expired");
    static final ResourceLocation EXPIRES_SOON_SPRITE = new ResourceLocation("realm_status/expires_soon");
    static final ResourceLocation OPEN_SPRITE = new ResourceLocation("realm_status/open");
    static final ResourceLocation CLOSED_SPRITE = new ResourceLocation("realm_status/closed");
    private static final ResourceLocation INVITE_SPRITE = new ResourceLocation("icon/invite");
    private static final ResourceLocation NEWS_SPRITE = new ResourceLocation("icon/news");
    static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation LOGO_LOCATION = new ResourceLocation("textures/gui/title/realms.png");
    private static final ResourceLocation NO_REALMS_LOCATION = new ResourceLocation("textures/gui/realms/no_realms.png");
    private static final Component TITLE = Component.translatable("menu.online");
    private static final Component LOADING_TEXT = Component.translatable("mco.selectServer.loading");
    static final Component SERVER_UNITIALIZED_TEXT = Component.translatable("mco.selectServer.uninitialized").withStyle(ChatFormatting.GREEN);
    static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredList");
    private static final Component SUBSCRIPTION_RENEW_TEXT = Component.translatable("mco.selectServer.expiredRenew");
    static final Component TRIAL_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredTrial");
    static final Component SELECT_MINIGAME_PREFIX = Component.translatable("mco.selectServer.minigame").append(CommonComponents.SPACE);
    private static final Component PLAY_TEXT = Component.translatable("mco.selectServer.play");
    private static final Component LEAVE_SERVER_TEXT = Component.translatable("mco.selectServer.leave");
    private static final Component CONFIGURE_SERVER_TEXT = Component.translatable("mco.selectServer.configure");
    static final Component SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
    static final Component SERVER_EXPIRES_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
    static final Component SERVER_EXPIRES_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
    static final Component SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
    static final Component SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
    static final Component UNITIALIZED_WORLD_NARRATION = Component.translatable("gui.narrate.button", SERVER_UNITIALIZED_TEXT);
    private static final Component NO_REALMS_TEXT = Component.translatable("mco.selectServer.noRealms");
    private static final Tooltip NO_PENDING_INVITES = Tooltip.create(Component.translatable("mco.invites.nopending"));
    private static final Tooltip PENDING_INVITES = Tooltip.create(Component.translatable("mco.invites.pending"));
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_COLUMNS = 3;
    private static final int BUTTON_SPACING = 4;
    private static final int CONTENT_WIDTH = 308;
    private static final int LOGO_WIDTH = 128;
    private static final int LOGO_HEIGHT = 34;
    private static final int LOGO_TEXTURE_WIDTH = 128;
    private static final int LOGO_TEXTURE_HEIGHT = 64;
    private static final int LOGO_PADDING = 5;
    private static final int HEADER_HEIGHT = 44;
    private static final int FOOTER_PADDING = 10;
    private static final int ENTRY_WIDTH = 216;
    private static final int ITEM_HEIGHT = 36;
    private final CompletableFuture<RealmsAvailability.Result> availability = RealmsAvailability.get();
    @Nullable
    private DataFetcher.Subscription dataSubscription;
    private final Set<UUID> handledSeenNotifications = new HashSet<>();
    private static boolean regionsPinged;
    private final RateLimiter inviteNarrationLimiter;
    private final Screen lastScreen;
    private Button playButton;
    private Button backButton;
    private Button renewButton;
    private Button configureButton;
    private Button leaveButton;
    private RealmsMainScreen.RealmSelectionList realmSelectionList;
    private RealmsServerList serverList;
    private volatile boolean trialsAvailable;
    @Nullable
    private volatile String newsLink;
    long lastClickTime;
    private final List<RealmsNotification> notifications = new ArrayList<>();
    private Button addRealmButton;
    private RealmsMainScreen.NotificationButton pendingInvitesButton;
    private RealmsMainScreen.NotificationButton newsButton;
    private RealmsMainScreen.LayoutState activeLayoutState;
    @Nullable
    private HeaderAndFooterLayout layout;

    public RealmsMainScreen(Screen lastScreen) {
        super(TITLE);
        this.lastScreen = lastScreen;
        this.inviteNarrationLimiter = RateLimiter.create(0.016666668F);
    }

    @Override
    public void init() {
        this.serverList = new RealmsServerList(this.minecraft);
        this.realmSelectionList = this.addRenderableWidget(new RealmsMainScreen.RealmSelectionList());
        Component component = Component.translatable("mco.invites.title");
        this.pendingInvitesButton = new RealmsMainScreen.NotificationButton(
            component, INVITE_SPRITE, button -> this.minecraft.setScreen(new RealmsPendingInvitesScreen(this, component))
        );
        Component component2 = Component.translatable("mco.news");
        this.newsButton = new RealmsMainScreen.NotificationButton(component2, NEWS_SPRITE, button -> {
            if (this.newsLink != null) {
                ConfirmLinkScreen.confirmLinkNow(this.newsLink, this, true);
                if (this.newsButton.notificationCount() != 0) {
                    RealmsPersistence.RealmsPersistenceData realmsPersistenceData = RealmsPersistence.readFile();
                    realmsPersistenceData.hasUnreadNews = false;
                    RealmsPersistence.writeFile(realmsPersistenceData);
                    this.newsButton.setNotificationCount(0);
                }
            }
        });
        this.newsButton.setTooltip(Tooltip.create(component2));
        this.playButton = Button.builder(PLAY_TEXT, button -> play(this.getSelectedServer(), this)).width(100).build();
        this.configureButton = Button.builder(CONFIGURE_SERVER_TEXT, button -> this.configureClicked(this.getSelectedServer())).width(100).build();
        this.renewButton = Button.builder(SUBSCRIPTION_RENEW_TEXT, button -> this.onRenew(this.getSelectedServer())).width(100).build();
        this.leaveButton = Button.builder(LEAVE_SERVER_TEXT, button -> this.leaveClicked(this.getSelectedServer())).width(100).build();
        this.addRealmButton = Button.builder(Component.translatable("mco.selectServer.purchase"), button -> this.openTrialAvailablePopup())
            .size(100, 20)
            .build();
        this.backButton = Button.builder(CommonComponents.GUI_BACK, button -> this.minecraft.setScreen(this.lastScreen)).width(100).build();
        this.updateLayout(RealmsMainScreen.LayoutState.LOADING);
        this.updateButtonStates();
        this.availability.thenAcceptAsync(result -> {
            Screen screen = result.createErrorScreen(this.lastScreen);
            if (screen == null) {
                this.dataSubscription = this.initDataFetcher(this.minecraft.realmsDataFetcher());
            } else {
                this.minecraft.setScreen(screen);
            }
        }, this.screenExecutor);
    }

    @Override
    protected void repositionElements() {
        if (this.layout != null) {
            this.realmSelectionList.updateSize(this.width, this.height, this.layout.getHeaderHeight(), this.height - this.layout.getFooterHeight());
            this.layout.arrangeElements();
        }
    }

    private void updateLayout(RealmsMainScreen.LayoutState layoutState) {
        if (this.activeLayoutState != layoutState) {
            if (this.layout != null) {
                this.layout.visitWidgets(guiEventListener -> this.removeWidget(guiEventListener));
            }

            this.layout = this.createLayout(layoutState);
            this.activeLayoutState = layoutState;
            this.layout.visitWidgets(guiEventListener -> {
                AbstractWidget var10000 = this.addRenderableWidget(guiEventListener);
            });
            this.repositionElements();
        }
    }

    private HeaderAndFooterLayout createLayout(RealmsMainScreen.LayoutState layoutState) {
        HeaderAndFooterLayout headerAndFooterLayout = new HeaderAndFooterLayout(this);
        headerAndFooterLayout.setHeaderHeight(44);
        headerAndFooterLayout.addToHeader(this.createHeader());
        Layout layout = this.createFooter(layoutState);
        layout.arrangeElements();
        headerAndFooterLayout.setFooterHeight(layout.getHeight() + 20);
        headerAndFooterLayout.addToFooter(layout);
        switch (layoutState) {
            case LOADING:
                headerAndFooterLayout.addToContents(new LoadingDotsWidget(this.font, LOADING_TEXT));
                break;
            case NO_REALMS:
                headerAndFooterLayout.addToContents(this.createNoRealmsContent());
        }

        return headerAndFooterLayout;
    }

    private Layout createHeader() {
        int i = 90;
        LinearLayout linearLayout = LinearLayout.horizontal().spacing(4);
        linearLayout.defaultCellSetting().alignVerticallyMiddle();
        linearLayout.addChild(this.pendingInvitesButton);
        linearLayout.addChild(this.newsButton);
        LinearLayout linearLayout2 = LinearLayout.horizontal();
        linearLayout2.defaultCellSetting().alignVerticallyMiddle();
        linearLayout2.addChild(SpacerElement.width(90));
        linearLayout2.addChild(ImageWidget.texture(128, 34, LOGO_LOCATION, 128, 64), LayoutSettings::alignHorizontallyCenter);
        linearLayout2.addChild(new FrameLayout(90, 44)).addChild(linearLayout, LayoutSettings::alignHorizontallyRight);
        return linearLayout2;
    }

    private Layout createFooter(RealmsMainScreen.LayoutState layoutState) {
        GridLayout gridLayout = new GridLayout().spacing(4);
        GridLayout.RowHelper rowHelper = gridLayout.createRowHelper(3);
        if (layoutState == RealmsMainScreen.LayoutState.LIST) {
            rowHelper.addChild(this.playButton);
            rowHelper.addChild(this.configureButton);
            rowHelper.addChild(this.renewButton);
            rowHelper.addChild(this.leaveButton);
        }

        rowHelper.addChild(this.addRealmButton);
        rowHelper.addChild(this.backButton);
        return gridLayout;
    }

    private LinearLayout createNoRealmsContent() {
        LinearLayout linearLayout = LinearLayout.vertical().spacing(10);
        linearLayout.defaultCellSetting().alignHorizontallyCenter();
        linearLayout.addChild(ImageWidget.texture(130, 64, NO_REALMS_LOCATION, 130, 64));
        FocusableTextWidget focusableTextWidget = new FocusableTextWidget(308, NO_REALMS_TEXT, this.font, false);
        linearLayout.addChild(focusableTextWidget);
        return linearLayout;
    }

    void updateButtonStates() {
        RealmsServer realmsServer = this.getSelectedServer();
        this.addRealmButton.active = this.activeLayoutState != RealmsMainScreen.LayoutState.LOADING;
        this.playButton.active = this.shouldPlayButtonBeActive(realmsServer);
        this.renewButton.active = this.shouldRenewButtonBeActive(realmsServer);
        this.leaveButton.active = this.shouldLeaveButtonBeActive(realmsServer);
        this.configureButton.active = this.shouldConfigureButtonBeActive(realmsServer);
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
        if (this.dataSubscription != null) {
            this.dataSubscription.tick();
        }
    }

    public static void refreshPendingInvites() {
        Minecraft.getInstance().realmsDataFetcher().pendingInvitesTask.reset();
    }

    public void refreshServerList() {
        Minecraft.getInstance().realmsDataFetcher().serverListUpdateTask.reset();
    }

    private DataFetcher.Subscription initDataFetcher(RealmsDataFetcher dataFetcher) {
        DataFetcher.Subscription subscription = dataFetcher.dataFetcher.createSubscription();
        subscription.subscribe(
            dataFetcher.serverListUpdateTask,
            list -> {
                this.serverList.updateServersList(list);
                this.updateLayout(
                    this.serverList.isEmpty() && this.notifications.isEmpty() ? RealmsMainScreen.LayoutState.NO_REALMS : RealmsMainScreen.LayoutState.LIST
                );
                this.refreshRealmsSelectionList();
                boolean bl = false;

                for (RealmsServer realmsServer : this.serverList) {
                    if (this.isSelfOwnedNonExpiredServer(realmsServer)) {
                        bl = true;
                    }
                }

                if (!regionsPinged && bl) {
                    regionsPinged = true;
                    this.pingRegions();
                }
            }
        );
        callRealmsClient(RealmsClient::getNotifications, list -> {
            this.notifications.clear();
            this.notifications.addAll(list);
            if (!this.notifications.isEmpty() && this.activeLayoutState != RealmsMainScreen.LayoutState.LOADING) {
                this.updateLayout(RealmsMainScreen.LayoutState.LIST);
                this.refreshRealmsSelectionList();
            }
        });
        subscription.subscribe(dataFetcher.pendingInvitesTask, integer -> {
            this.pendingInvitesButton.setNotificationCount(integer);
            this.pendingInvitesButton.setTooltip(integer == 0 ? NO_PENDING_INVITES : PENDING_INVITES);
            if (integer > 0 && this.inviteNarrationLimiter.tryAcquire(1)) {
                this.minecraft.getNarrator().sayNow(Component.translatable("mco.configure.world.invite.narration", integer));
            }
        });
        subscription.subscribe(dataFetcher.trialAvailabilityTask, boolean_ -> this.trialsAvailable = boolean_);
        subscription.subscribe(dataFetcher.newsTask, realmsNews -> {
            dataFetcher.newsManager.updateUnreadNews(realmsNews);
            this.newsLink = dataFetcher.newsManager.newsLink();
            this.newsButton.setNotificationCount(dataFetcher.newsManager.hasUnreadNews() ? Integer.MAX_VALUE : 0);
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
        RealmsServer realmsServer = this.getSelectedServer();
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

        for (RealmsServer realmsServer2 : this.serverList) {
            RealmsMainScreen.ServerEntry serverEntry = new RealmsMainScreen.ServerEntry(realmsServer2);
            this.realmSelectionList.addEntry(serverEntry);
            if (realmsServer != null && realmsServer.id == realmsServer2.id) {
                this.realmSelectionList.setSelected(serverEntry);
            }
        }

        this.updateButtonStates();
    }

    private void addEntriesForNotification(RealmsMainScreen.RealmSelectionList selectionList, RealmsNotification notification) {
        if (notification instanceof RealmsNotification.VisitUrl visitUrl) {
            Component component = visitUrl.getMessage();
            int i = this.font.wordWrapHeight(component, 216);
            int j = Mth.positiveCeilDiv(i + 7, 36) - 1;
            selectionList.addEntry(new RealmsMainScreen.NotificationMessageEntry(component, j + 2, visitUrl));

            for (int k = 0; k < j; k++) {
                selectionList.addEntry(new RealmsMainScreen.EmptyEntry());
            }

            selectionList.addEntry(new RealmsMainScreen.ButtonEntry(visitUrl.buildOpenLinkButton(this)));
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

        for (RealmsServer realmsServer : this.serverList) {
            if (this.isSelfOwnedNonExpiredServer(realmsServer)) {
                list.add(realmsServer.id);
            }
        }

        return list;
    }

    private void onRenew(@Nullable RealmsServer realmsServer) {
        if (realmsServer != null) {
            String string = CommonLinks.extendRealms(realmsServer.remoteSubscriptionId, this.minecraft.getUser().getProfileId(), realmsServer.expiredTrial);
            this.minecraft.keyboardHandler.setClipboard(string);
            Util.getPlatform().openUri(string);
        }
    }

    private void configureClicked(@Nullable RealmsServer realmsServer) {
        if (realmsServer != null && this.minecraft.isLocalPlayer(realmsServer.ownerUUID)) {
            this.minecraft.setScreen(new RealmsConfigureWorldScreen(this, realmsServer.id));
        }
    }

    private void leaveClicked(@Nullable RealmsServer realmsServer) {
        if (realmsServer != null && !this.minecraft.isLocalPlayer(realmsServer.ownerUUID)) {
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

    @Nullable
    private RealmsServer getSelectedServer() {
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
                            RealmsMainScreen.LOGGER.error("Couldn't configure world", realmsServiceException);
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
        this.serverList.removeItem(server);
        this.realmSelectionList.children().removeIf(entry -> {
            RealmsServer realmsServer2 = entry.getServer();
            return realmsServer2 != null && realmsServer2.id == server.id;
        });
        this.realmSelectionList.setSelected((RealmsMainScreen.Entry)null);
        this.updateButtonStates();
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
        this.realmSelectionList.setSelected((RealmsMainScreen.Entry)null);
    }

    @Override
    public Component getNarrationMessage() {
        return switch (this.activeLayoutState) {
            case LOADING -> CommonComponents.joinForNarration(super.getNarrationMessage(), LOADING_TEXT);
            case NO_REALMS -> CommonComponents.joinForNarration(super.getNarrationMessage(), NO_REALMS_TEXT);
            case LIST -> super.getNarrationMessage();
        };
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
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (this.trialsAvailable && this.addRealmButton.active) {
            RealmsPopupScreen.renderDiamond(guiGraphics, this.addRealmButton);
        }

        switch (RealmsClient.ENVIRONMENT) {
            case STAGE:
                this.renderEnvironment(guiGraphics, "STAGE!", -256);
                break;
            case LOCAL:
                this.renderEnvironment(guiGraphics, "LOCAL!", 8388479);
        }
    }

    private void openTrialAvailablePopup() {
        this.minecraft.setScreen(new RealmsPopupScreen(this, this.trialsAvailable));
    }

    public static void play(@Nullable RealmsServer realmsServer, Screen lastScreen) {
        if (realmsServer != null) {
            Minecraft.getInstance().setScreen(new RealmsLongRunningMcoTaskScreen(lastScreen, new GetServerDetailsTask(lastScreen, realmsServer)));
        }
    }

    boolean isSelfOwnedServer(RealmsServer server) {
        return this.minecraft.isLocalPlayer(server.ownerUUID);
    }

    private boolean isSelfOwnedNonExpiredServer(RealmsServer server) {
        return this.isSelfOwnedServer(server) && !server.expired;
    }

    private void renderEnvironment(GuiGraphics guiGraphics, String text, int color) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(this.width / 2 - 25, 20.0F, 0.0F);
        guiGraphics.pose().mulPose(Axis.ZP.rotationDegrees(-20.0F));
        guiGraphics.pose().scale(1.5F, 1.5F, 1.5F);
        guiGraphics.drawString(this.font, text, 0, 0, color, false);
        guiGraphics.pose().popPose();
    }

    @Environment(EnvType.CLIENT)
    class ButtonEntry extends RealmsMainScreen.Entry {
        private final Button button;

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
            this.button.setPosition(RealmsMainScreen.this.width / 2 - 75, top + 4);
            this.button.render(guiGraphics, mouseX, mouseY, partialTick);
        }

        @Override
        public Component getNarration() {
            return this.button.getMessage();
        }
    }

    @Environment(EnvType.CLIENT)
    static class CrossButton extends ImageButton {
        private static final WidgetSprites SPRITES = new WidgetSprites(
            new ResourceLocation("widget/cross_button"), new ResourceLocation("widget/cross_button_highlighted")
        );

        protected CrossButton(Button.OnPress onPress, Component message) {
            super(0, 0, 14, 14, SPRITES, onPress);
            this.setTooltip(Tooltip.create(message));
        }
    }

    @Environment(EnvType.CLIENT)
    class EmptyEntry extends RealmsMainScreen.Entry {
        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
        }

        @Override
        public Component getNarration() {
            return Component.empty();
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
    enum LayoutState {
        LOADING,
        NO_REALMS,
        LIST;
    }

    @Environment(EnvType.CLIENT)
    static class NotificationButton extends SpriteIconButton.CenteredIcon {
        private static final ResourceLocation[] NOTIFICATION_ICONS = new ResourceLocation[]{
            new ResourceLocation("notification/1"),
            new ResourceLocation("notification/2"),
            new ResourceLocation("notification/3"),
            new ResourceLocation("notification/4"),
            new ResourceLocation("notification/5"),
            new ResourceLocation("notification/more")
        };
        private static final int UNKNOWN_COUNT = Integer.MAX_VALUE;
        private static final int SIZE = 20;
        private static final int SPRITE_SIZE = 14;
        private int notificationCount;

        public NotificationButton(Component message, ResourceLocation sprite, Button.OnPress onPress) {
            super(20, 20, message, 14, 14, sprite, onPress);
        }

        int notificationCount() {
            return this.notificationCount;
        }

        public void setNotificationCount(int notificationCount) {
            this.notificationCount = notificationCount;
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
            if (this.active && this.notificationCount != 0) {
                this.drawNotificationCounter(guiGraphics);
            }
        }

        private void drawNotificationCounter(GuiGraphics guiGraphics) {
            guiGraphics.blitSprite(NOTIFICATION_ICONS[Math.min(this.notificationCount, 6) - 1], this.getX() + this.getWidth() - 5, this.getY() - 3, 8, 8);
        }
    }

    @Environment(EnvType.CLIENT)
    class NotificationMessageEntry extends RealmsMainScreen.Entry {
        private static final int SIDE_MARGINS = 40;
        private static final int OUTLINE_COLOR = -12303292;
        private final Component text;
        private final int frameItemHeight;
        private final List<AbstractWidget> children = new ArrayList<>();
        @Nullable
        private final RealmsMainScreen.CrossButton dismissButton;
        private final MultiLineTextWidget textWidget;
        private final GridLayout gridLayout;
        private final FrameLayout textFrame;
        private int lastEntryWidth = -1;

        public NotificationMessageEntry(Component text, int frameItemHeight, RealmsNotification notification) {
            this.text = text;
            this.frameItemHeight = frameItemHeight;
            this.gridLayout = new GridLayout();
            int i = 7;
            this.gridLayout.addChild(ImageWidget.sprite(20, 20, RealmsMainScreen.INFO_SPRITE), 0, 0, this.gridLayout.newCellSettings().padding(7, 7, 0, 0));
            this.gridLayout.addChild(SpacerElement.width(40), 0, 0);
            this.textFrame = this.gridLayout.addChild(new FrameLayout(0, 9 * 3 * (frameItemHeight - 1)), 0, 1, this.gridLayout.newCellSettings().paddingTop(7));
            this.textWidget = this.textFrame
                .addChild(
                    new MultiLineTextWidget(text, RealmsMainScreen.this.font).setCentered(true),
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
            guiGraphics.renderOutline(left - 2, top - 2, width, 36 * this.frameItemHeight - 2, -12303292);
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
    class RealmSelectionList extends RealmsObjectSelectionList<RealmsMainScreen.Entry> {
        public RealmSelectionList() {
            super(RealmsMainScreen.this.width, RealmsMainScreen.this.height, 0, RealmsMainScreen.this.height, 36);
        }

        public void setSelected(@Nullable RealmsMainScreen.Entry entry) {
            super.setSelected(entry);
            RealmsMainScreen.this.updateButtonStates();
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
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                guiGraphics.blitSprite(RealmsMainScreen.NEW_REALM_SPRITE, left + 36 + 10, top + 6, 40, 20);
                int i = left + 36 + 10 + 40 + 10;
                guiGraphics.drawString(RealmsMainScreen.this.font, RealmsMainScreen.SERVER_UNITIALIZED_TEXT, i, top + 12, -1);
            } else {
                int j = 225;
                int k = 2;
                this.renderStatusLights(this.serverData, guiGraphics, left + 36, top, mouseX, mouseY, 225, 2);
                if (RealmsMainScreen.this.isSelfOwnedServer(this.serverData) && this.serverData.expired) {
                    Component component = this.serverData.expiredTrial ? RealmsMainScreen.TRIAL_EXPIRED_TEXT : RealmsMainScreen.SUBSCRIPTION_EXPIRED_TEXT;
                    int l = top + 11 + 5;
                    guiGraphics.drawString(RealmsMainScreen.this.font, component, left + 36 + 2, l + 1, 15553363, false);
                } else {
                    if (this.serverData.worldType == RealmsServer.WorldType.MINIGAME) {
                        int m = 13413468;
                        int n = RealmsMainScreen.this.font.width(RealmsMainScreen.SELECT_MINIGAME_PREFIX);
                        guiGraphics.drawString(RealmsMainScreen.this.font, RealmsMainScreen.SELECT_MINIGAME_PREFIX, left + 36 + 2, top + 12, 13413468, false);
                        guiGraphics.drawString(RealmsMainScreen.this.font, this.serverData.getMinigameName(), left + 36 + 2 + n, top + 12, 7105644, false);
                    } else {
                        guiGraphics.drawString(RealmsMainScreen.this.font, this.serverData.getDescription(), left + 36 + 2, top + 12, 7105644, false);
                    }

                    if (!RealmsMainScreen.this.isSelfOwnedServer(this.serverData)) {
                        guiGraphics.drawString(RealmsMainScreen.this.font, this.serverData.owner, left + 36 + 2, top + 12 + 11, 5000268, false);
                    }
                }

                guiGraphics.drawString(RealmsMainScreen.this.font, this.serverData.getName(), left + 36 + 2, top + 1, -1, false);
                RealmsUtil.renderPlayerFace(guiGraphics, left + 36 - 36, top, 32, this.serverData.ownerUUID);
            }
        }

        private void playRealm() {
            RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            RealmsMainScreen.play(this.serverData, RealmsMainScreen.this);
        }

        private void createUnitializedRealm() {
            RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            RealmsCreateRealmScreen realmsCreateRealmScreen = new RealmsCreateRealmScreen(this.serverData, RealmsMainScreen.this);
            RealmsMainScreen.this.minecraft.setScreen(realmsCreateRealmScreen);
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
                this.createUnitializedRealm();
            } else if (RealmsMainScreen.this.shouldPlayButtonBeActive(this.serverData)) {
                if (Util.getMillis() - RealmsMainScreen.this.lastClickTime < 250L && this.isFocused()) {
                    this.playRealm();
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
            if (CommonInputs.selected(keyCode)) {
                if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                    this.createUnitializedRealm();
                    return true;
                }

                if (RealmsMainScreen.this.shouldPlayButtonBeActive(this.serverData)) {
                    this.playRealm();
                    return true;
                }
            }

            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        private void renderStatusLights(RealmsServer realmsServer, GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, int width, int height) {
            int i = x + width + 22;
            if (realmsServer.expired) {
                this.drawRealmStatus(guiGraphics, i, y + height, mouseX, mouseY, RealmsMainScreen.EXPIRED_SPRITE, () -> RealmsMainScreen.SERVER_EXPIRED_TOOLTIP);
            } else if (realmsServer.state == RealmsServer.State.CLOSED) {
                this.drawRealmStatus(guiGraphics, i, y + height, mouseX, mouseY, RealmsMainScreen.CLOSED_SPRITE, () -> RealmsMainScreen.SERVER_CLOSED_TOOLTIP);
            } else if (RealmsMainScreen.this.isSelfOwnedServer(realmsServer) && realmsServer.daysLeft < 7) {
                this.drawRealmStatus(
                    guiGraphics,
                    i,
                    y + height,
                    mouseX,
                    mouseY,
                    RealmsMainScreen.EXPIRES_SOON_SPRITE,
                    () -> {
                        if (realmsServer.daysLeft <= 0) {
                            return RealmsMainScreen.SERVER_EXPIRES_SOON_TOOLTIP;
                        } else {
                            return realmsServer.daysLeft == 1
                                ? RealmsMainScreen.SERVER_EXPIRES_IN_DAY_TOOLTIP
                                : Component.translatable("mco.selectServer.expires.days", realmsServer.daysLeft);
                        }
                    }
                );
            } else if (realmsServer.state == RealmsServer.State.OPEN) {
                this.drawRealmStatus(guiGraphics, i, y + height, mouseX, mouseY, RealmsMainScreen.OPEN_SPRITE, () -> RealmsMainScreen.SERVER_OPEN_TOOLTIP);
            }
        }

        private void drawRealmStatus(
            GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, ResourceLocation sprite, Supplier<Component> tooltipSupplier
        ) {
            guiGraphics.blitSprite(sprite, x, y, 10, 28);
            if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27 && mouseY < RealmsMainScreen.this.height - 40 && mouseY > 32) {
                RealmsMainScreen.this.setTooltipForNextRenderPass(tooltipSupplier.get());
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
}

