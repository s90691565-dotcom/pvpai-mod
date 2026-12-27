package com.mrssrece.pvpai.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 更换皮肤：右键由客户端钩子打开菜单（见 PvpAiClient）。 */
public class SkinChangeItem extends Item {
	public SkinChangeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return InteractionResultHolder.success(player.getItemInHand(hand));
	}
}
