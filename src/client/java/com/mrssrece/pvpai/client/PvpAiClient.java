package com.mrssrece.pvpai.client;

import com.mrssrece.pvpai.PvpAiMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

public class PvpAiClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		registerRenderer();
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (level.isClientSide() && stack.is(PvpAiMod.AI_CHANGE_SKIN)) {
				Minecraft.getInstance().setScreenAndShow(new SkinScreen());
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private void registerRenderer() {
		try {
			Method m = EntityRenderers.class.getDeclaredMethod("register",
					Registry.class, net.minecraft.world.entity.EntityType.class, EntityRendererProvider.class);
			m.setAccessible(true);
			m.invoke(null, BuiltInClientRegistries.ENTITY_RENDERER, PvpAiMod.AI, (EntityRendererProvider) PvpAiRenderer::new);
			PvpAiMod.LOGGER.info("[PvP AI] renderer registered via EntityRenderers.register");
			return;
		} catch (Throwable t) {
			PvpAiMod.LOGGER.warn("[PvP AI] EntityRenderers.register failed: {}", t.toString());
		}
		try {
			ResourceKey<EntityRendererProvider<?>> key =
					ResourceKey.create(net.minecraft.client.core.registries.ClientRegistries.ENTITY_RENDERER, PvpAiMod.id("ai"));
			Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, (EntityRendererProvider) PvpAiRenderer::new);
			PvpAiMod.LOGGER.info("[PvP AI] renderer registered via Registry.register");
		} catch (Throwable t) {
			PvpAiMod.LOGGER.error("[PvP AI] renderer registration failed: {}", t.toString());
		}
	}
}
