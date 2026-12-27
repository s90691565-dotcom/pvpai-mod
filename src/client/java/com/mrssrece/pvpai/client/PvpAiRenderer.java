package com.mrssrece.pvpai.client;

import com.mrssrece.pvpai.entity.PvpAiEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PvpAiRenderer extends MobRenderer<PvpAiEntity, HumanoidModel<PvpAiEntity>> {
	public PvpAiRenderer(EntityRendererProvider.Context context) {
		super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(PvpAiEntity entity) {
		return SkinManager.textureFor(SkinManager.current());
	}
}
