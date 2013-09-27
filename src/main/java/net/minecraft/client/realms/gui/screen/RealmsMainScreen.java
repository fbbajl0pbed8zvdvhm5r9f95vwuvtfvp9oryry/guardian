package net.minecraft.client.realms.gui.screen;

import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.RealmsServerList;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsServerState;
import net.minecraft.client.realms.gui.MoreInfoButtonWidget;
import net.minecraft.client.realms.task.RealmsServerLoginTask;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Formatting;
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
    private Screen parent;
    private RealmsMainScreen__SelectionList realmsSelectionList;
    private static int f_31682151;
    private static final Object f_20088247 = new Object();
    private long serverId = -1L;
    private ButtonWidget configureButton;
    private ButtonWidget subscribeButton;
    private MoreInfoButtonWidget moreInfoButton;
    private ButtonWidget playButton;
    private String textPromptText;
    private static RealmsServerList realmsServerList = new RealmsServerList();
    private boolean selectionListInitialized;
    private List serverList = Lists.newArrayList();
    private volatile int realmsSubscriptionStatus = 0;
    private Long f_66056178;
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
        this.buttons.add(this.subscribeButton = new ButtonWidget(2, this.width / 2 - 48, this.height - 52, 100, 20, I18n.translate("mco.selectServer.create")));
        this.buttons
            .add(this.configureButton = new ButtonWidget(3, this.width / 2 + 58, this.height - 52, 100, 20, I18n.translate("mco.selectServer.configure")));
        this.buttons
            .add(
                this.moreInfoButton = new MoreInfoButtonWidget(4, this.width / 2 - 154, this.height - 28, 154, 20, I18n.translate("mco.selectServer.moreinfo"))
            );
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 28, 153, 20, I18n.translate("gui.cancel")));
        RealmsServer var1 = this.findServer(this.serverId);
        this.configureButton.active = false;
        this.playButton.active = var1 != null && var1.state.equals(RealmsServerState.OPEN.name()) && !var1.expired;
        this.subscribeButton.active = this.realmsSubscriptionStatus > 0;
        if (var1 != null && !var1.owner.equals(this.minecraft.getSession().getUsername())) {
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
                        if (this.f_66056178 != null && this.f_66056178 == var3.id) {
                            this.f_66056178 = null;
                            var3.f_59827928 = false;
                        }
                        break;
                    }
                }
            }

            this.realmsSubscriptionStatus = realmsServerList.getSubscriptionStatus();
            this.serverList = var1;
            realmsServerList.unset();
        }

        this.subscribeButton.active = this.realmsSubscriptionStatus > 0;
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
                realmsServerList.cancelTimer();
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 2) {
                realmsServerList.cancelTimer();
                this.minecraft.openScreen(new CreateRealmsServerScreen(this));
            } else if (var1.id == 4) {
                this.moreInfoButton.openLink("http://realms.minecraft.net/");
            } else {
                this.realmsSelectionList.buttonClicked(var1);
            }
        }
    }

    private void openLeaveScreen() {
        RealmsServer var1 = this.findServer(this.serverId);
        if (var1 != null) {
            if (this.minecraft.getSession().getUsername().equals(var1.owner)) {
                RealmsServer var2 = this.getOwnWorld(var1.id);
                if (var2 != null) {
                    realmsServerList.cancelTimer();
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

    public void resetServerId(long var1) {
        this.serverId = -1L;
        this.f_66056178 = var1;
    }

    private RealmsServer getOwnWorld(long var1) {
        Session var3 = this.minecraft.getSession();
        RealmsClient var4 = new RealmsClient(var3.getId(), var3.getUsername(), "13w39b", Minecraft.getInstance().getNetworkProxy());

        try {
            return var4.createServer(var1);
        } catch (RealmsException var6) {
            LOGGER.error("Couldn't get own world", var6);
        } catch (IOException var7) {
            LOGGER.error("Couldn't parse response getting own world", var7);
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
            InviteListScreen var4 = new InviteListScreen(this);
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

        if (var4 && var3 != 0) {
            int var9 = var1 + 12;
            int var10 = var2 - 12;
            String var7 = I18n.translate("mco.invites.pending");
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
            realmsServerList.cancelTimer();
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

    private void m_15538340(RealmsServer var1) {
        if (var1.serverName.equals("")) {
            var1.serverName = Formatting.GRAY + "" + 0;
        }

        var1.serverId = 80;
        ServerAddress var2 = ServerAddress.parse(var1.ip);
        Socket var3 = null;
        DataInputStream var4 = null;
        DataOutputStream var5 = null;

        try {
            var3 = new Socket();
            var3.setSoTimeout(3000);
            var3.setTcpNoDelay(true);
            var3.setTrafficClass(18);
            var3.connect(new InetSocketAddress(var2.getAddress(), var2.getPort()), 3000);
            var4 = new DataInputStream(var3.getInputStream());
            var5 = new DataOutputStream(var3.getOutputStream());
            var5.write(254);
            var5.write(1);
            if (var4.read() != 255) {
                throw new IOException("Bad message");
            }

            String var6 = Packet.readString(var4, 256);
            char[] var7 = var6.toCharArray();

            for (int var8 = 0; var8 < var7.length; var8++) {
                if (var7[var8] != 167 && var7[var8] != 0 && SharedConstants.VALID_CHAT_CHARACTERS.indexOf(var7[var8]) < 0) {
                    var7[var8] = '?';
                }
            }

            var6 = new String(var7);
            if (var6.startsWith("§") && var6.length() > 1) {
                String[] var30 = var6.substring(1).split("\u0000");
                if (MathHelper.parseInt(var30[0], 0) == 1) {
                    var1.serverId = MathHelper.parseInt(var30[1], var1.serverId);
                    int var31 = MathHelper.parseInt(var30[4], 0);
                    int var32 = MathHelper.parseInt(var30[5], 0);
                    if (var31 >= 0 && var32 >= 0) {
                        var1.serverName = Formatting.GRAY + "" + var31;
                    } else {
                        var1.serverName = "" + Formatting.DARK_GRAY + "???";
                    }
                } else {
                    var1.serverId = 81;
                    var1.serverName = "" + Formatting.DARK_GRAY + "???";
                }
            } else {
                String[] var29 = var6.split("§");
                Serializable var28 = var29[0];
                int var9 = -1;
                int var10 = -1;

                try {
                    var9 = Integer.parseInt(var29[1]);
                    var10 = Integer.parseInt(var29[2]);
                } catch (Exception var25) {
                }

                var1.motd = Formatting.GRAY + var28;
                if (var9 >= 0 && var10 > 0) {
                    var1.serverName = Formatting.GRAY + "" + var9;
                } else {
                    var1.serverName = "" + Formatting.DARK_GRAY + "???";
                }

                var1.serverId = 79;
            }
        } finally {
            try {
                if (var4 != null) {
                    var4.close();
                }
            } catch (Throwable var24) {
            }

            try {
                if (var5 != null) {
                    var5.close();
                }
            } catch (Throwable var23) {
            }

            try {
                if (var3 != null) {
                    var3.close();
                }
            } catch (Throwable var22) {
            }
        }
    }
}

