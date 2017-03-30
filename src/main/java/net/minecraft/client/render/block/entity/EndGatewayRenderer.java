package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EndGatewayRenderer extends EndPortalRenderer {
    private static final Identifier END_GATEWAY_BEAM_LOCATION = new Identifier("textures/entity/end_gateway_beam.png");
}

