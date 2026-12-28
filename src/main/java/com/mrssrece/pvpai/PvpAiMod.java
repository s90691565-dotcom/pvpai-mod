package com.mrssrece.pvpai;

import com.mrssrece.pvpai.entity.PvpAiEntity;
import com.mrssrece.pvpai.item.AiSpawnerItem;
import com.mrssrece.pvpai.item.SkinChangeItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PvpAiMod implements ModInitializer {
	public static final String MOD_ID = "pvpai";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static final ResourceKey<EntityType<?>> AI_KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, id("ai"));

	public static final EntityType<PvpAiEntity> AI = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			AI_KEY,
			EntityType.Builder.<PvpAiEntity>of(PvpAiEntity::new, MobCategory.MONSTER)
					.sized(0.6F, 1.8F)
					.clientTrackingRange(10)
					.build(AI_KEY));

	public static final Item AI_CHANGE_SKIN = Registry.register(
			BuiltInRegistries.ITEM,
			id("ai_change_skin"),
			new SkinChangeItem(itemProps("ai_change_skin").stacksTo(1)));

	public static final Item AI_SPAWN_EGG = Registry.register(
			BuiltInRegistries.ITEM,
			id("ai_spawn_egg"),
			new AiSpawnerItem(itemProps("ai_spawn_egg").stacksTo(16)));

	private static Item.Properties itemProps(String path) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(path)));
	}

	private static ResourceKey<CreativeModeTab> tab(String vanillaPath) {
		return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(vanillaPath));
	}

	@Override
	public void onInitialize() {
		FabricDefaultAttributeRegistry.register(AI, PvpAiEntity.createAttributes());
		Profile.get();

		CreativeModeTabEvents.modifyOutputEvent(tab("spawn_eggs")).register(output -> {
			output.accept(new ItemStack(AI_SPAWN_EGG), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			output.accept(new ItemStack(AI_CHANGE_SKIN), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		});
		CreativeModeTabEvents.modifyOutputEvent(tab("tools_and_utilities")).register(output -> {
			output.accept(new ItemStack(AI_CHANGE_SKIN), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		});

		LOGGER.info("[PvP AI] loaded, items: {}, {}", BuiltInRegistries.ITEM.getKey(AI_SPAWN_EGG),
				BuiltInRegistries.ITEM.getKey(AI_CHANGE_SKIN));
	}
}
