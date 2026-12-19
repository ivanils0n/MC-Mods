package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class ParticleCommand {
	private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.particle.failed"));

	public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
			Commands.literal("particle")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(
					Commands.argument("name", ParticleArgument.particle())
						.executes(
							c -> sendParticles(
								c.getSource(),
								ParticleArgument.getParticle(c, "name"),
								c.getSource().getPosition(),
								Vec3.ZERO,
								0.0F,
								0,
								false,
								c.getSource().getServer().getPlayerList().getPlayers()
							)
						)
						.then(
							Commands.argument("pos", Vec3Argument.vec3())
								.executes(
									c -> sendParticles(
										c.getSource(),
										ParticleArgument.getParticle(c, "name"),
										Vec3Argument.getVec3(c, "pos"),
										Vec3.ZERO,
										0.0F,
										0,
										false,
										c.getSource().getServer().getPlayerList().getPlayers()
									)
								)
								.then(
									Commands.argument("delta", Vec3Argument.vec3(false))
										.then(
											Commands.argument("speed", FloatArgument.floatArg(0.0F))
												.then(
													Commands.argument("count", IntegerArgument.integer(0))
														.executes(
															c -> sendParticles(
																c.getSource(),
																ParticleArgument.getParticle(c, "name"),
																Vec3Argument.getVec3(c, "pos"),
																Vec3Argument.getVec3(c, "delta"),
																FloatArgument.getFloat(c, "speed"),
																IntegerArgument.getInteger(c, "count"),
																false,
																c.getSource().getServer().getPlayerList().getPlayers()
															)
														)
														.then(
															Commands.literal("force")
																.executes(
																	c -> sendParticles(
																		c.getSource(),
																		ParticleArgument.getParticle(c, "name"),
																		Vec3Argument.getVec3(c, "pos"),
																		Vec3Argument.getVec3(c, "delta"),
																		FloatArgument.getFloat(c, "speed"),
																		IntegerArgument.getInteger(c, "count"),
																		true,
																		c.getSource().getServer().getPlayerList().getPlayers()
																	)
																)
																.then(
																	Commands.argument("viewers", EntityArgument.players())
																		.executes(
																			c -> sendParticles(
																				c.getSource(),
																				ParticleArgument.getParticle(c, "name"),
																				Vec3Argument.getVec3(c, "pos"),
																				Vec3Argument.getVec3(c, "delta"),
																				FloatArgument.getFloat(c, "speed"),
																				IntegerArgument.getInteger(c, "count"),
																				true,
																				EntityArgument.getPlayers(c, "viewers")
																			)
																		)
																)
														)
														.then(
															Commands.literal("normal")
																.executes(
																	c -> sendParticles(
																		c.getSource(),
																		ParticleArgument.getParticle(c, "name"),
																		Vec3Argument.getVec3(c, "pos"),
																		Vec3Argument.getVec3(c, "delta"),
																		FloatArgument.getFloat(c, "speed"),
																		IntegerArgument.getInteger(c, "count"),
																		false,
																		c.getSource().getServer().getPlayerList().getPlayers()
																	)
																)
																.then(
																	Commands.argument("viewers", EntityArgument.players())
																		.executes(
																			c -> sendParticles(
																				c.getSource(),
																				ParticleArgument.getParticle(c, "name"),
																				Vec3Argument.getVec3(c, "pos"),
																				Vec3Argument.getVec3(c, "delta"),
																				FloatArgument.getFloat(c, "speed"),
																				IntegerArgument.getInteger(c, "count"),
																				false,
																				EntityArgument.getPlayers(c, "viewers")
																			)
																		)
																)
														)
												)
										)
								)
						)
				)
		);
	}

	private static int sendParticles(
		final CommandSourceStack source,
		final ParticleOptions particle,
		final Vec3 pos,
		final Vec3 delta,
		final float speed,
		final int count,
		final boolean force,
		final Collection<ServerPlayer> players
	) throws CommandSyntaxException {
		int result = 0;

		for (ServerPlayer player : players) {
			if (source.getLevel().sendParticles(player, particle, force, false, pos.x, pos.y, pos.z, count, delta.x, delta.y, delta.z, speed)) {
				result++;
			}
		}

		if (result == 0) {
			throw ERROR_FAILED.create();
		}

		source.sendSuccess(() -> Component.translatable("commands.particle.success", BuiltInRegistries.PARTICLE_TYPE.getKey(particle.getType()).toString()), true);
		return result;
	}
}
