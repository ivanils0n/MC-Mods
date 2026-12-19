package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;

@Environment(EnvType.CLIENT)
public interface Updatable {
	void update(DeltaTracker deltaTracker);
}
