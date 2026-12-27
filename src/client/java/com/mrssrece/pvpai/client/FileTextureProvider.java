package com.mrssrece.pvpai.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** 26.4 的纹理系统改成 provider/handle，这里把一个本地 PNG 变成游戏纹理。 */
public class FileTextureProvider extends TextureProvider2d {
	private final Path file;

	public FileTextureProvider(Path file) {
		this.file = file;
	}

	@Override
	public TextureContents prepareState(ResourceManager resourceManager, Identifier id) throws IOException {
		try (InputStream in = Files.newInputStream(this.file)) {
			return new TextureContents(NativeImage.read(in), null);
		}
	}
}
