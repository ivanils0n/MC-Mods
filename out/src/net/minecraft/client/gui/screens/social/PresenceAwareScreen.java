package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.services.response.PresenceResponse;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface PresenceAwareScreen {
	void applyPresenceUpdate(PresenceResponse latestPresence);
}
