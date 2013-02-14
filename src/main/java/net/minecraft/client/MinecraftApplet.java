package net.minecraft.client;

import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftApplet$net.minecraft.client.MinecraftApplet__1;
import net.minecraft.client.MinecraftApplet$net.minecraft.client.MinecraftApplet__2;

@Environment(EnvType.CLIENT)
public class MinecraftApplet extends Applet {
    private Canvas canvas;
    private Minecraft minecraft;
    private Thread thread = null;

    @Override
    public void init() {
        this.canvas = new MinecraftApplet__1(this);
        boolean var1 = "true".equalsIgnoreCase(this.getParameter("fullscreen"));
        this.minecraft = new MinecraftApplet__2(this, this.canvas, this, this.getWidth(), this.getHeight(), var1);
        this.minecraft.hostAddress = this.getDocumentBase().getHost();
        if (this.getDocumentBase().getPort() > 0) {
            this.minecraft.hostAddress = this.minecraft.hostAddress + ":" + this.getDocumentBase().getPort();
        }

        if (this.getParameter("username") != null && this.getParameter("sessionid") != null) {
            this.minecraft.session = new Session(this.getParameter("username"), this.getParameter("sessionid"));
            this.minecraft.getLogger().info("Setting user: " + this.minecraft.session.username);
            System.out.println("(Session ID is " + this.minecraft.session.id + ")");
        } else {
            this.minecraft.session = new Session("Player", "");
        }

        this.minecraft.setDemo("true".equals(this.getParameter("demo")));
        if (this.getParameter("server") != null && this.getParameter("port") != null) {
            this.minecraft.setStartupServer(this.getParameter("server"), Integer.parseInt(this.getParameter("port")));
        }

        this.minecraft.appletMode = !"true".equals(this.getParameter("stand-alone"));
        this.setLayout(new BorderLayout());
        this.add(this.canvas, "Center");
        this.canvas.setFocusable(true);
        this.canvas.setFocusTraversalKeysEnabled(false);
        this.validate();
    }

    public void startThread() {
        if (this.thread == null) {
            this.thread = new Thread(this.minecraft, "Minecraft main thread");
            this.thread.start();
        }
    }

    @Override
    public void start() {
        if (this.minecraft != null) {
            this.minecraft.paused = false;
        }
    }

    @Override
    public void stop() {
        if (this.minecraft != null) {
            this.minecraft.paused = true;
        }
    }

    @Override
    public void destroy() {
        this.stopThread();
    }

    public void stopThread() {
        if (this.thread != null) {
            this.minecraft.stop();

            try {
                this.thread.join(10000L);
            } catch (InterruptedException var4) {
                try {
                    this.minecraft.shutdown();
                } catch (Exception var3) {
                    var3.printStackTrace();
                }
            }

            this.thread = null;
        }
    }
}

