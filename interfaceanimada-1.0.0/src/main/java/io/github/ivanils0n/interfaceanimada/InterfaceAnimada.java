package io.github.ivanils0n.interfaceanimada;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Entrada do mod: opções, teclas, eventos e a camada do martelo. A cena em si fica em {@link Cena}. */
public class InterfaceAnimada implements ClientModInitializer {
	/** Câmera da cena: automática (desvia de paredes), sempre o ângulo da pose, por cima de um ombro ou sem mexer. */
	public enum ModoCamera { AUTO, POSE, OMBRO_DIREITO, OMBRO_ESQUERDO, DESLIGADA }

	/** Opções (config/palco.json). */
	public static final class Opcoes {
		/** Multiplica a velocidade das animações (0,5 a 2). */
		public float velocidade = 1;
		/** Tela à direita (personagem à esquerda) ou o contrário. */
		public boolean direita = true;
		/** Painel 3D curvo e virado para o personagem (desligado: reto, de frente para a câmera). */
		public boolean painel3d = true;
		/** O personagem caminha até o bloco quando abre de longe. */
		public boolean andar = true;
		public boolean particulas = true;
		public boolean tremor = true;
		public boolean respirar = true;
		/** Câmera fecha um pouco o zoom no fim do giro. */
		public boolean zoom = true;
		/** Poses desligadas (nomes de {@link Cena.Pose}). */
		public Set<String> desligadas = new HashSet<>();
		public ModoCamera camera = ModoCamera.AUTO;
		/** Multiplica a distância da câmera (0,75 a 1,5). */
		public float distCamera = 1;
		/** Sobe ou desce a câmera (-0,5 a 0,5 bloco). */
		public float alturaCamera = 0;

		void arrumar() {
			if (!(velocidade >= 0.5F && velocidade <= 2F)) velocidade = 1;
			if (desligadas == null) desligadas = new HashSet<>();
			if (camera == null) camera = ModoCamera.AUTO;
			if (!(distCamera >= 0.75F && distCamera <= 1.5F)) distCamera = 1;
			if (!(alturaCamera >= -0.5F && alturaCamera <= 0.5F)) alturaCamera = 0;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path ARQUIVO = FabricLoader.getInstance().getConfigDir().resolve("interfaceanimada.json");
	public static Opcoes opcoes = new Opcoes();

	private static final KeyMapping.Category CATEGORIA = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("interfaceanimada", "interfaceanimada"));
	/** Pula a animação de abrir (funciona com a tela aberta). */
	public static final KeyMapping PULAR = tecla("pular", GLFW.GLFW_KEY_SPACE);

	private static KeyMapping tecla(String nome, int codigo) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.palco." + nome, InputConstants.Type.KEYSYM, codigo, CATEGORIA));
	}

	@Override
	public void onInitializeClient() {
		carregar();
		Painel.iniciar();
		ClientTickEvents.END_CLIENT_TICK.register(mc -> Cena.tick());
		LevelRenderEvents.COLLECT_SUBMITS.register(Painel::desenhar);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((tipo, renderer, ajudante, ctx) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) ajudante.register(new Membros(avatar, ctx.getBlockModelResolver(), ctx.getEquipmentRenderer()));
		});
	}

	static void carregar() {
		try {
			if (Files.exists(ARQUIVO)) opcoes = GSON.fromJson(Files.readString(ARQUIVO, StandardCharsets.UTF_8), Opcoes.class);
		} catch (Exception e) {
			opcoes = null;
		}
		if (opcoes == null) opcoes = new Opcoes();
		opcoes.arrumar();
	}

	static void salvar() {
		try {
			Files.createDirectories(ARQUIVO.getParent());
			Files.writeString(ARQUIVO, GSON.toJson(opcoes), StandardCharsets.UTF_8);
		} catch (Exception ignored) {
			// sem salvar: as opções valem até fechar o jogo
		}
	}
}
