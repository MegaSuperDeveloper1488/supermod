package com.dakvas.gigaroom.room;

import com.dakvas.gigaroom.GigaRoomMod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Giga Room — бесконечная комната-ловушка (NeoForge 1.21.1).
 *
 * <p>Ловушка активируется касанием блока {@code gigaroom:purple_light}. Игрок
 * телепортируется в пустое измерение {@code gigaroom:void} внутрь комнаты
 * 7×7×7 (воздух, 1–3 факела на полу или стенах). Вокруг комнаты в сетке с шагом 8
 * (комната 7 + общая стена 1) генерируются 6 соседних комнат. Пространство между
 * комнатами заполняется случайными фиолетовыми блоками (без шерсти), внешние
 * грани и рёбра — бедроком. Когда игрок прокапывает стену в соседнюю комнату, для
 * неё достраиваются недостающие соседние комнаты; старые комнаты не заменяются.</p>
 *
 * <p>Ловушка не проверяется каждый тик: расширение комнат запускается событием
 * разрушения блока ({@link BlockEvent.BreakEvent}). Единственный выход — смерть
 * (или выход из мира): сгенерированные блоки стираются в воздух.</p>
 */
public final class RoomReplicator {
	public static final ResourceKey<Level> VOID_DIMENSION = ResourceKey.create(
			Registries.DIMENSION,
			ResourceLocation.fromNamespaceAndPath(GigaRoomMod.MOD_ID, "void")
	);

	private static final int ROOM_SIZE = 7;          // 7x7x7 interior
	private static final int ROOM_CENTER = ROOM_SIZE / 2;
	private static final int PITCH = ROOM_SIZE + 1;  // room (7) + shared wall (1)
	private static final int SHELL_MIN = -1;         // 1-block shell around interior
	private static final int SHELL_MAX = ROOM_SIZE;  // offsets -1..7 relative to interior min
	/**
	 * How many room steps ahead of the player's room are kept generated.
	 * Radius 2 means: every face-neighbour of the current room has all 6 of its
	 * own neighbours generated too, so the surrounding rooms are fully built
	 * from the purple palette instead of showing frontier bedrock.
	 */
	private static final int AHEAD_RADIUS = 2;

	private static final BlockState AIR = Blocks.AIR.defaultBlockState();
	private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();
	private static final BlockState TORCH = Blocks.TORCH.defaultBlockState();
	private static final BlockState[] PALETTE = {
			Blocks.PURPUR_BLOCK.defaultBlockState(),
			Blocks.PURPUR_PILLAR.defaultBlockState(),
			Blocks.AMETHYST_BLOCK.defaultBlockState(),
			Blocks.PURPLE_CONCRETE.defaultBlockState(),
			Blocks.PURPLE_TERRACOTTA.defaultBlockState(),
			Blocks.PURPLE_GLAZED_TERRACOTTA.defaultBlockState(),
			Blocks.CRYING_OBSIDIAN.defaultBlockState()
	};
	private static final int[] WEIGHTS = {4, 3, 3, 2, 2, 1, 1};
	private static final String[] KNIGHT_VARIANTS = {
			"amethyst_priest", "purpur_paladin", "void_bishop", "amethyst_spellblade"
	};

	private static final Map<UUID, Trap> TRAPS = new ConcurrentHashMap<>();
	private static final Set<UUID> PENDING_ACTIVATIONS = ConcurrentHashMap.newKeySet();

	private RoomReplicator() {
	}

	/** Room lattice cell; world interior min = base + cell * PITCH. */
	private record RoomCell(int x, int y, int z) {
	}

	/** Active trap for one player. */
	private static final class Trap {
		final int baseX;
		final int baseY;
		final int baseZ;
		final Set<RoomCell> rooms = new HashSet<>();
		final Set<Long> generated = new HashSet<>();

		Trap(int baseX, int baseY, int baseZ) {
			this.baseX = baseX;
			this.baseY = baseY;
			this.baseZ = baseZ;
		}
	}

	/** Serialized trap state: only the base and generated room cells are needed. */
	private static final class SavedTrap {
		final int baseX;
		final int baseY;
		final int baseZ;
		final Set<RoomCell> rooms;

