package com.mrssrece.pvpai.item;

import com.mrssrece.pvpai.PvpAiMod;
import com.mrssrece.pvpai.entity.PvpAiEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** PvP AI 刷怪蛋：右键在自己面前放一只 AI。 */
public class AiSpawnerItem extends Item {
	public AiSpawnerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide()) {
			PvpAiEntity ai = PvpAiMod.AI.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (ai != null) {
				Direction facing = player.getDirection();
				double x = player.getX() + facing.getStepX() * 2.0D;
				double z = player.getZ() + facing.getStepZ() * 2.0D;
				ai.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);
				ai.setTarget(player);
				level.addFreshEntity(ai);
			}
		}
		return InteractionResultHolder.success(stack);
	}
}
