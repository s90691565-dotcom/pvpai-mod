package com.mrssrece.pvpai.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** 更换皮肤：右键由客户端钩子打开菜单（见 PvpAiClient）。 */
public class SkinChangeItem extends Item {
	public SkinChangeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return InteractionResult.SUCCESS;
	}
}
