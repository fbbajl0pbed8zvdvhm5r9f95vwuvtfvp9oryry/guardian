package net.minecraft.client.realms.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.realms.dto.RealmsWorldLocationValueObject;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class CreateRealmsWorldScreen extends Screen {
    protected CreateRealmsServerScreen parent;
    private int cooldown = -1;
    private CreateRealmsWorldScreen__WorldList worlds;
    private OptionButtonWidget optionButton;
    private RealmsWorldLocationValueObject location;
    private List<RealmsWorldLocationValueObject> f_95182673;
    private String name;
    private String f_41389304;

    public CreateRealmsWorldScreen(
        CreateRealmsServerScreen var1, List<RealmsWorldLocationValueObject> var2, RealmsWorldLocationValueObject var3, String var4, String var5
    ) {
        this.parent = var1;
        this.f_95182673 = var2;
        this.location = var3;
        this.name = var4;
        this.f_41389304 = var5;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.add(this.optionButton = new OptionButtonWidget(6, this.width / 2 - 75, this.height - 38, var1.translate("gui.done")));
        this.worlds = new CreateRealmsWorldScreen__WorldList(this);
        this.worlds.setScrollButtonIds(this.buttons, 7, 8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            switch (var1.id) {
                case 5:
                    break;
                case 6:
                    this.parent.m_13837016(this.location, this.name, this.f_41389304);
                    this.minecraft.openScreen(this.parent);
                    break;
                default:
                    this.worlds.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.worlds.render(var1, var2, var3);
        if (this.cooldown <= 0) {
            this.minecraft.texturePacks.reload();
            this.cooldown += 20;
        }

        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.create.world.location.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + var4.translate("mco.create.world.location.warning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        super.tick();
        this.cooldown--;
    }
}

