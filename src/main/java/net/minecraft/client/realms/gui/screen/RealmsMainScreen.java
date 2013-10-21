package net.minecraft.client.realms.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RealmsServerList;
import net.minecraft.client.realms.RealmsServerPinger;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsServerState;
import net.minecraft.client.realms.gui.MoreInfoButtonWidget;
import net.minecraft.client.realms.task.RealmsServerLoginTask;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RealmsMainScreen extends Screen {
    private static final AtomicInteger configureRequesterId = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private static final Identifier TITLE_LOCATION = new Identifier("textures/gui/title/minecraft.png");
    private static RealmsServerList realmsServerList = new RealmsServerList();
    private static RealmsServerPinger realmsServerPinger = new RealmsServerPinger();
    private static final ThreadPoolExecutor SERVER_PINGER_THREAD_POOL = new ScheduledThreadPoolExecutor(
        5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
    );
    private Screen parent;
    private RealmsMainScreen__SelectionList realmsSelectionList;
    private long serverId = -1L;
    private ButtonWidget configureButton;
    private ButtonWidget subscribeButton;
    private MoreInfoButtonWidget moreInfoButton;
    private ButtonWidget playButton;
    private String textPromptText;
    private boolean selectionListInitialized;
    private List serverList = Lists.newArrayList();
    private volatile int realmsSubscriptionStatus = 0;
    private int tick;

    public RealmsMainScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        realmsServerList.init(this.minecraft.getSession());
        if (!this.selectionListInitialized) {
            this.selectionListInitialized = true;
            this.realmsSelectionList = new RealmsMainScreen__SelectionList(this);
        } else {
            this.realmsSelectionList.updateBounds(this.width, this.height, 32, this.height - 64);
        }

        this.addButtons();
    }

    public void addButtons() {
        this.buttons.add(this.playButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("mco.selectServer.play")));
        String var1 = this.realmsSubscriptionStatus > 0 ? I18n.translate("mco.selectServer.create") : I18n.translate("mco.selectServer.buy");
        this.buttons.add(this.subscribeButton = new ButtonWidget(2, this.width / 2 - 48, this.height - 52, 100, 20, var1));
        this.buttons
            .add(this.configureButton = new ButtonWidget(3, this.width / 2 + 58, this.height - 52, 100, 20, I18n.translate("mco.selectServer.configure")));
        this.buttons
            .add(
                this.moreInfoButton = new MoreInfoButtonWidget(4, this.width / 2 - 154, this.height - 28, 154, 20, I18n.translate("mco.selectServer.moreinfo"))
            );
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 28, 153, 20, I18n.translate("gui.cancel")));
        RealmsServer var2 = this.findServer(this.serverId);
        this.playButton.active = var2 != null && var2.state.equals(RealmsServerState.OPEN.name()) && !var2.expired;
        this.configureButton.active = var2 != null && !var2.state.equals(RealmsServerState.ADMIN_LOCK.name());
        if (var2 != null && !var2.owner.equals(this.minecraft.getSession().getUsername())) {
            this.configureButton.message = I18n.translate("mco.selectServer.leave");
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.tick++;
        if (realmsServerList.isSet()) {
            List var1 = realmsServerList.getServerList();

            for (RealmsServer var3 : var1) {
                for (RealmsServer var5 : this.serverList) {
                    if (var3.id == var5.id) {
                        var3.copyFromServer(var5);
                        break;
                    }
                }
            }

            this.realmsSubscriptionStatus = realmsServerList.getSubscriptionStatus();
            this.serverList = var1;
            realmsServerList.unset();
        }

        this.subscribeButton.message = this.realmsSubscriptionStatus > 0 ? I18n.translate("mco.selectServer.create") : I18n.translate("mco.selectServer.buy");
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.openScreen(this.serverId);
            } else if (var1.id == 3) {
                this.openLeaveScreen();
            } else if (var1.id == 0) {
                this.cancel();
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 2) {
                this.cancel();
                this.minecraft.openScreen(this.realmsSubscriptionStatus > 0 ? new CreateRealmsServerScreen(this) : new BuyRealmsScreen(this));
            } else if (var1.id == 4) {
                this.openQuestionScreen();
            } else {
                this.realmsSelectionList.buttonClicked(var1);
            }
        }
    }

    private void cancel() {
        realmsServerList.cancelTimer();
        realmsServerPinger.cancel();
    }

    private void openQuestionScreen() {
        String var1 = I18n.translate("mco.more.info.question.line1");
        String var2 = I18n.translate("mco.more.info.question.line2");
        this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.INFO, var1, var2, 4));
    }

    private void openLeaveScreen() {
        RealmsServer var1 = this.findServer(this.serverId);
        if (var1 != null) {
            if (this.minecraft.getSession().getUsername().equals(var1.owner)) {
                RealmsServer var2 = this.getOwnWorld(var1.id);
                if (var2 != null) {
                    this.cancel();
                    this.minecraft.openScreen(new ConfigureRealmsWorldScreen(this, var2));
                }
            } else {
                String var4 = I18n.translate("mco.configure.world.leave.question.line1");
                String var3 = I18n.translate("mco.configure.world.leave.question.line2");
                this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.INFO, var4, var3, 3));
            }
        }
    }

    private RealmsServer findServer(long var1) {
        for (RealmsServer var4 : this.serverList) {
            if (var4.id == var1) {
                return var4;
            }
        }

        return null;
    }

    private int getServerListPosition(long var1) {
        for (int var3 = 0; var3 < this.serverList.size(); var3++) {
            if (((RealmsServer)this.serverList.get(var3)).id == var1) {
                return var3;
            }
        }

        return -1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 3 && var1) {
            new RealmsMainScreen__60360506(this, "MCO Configure Requester #" + configureRequesterId.incrementAndGet()).start();
        } else if (var2 == 4 && var1) {
            this.moreInfoButton.openLink("http://realms.minecraft.net/");
        }

        this.minecraft.openScreen(this);
    }

    private void getServerListSize() {
        int var1 = this.getServerListPosition(this.serverId);
        if (this.serverList.size() - 1 == var1) {
            var1--;
        }

        if (this.serverList.size() == 0) {
            var1 = -1;
        }

        if (var1 >= 0 && var1 < this.serverList.size()) {
            this.serverId = ((RealmsServer)this.serverList.get(var1)).id;
        }
    }

    public void resetServerId() {
        this.serverId = -1L;
    }

    private RealmsServer getOwnWorld(long var1) {
        Session var3 = this.minecraft.getSession();
        RealmsClient var4 = new RealmsClient(var3.getSessionId(), var3.getUsername(), "13w43a", Minecraft.getInstance().getNetworkProxy());

        try {
            return var4.createServer(var1);
        } catch (RealmsException var6) {
            LOGGER.error("Couldn't get own world");
        } catch (IOException var7) {
            LOGGER.error("Couldn't parse response getting own world");
        }

        return null;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 59) {
            this.minecraft.options.hideServerAddress = !this.minecraft.options.hideServerAddress;
            this.minecraft.options.save();
        } else {
            if (var2 != 28 && var2 != 156) {
                super.keyPressed(var1, var2);
            } else {
                this.buttonClicked((ButtonWidget)this.buttons.get(0));
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.textPromptText = null;
        this.renderBackground();
        this.realmsSelectionList.render(var1, var2, var3);
        this.drawTexture(this.width / 2 - 50, 7);
        super.render(var1, var2, var3);
        if (this.textPromptText != null) {
            this.renderPrompt(this.textPromptText, var1, var2);
        }

        this.click(var1, var2);
    }

    private void drawTexture(int var1, int var2) {
        this.minecraft.getTextureManager().bind(TITLE_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 0, 97, 200, 50);
        GL11.glPopMatrix();
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.clickedButton(var1, var2) && realmsServerList.isClickable() != 0) {
            this.cancel();
            InviteListScreen var4 = new InviteListScreen(this.parent);
            this.minecraft.openScreen(var4);
        }
    }

    private void click(int var1, int var2) {
        int var3 = realmsServerList.isClickable();
        boolean var4 = this.clickedButton(var1, var2);
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        this.drawTexture(this.width / 2 + 58, 12, var4 ? 166 : 182, 22, 16, 16);
        GL11.glPopMatrix();
        if (var3 != 0) {
            int var5 = 198 + (Math.min(var3, 6) - 1) * 8;
            int var6 = (int)(Math.max(0.0F, Math.max(MathHelper.sin((10 + this.tick) * 0.57F), MathHelper.cos(this.tick * 0.35F))) * -6.0F);
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            this.drawTexture(this.width / 2 + 58 + 4, 16 + var6, var5, 22, 8, 8);
            GL11.glPopMatrix();
        }

        if (var4) {
            int var9 = var1 + 12;
            int var10 = var2 - 12;
            String var7 = "";
            if (var3 != 0) {
                var7 = I18n.translate("mco.invites.pending");
            } else {
                var7 = I18n.translate("mco.invites.nopending");
            }

            int var8 = this.textRenderer.getWidth(var7);
            this.fillGradient(var9 - 3, var10 - 3, var9 + var8 + 3, var10 + 8 + 3, -1073741824, -1073741824);
            this.textRenderer.drawWithShadow(var7, var9, var10, -1);
        }
    }

    private boolean clickedButton(int var1, int var2) {
        int var3 = this.width / 2 + 56;
        int var4 = this.width / 2 + 78;
        byte var5 = 13;
        byte var6 = 27;
        return var3 <= var1 && var1 <= var4 && var5 <= var2 && var2 <= var6;
    }

    private void openScreen(long var1) {
        RealmsServer var3 = this.findServer(var1);
        if (var3 != null) {
            this.cancel();
            RealmsLoadingScreen var4 = new RealmsLoadingScreen(this.minecraft, this, new RealmsServerLoginTask(this, var3));
            var4.start();
            this.minecraft.openScreen(var4);
        }
    }

    private void renderServerExpiredPrompt(int var1, int var2, int var3, int var4) {
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 191, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.textPromptText = I18n.translate("mco.selectServer.expired");
        }
    }

    private void renderServerExpiresSoonPrompt(int var1, int var2, int var3, int var4, int var5) {
        if (this.tick % 20 < 10) {
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.drawTexture(var1 * 2, var2 * 2, 207, 0, 16, 15);
            GL11.glPopMatrix();
        }

        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            if (var5 == 0) {
                this.textPromptText = I18n.translate("mco.selectServer.expires.soon");
            } else if (var5 == 1) {
                this.textPromptText = I18n.translate("mco.selectServer.expires.day");
            } else {
                this.textPromptText = I18n.translate("mco.selectServer.expires.days", var5);
            }
        }
    }

    private void renderServerOpenPrompt(int var1, int var2, int var3, int var4) {
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 207, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.textPromptText = I18n.translate("mco.selectServer.open");
        }
    }

    private void renderServerClosedPrompt(int var1, int var2, int var3, int var4) {
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.textPromptText = I18n.translate("mco.selectServer.closed");
        }
    }

    private void renderServerLockedPrompt(int var1, int var2, int var3, int var4) {
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.textPromptText = I18n.translate("mco.selectServer.locked");
        }
    }

    protected void renderPrompt(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.textRenderer.getWidth(var1);
            this.fillGradient(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.textRenderer.drawWithShadow(var1, var4, var5, -1);
        }
    }
}

