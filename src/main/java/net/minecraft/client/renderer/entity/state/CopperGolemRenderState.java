package net.minecraft.client.renderer.entity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.animal.coppergolem.CopperGolemState;
import net.minecraft.world.level.block.WeatheringCopper;

@Environment(EnvType.CLIENT)
public class CopperGolemRenderState extends ArmedEntityRenderState {
    public WeatheringCopper.WeatherState weathering = WeatheringCopper.WeatherState.UNAFFECTED;
    public CopperGolemState copperGolemState = CopperGolemState.IDLE;
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState walkWithItemAnimationState = new AnimationState();
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState interactionGetItem = new AnimationState();
    public final AnimationState interactionGetNoItem = new AnimationState();
    public final AnimationState interactionDropItem = new AnimationState();
    public final AnimationState interactionDropNoItem = new AnimationState();
}