		SavedTrap(int baseX, int baseY, int baseZ, Set<RoomCell> rooms) {
			this.baseX = baseX;
			this.baseY = baseY;
			this.baseZ = baseZ;
			this.rooms = rooms;
		}
	}

	/**
	 * Persistent storage (world/data/gigaroom_traps.dat) so rooms survive
	 * exiting/re-entering the world or restarting the server.
	 */
	public static final class TrapSavedData extends SavedData {
		public static final SavedData.Factory<TrapSavedData> FACTORY =
				new SavedData.Factory<>(TrapSavedData::new, TrapSavedData::load);

		final Map<UUID, SavedTrap> traps = new HashMap<>();

		public static TrapSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
			TrapSavedData data = new TrapSavedData();
			ListTag list = tag.getList("traps", Tag.TAG_COMPOUND);
			for (int i = 0; i < list.size(); i++) {
				CompoundTag entry = list.getCompound(i);
				UUID id = entry.getUUID("player");
				int baseX = entry.getInt("baseX");
				int baseY = entry.getInt("baseY");
				int baseZ = entry.getInt("baseZ");
				int[] flat = entry.getIntArray("rooms");
				Set<RoomCell> rooms = new HashSet<>();
				for (int j = 0; j + 2 < flat.length; j += 3) {
					rooms.add(new RoomCell(flat[j], flat[j + 1], flat[j + 2]));
				}
				data.traps.put(id, new SavedTrap(baseX, baseY, baseZ, rooms));
			}
			return data;
		}

