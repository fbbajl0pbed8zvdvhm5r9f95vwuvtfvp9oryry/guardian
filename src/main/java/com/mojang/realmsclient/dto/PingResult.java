package com.mojang.realmsclient.dto;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;

@Environment(EnvType.CLIENT)
public class PingResult extends C_0192857 {
    public List<RegionPingResult> pingResults = new ArrayList<>();
    public List<Long> worldIds = new ArrayList<>();
}

