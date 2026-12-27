package com.mrssrece.pvpai.entity;

import com.mrssrece.pvpai.Profile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * PvP AI：追人 -> 自瞄砍一下 -> 横移偏一点 -> 再自瞄砍一下 -> 回追
 * 概率：原地起跳转 360°，转半圈出刀
 * 血量 <= fleeHpRatio 跳着跑并回血，回到 recoverHpRatio 继续打
 */
public class PvpAiEntity extends PathfinderMob {
	private static final int ST_CHASE = 0;
	private static final int ST_STRIKE = 1;
	private static final int ST_OFFSET = 2;
	private static final int ST_SPIN = 3;
	private static final int ST_FLEE = 4;
	private static final int ST_BACKOFF = 5;
	private static final int SPIN_TOTAL = 10;

	private final RandomSource rnd = RandomSource.create();
	private int state = ST_CHASE;
	private int stateTicks = 0;
	private int hitIndex = 0;
	private int attackCooldown = 0;
	private float offsetSide = 1.0F;
	private float spinStartYaw = 0.0F;
	private float healAcc = 0.0F;
	private int jumpTimer = 0;

	public PvpAiEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
		this.xpReward = 5;
		this.setPersistenceRequired();
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.30D)
				.add(Attributes.ATTACK_DAMAGE, 5.0D)
				.add(Attributes.FOLLOW_RANGE, 32.0D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			return;
		}
		this.tickAi();
	}

	private void tickAi() {
		Profile prof = Profile.get();

		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}

		LivingEntity target = this.getTarget();
		if (target != null && (!target.isAlive() || target.isSpectator())) {
			this.setTarget(null);
			target = null;
		}
		if (target == null) {
			Player near = this.level().getNearestPlayer(this, 24.0D);
			if (near != null) {
				this.setTarget(near);
				target = near;
			}
		}

		float hpRatio = this.getHealth() / this.getMaxHealth();

		if (target == null) {
			this.getNavigation().stop();
			if (this.state == ST_FLEE || this.state == ST_SPIN) {
				this.state = ST_CHASE;
			}
			return;
		}

		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		double dy = target.getY(0.6D) - this.getEyeY();
		double horiz = Math.sqrt(dx * dx + dz * dz);
		double nx = dx / Math.max(horiz, 1.0E-4D);
		double nz = dz / Math.max(horiz, 1.0E-4D);

		if (this.state == ST_FLEE) {
			if (hpRatio >= prof.recoverHpRatio) {
				this.state = ST_CHASE;
			}
		} else if (hpRatio <= prof.fleeHpRatio) {
			this.state = ST_FLEE;
			this.jumpTimer = 0;
		}

		switch (this.state) {
			case ST_FLEE -> {
				this.healAcc += (float) prof.regenHpPerSec / 20.0F;
				if (this.healAcc >= 1.0F) {
					this.healAcc -= 1.0F;
					this.heal(1.0F);
				}
				if (horiz > prof.fleeBreakDist) {
					this.getNavigation().stop();
				} else {
					this.getNavigation().moveTo(this.getX() - nx * 14.0D, this.getY(), this.getZ() - nz * 14.0D, prof.fleeSpeed);
					if (this.jumpTimer <= 0) {
						this.jumpLike();
						this.jumpTimer = 14;
					}
				}
				if (this.jumpTimer > 0) {
					this.jumpTimer--;
				}
				this.snapAim(target, false, prof);
			}
			case ST_CHASE -> {
				this.snapAim(target, false, prof);
				if (horiz > prof.approachDist) {
					this.getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), prof.chaseSpeed);
					if (horiz > 3.5D && this.tickCount % 18 == 0) {
						this.jumpLike();
					}
				} else {
					this.state = ST_STRIKE;
					this.stateTicks = 3;
					this.hitIndex = 0;
				}
			}
			case ST_STRIKE -> {
				if (horiz > prof.approachDist * 1.8D) {
					this.state = ST_CHASE;
					break;
				}
				if (horiz > prof.approachDist * 0.8D) {
					this.getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), prof.chaseSpeed * 0.6D);
				} else {
					this.getNavigation().stop();
				}
				this.snapAim(target, true, prof);

				if (this.stateTicks > 0) {
					this.stateTicks--;
					break;
				}
				if (this.attackCooldown > 0) {
					break;
				}

				if (this.rnd.nextDouble() < prof.spinProb) {
					this.spinStartYaw = this.yawTo(target);
					this.jumpLike();
					this.state = ST_SPIN;
					this.stateTicks = SPIN_TOTAL;
					break;
				}

				boolean jumpHit = this.rnd.nextDouble() < prof.jumpAttackProb;
				this.strike(target, jumpHit);
				this.attackCooldown = Math.max(2, prof.hitIntervalTicks - 2);

				int next = this.hitIndex + 1;
				if (next < Math.max(1, prof.comboHits)) {
					this.offsetSide = this.rnd.nextBoolean() ? 1.0F : -1.0F;
					this.state = ST_OFFSET;
					this.stateTicks = 5;
					this.hitIndex = next;
				} else if (prof.backoffTicks > 0) {
					this.state = ST_BACKOFF;
					this.stateTicks = prof.backoffTicks;
				} else {
					this.state = ST_CHASE;
				}
			}
			case ST_OFFSET -> {
				double px = nz * this.offsetSide;
				double pz = -nx * this.offsetSide;
				double off = prof.offsetDist * 2.2D;
				this.getNavigation().moveTo(this.getX() + px * off, this.getY(), this.getZ() + pz * off, prof.strafeSpeed);
				this.snapAim(target, false, prof);
				if (this.stateTicks <= 1) {
					this.state = ST_STRIKE;
					this.stateTicks = 2;
				} else {
					this.stateTicks--;
				}
			}
			case ST_SPIN -> {
				int left = this.stateTicks;
				float progress = 1.0F - (float) left / SPIN_TOTAL;
				float yaw = this.spinStartYaw + 360.0F * progress;
				this.setYRot(yaw);
				this.setYHeadRot(yaw);
				this.yBodyRot = yaw;
				this.getNavigation().stop();

				if (left == SPIN_TOTAL / 2 && this.attackCooldown <= 0) {
					this.swingForAttack(InteractionHand.MAIN_HAND);
					this.hurtTarget(target);
					this.attackCooldown = 4;
				}
				if (left <= 1) {
					int next = this.hitIndex + 1;
					if (next < Math.max(1, prof.comboHits)) {
						this.offsetSide = this.rnd.nextBoolean() ? 1.0F : -1.0F;
						this.state = ST_OFFSET;
						this.stateTicks = 5;
						this.hitIndex = next;
					} else {
						this.state = ST_CHASE;
					}
				} else {
					this.stateTicks = left - 1;
				}
			}
			case ST_BACKOFF -> {
				this.getNavigation().moveTo(this.getX() - nx * 3.0D, this.getY(), this.getZ() - nz * 3.0D, prof.strafeSpeed);
				this.snapAim(target, false, prof);
				if (this.stateTicks <= 1) {
					this.state = ST_CHASE;
				} else {
					this.stateTicks--;
				}
			}
			default -> this.state = ST_CHASE;
		}
	}

	private float yawTo(LivingEntity target) {
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		return (float) Math.toDegrees(Math.atan2(-dx, dz));
	}

	private void snapAim(LivingEntity target, boolean spread, Profile prof) {
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		double dy = target.getY(0.6D) - this.getEyeY();
		double horiz = Math.max(Math.sqrt(dx * dx + dz * dz), 0.001D);

		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));

		if (spread && prof.aimSpreadDeg > 0.0D) {
			yaw += ((float) this.rnd.nextDouble() - 0.5F) * 2.0F * (float) prof.aimSpreadDeg;
			pitch += ((float) this.rnd.nextDouble() - 0.5F) * 1.2F * (float) prof.aimSpreadDeg;
		}

		this.setYRot(yaw);
		this.setYHeadRot(yaw);
		this.yBodyRot = yaw;
		this.setXRot(Math.max(-80.0F, Math.min(80.0F, pitch)));
	}

	private void strike(LivingEntity target, boolean jumpHit) {
		if (jumpHit) {
			this.jumpLike();
		}
		this.swingForAttack(InteractionHand.MAIN_HAND);
		this.hurtTarget(target);
	}

	private void hurtTarget(LivingEntity target) {
		if (this.level() instanceof ServerLevel serverLevel) {
			this.doHurtTarget(serverLevel, target);
		}
	}

	private void jumpLike() {
		if (this.onGround()) {
			this.setDeltaMovement(this.getDeltaMovement().x, 0.42D, this.getDeltaMovement().z);
			this.needsSync = true;
			this.syncVelocity = true;
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
		boolean result = super.hurtServer(level, source, amount);
		if (result && source.getEntity() instanceof LivingEntity attacker) {
			this.setTarget(attacker);
		}
		return result;
	}
}
