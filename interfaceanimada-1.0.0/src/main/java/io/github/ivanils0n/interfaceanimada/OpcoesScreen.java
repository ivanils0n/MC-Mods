package io.github.ivanils0n.interfaceanimada;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Opções da Interface Animada (menu de opções do jogo, acima de Músicas e sons): velocidade, lado da tela, efeitos e cada bloco ligado ou não. */
public final class OpcoesScreen extends Screen {
	private static final float[] VELOCIDADES = {0.5F, 0.75F, 1F, 1.5F, 2F};
	private final Screen pai;

	public OpcoesScreen(Screen pai) {
		super(Component.translatable("interfaceanimada.opcoes.titulo"));
		this.pai = pai;
	}

	@Override
	protected void init() {
		InterfaceAnimada.Opcoes o = InterfaceAnimada.opcoes;
		int esq = width / 2 - 155, dir = width / 2 + 5, y = 36;
		botao(esq, y, () -> Component.translatable("interfaceanimada.opcoes.velocidade", o.velocidade + "x"), () -> {
			int i = 0;
			while (i < VELOCIDADES.length && VELOCIDADES[i] <= o.velocidade) i++;
			o.velocidade = VELOCIDADES[i % VELOCIDADES.length];
		});
		botao(dir, y, () -> Component.translatable("interfaceanimada.opcoes.lado", Component.translatable(o.direita ? "interfaceanimada.opcoes.lado.direita" : "interfaceanimada.opcoes.lado.esquerda")),
			() -> o.direita = !o.direita);
		y += 24;
		chave(esq, y, "painel3d", () -> o.painel3d, v -> o.painel3d = v);
		chave(dir, y, "andar", () -> o.andar, v -> o.andar = v);
		y += 24;
		chave(esq, y, "particulas", () -> o.particulas, v -> o.particulas = v);
		addRenderableWidget(Button.builder(Component.translatable("interfaceanimada.camera.botao"), b -> minecraft.gui.setScreen(new CameraScreen(this))).bounds(dir, y, 150, 20).build());
		y += 24;
		y += 36;
		int i = 0;
		for (Cena.Pose p : Cena.Pose.values()) {
			String nome = p.name();
			chave(i % 2 == 0 ? esq : dir, y, "pose." + nome.toLowerCase(Locale.ROOT), () -> !o.desligadas.contains(nome), v -> {
				if (v) o.desligadas.remove(nome); else o.desligadas.add(nome);
			});
			if (i++ % 2 == 1) y += 24;
		}
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(width / 2 - 100, height - 28, 200, 20).build());
	}

	private void botao(int x, int y, Supplier<Component> texto, Runnable acao) {
		addRenderableWidget(Button.builder(texto.get(), b -> {
			acao.run();
			b.setMessage(texto.get());
		}).bounds(x, y, 150, 20).build());
	}

	private void chave(int x, int y, String nome, Supplier<Boolean> get, Consumer<Boolean> set) {
		botao(x, y, () -> Component.translatable("interfaceanimada.opcoes." + nome).append(": ").append(get.get() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF),
			() -> set.accept(!get.get()));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		g.centeredText(font, title, width / 2, 14, 0xFFFFFFFF);
		g.centeredText(font, Component.translatable("interfaceanimada.opcoes.blocos"), width / 2, 36 + 24 * 3 + 2, 0xFFA0A0A0);
	}

	@Override
	public void onClose() {
		InterfaceAnimada.salvar();
		minecraft.gui.setScreen(pai);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
