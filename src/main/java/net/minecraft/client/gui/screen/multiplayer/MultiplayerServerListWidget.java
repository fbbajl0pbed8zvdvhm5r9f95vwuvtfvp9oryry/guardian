package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.network.LanServerEntry;
import net.minecraft.client.options.ServerList;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListWidget extends EntryListWidget<MultiplayerServerListWidget.C_6890414> {
    private final MultiplayerScreen parent;
    private final List<ServerListEntryWidget> servers = Lists.newArrayList();
    private final MultiplayerServerListWidget.C_6890414 scanningWidget = new LanScanWidget();
    private final List<net.minecraft.client.gui.widget.LanServerEntry> lanServers = Lists.newArrayList();
    private int currentServerIndex = -1;

    private void m_0869628() {
        this.clear();
        this.servers.forEach(this::add);
        this.add(this.scanningWidget);
        this.lanServers.forEach(this::add);
    }

    public MultiplayerServerListWidget(MultiplayerScreen multiplayerScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.parent = multiplayerScreen;
    }

    public void setCurrentServerIndex(int i) {
        this.currentServerIndex = i;
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return i == this.currentServerIndex;
    }

    @Override
    protected void m_4868929(int i) {
        this.parent.m_8176405(i);
        if (this.getChildren().get(this.getCurrentServerIndex()) instanceof LanScanWidget) {
            this.parent.m_8176405(i > 0 ? 1 : -1);
        }
    }

    public int getCurrentServerIndex() {
        return this.currentServerIndex;
    }

    public void setServers(ServerList serverList) {
        this.servers.clear();

        for (int i = 0; i < serverList.size(); i++) {
            this.servers.add(new ServerListEntryWidget(this.parent, serverList.get(i)));
        }

        this.m_0869628();
    }

    public void setLanServers(List<LanServerEntry> list) {
        this.lanServers.clear();

        for (LanServerEntry lanServerEntry : list) {
            this.lanServers.add(new net.minecraft.client.gui.widget.LanServerEntry(this.parent, lanServerEntry));
        }

        this.m_0869628();
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 30;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 85;
    }

    @Override
    public boolean m_9957849() {
        return true;
    }

    @Override
    protected boolean m_5773187() {
        return this.parent.getFocused() == this;
    }

    @Override
    public void changeFocus(boolean bl) {
        if (bl && this.getCurrentServerIndex() < 0 && this.size() > 0) {
            this.m_4868929(1);
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class C_6890414 extends EntryListWidget.Entry<MultiplayerServerListWidget.C_6890414> {
    }
}

