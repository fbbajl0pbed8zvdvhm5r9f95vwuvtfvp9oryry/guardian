package com.mojang.realmsclient.dto;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;

@Environment(EnvType.CLIENT)
public class PingResult extends C_41700214 {
    public List<RegionPingResult> f_83095309 = new ArrayList<>();
    public List<Long> f_39138901 = new ArrayList<>();
}

