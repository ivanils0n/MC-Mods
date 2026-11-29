package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.OpcoesScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Botão "Interface Animada" no menu de opções do jogo, numa linha nova logo acima de "Músicas e sons". */
@Mixin(OptionsScreen.class)
abstract class OptionsScreenMixin {
	@Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout;createRowHelper(I)Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;"))
	private GridLayout.RowHelper interfaceanimada$botao(GridLayout grade, int colunas) {
		GridLayout.RowHelper linhas = grade.createRowHelper(colunas);
		Screen tela = (Screen) (Object) this;
		linhas.addChild(SpacerElement.width(150));
		linhas.addChild(Button.builder(Component.translatable("interfaceanimada.botao"), b -> Minecraft.getInstance().gui.setScreen(new OpcoesScreen(tela))).width(150).build());
		return linhas;
	}
}
