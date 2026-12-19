package net.minecraft.client.gui.components.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;

@Environment(EnvType.CLIENT)
public interface DebugCustomRenderer {
	void extract(final GuiGraphicsExtractor graphics, final int left, final int top, final DebugColumn.Side side);

	int height();

	int width(int groupWidth);
}
