package com.mrssrece.pvpai.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** 26.4 起渲染状态与实体分离，皮肤贴图挂在状态上。 */
public class PvpAiRenderState extends HumanoidRenderState {
	public Identifier texture = Identifier.parse("minecraft:textures/entity/player/wide/steve.png");
}
