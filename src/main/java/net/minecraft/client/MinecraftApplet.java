package net.minecraft.client;

import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.awt.AppletCanvas;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class MinecraftApplet extends Applet {
    private Canvas canvas;
    private Minecraft clientInstance;
    private Thread gameMainThread = null;

    @Override
    public void init() {
        this.canvas = new AppletCanvas(this);
        boolean var1 = "true".equalsIgnoreCase(this.getParameter("fullscreen"));
        this.clientInstance = new AppletMinecraft(this, this.canvas, this, this.getWidth(), this.getHeight(), var1);
        this.clientInstance.host = this.getDocumentBase().getHost();
        if (this.getDocumentBase().getPort() > 0) {
            this.clientInstance.host = this.clientInstance.host + ":" + this.getDocumentBase().getPort();
        }

        if (this.getParameter("username") != null && this.getParameter("sessionid") != null) {
            this.clientInstance.session = new Session(this.getParameter("username"), this.getParameter("sessionid"));
            this.clientInstance.getLogManager().info("Setting user: " + this.clientInstance.session.username);
            System.out.println("(Session ID is " + this.clientInstance.session.field_1048 + ")");
        } else {
            this.clientInstance.session = new Session("Player", "");
        }

        this.clientInstance.setDemo("true".equals(this.getParameter("demo")));
        if (this.getParameter("server") != null && this.getParameter("port") != null) {
            this.clientInstance.setServer(this.getParameter("server"), Integer.parseInt(this.getParameter("port")));
        }

        this.clientInstance.isApplet = !"true".equals(this.getParameter("stand-alone"));
        this.setLayout(new BorderLayout());
        this.add(this.canvas, "Center");
        this.canvas.setFocusable(true);
        this.canvas.setFocusTraversalKeysEnabled(false);
        this.validate();
    }

    public void startMainThread() {
        if (this.gameMainThread == null) {
            this.gameMainThread = new Thread(this.clientInstance, "Minecraft main thread");
            this.gameMainThread.start();
        }
    }

    @Override
    public void start() {
        if (this.clientInstance != null) {
            this.clientInstance.paused = false;
        }
    }

    @Override
    public void stop() {
        if (this.clientInstance != null) {
            this.clientInstance.paused = true;
        }
    }

    @Override
    public void destroy() {
        this.stopMainThread();
    }

    public void stopMainThread() {
        if (this.gameMainThread != null) {
            this.clientInstance.scheduleStop();

            try {
                this.gameMainThread.join(10000L);
            } catch (InterruptedException var4) {
                try {
                    this.clientInstance.stop();
                } catch (Exception var3) {
                    var3.printStackTrace();
                }
            }

            this.gameMainThread = null;
        }
    }
}

