package net.minecraft.client.gui.components.tabs;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class TabNavigationBar extends GridLayout {
    private int width;
    private final TabManager tabManager;
    private final ImmutableList<Tab> tabs;
    private final ImmutableMap<Tab, Button> tabButtons;

    public void setWidth(int i) {
        this.width = i;
    }

    public static Builder builder(TabManager tabManager, int i) {
        return new Builder(tabManager, i);
    }

    TabNavigationBar(int i, int j, int k, TabManager tabManager, Iterable<Tab> iterable) {
        super(i, j);
        this.width = k;
        this.tabManager = tabManager;
        this.tabs = ImmutableList.copyOf(iterable);
        ImmutableMap.Builder<Tab, Button> builder = ImmutableMap.builder();
        int l = 0;
        Iterator var8 = iterable.iterator();

        while(var8.hasNext()) {
            Tab tab = (Tab)var8.next();
            Button button = Button.builder(tab.getTabTitle(), (buttonx) -> {
                this.selectTab(Optional.of(buttonx), tab);
            }).createNarration((supplier) -> {
                return Component.translatable("gui.narrate.tab", tab.getTabTitle());
            }).build();
            builder.put(tab, (Button)this.addChild(button, 0, l++));
        }

        this.tabButtons = builder.build();
        this.arrangeElements();
    }

    public void arrangeElements() {
        Divisor divisor = new Divisor(this.width, this.tabs.size());
        UnmodifiableIterator var2 = this.tabButtons.values().iterator();

        while(var2.hasNext()) {
            Button button = (Button)var2.next();
            button.setWidth(divisor.nextInt());
        }

        super.arrangeElements();
    }

    private void selectTab(Optional<Button> optional, Tab tab) {
        this.tabButtons.values().forEach((button) -> {
            button.active = true;
        });
        optional.ifPresent((button) -> {
            button.active = false;
        });
        this.tabManager.setCurrentTab(tab);
    }

    public void setInitialTab(Tab tab) {
        this.selectTab(Optional.ofNullable((Button)this.tabButtons.get(tab)), tab);
    }

    public void setInitialTab(int i) {
        this.setInitialTab((Tab)this.tabs.get(i));
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private int x = 0;
        private int y = 0;
        private int width;
        private final TabManager tabManager;
        private final List<Tab> tabs = new ArrayList();

        Builder(TabManager tabManager, int i) {
            this.tabManager = tabManager;
            this.width = i;
        }

        public Builder addTab(Tab tab) {
            this.tabs.add(tab);
            return this;
        }

        public Builder addTabs(Tab... tabs) {
            Collections.addAll(this.tabs, tabs);
            return this;
        }

        public Builder setX(int i) {
            this.x = i;
            return this;
        }

        public Builder setY(int i) {
            this.y = i;
            return this;
        }

        public Builder setPosition(int i, int j) {
            return this.setX(i).setY(j);
        }

        public Builder setWidth(int i) {
            this.width = i;
            return this;
        }

        public TabNavigationBar build() {
            return new TabNavigationBar(this.x, this.y, this.width, this.tabManager, this.tabs);
        }
    }
}

