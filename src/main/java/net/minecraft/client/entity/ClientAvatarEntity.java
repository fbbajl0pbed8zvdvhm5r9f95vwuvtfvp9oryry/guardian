package net.minecraft.client.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.Parrot;

@Environment(EnvType.CLIENT)
public interface ClientAvatarEntity {
    ClientAvatarState avatarState();

    PlayerSkin getSkin();

    @Nullable
    Component belowNameDisplay();

    @Nullable
    Parrot.Variant getParrotVariantOnShoulder(boolean bl);

    boolean showExtraEars();
}

