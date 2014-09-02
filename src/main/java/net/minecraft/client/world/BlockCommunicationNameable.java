package net.minecraft.client.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class BlockCommunicationNameable implements NamedScreenHandlerFactory {
    private String id;
    private Text text;

    public BlockCommunicationNameable(String var1, Text var2) {
        this.id = var1;
        this.text = var2;
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getTranslationKey() {
        return this.text.asUnformattedString();
    }

    @Override
    public boolean hasCustomName() {
        return true;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public Text getName() {
        return this.text;
    }
}

