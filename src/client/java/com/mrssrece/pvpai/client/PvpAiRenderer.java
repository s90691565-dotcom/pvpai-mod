package com.mrssrece.pvpai.client;

import com.mrssrece.pvpai.entity.PvpAiEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class PvpAiRenderer extends MobRenderer<PvpAiEntity, PvpAiRenderState, HumanoidModel<PvpAiRenderState>> {
	public PvpAiRenderer(EntityRendererProvider.Context context) {
		super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
	}

	@Override
	public PvpAiRenderState createRenderState() {
		return new PvpAiRenderState();
	}

	@Override
	public void extractRenderState(PvpAiEntity entity, PvpAiRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.texture = SkinManager.textureFor(SkinManager.current());
	}

	@Override
	public Identifier getTextureLocation(PvpAiRenderState state) {
		return state.texture;
	}
}
