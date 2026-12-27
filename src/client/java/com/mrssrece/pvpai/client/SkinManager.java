package com.mrssrece.pvpai.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mrssrece.pvpai.PvpAiMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** 皮肤来源：config/pvpai_skins 与手机相册（64x64 / 128x128 PNG）。 */
public final class SkinManager {
	private static final Map<String, Path> FILES = new LinkedHashMap<>();
	private static final Map<String, ResourceLocation> LOADED = new HashMap<>();
	private static String current = "steve";

	private SkinManager() {
	}

	public static String current() {
		return current;
	}

	public static void setCurrent(String name) {
		current = name;
	}

	public static List<Path> dirs() {
		List<Path> list = new ArrayList<>();
		list.add(FabricLoader.getInstance().getConfigDir().resolve("pvpai_skins"));
		list.add(Path.of("/storage/emulated/0/Pictures"));
		list.add(Path.of("/storage/emulated/0/DCIM/Camera"));
		list.add(Path.of("/storage/emulated/0/Download"));
		return list;
	}

	public static List<String> scan() {
		FILES.clear();
		for (Path dir : dirs()) {
			if (!Files.isDirectory(dir)) {
				continue;
			}
			try (Stream<Path> stream = Files.list(dir)) {
				stream.filter(Files::isRegularFile)
						.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".png"))
						.sorted(Comparator.comparing(p -> p.getFileName().toString()))
						.forEach(p -> {
							String fileName = p.getFileName().toString();
							String stem = fileName.substring(0, fileName.length() - 4);
							if (!FILES.containsKey(stem) && usable(p)) {
								FILES.put(stem, p);
							}
						});
			} catch (Exception e) {
				PvpAiMod.LOGGER.warn("[PvP AI] skin dir scan failed {}: {}", dir, e.toString());
			}
		}
		List<String> names = new ArrayList<>(FILES.keySet());
		if (!names.contains("steve")) {
			names.add(0, "steve");
		}
		return names;
	}

	private static boolean usable(Path p) {
		try (InputStream in = Files.newInputStream(p)) {
			NativeImage image = NativeImage.read(in);
			int w = image.getWidth();
			int h = image.getHeight();
			image.close();
			return (w == 64 && h == 64) || (w == 128 && h == 128);
		} catch (Exception e) {
			return false;
		}
	}

	public static ResourceLocation textureFor(String name) {
		if (name == null || name.isEmpty() || name.equals("steve")) {
			return steve();
		}
		ResourceLocation cached = LOADED.get(name);
		if (cached != null) {
			return cached;
		}
		Path file = FILES.get(name);
		if (file == null) {
			for (Path dir : dirs()) {
				Path candidate = dir.resolve(name + ".png");
				if (Files.isRegularFile(candidate)) {
					file = candidate;
					break;
				}
			}
		}
		if (file == null) {
			return steve();
		}
		try (InputStream in = Files.newInputStream(file)) {
			NativeImage image = NativeImage.read(in);
			ResourceLocation id = PvpAiMod.id("skins/" + name.toLowerCase().replaceAll("[^a-z0-9_-]", "_"));
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
			LOADED.put(name, id);
			return id;
		} catch (Exception e) {
			PvpAiMod.LOGGER.warn("[PvP AI] skin load failed {}: {}", name, e.toString());
			return steve();
		}
	}

	private static ResourceLocation steve() {
		return ResourceLocation.parse("minecraft:textures/entity/player/wide/steve.png");
	}
}
