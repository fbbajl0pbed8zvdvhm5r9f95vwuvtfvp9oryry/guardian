package net.minecraft.client.gui.screens.options;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class VideoSettingsScreen extends OptionsSubScreen {
    private static final Component TITLE = Component.translatable("options.videoTitle");
    private static final Component FABULOUS = Component.translatable("options.graphics.fabulous").withStyle(ChatFormatting.ITALIC);
    private static final Component WARNING_MESSAGE = Component.translatable("options.graphics.warning.message", FABULOUS, FABULOUS);
    private static final Component WARNING_TITLE = Component.translatable("options.graphics.warning.title").withStyle(ChatFormatting.RED);
    private static final Component BUTTON_ACCEPT = Component.translatable("options.graphics.warning.accept");
    private static final Component BUTTON_CANCEL = Component.translatable("options.graphics.warning.cancel");
    private final GpuWarnlistManager gpuWarnlistManager;
    private final int oldMipmaps;

    private static OptionInstance<?>[] options(Options options) {
        return new OptionInstance[]{
            options.graphicsMode(),
            options.renderDistance(),
            options.prioritizeChunkUpdates(),
            options.simulationDistance(),
            options.ambientOcclusion(),
            options.framerateLimit(),
            options.enableVsync(),
            options.inactivityFpsLimit(),
            options.guiScale(),
            options.attackIndicator(),
            options.gamma(),
            options.cloudStatus(),
            options.fullscreen(),
            options.particles(),
            options.mipmapLevels(),
            options.entityShadows(),
            options.screenEffectScale(),
            options.entityDistanceScaling(),
            options.fovEffectScale(),
            options.showAutosaveIndicator(),
            options.glintSpeed(),
            options.glintStrength(),
            options.menuBackgroundBlurriness(),
            options.bobView(),
            options.cloudRange()
        };
    }

    public VideoSettingsScreen(Screen screen, Minecraft minecraft, Options options) {
        super(screen, options, TITLE);
        this.gpuWarnlistManager = minecraft.getGpuWarnlistManager();
        this.gpuWarnlistManager.resetWarnings();
        if (options.graphicsMode().get() == GraphicsStatus.FABULOUS) {
            this.gpuWarnlistManager.dismissWarning();
        }

        this.oldMipmaps = options.mipmapLevels().get();
    }

    @Override
    protected void addOptions() {
        int i = -1;
        Window window = this.minecraft.getWindow();
        Monitor monitor = window.findBestMonitor();
        int j;
        if (monitor == null) {
            j = -1;
        } else {
            Optional<VideoMode> optional = window.getPreferredFullscreenVideoMode();
            j = optional.map(monitor::getVideoModeIndex).orElse(-1);
        }

        OptionInstance<Integer> optionInstance = new OptionInstance<>(
            "options.fullscreen.resolution",
            OptionInstance.noTooltip(),
            (component, integer) -> {
                if (monitor == null) {
                    return Component.translatable("options.fullscreen.unavailable");
                }

                if (integer == -1) {
                    return Options.genericValueLabel(component, Component.translatable("options.fullscreen.current"));
                }

                VideoMode videoMode = monitor.getMode(integer);
                return Options.genericValueLabel(
                    component,
                    Component.translatable(
                        "options.fullscreen.entry",
                        videoMode.getWidth(),
                        videoMode.getHeight(),
                        videoMode.getRefreshRate(),
                        videoMode.getRedBits() + videoMode.getGreenBits() + videoMode.getBlueBits()
                    )
                );
            },
            new OptionInstance.IntRange(-1, monitor != null ? monitor.getModeCount() - 1 : -1),
            j,
            integer -> {
                if (monitor != null) {
                    window.setPreferredFullscreenVideoMode(integer == -1 ? Optional.empty() : Optional.of(monitor.getMode(integer)));
                }
            }
        );
        this.list.addBig(optionInstance);
        this.list.addBig(this.options.biomeBlendRadius());
        this.list.addSmall(options(this.options));
    }

    @Override
    public void onClose() {
        this.minecraft.getWindow().changeFullscreenVideoMode();
        super.onClose();
    }

    @Override
    public void removed() {
        if (this.options.mipmapLevels().get() != this.oldMipmaps) {
            this.minecraft.updateMaxMipLevel(this.options.mipmapLevels().get());
            this.minecraft.delayTextureReload();
        }

        super.removed();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 00: aload 0
        // 01: aload 1
        // 02: iload 2
        // 03: invokespecial net/minecraft/client/gui/screens/options/OptionsSubScreen.mouseClicked (Lnet/minecraft/client/input/MouseButtonEvent;Z)Z
        // 06: ifeq fa
        // 09: aload 0
        // 0a: getfield net/minecraft/client/gui/screens/options/VideoSettingsScreen.gpuWarnlistManager Lnet/minecraft/client/renderer/GpuWarnlistManager;
        // 0d: invokevirtual net/minecraft/client/renderer/GpuWarnlistManager.isShowingWarning ()Z
        // 10: ifeq f8
        // 13: bipush 2
        // 14: anewarray 342
        // 17: dup
        // 18: bipush 0
        // 19: getstatic net/minecraft/client/gui/screens/options/VideoSettingsScreen.WARNING_MESSAGE Lnet/minecraft/network/chat/Component;
        // 1c: aastore
        // 1d: dup
        // 1e: bipush 1
        // 1f: getstatic net/minecraft/network/chat/CommonComponents.NEW_LINE Lnet/minecraft/network/chat/Component;
        // 22: aastore
        // 23: invokestatic com/google/common/collect/Lists.newArrayList ([Ljava/lang/Object;)Ljava/util/ArrayList;
        // 26: astore 3
        // 27: aload 0
        // 28: getfield net/minecraft/client/gui/screens/options/VideoSettingsScreen.gpuWarnlistManager Lnet/minecraft/client/renderer/GpuWarnlistManager;
        // 2b: invokevirtual net/minecraft/client/renderer/GpuWarnlistManager.getRendererWarnings ()Ljava/lang/String;
        // 2e: astore 4
        // 30: aload 4
        // 32: ifnull 5b
        // 35: aload 3
        // 36: getstatic net/minecraft/network/chat/CommonComponents.NEW_LINE Lnet/minecraft/network/chat/Component;
        // 39: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // 3e: pop
        // 3f: aload 3
        // 40: ldc_w "options.graphics.warning.renderer"
        // 43: bipush 1
        // 44: anewarray 369
        // 47: dup
        // 48: bipush 0
        // 49: aload 4
        // 4b: aastore
        // 4c: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;
        // 4f: getstatic net/minecraft/ChatFormatting.GRAY Lnet/minecraft/ChatFormatting;
        // 52: invokevirtual net/minecraft/network/chat/MutableComponent.withStyle (Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;
        // 55: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // 5a: pop
        // 5b: aload 0
        // 5c: getfield net/minecraft/client/gui/screens/options/VideoSettingsScreen.gpuWarnlistManager Lnet/minecraft/client/renderer/GpuWarnlistManager;
        // 5f: invokevirtual net/minecraft/client/renderer/GpuWarnlistManager.getVendorWarnings ()Ljava/lang/String;
        // 62: astore 5
        // 64: aload 5
        // 66: ifnull 8f
        // 69: aload 3
        // 6a: getstatic net/minecraft/network/chat/CommonComponents.NEW_LINE Lnet/minecraft/network/chat/Component;
        // 6d: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // 72: pop
        // 73: aload 3
        // 74: ldc_w "options.graphics.warning.vendor"
        // 77: bipush 1
        // 78: anewarray 369
        // 7b: dup
        // 7c: bipush 0
        // 7d: aload 5
        // 7f: aastore
        // 80: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;
        // 83: getstatic net/minecraft/ChatFormatting.GRAY Lnet/minecraft/ChatFormatting;
        // 86: invokevirtual net/minecraft/network/chat/MutableComponent.withStyle (Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;
        // 89: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // 8e: pop
        // 8f: aload 0
        // 90: getfield net/minecraft/client/gui/screens/options/VideoSettingsScreen.gpuWarnlistManager Lnet/minecraft/client/renderer/GpuWarnlistManager;
        // 93: invokevirtual net/minecraft/client/renderer/GpuWarnlistManager.getVersionWarnings ()Ljava/lang/String;
        // 96: astore 6
        // 98: aload 6
        // 9a: ifnull c3
        // 9d: aload 3
        // 9e: getstatic net/minecraft/network/chat/CommonComponents.NEW_LINE Lnet/minecraft/network/chat/Component;
        // a1: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // a6: pop
        // a7: aload 3
        // a8: ldc_w "options.graphics.warning.version"
        // ab: bipush 1
        // ac: anewarray 369
        // af: dup
        // b0: bipush 0
        // b1: aload 6
        // b3: aastore
        // b4: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;
        // b7: getstatic net/minecraft/ChatFormatting.GRAY Lnet/minecraft/ChatFormatting;
        // ba: invokevirtual net/minecraft/network/chat/MutableComponent.withStyle (Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;
        // bd: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // c2: pop
        // c3: aload 0
        // c4: getfield net/minecraft/client/gui/screens/options/VideoSettingsScreen.minecraft Lnet/minecraft/client/Minecraft;
        // c7: new net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen
        // ca: dup
        // cb: getstatic net/minecraft/client/gui/screens/options/VideoSettingsScreen.WARNING_TITLE Lnet/minecraft/network/chat/Component;
        // ce: aload 3
        // cf: new net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen$ButtonOption
        // d2: dup
        // d3: getstatic net/minecraft/client/gui/screens/options/VideoSettingsScreen.BUTTON_ACCEPT Lnet/minecraft/network/chat/Component;
        // d6: aload 0
        // d7: invokedynamic onPress (Lnet/minecraft/client/gui/screens/options/VideoSettingsScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/options/VideoSettingsScreen.lambda$mouseClicked$2 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // dc: invokespecial net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen$ButtonOption.<init> (Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)V
        // df: new net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen$ButtonOption
        // e2: dup
        // e3: getstatic net/minecraft/client/gui/screens/options/VideoSettingsScreen.BUTTON_CANCEL Lnet/minecraft/network/chat/Component;
        // e6: aload 0
        // e7: invokedynamic onPress (Lnet/minecraft/client/gui/screens/options/VideoSettingsScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/options/VideoSettingsScreen.lambda$mouseClicked$3 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // ec: invokespecial net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen$ButtonOption.<init> (Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)V
        // ef: invokestatic com/google/common/collect/ImmutableList.of (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableList;
        // f2: invokespecial net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen.<init> (Lnet/minecraft/network/chat/Component;Ljava/util/List;Lcom/google/common/collect/ImmutableList;)V
        // f5: invokevirtual net/minecraft/client/Minecraft.setScreen (Lnet/minecraft/client/gui/screens/Screen;)V
        // f8: bipush 1
        // f9: ireturn
        // fa: bipush 0
        // fb: ireturn
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f, double g) {
        if (this.minecraft.hasControlDown()) {
            OptionInstance<Integer> optionInstance = this.options.guiScale();
            if (optionInstance.values() instanceof OptionInstance.ClampingLazyMaxIntRange clampingLazyMaxIntRange) {
                int i = optionInstance.get();
                int j = i == 0 ? clampingLazyMaxIntRange.maxInclusive() + 1 : i;
                int k = j + (int)Math.signum(g);
                if (k != 0 && k <= clampingLazyMaxIntRange.maxInclusive() && k >= clampingLazyMaxIntRange.minInclusive()) {
                    CycleButton<Integer> cycleButton = (CycleButton<Integer>)this.list.findOption(optionInstance);
                    if (cycleButton != null) {
                        optionInstance.set(k);
                        cycleButton.setValue(k);
                        this.list.setScrollAmount(0.0);
                        return true;
                    }
                }
            }

            return false;
        } else {
            return super.mouseScrolled(d, e, f, g);
        }
    }

    public void updateFullscreenButton(boolean bl) {
        if (this.list != null) {
            AbstractWidget abstractWidget = this.list.findOption(this.options.fullscreen());
            if (abstractWidget != null) {
                CycleButton<Boolean> cycleButton = (CycleButton<Boolean>)abstractWidget;
                cycleButton.setValue(bl);
            }
        }
    }
}

