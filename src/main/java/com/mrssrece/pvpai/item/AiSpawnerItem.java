package com.mrssrece.pvpai.item;

import com.mrssrece.pvpai.PvpAiMod;
import com.mrssrece.pvpai.entity.PvpAiEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** PvP AI 刷怪蛋：右键在自己面前放一只 AI。 */
public class AiSpawnerItem extends Item {
	public AiSpawnerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide()) {
			PvpAiEntity ai = PvpAiMod.AI.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (ai != null) {
				Direction facing = player.getDirection();
				double x = player.getX() + facing.getStepX() * 2.0D;
				double z = player.getZ() + facing.getStepZ() * 2.0D;
				ai.setPos(x, player.getY(), z);
				ai.setYRot(player.getYRot());
				ai.setYHeadRot(player.getYRot());
				ai.setTarget(player);
				level.addFreshEntity(ai);
			}
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.SUCCESS;
	}
}