		@Override
		public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
			ListTag list = new ListTag();
			for (Map.Entry<UUID, SavedTrap> e : traps.entrySet()) {
				SavedTrap trap = e.getValue();
				CompoundTag entry = new CompoundTag();
				entry.putUUID("player", e.getKey());
				entry.putInt("baseX", trap.baseX);
				entry.putInt("baseY", trap.baseY);
				entry.putInt("baseZ", trap.baseZ);
				int[] flat = new int[trap.rooms.size() * 3];
				int k = 0;
				for (RoomCell cell : trap.rooms) {
					flat[k++] = cell.x();
					flat[k++] = cell.y();
					flat[k++] = cell.z();
				}
				entry.putIntArray("rooms", flat);
				list.add(entry);
			}
			tag.put("traps", list);
			return tag;
		}
	}

	public static void register() {
		NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> onLevelTick(event));
		NeoForge.EVENT_BUS.addListener((LivingDeathEvent event) -> onLivingDeath(event));
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> onPlayerLoggedOut(event));
		NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent event) -> onBlockBreak(event));
		NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> onServerStarted(event));
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> onServerStopped(event));
	}

	private static TrapSavedData getData(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TrapSavedData.FACTORY, "gigaroom_traps");
	}

	private static void saveTrap(MinecraftServer server, UUID id, Trap trap) {
		if (server == null) {
			return;
		}
		TrapSavedData data = getData(server);
		data.traps.put(id, new SavedTrap(trap.baseX, trap.baseY, trap.baseZ, new HashSet<>(trap.rooms)));
		data.setDirty();
	}

	private static void removeSavedTrap(MinecraftServer server, UUID id) {
		if (server == null) {
			return;
		}
		TrapSavedData data = getData(server);
		if (data.traps.remove(id) != null) {
			data.setDirty();
		}
	}

	/** Restores saved traps when a world/server starts (no blocks are re-placed; they are already saved in the level). */
	private static void onServerStarted(ServerStartedEvent event) {
		MinecraftServer server = event.getServer();
		TRAPS.clear();
		PENDING_ACTIVATIONS.clear();
		ServerLevel voidLevel = server.getLevel(VOID_DIMENSION);
		if (voidLevel == null) {
			return;
		}
		int minY = voidLevel.getMinBuildHeight();
		int maxY = voidLevel.getMaxBuildHeight() - 1;
		TrapSavedData data = getData(server);
		for (Map.Entry<UUID, SavedTrap> entry : data.traps.entrySet()) {
			SavedTrap saved = entry.getValue();
			Trap trap = new Trap(saved.baseX, saved.baseY, saved.baseZ);
			trap.rooms.addAll(saved.rooms);
			rebuildGenerated(trap, minY, maxY);
			TRAPS.put(entry.getKey(), trap);
		}
		if (!TRAPS.isEmpty()) {
			GigaRoomMod.LOGGER.info("Giga Room: restored {} saved trap(s)", TRAPS.size());
		}
	}

	private static void onServerStopped(ServerStoppedEvent event) {
		TRAPS.clear();
		PENDING_ACTIVATIONS.clear();
	}

	/** Rebuilds the generated-position set for a restored trap from its saved room cells. */
	private static void rebuildGenerated(Trap trap, int minY, int maxY) {
		for (RoomCell cell : trap.rooms) {
			int minX = trap.baseX + cell.x() * PITCH;
			int minYRoom = trap.baseY + cell.y() * PITCH;
			int minZ = trap.baseZ + cell.z() * PITCH;
			for (int dx = SHELL_MIN; dx <= SHELL_MAX; dx++) {
				int x = minX + dx;
				for (int dy = SHELL_MIN; dy <= SHELL_MAX; dy++) {
					int y = minYRoom + dy;
					if (y < minY || y > maxY) {
						continue;
					}
					for (int dz = SHELL_MIN; dz <= SHELL_MAX; dz++) {
						int z = minZ + dz;
						trap.generated.add(BlockPos.asLong(x, y, z));
					}
				}
			}
		}
	}

	/**
	 * Queues activation from the block's {@code entityInside} callback; the actual
	 * teleport happens at the end of the level tick, outside entity movement code.
	 */
	public static void queueActivation(ServerPlayer player) {
		if (player == null || player.isSpectator() || TRAPS.containsKey(player.getUUID())) {
			return;
		}
		if (player.level().dimension().equals(VOID_DIMENSION)) {
			return;
		}
		PENDING_ACTIVATIONS.add(player.getUUID());
	}

	/**
	 * Activates the trap: teleports the player into the void dimension and
	 * generates the initial 7 rooms (the player's room plus 6 face neighbours).
	 */
	private static void activate(ServerPlayer player) {
		if (player == null || player.isSpectator()) {
			return;
		}
		if (TRAPS.containsKey(player.getUUID())) {
			return;
		}
		ServerLevel fromLevel = player.serverLevel();
		if (fromLevel.dimension().equals(VOID_DIMENSION)) {
			return;
		}

		ServerLevel voidLevel = fromLevel.getServer().getLevel(VOID_DIMENSION);
		if (voidLevel == null) {
			GigaRoomMod.LOGGER.warn("Void dimension {} is missing, room trap cancelled", VOID_DIMENSION.location());
			return;
		}

		BlockPos feet = player.blockPosition();
		int baseX = feet.getX() - ROOM_CENTER;
		int baseZ = feet.getZ() - ROOM_CENTER;
		int voidMinY = voidLevel.getMinBuildHeight();
		int voidMaxY = voidLevel.getMaxBuildHeight() - 1;
		int baseY = Math.max(voidMinY + 1, Math.min(voidMaxY - 1, feet.getY()));

		Vec3 target = new Vec3(baseX + ROOM_CENTER + 0.5, baseY, baseZ + ROOM_CENTER + 0.5);
		player.teleportTo(voidLevel, target.x, target.y, target.z, player.getYRot(), player.getXRot());
		if (!player.level().dimension().equals(VOID_DIMENSION)) {
			GigaRoomMod.LOGGER.warn("Giga Room: teleport to void dimension failed for {}", player.getName().getString());
			return;
		}

		Trap trap = new Trap(baseX, baseY, baseZ);
		TRAPS.put(player.getUUID(), trap);

		Set<RoomCell> initial = new LinkedHashSet<>();
		addBall(initial, new RoomCell(0, 0, 0), AHEAD_RADIUS);
		generateRooms(voidLevel, trap, initial);
		saveTrap(voidLevel.getServer(), player.getUUID(), trap);

		GigaRoomMod.LOGGER.info("Giga Room: trap activated for {} at {}, base=({}, {}, {})",
				player.getName().getString(), player.blockPosition(), baseX, baseY, baseZ);
	}

	private static void onLevelTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel level)) {
			return;
		}

		if (!PENDING_ACTIVATIONS.isEmpty() && !level.dimension().equals(VOID_DIMENSION)) {
			for (UUID id : new ArrayList<>(PENDING_ACTIVATIONS)) {
				if (level.getPlayerByUUID(id) instanceof ServerPlayer player) {
					PENDING_ACTIVATIONS.remove(id);
					if (!player.isSpectator() && !TRAPS.containsKey(id)) {
						activate(player);
					}
				}
			}
		}

		if (!level.dimension().equals(VOID_DIMENSION) || TRAPS.isEmpty()) {
			return;
		}
		// Fallback cleanup: traps of players who are online but no longer in the
		// void level. Offline players (disconnected) keep their saved rooms so
		// exploration continues after re-entering the world.
		List<UUID> stale = new ArrayList<>();
		MinecraftServer server = level.getServer();
		for (Map.Entry<UUID, Trap> entry : TRAPS.entrySet()) {
			UUID id = entry.getKey();
			boolean online = server.getPlayerList().getPlayer(id) != null;
			if (online && level.getPlayerByUUID(id) == null) {
				stale.add(id);
			}
		}
		for (UUID id : stale) {
			clearTrap(server, id, "left dimension");
		}
	}

	private static void onLivingDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			clearTrap(player.getServer(), player.getUUID(), "death");
		}
	}

	private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			UUID id = player.getUUID();
			PENDING_ACTIVATIONS.remove(id);
			Trap trap = TRAPS.get(id);
			if (trap != null) {
				// Keep the trap and its rooms: the player will rejoin inside the
				// same room and can continue exploring from where they left off.
				saveTrap(player.getServer(), id, trap);
				GigaRoomMod.LOGGER.info("Giga Room: trap saved on disconnect for {}", player.getName().getString());
			}
		}
	}

	/**
	 * Trigger on block break: if the broken block borders room interiors, make
	 * sure those rooms have all 6 neighbours generated. Runs synchronously in the
	 * same tick as the break (like Fabric's AFTER event), so the neighbour rooms
	 * and their next ring already exist before the client sees the opened wall.
	 */
	private static void onBlockBreak(BlockEvent.BreakEvent event) {
		if (event.isCanceled()) {
			return;
		}
		if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
			return;
		}
		if (!(event.getPlayer() instanceof ServerPlayer serverPlayer)) {
			return;
		}
		if (!serverLevel.dimension().equals(VOID_DIMENSION)) {
			return;
		}
		expandRooms(serverLevel, serverPlayer, event.getPos().immutable());
	}

	private static void expandRooms(ServerLevel serverLevel, ServerPlayer serverPlayer, BlockPos pos) {
		Trap trap = TRAPS.get(serverPlayer.getUUID());
		if (trap == null) {
			return;
		}

		Set<RoomCell> touchedRooms = new HashSet<>();
		collectRoomAt(trap, pos, touchedRooms);
		for (Direction dir : Direction.values()) {
			collectRoomAt(trap, pos.relative(dir), touchedRooms);
		}
		collectRoomAt(trap, serverPlayer.blockPosition(), touchedRooms);

		Set<RoomCell> missing = new LinkedHashSet<>();
		for (RoomCell room : touchedRooms) {
			if (!trap.rooms.contains(room)) {
				continue;
			}
			// Keep a full 2-step ball around every touched room (the current
			// room and the room behind the broken wall), so the next room is
			// already complete and its own neighbours are generated too.
			Set<RoomCell> ball = new LinkedHashSet<>();
			addBall(ball, room, AHEAD_RADIUS);
			for (RoomCell cell : ball) {
				if (!trap.rooms.contains(cell)) {
					missing.add(cell);
				}
			}
		}
		if (!missing.isEmpty()) {
			int before = trap.rooms.size();
			generateRooms(serverLevel, trap, missing);
			saveTrap(serverLevel.getServer(), serverPlayer.getUUID(), trap);
			GigaRoomMod.LOGGER.info("Giga Room: expanded rooms {} -> {}",
					before, trap.rooms.size());
		}
	}

	/** Adds all lattice cells within Manhattan distance {@code radius} of {@code center}. */
	private static void addBall(Set<RoomCell> out, RoomCell center, int radius) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= radius) {
						out.add(new RoomCell(center.x() + dx, center.y() + dy, center.z() + dz));
					}
				}
			}
		}
	}

	private static void collectRoomAt(Trap trap, BlockPos pos, Set<RoomCell> out) {
		int relX = pos.getX() - trap.baseX;
		int relY = pos.getY() - trap.baseY;
		int relZ = pos.getZ() - trap.baseZ;
		int cellX = Math.floorDiv(relX, PITCH);
		int cellY = Math.floorDiv(relY, PITCH);
		int cellZ = Math.floorDiv(relZ, PITCH);
		int localX = Math.floorMod(relX, PITCH);
		int localY = Math.floorMod(relY, PITCH);
		int localZ = Math.floorMod(relZ, PITCH);
		if (localX < ROOM_SIZE && localY < ROOM_SIZE && localZ < ROOM_SIZE) {
			out.add(new RoomCell(cellX, cellY, cellZ));
		}
	}

	/** Adds all missing cells to the trap, then fills each new room. */
	private static void generateRooms(ServerLevel level, Trap trap, Collection<RoomCell> cells) {
		List<RoomCell> fresh = new ArrayList<>();
		for (RoomCell cell : cells) {
			if (trap.rooms.add(cell)) {
				fresh.add(cell);
			}
		}
		// All new cells are known before filling, so walls shared between two
		// newly generated rooms are immediately stone rather than bedrock.
		for (RoomCell cell : fresh) {
			fillRoom(level, trap, cell);
		}
	}

	private static void fillRoom(ServerLevel level, Trap trap, RoomCell cell) {
		int minX = trap.baseX + cell.x() * PITCH;
		int minY = trap.baseY + cell.y() * PITCH;
		int minZ = trap.baseZ + cell.z() * PITCH;
		int levelMinY = level.getMinBuildHeight();
		int levelMaxY = level.getMaxBuildHeight() - 1;
		Map<Long, BlockState> torches = pickTorches(cell, minX, minY, minZ);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int dx = SHELL_MIN; dx <= SHELL_MAX; dx++) {
			int x = minX + dx;
			for (int dy = SHELL_MIN; dy <= SHELL_MAX; dy++) {
				int y = minY + dy;
				if (y < levelMinY || y > levelMaxY) {
					continue;
				}
				for (int dz = SHELL_MIN; dz <= SHELL_MAX; dz++) {
					int z = minZ + dz;
					pos.set(x, y, z);

					boolean interior = dx >= 0 && dx < ROOM_SIZE
							&& dy >= 0 && dy < ROOM_SIZE
							&& dz >= 0 && dz < ROOM_SIZE;

					long key = BlockPos.asLong(x, y, z);
					BlockState target;
					if (y == levelMinY || y == levelMaxY) {
						// Unbreakable world floor and roof.
						target = BEDROCK;
					} else if (interior) {
						target = AIR;
					} else {
						target = shellState(trap, cell, minX, minY, minZ, dx, dy, dz);
					}

					boolean firstTime = trap.generated.add(key);
					BlockState current = level.getBlockState(pos);
					if (target.equals(current)) {
						continue;
					}
					if (!firstTime) {
						// Old rooms are never replaced. The only allowed change is
						// opening a new passage: a frontier bedrock wall becomes stone
						// when the room behind it is generated.
						if (!current.equals(BEDROCK) || target.equals(BEDROCK)) {
							continue;
						}
					}
					level.setBlock(pos, target, 3);
				}
			}
		}

		// Torches are placed after the room blocks so their support walls/floor exist.
		for (Map.Entry<Long, BlockState> entry : torches.entrySet()) {
			BlockPos p = BlockPos.of(entry.getKey());
			pos.set(p.getX(), p.getY(), p.getZ());
			if (level.getBlockState(pos).isAir()) {
				level.setBlock(pos, entry.getValue(), 3);
			}
		}
		spawnKnights(level, minX, minY, minZ);
	}

	/**
	 * Randomly spawns 0..4 amethyst knights inside a newly generated room, if
	 * the priestknight mod is present. Picks distinct free air cells, keeps the
	 * room center cell free and uses vanilla entity creation.
	 */
	private static void spawnKnights(ServerLevel level, int minX, int minY, int minZ) {
		if (level.isClientSide || minY < level.getMinBuildHeight()) {
			return;
		}
		List<EntityType<?>> types = new ArrayList<>();
		for (String id : KNIGHT_VARIANTS) {
			BuiltInRegistries.ENTITY_TYPE.getOptional(
					ResourceLocation.fromNamespaceAndPath("priestknight", id)).ifPresent(types::add);
		}
		if (types.isEmpty()) {
			return;
		}
		RandomSource random = level.getRandom();
		int count = random.nextInt(5); // 0..4 inclusive
		if (count == 0) {
			return;
		}
		Set<Long> used = new HashSet<>();
		for (int i = 0; i < count; i++) {
			for (int attempt = 0; attempt < 24; attempt++) {
				int lx = random.nextInt(ROOM_SIZE);
				int lz = random.nextInt(ROOM_SIZE);
				if (lx == ROOM_CENTER && lz == ROOM_CENTER) {
					continue;
				}
				BlockPos feet = new BlockPos(minX + lx, minY, minZ + lz);
				long key = BlockPos.asLong(feet.getX(), feet.getY(), feet.getZ());
				if (used.contains(key)) {
					continue;
				}
				if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()) {
					continue;
				}
				EntityType<?> type = types.get(random.nextInt(types.size()));
				Entity entity = type.create(level);
				if (entity == null) {
					continue;
				}
				used.add(key);
				entity.moveTo(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D,
						random.nextFloat() * 360.0F, 0.0F);
				if (entity instanceof Mob mob) {
					mob.setPersistenceRequired();
				}
				level.addFreshEntity(entity);
				break;
			}
		}
	}

	/**
	 * Picks 1..3 distinct torches for a room: each is either a standing torch on
	 * the floor or a wall torch on one of the four walls (at a random side, cell
	 * along the wall and height). Deterministic per room position. In the
	 * starting room the player's spawn cell is kept free.
	 */
	private static Map<Long, BlockState> pickTorches(RoomCell cell, int minX, int minY, int minZ) {
		long seed = minX * 0x9E3779B97F4A7C15L
				^ minY * 0xC2B2AE3D27D4EB4FL
				^ minZ * 0x165667B19E3779F9L;
		java.util.Random random = new java.util.Random(seed);
		int count = 1 + random.nextInt(3);
		Map<Long, BlockState> picked = new HashMap<>();
		while (picked.size() < count) {
			int lx;
			int ly;
			int lz;
			BlockState state;
			if (random.nextBoolean()) {
				// Standing torch on the floor.
				lx = random.nextInt(ROOM_SIZE);
				ly = 0;
				lz = random.nextInt(ROOM_SIZE);
				if (cell.x() == 0 && cell.y() == 0 && cell.z() == 0
						&& lx == ROOM_CENTER && lz == ROOM_CENTER) {
					continue;
				}
				state = TORCH;
			} else {
				// Wall torch: pick one of the four walls, a cell along it and a height.
				int side = random.nextInt(4);
				int along = random.nextInt(ROOM_SIZE);
				ly = 1 + random.nextInt(ROOM_SIZE - 2);
				switch (side) {
					case 0 -> {
						// West wall at local x=-1: torch sits at x=0 and faces east.
						lx = 0;
						lz = along;
						state = Blocks.WALL_TORCH.defaultBlockState()
								.setValue(WallTorchBlock.FACING, Direction.EAST);
					}
					case 1 -> {
						// East wall at local x=ROOM_SIZE: torch at x=ROOM_SIZE-1 faces west.
						lx = ROOM_SIZE - 1;
						lz = along;
						state = Blocks.WALL_TORCH.defaultBlockState()
								.setValue(WallTorchBlock.FACING, Direction.WEST);
					}
					case 2 -> {
						// North wall at local z=-1: torch sits at z=0 and faces south.
						lx = along;
						lz = 0;
						state = Blocks.WALL_TORCH.defaultBlockState()
								.setValue(WallTorchBlock.FACING, Direction.SOUTH);
					}
					default -> {
						// South wall at local z=ROOM_SIZE: torch at z=ROOM_SIZE-1 faces north.
						lx = along;
						lz = ROOM_SIZE - 1;
						state = Blocks.WALL_TORCH.defaultBlockState()
								.setValue(WallTorchBlock.FACING, Direction.NORTH);
					}
				}
			}
			long key = BlockPos.asLong(minX + lx, minY + ly, minZ + lz);
			picked.putIfAbsent(key, state);
		}
		return picked;
	}

	/**
	 * Material of a shell block around a room.
	 *
	 * <ul>
	 *   <li>Face slab facing an already generated room: random purple palette
	 *       (diggable wall between rooms).</li>
	 *   <li>Face slab facing ungenerated space: bedrock (outer face).</li>
	 *   <li>Edges and corners between rooms: bedrock, so diagonal ungenerated
	 *       rooms are never visible and cannot be reached.</li>
	 * </ul>
	 */
	private static BlockState shellState(Trap trap, RoomCell cell,
			int minX, int minY, int minZ, int dx, int dy, int dz) {
		boolean bx = dx == SHELL_MIN || dx == SHELL_MAX;
		boolean by = dy == SHELL_MIN || dy == SHELL_MAX;
		boolean bz = dz == SHELL_MIN || dz == SHELL_MAX;
		int boundaryAxes = (bx ? 1 : 0) + (by ? 1 : 0) + (bz ? 1 : 0);
		if (boundaryAxes >= 2) {
			return BEDROCK;
		}

		int nx = cell.x();
		int ny = cell.y();
		int nz = cell.z();
		if (dx == SHELL_MIN) {
			nx--;
		} else if (dx == SHELL_MAX) {
			nx++;
		}
		if (dy == SHELL_MIN) {
			ny--;
		} else if (dy == SHELL_MAX) {
			ny++;
		}
		if (dz == SHELL_MIN) {
			nz--;
		} else if (dz == SHELL_MAX) {
			nz++;
		}

		RoomCell neighbour = new RoomCell(nx, ny, nz);
		if (trap.rooms.contains(neighbour)) {
			return palette(minX + dx, minY + dy, minZ + dz);
		}
		return BEDROCK;
	}

	private static void clearTrap(MinecraftServer server, UUID id, String reason) {
		PENDING_ACTIVATIONS.remove(id);
		Trap trap = TRAPS.remove(id);
		if (trap == null || server == null) {
			return;
		}
		removeSavedTrap(server, id);
		ServerLevel level = server.getLevel(VOID_DIMENSION);
		if (level == null) {
			return;
		}
		int cleared = clearGenerated(level, trap);
		GigaRoomMod.LOGGER.info("Giga Room: trap cleared ({}), {} blocks wiped in void dimension", reason, cleared);
	}

	/**
	 * Wipes every block generated by the trap (air interior included, so player
	 * modifications inside the rooms are removed too) in the void dimension.
	 */
	private static int clearGenerated(ServerLevel level, Trap trap) {
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int cleared = 0;
		for (long key : trap.generated) {
			BlockPos p = BlockPos.of(key);
			// Make sure the chunk is loaded before touching it.
			level.getChunk(p.getX() >> 4, p.getZ() >> 4);
			pos.set(p.getX(), p.getY(), p.getZ());
			if (!level.getBlockState(pos).isAir()) {
				level.setBlock(pos, air, 3);
				cleared++;
			}
		}
		trap.generated.clear();
		trap.rooms.clear();
		return cleared;
	}

	/** Deterministic weighted random purple block mix (no wool). */
	private static BlockState palette(int x, int y, int z) {
		int total = 0;
		for (int weight : WEIGHTS) {
			total += weight;
		}
		long h = x * 0x9E3779B97F4A7C15L;
		h ^= y * 0xC2B2AE3D27D4EB4FL;
		h ^= z * 0x165667B19E3779F9L;
		h ^= h >>> 29;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 32;
		h *= 0x94D049BB133111EBL;
		h ^= h >>> 29;
		int v = Math.floorMod(h, total);
		int acc = 0;
		for (int i = 0; i < WEIGHTS.length; i++) {
			acc += WEIGHTS[i];
			if (v < acc) {
				return PALETTE[i];
			}
		}
		return PALETTE[0];
	}
}
