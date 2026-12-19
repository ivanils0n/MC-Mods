package net.minecraft.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record KeyEvent(@InputConstants.Value int key, int keycode, @InputWithModifiers.Modifiers int modifiers, boolean repeat) implements InputWithModifiers {
	@Override
	public int input() {
		return this.key;
	}

	@Override
	public int shortcutKey() {
		return this.keycode;
	}

	@Retention(RetentionPolicy.CLASS)
	@Target(ElementType.TYPE_USE)
	@Environment(EnvType.CLIENT)
	public @interface Action {
	}
}
