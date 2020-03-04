package net.minecraft.realms;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.TickableWidget;
import net.minecraft.client.gui.screens.Screen;

@Environment(EnvType.CLIENT)
public abstract class RealmsScreen extends Screen {
    public RealmsScreen() {
        super(NarratorChatListener.NO_TITLE);
    }

    protected static int row(int i) {
        return 40 + i * 13;
    }

    public void tick() {
        Iterator var1 = this.buttons.iterator();

        while(var1.hasNext()) {
            AbstractWidget abstractWidget = (AbstractWidget)var1.next();
            if (abstractWidget instanceof TickableWidget) {
                ((TickableWidget)abstractWidget).tick();
            }
        }

    }

    public void narrateLabels() {
        Stream var10000 = this.children.stream();
        RealmsLabel.class.getClass();
        var10000 = var10000.filter(RealmsLabel.class::isInstance);
        RealmsLabel.class.getClass();
        List<String> list = (List)var10000.map(RealmsLabel.class::cast).map(RealmsLabel::getText).collect(Collectors.toList());
        NarrationHelper.now((Iterable)list);
    }
}

