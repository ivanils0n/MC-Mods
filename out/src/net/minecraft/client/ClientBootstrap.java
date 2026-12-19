package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.dialog.DialogScreens;
import net.minecraft.client.gui.screens.dialog.body.DialogBodyHandlers;
import net.minecraft.client.gui.screens.dialog.input.InputControlHandlers;

@Environment(EnvType.CLIENT)
public class ClientBootstrap {
	private static volatile boolean isBootstrapped;

	public static void bootstrap() {
		if (!isBootstrapped) {
			isBootstrapped = true;
			DialogScreens.bootstrap();
			InputControlHandlers.bootstrap();
			DialogBodyHandlers.bootstrap();
			BuiltInClientRegistries.bootStrap();
		}
	}
}
