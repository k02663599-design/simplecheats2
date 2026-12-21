package com.example.simplecheats;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Sag Shift ile acilan mod menusu. Butona tikla: ozellik ac/kapa. */
public class CheatMenuScreen extends Screen {

	public CheatMenuScreen() {
		super(Text.literal("Simple Cheats"));
	}

	private static Text label(SimpleCheatsClient.Feature f) {
		return Text.literal(f.name + ": " + (f.enabled ? "ACIK" : "KAPALI"));
	}

	@Override
	protected void init() {
		int buttonWidth = 160;
		int buttonHeight = 20;
		int gap = 4;
		int columns = 2;
		int rows = (SimpleCheatsClient.FEATURES.size() + columns - 1) / columns;
		int totalWidth = columns * buttonWidth + (columns - 1) * gap;
		int startX = (this.width - totalWidth) / 2;
		int startY = this.height / 2 - (rows * (buttonHeight + gap)) / 2;

		for (int i = 0; i < SimpleCheatsClient.FEATURES.size(); i++) {
			SimpleCheatsClient.Feature f = SimpleCheatsClient.FEATURES.get(i);
			int x = startX + (i % columns) * (buttonWidth + gap);
			int y = startY + (i / columns) * (buttonHeight + gap);

			this.addDrawableChild(ButtonWidget.builder(label(f), button -> {
				SimpleCheatsClient.toggle(f);
				button.setMessage(label(f));
			}).dimensions(x, y, buttonWidth, buttonHeight).build());
		}

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Kapat"), button -> this.close())
				.dimensions(this.width / 2 - 50, startY + rows * (buttonHeight + gap) + 8, 100, buttonHeight)
				.build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
