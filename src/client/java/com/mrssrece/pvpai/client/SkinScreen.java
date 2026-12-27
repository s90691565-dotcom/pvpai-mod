package com.mrssrece.pvpai.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** 更换皮肤菜单：列出相册里能用的皮肤，点一个就套上。 */
public class SkinScreen extends Screen {
	private static final int COLS = 3;
	private static final int BTN_W = 96;
	private static final int BTN_H = 20;

	public SkinScreen() {
		super(Component.literal("更换皮肤"));
	}

	@Override
	protected void init() {
		List<String> names = SkinManager.scan();
		int rows = (names.size() + COLS - 1) / COLS;
		int gridW = COLS * BTN_W + (COLS - 1) * 6;
		int startX = (this.width - gridW) / 2;
		int startY = Math.max(56, (this.height - rows * (BTN_H + 6)) / 2);

		for (int i = 0; i < names.size(); i++) {
			String name = names.get(i);
			int col = i % COLS;
			int row = i / COLS;
			int x = startX + col * (BTN_W + 6);
			int y = startY + row * (BTN_H + 6);
			this.addRenderableWidget(Button.builder(Component.literal(name), b -> {
				SkinManager.setCurrent(name);
				this.onClose();
			}).bounds(x, y, BTN_W, BTN_H).build());
		}

		this.addRenderableWidget(Button.builder(Component.literal("刷新"), b -> this.rebuildWidgets())
				.bounds(this.width / 2 - 50, this.height - 52, 100, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("关闭"), b -> this.onClose())
				.bounds(this.width / 2 - 50, this.height - 28, 100, 20).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 0xFFFFFF);
		graphics.drawCenteredString(this.font,
				Component.literal("皮肤来源: config/pvpai_skins 或相册 Pictures / DCIM / Download (64x64 PNG)"),
				this.width / 2, 32, 0xA0A0A0);
		if (this.children().isEmpty()) {
			graphics.drawCenteredString(this.font, Component.literal("没扫到皮肤"), this.width / 2, this.height / 2, 0xFF8080);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
