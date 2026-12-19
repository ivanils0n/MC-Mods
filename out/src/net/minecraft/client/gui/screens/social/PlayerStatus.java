package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.services.response.PresenceStatus;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record PlayerStatus(PresenceStatus presence, PlayerSocialManager.Visibility visibility) {
	public static final PlayerStatus DEFAULT = new PlayerStatus(PresenceStatus.OFFLINE, PlayerSocialManager.Visibility.NORMAL);
}
