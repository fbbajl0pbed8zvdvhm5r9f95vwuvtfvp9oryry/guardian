package net.minecraft.client.realms.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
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
import net.minecraft.client.realms.task.RealmsServerLoginTask;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_16001007;
import net.minecraft.unmapped.C_64187860;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class RealmsMainScreen extends Screen {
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
    private ButtonWidget f_31966161;
    private ButtonWidget subscribeButton;
    private ButtonWidget playButton;
    private String textPromptText;
    private boolean selectionListInitialized;
    private List serverList = Lists.newArrayList();
    private volatile int realmsSubscriptionStatus = 0;
    private volatile int f_20177071 = 0;
    private int tick;
    private boolean f_52609134 = false;

    public RealmsMainScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        realmsServerList.m_50898089();
        if (!this.selectionListInitialized) {
            this.selectionListInitialized = true;
            this.realmsSelectionList = new RealmsMainScreen__SelectionList(this);
        } else {
            this.realmsSelectionList.updateBounds(this.width, this.height, 32, this.height - 64);
        }

        this.addButtons();
    }

    public void addButtons() {
        this.buttons.add(this.playButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 154, 20, I18n.translate("mco.selectServer.play")));
        this.buttons.add(this.f_31966161 = new ButtonWidget(5, this.width / 2 + 6, this.height - 52, 154, 20, I18n.translate("mco.selectServer.leave")));
        String var1 = this.realmsSubscriptionStatus > 0 ? I18n.translate("mco.selectServer.create") : I18n.translate("mco.selectServer.buy");
        this.buttons
            .add(this.configureButton = new ButtonWidget(3, this.width / 2 - 154, this.height - 28, 102, 20, I18n.translate("mco.selectServer.configure")));
        this.buttons.add(this.subscribeButton = new ButtonWidget(2, this.width / 2 - 48, this.height - 28, 102, 20, var1));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 58, this.height - 28, 102, 20, I18n.translate("gui.cancel")));
        RealmsServer var2 = this.findServer(this.serverId);
        this.playButton.active = var2 != null && var2.state.equals(RealmsServerState.OPEN.name()) && !var2.expired;
        this.configureButton.active = var2 != null
            && !var2.state.equals(RealmsServerState.ADMIN_LOCK.name())
            && var2.owner.equals(this.minecraft.getSession().getUsername());
        this.f_31966161.active = var2 != null
            && !var2.state.equals(RealmsServerState.ADMIN_LOCK.name())
            && !var2.owner.equals(this.minecraft.getSession().getUsername());
    }

    @Override
    public void tick() {
        super.tick();
        this.tick++;
        if (realmsServerList.m_42326827(C_16001007.SERVER_LIST)) {
            List var1 = realmsServerList.getServerList();

            for (RealmsServer var3 : var1) {
                for (RealmsServer var5 : this.serverList) {
                    if (var3.id == var5.id) {
                        var3.copyFromServer(var5);
                        break;
                    }
                }
            }

            this.serverList = var1;
        }

        if (realmsServerList.m_42326827(C_16001007.UNUSED_TOKENS)) {
            this.realmsSubscriptionStatus = realmsServerList.m_72384008();
        }

        if (realmsServerList.m_42326827(C_16001007.PENDING_INVITE)) {
            this.f_20177071 = realmsServerList.m_92759803();
        }

        realmsServerList.m_68894338();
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
                this.m_08813536();
            } else if (var1.id == 5) {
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
        realmsServerList.m_88771675();
        realmsServerPinger.cancel();
    }

    private void openQuestionScreen() {
        String var1 = I18n.translate("mco.more.info.question.line1");
        String var2 = I18n.translate("mco.more.info.question.line2");
        this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.INFO, var1, var2, 4));
    }

    private void m_08813536() {
        RealmsServer var1 = this.findServer(this.serverId);
        if (var1 != null && this.minecraft.getSession().getUsername().equals(var1.owner)) {
            RealmsServer var2 = this.getOwnWorld(var1.id);
            if (var2 != null) {
                this.cancel();
                this.minecraft.openScreen(new ConfigureRealmsWorldScreen(this, var2));
            }
        }
    }

    private void openLeaveScreen() {
        RealmsServer var1 = this.findServer(this.serverId);
        if (var1 != null && !this.minecraft.getSession().getUsername().equals(var1.owner)) {
            String var2 = I18n.translate("mco.configure.world.leave.question.line1");
            String var3 = I18n.translate("mco.configure.world.leave.question.line2");
            this.minecraft.openScreen(new ConfirmationScreen(this, ConfirmationType.INFO, var2, var3, 5));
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
        if (var2 == 5 && var1) {
            C_64187860.f_29340829.submit(new RealmsMainScreen__60360506(this));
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
        RealmsClient var4 = new RealmsClient(var3.getSessionId(), var3.getUsername(), "14w28a", Minecraft.getInstance().getNetworkProxy());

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
        } else if (var2 != 28 && var2 != 156) {
            super.keyPressed(var1, var2);
        } else {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.textPromptText = null;
        this.renderBackground();
        this.realmsSelectionList.render(var1, var2, var3);
        this.drawTexture(this.width / 2 - 50, 7);
        this.m_20959574(var1, var2);
        super.render(var1, var2, var3);
        if (this.textPromptText != null) {
            this.renderPrompt(this.textPromptText, var1, var2);
        }

        this.click(var1, var2);
    }

    private void m_20959574(int var1, int var2) {
        String var3 = I18n.translate("mco.selectServer.whatisrealms");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        int var4 = 3368635;
        int var5 = 7107012;
        int var6 = this.textRenderer.getWidth(var3) / 2;
        byte var7 = 10;
        byte var8 = 15;
        int var9 = this.width - var6 - var7;
        int var10 = var9 + var6 + 1;
        byte var11 = var8;
        int var12 = var11 + this.textRenderer.fontHeight;
        GlStateManager.translatef(var9, var11, 0.0F);
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        if (var9 <= var1 && var1 <= var10 && var11 <= var2 && var2 <= var12) {
            this.f_52609134 = true;
            this.drawString(this.textRenderer, var3, 0, 0, var5);
        } else {
            this.f_52609134 = false;
            this.drawString(this.textRenderer, var3, 0, 0, var4);
        }

        GlStateManager.popMatrix();
    }

    private void drawTexture(int var1, int var2) {
        this.minecraft.getTextureManager().bind(TITLE_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 0, 97, 200, 50);
        GlStateManager.popMatrix();
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.clickedButton(var1, var2) && this.f_20177071 != 0) {
            this.cancel();
            InviteListScreen var4 = new InviteListScreen(this.parent);
            this.minecraft.openScreen(var4);
        }

        if (this.f_52609134) {
            this.m_24594041("https://minecraft.net/realms");
        }
    }

    private void m_24594041(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            LOGGER.error("Couldn't open link");
        }
    }

    private void click(int var1, int var2) {
        int var3 = this.f_20177071;
        boolean var4 = this.clickedButton(var1, var2);
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        this.drawTexture(this.width / 2 + 58, 12, var4 ? 166 : 182, 22, 16, 16);
        GlStateManager.popMatrix();
        if (var3 != 0) {
            int var5 = 198 + (Math.min(var3, 6) - 1) * 8;
            int var6 = (int)(Math.max(0.0F, Math.max(MathHelper.sin((10 + this.tick) * 0.57F), MathHelper.cos(this.tick * 0.35F))) * -6.0F);
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            this.drawTexture(this.width / 2 + 58 + 4, 16 + var6, var5, 22, 8, 8);
            GlStateManager.popMatrix();
        }

        if (var4) {
            int var9 = var1 + 12;
            int var10 = var2 - 12;
            String var7;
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
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 191, 0, 16, 15);
        GlStateManager.popMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.textPromptText = I18n.translate("mco.selectServer.expired");
        }
    }

    private void renderServerExpiresSoonPrompt(int var1, int var2, int var3, int var4, int var5) {
        if (this.tick % 20 < 10) {
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            this.drawTexture(var1 * 2, var2 * 2, 207, 0, 16, 15);
            GlStateManager.popMatrix();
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
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 207, 0, 16, 15);
        GlStateManager.popMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.textPromptText = I18n.translate("mco.selectServer.open");
        }
    }

    private void renderServerClosedPrompt(int var1, int var2, int var3, int var4) {
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GlStateManager.popMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.textPromptText = I18n.translate("mco.selectServer.closed");
        }
    }

    private void renderServerLockedPrompt(int var1, int var2, int var3, int var4) {
        this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        this.drawTexture(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GlStateManager.popMatrix();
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

