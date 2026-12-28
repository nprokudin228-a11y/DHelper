package io.github.nprokudin228_a11y.dhelper.client;

import io.github.nprokudin228_a11y.dhelper.entity.DHelperEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public class DHelperRenderer extends MobRenderer<DHelperEntity, PlayerModel<DHelperEntity>> {
    private static final UUID STEVE_SKIN_UUID = new UUID(0L, 0L);

    public DHelperRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(DHelperEntity entity) {
        return DefaultPlayerSkin.getDefaultSkin(STEVE_SKIN_UUID);
    }
}
