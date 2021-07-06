package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.Subscription;
import com.mojang.realmsclient.exception.RealmsServiceException;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsSubscriptionInfoScreen extends RealmsScreen {
    static final Logger LOGGER = LogManager.getLogger();
    private static final Component SUBSCRIPTION_TITLE = new TranslatableComponent("mco.configure.world.subscription.title");
    private static final Component SUBSCRIPTION_START_LABEL = new TranslatableComponent("mco.configure.world.subscription.start");
    private static final Component TIME_LEFT_LABEL = new TranslatableComponent("mco.configure.world.subscription.timeleft");
    private static final Component DAYS_LEFT_LABEL = new TranslatableComponent("mco.configure.world.subscription.recurring.daysleft");
    private static final Component SUBSCRIPTION_EXPIRED_TEXT = new TranslatableComponent("mco.configure.world.subscription.expired");
    private static final Component SUBSCRIPTION_LESS_THAN_A_DAY_TEXT = new TranslatableComponent("mco.configure.world.subscription.less_than_a_day");
    private static final Component MONTH_SUFFIX = new TranslatableComponent("mco.configure.world.subscription.month");
    private static final Component MONTHS_SUFFIX = new TranslatableComponent("mco.configure.world.subscription.months");
    private static final Component DAY_SUFFIX = new TranslatableComponent("mco.configure.world.subscription.day");
    private static final Component DAYS_SUFFIX = new TranslatableComponent("mco.configure.world.subscription.days");
    private static final Component UNKNOWN = new TranslatableComponent("mco.configure.world.subscription.unknown");
    private final Screen lastScreen;
    final RealmsServer serverData;
    final Screen mainScreen;
    private Component daysLeft = UNKNOWN;
    private Component startDate = UNKNOWN;
    @Nullable
    private Subscription.SubscriptionType type;
    private static final String PURCHASE_LINK = "https://aka.ms/ExtendJavaRealms";

    public RealmsSubscriptionInfoScreen(Screen lastScreen, RealmsServer serverData, Screen mainScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.lastScreen = lastScreen;
        this.serverData = serverData;
        this.mainScreen = mainScreen;
    }

    @Override
    public void init() {
        this.getSubscription(this.serverData.id);
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addRenderableWidget(
            new Button(
                this.width / 2 - 100,
                row(6),
                200,
                20,
                new TranslatableComponent("mco.configure.world.subscription.extend"),
                button -> {
                    String string = "https://aka.ms/ExtendJavaRealms?subscriptionId="
                        + this.serverData.remoteSubscriptionId
                        + "&profileId="
                        + this.minecraft.getUser().getUuid();
                    this.minecraft.keyboardHandler.setClipboard(string);
                    Util.getPlatform().openUri(string);
                }
            )
        );
        this.addRenderableWidget(
            new Button(this.width / 2 - 100, row(12), 200, 20, CommonComponents.GUI_BACK, button -> this.minecraft.setScreen(this.lastScreen))
        );
        if (this.serverData.expired) {
            this.addRenderableWidget(
                new Button(
                    this.width / 2 - 100,
                    row(10),
                    200,
                    20,
                    new TranslatableComponent("mco.configure.world.delete.button"),
                    button -> {
                        Component component = new TranslatableComponent("mco.configure.world.delete.question.line1");
                        Component component2 = new TranslatableComponent("mco.configure.world.delete.question.line2");
                        this.minecraft
                            .setScreen(
                                new RealmsLongConfirmationScreen(this::deleteRealm, RealmsLongConfirmationScreen.Type.Warning, component, component2, true)
                            );
                    }
                )
            );
        }
    }

    @Override
    public Component getNarrationMessage() {
        return CommonComponents.joinLines(SUBSCRIPTION_TITLE, SUBSCRIPTION_START_LABEL, this.startDate, TIME_LEFT_LABEL, this.daysLeft);
    }

    private void deleteRealm(boolean bl) {
        if (bl) {
            (new Thread("Realms-delete-realm") {
                    @Override
                    public void run() {
                        try {
                            RealmsClient realmsClient = RealmsClient.create();
                            realmsClient.deleteWorld(RealmsSubscriptionInfoScreen.this.serverData.id);
                        } catch (RealmsServiceException realmsServiceException) {
                            RealmsSubscriptionInfoScreen.LOGGER.error("Couldn't delete world");
                            RealmsSubscriptionInfoScreen.LOGGER.error(realmsServiceException);
                        }

                        RealmsSubscriptionInfoScreen.this.minecraft
                            .execute(() -> RealmsSubscriptionInfoScreen.this.minecraft.setScreen(RealmsSubscriptionInfoScreen.this.mainScreen));
                    }
                })
                .start();
        }

        this.minecraft.setScreen(this);
    }

    private void getSubscription(long serverId) {
        RealmsClient realmsClient = RealmsClient.create();

        try {
            Subscription subscription = realmsClient.subscriptionFor(serverId);
            this.daysLeft = this.daysLeftPresentation(subscription.daysLeft);
            this.startDate = localPresentation(subscription.startDate);
            this.type = subscription.type;
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't get subscription");
            this.minecraft.setScreen(new RealmsGenericErrorScreen(realmsServiceException, this.lastScreen));
        }
    }

    private static Component localPresentation(long l) {
        Calendar calendar = new GregorianCalendar(TimeZone.getDefault());
        calendar.setTimeInMillis(l);
        return new TextComponent(DateFormat.getDateTimeInstance().format(calendar.getTime()));
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.minecraft.setScreen(this.lastScreen);
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        int i = this.width / 2 - 100;
        drawCenteredString(poseStack, this.font, SUBSCRIPTION_TITLE, this.width / 2, 17, 16777215);
        this.font.draw(poseStack, SUBSCRIPTION_START_LABEL, i, row(0), 10526880);
        this.font.draw(poseStack, this.startDate, i, row(1), 16777215);
        if (this.type == Subscription.SubscriptionType.NORMAL) {
            this.font.draw(poseStack, TIME_LEFT_LABEL, i, row(3), 10526880);
        } else if (this.type == Subscription.SubscriptionType.RECURRING) {
            this.font.draw(poseStack, DAYS_LEFT_LABEL, i, row(3), 10526880);
        }

        this.font.draw(poseStack, this.daysLeft, i, row(4), 16777215);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    private Component daysLeftPresentation(int i) {
        if (i < 0 && this.serverData.expired) {
            return SUBSCRIPTION_EXPIRED_TEXT;
        }

        if (i <= 1) {
            return SUBSCRIPTION_LESS_THAN_A_DAY_TEXT;
        }

        int j = i / 30;
        int k = i % 30;
        MutableComponent mutableComponent = new TextComponent("");
        if (j > 0) {
            mutableComponent.append(Integer.toString(j)).append(" ");
            if (j == 1) {
                mutableComponent.append(MONTH_SUFFIX);
            } else {
                mutableComponent.append(MONTHS_SUFFIX);
            }
        }

        if (k > 0) {
            if (j > 0) {
                mutableComponent.append(", ");
            }

            mutableComponent.append(Integer.toString(k)).append(" ");
            if (k == 1) {
                mutableComponent.append(DAY_SUFFIX);
            } else {
                mutableComponent.append(DAYS_SUFFIX);
            }
        }

        return mutableComponent;
    }
}

