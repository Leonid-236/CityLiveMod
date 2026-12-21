package com.citylive;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import com.mojang.math.Transformation;

import java.util.*;

public class CityLive implements ModInitializer {
    public static final ResourceLocation OPEN_PHONE_PACKET = new ResourceLocation("citylive", "open_phone");
    public static final ResourceLocation OPEN_ELEVATOR_PACKET = new ResourceLocation("citylive", "open_elevator");
    public static final ResourceLocation OPEN_MINIGAME_PACKET = new ResourceLocation("citylive", "open_minigame");
    public static final ResourceLocation OPEN_AUTOSALON_PACKET = new ResourceLocation("citylive", "open_autosalon");
    public static final ResourceLocation OPEN_CASINO_PACKET = new ResourceLocation("citylive", "open_casino");
    public static final ResourceLocation PHONE_ACTION_PACKET = new ResourceLocation("citylive", "phone_action");
    public static final ResourceLocation ELEVATOR_ACTION_PACKET = new ResourceLocation("citylive", "elevator_action");
    public static final ResourceLocation MINIGAME_REWARD_PACKET = new ResourceLocation("citylive", "minigame_reward");
    public static final ResourceLocation CAR_DRIVE_PACKET = new ResourceLocation("citylive", "car_drive");

    public static final Item SMARTPHONE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item BANK_CARD = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CASH_5000 = new Item(new FabricItemSettings().stacksTo(64));
    public static final Item HOUSE_KEYS = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CONTRACT = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item PARCEL = new Item(new FabricItemSettings().stacksTo(16));
    public static final Item CAR_KEY_LADA = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CAR_KEY_GELIK = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item FUEL_CANISTER = new Item(new FabricItemSettings().stacksTo(16));
    public static final Item SHAWARMA = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(12).saturationMod(1.2f)
                    .effect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0f).build()));

    public static final Block ATM_BLOCK = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(7));
    public static final Block ELEVATOR_PANEL = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(5));
    public static final Block SIGN_PYATEROCHKA = new Block(FabricBlockSettings.copyOf(Blocks.RED_CONCRETE).luminance(12));
    public static final Block SIGN_BANK = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_POLICE = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_POST = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_AUTO = new Block(FabricBlockSettings.copyOf(Blocks.BLACK_CONCRETE).luminance(12));
    public static final Block SIGN_FOOD = new Block(FabricBlockSettings.copyOf(Blocks.ORANGE_CONCRETE).luminance(12));
    public static final Block GAS_PUMP = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(8));

    public static final CreativeModeTab CITY_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(SMARTPHONE))
            .title(Component.literal("Город и Ипотека"))
            .displayItems((context, entries) -> {
                entries.accept(SMARTPHONE);
                entries.accept(BANK_CARD);
                entries.accept(CASH_5000);
                entries.accept(HOUSE_KEYS);
                entries.accept(CONTRACT);
                entries.accept(PARCEL);
                entries.accept(CAR_KEY_LADA);
                entries.accept(CAR_KEY_GELIK);
                entries.accept(FUEL_CANISTER);
                entries.accept(SHAWARMA);
                entries.accept(ATM_BLOCK);
                entries.accept(ELEVATOR_PANEL);
                entries.accept(GAS_PUMP);
                entries.accept(SIGN_PYATEROCHKA);
                entries.accept(SIGN_BANK);
                entries.accept(SIGN_POLICE);
                entries.accept(SIGN_POST);
                entries.accept(SIGN_AUTO);
                entries.accept(SIGN_FOOD);
            })
            .build();

    private static final Map<UUID, Integer> balance = new HashMap<>();
    private static final Map<UUID, Integer> debt = new HashMap<>();
    private static final Map<UUID, Integer> dailyPayment = new HashMap<>();
    private static final Map<UUID, Integer> overdueDays = new HashMap<>();
    private static final Map<UUID, Integer> jailTicks = new HashMap<>();
    private static final Map<UUID, Integer> wantedLevel = new HashMap<>();
    private static final Map<UUID, Float> carFuel = new HashMap<>();
    private static final Map<UUID, Integer> elevatorTargetY = new HashMap<>();
    private static final Map<BlockPos, Integer> doorToApt = new HashMap<>();
    private static final List<Integer> availableApts = new ArrayList<>();
    private static final Set<String> builtWorlds = new HashSet<>();
    private static BlockPos lastCityOrigin = null;
    private static final Random rng = new Random();

    private static void registerBlockWithItem(String id, Block block) {
        ResourceLocation rl = new ResourceLocation("citylive", id);
        Registry.register(BuiltInRegistries.BLOCK, rl, block);
        Registry.register(BuiltInRegistries.ITEM, rl, new BlockItem(block, new FabricItemSettings()));
    }

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "smartphone"), SMARTPHONE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "bank_card"), BANK_CARD);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "cash_5000"), CASH_5000);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "house_keys"), HOUSE_KEYS);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "contract"), CONTRACT);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "parcel"), PARCEL);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_lada"), CAR_KEY_LADA);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_gelik"), CAR_KEY_GELIK);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "fuel_canister"), FUEL_CANISTER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "shawarma"), SHAWARMA);

        registerBlockWithItem("atm", ATM_BLOCK);
        registerBlockWithItem("elevator_panel", ELEVATOR_PANEL);
        registerBlockWithItem("gas_pump", GAS_PUMP);
        registerBlockWithItem("sign_pyaterochka", SIGN_PYATEROCHKA);
        registerBlockWithItem("sign_bank", SIGN_BANK);
        registerBlockWithItem("sign_police", SIGN_POLICE);
        registerBlockWithItem("sign_post", SIGN_POST);
        registerBlockWithItem("sign_auto", SIGN_AUTO);
        registerBlockWithItem("sign_food", SIGN_FOOD);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, new ResourceLocation("citylive", "city_tab"), CITY_TAB);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            ServerLevel world = player.serverLevel();
            String worldKey = world.dimension().location().toString();

            giveStarterKit(player);

            if (!builtWorlds.contains(worldKey)) {
                builtWorlds.add(worldKey);
                lastCityOrigin = player.blockPosition().offset(6, 0, 6);
                buildMegapolisAndVillage(world, lastCityOrigin);
                player.sendSystemMessage(Component.literal("§6[Мегаполис 4.0] §fПостроены большие дома с квартирами №101..№802, 3D-машины, новая детская площадка и жители!"));
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                if (stack.is(SMARTPHONE)) {
                    openPhoneFor((ServerPlayer) player, false);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(BANK_CARD)) {
                    openPhoneFor((ServerPlayer) player, true);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CASH_5000)) {
                    stack.shrink(1);
                    int money = balance.getOrDefault(player.getUUID(), 5000) + 5000;
                    balance.put(player.getUUID(), money);
                    player.sendSystemMessage(Component.literal("§a[Банкомат] §fКупюра 5 000 ₽ зачислена на карту! Баланс: §e" + money + " ₽"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CAR_KEY_LADA) || stack.is(CAR_KEY_GELIK)) {
                    boolean isGelik = stack.is(CAR_KEY_GELIK);
                    spawn3DCar((ServerLevel) world, (ServerPlayer) player, isGelik);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(FUEL_CANISTER)) {
                    stack.shrink(1);
                    carFuel.put(player.getUUID(), 100.0f);
                    player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% из канистры!"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(PARCEL)) {
                    stack.shrink(1);
                    int r = rng.nextInt(3);
                    if (r == 0) {
                        player.getInventory().add(new ItemStack(Items.DIAMOND, 2));
                        player.sendSystemMessage(Component.literal("§6[Почта] §fВ посылке 2 алмаза!"));
                    } else if (r == 1) {
                        player.getInventory().add(new ItemStack(SHAWARMA, 3));
                        player.sendSystemMessage(Component.literal("§6[Почта] §fВ посылке 3 свежих шаурмы!"));
                    } else {
                        player.getInventory().add(new ItemStack(CASH_5000, 1));
                        player.sendSystemMessage(Component.literal("§a[Почта] §fПеревод в конверте: +5 000 ₽!"));
                    }
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.pass(stack);
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND && entity instanceof Zombie) {
                String name = entity.getName().getString();
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);
                boolean isNfc = player.getMainHandItem().is(SMARTPHONE);

                if (name.contains("Баба")) {
                    String[] quotes = {
                        "§d[Баба Зина] §fОпять гречка на 5 рублей подорожала! Куда катится этот город?!",
                        "§d[Баба Люда] §fА ну не толкайся в очереди в банк, я тут с 6 утра стою!",
                        "§d[Баба Зина] §fНаркоманы проклятые, на своих Геликах по тротуарам гоняют!"
                    };
                    player.sendSystemMessage(Component.literal(quotes[rng.nextInt(quotes.length)]));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Дед")) {
                    String[] quotes = {
                        "§7[Дед Степан] §fЭх, внучок, в моё время ипотеку алмазами платили, и ничего — выжили!",
                        "§7[Дед Петрович] §fВчера на речке во-о-от такого карася поймал, еле в инвентарь влез!",
                        "§7[Дед Степан] §fПриора — зверь машина, только масло подливать не забывай!"
                    };
                    player.sendSystemMessage(Component.literal(quotes[rng.nextInt(quotes.length)]));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Вовочка") || name.contains("Машенька")) {
                    String[] quotes = {
                        "§b[Ребёнок] §fДядя, купи шаурму, а то мама в Майнкрафт играть не разрешает!",
                        "§b[Ребёнок] §fА у меня папа в спецназе работает, он тебя в камеру посадит!",
                        "§b[Ребёнок] §fПошли на горку кататься!"
                    };
                    player.sendSystemMessage(Component.literal(quotes[rng.nextInt(quotes.length)]));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Житель")) {
                    String[] quotes = {
                        "§e[" + name.replace(" §7(ПКМ)", "") + "] §fПривет! Говорят, в 8-этажке квартиры с евроремонтом и книжными полками!",
                        "§e[" + name.replace(" §7(ПКМ)", "") + "] §fТолько что в казино 1xБлок чуть не сорвал джекпот, эх!",
                        "§e[" + name.replace(" §7(ПКМ)", "") + "] §fВзял ипотеку — выдали именной ключ от квартиры, теперь никто не зайдёт!",
                        "§e[" + name.replace(" §7(ПКМ)", "") + "] §fШаурма возле почты просто огонь, всем советую!"
                    };
                    player.sendSystemMessage(Component.literal(quotes[rng.nextInt(quotes.length)]));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Библиотекарь")) {
                    if (money >= 1500) {
                        balance.put(player.getUUID(), money - 1500);
                        ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(Enchantments.UNBREAKING, 3));
                        player.getInventory().add(book);
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§b[Библиотека] §fВы приобрели редкую книгу «Прочность III» за 1 500 ₽!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Библиотекарь] §fРедкая книга стоит 1 500 ₽. Почитайте пока бесплатно!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Крупье")) {
                    FriendlyByteBuf out = PacketByteBufs.create();
                    out.writeInt(money);
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_CASINO_PACKET, out);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Банкир")) {
                    openPhoneFor((ServerPlayer) player, false);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Автодилер")) {
                    FriendlyByteBuf out = PacketByteBufs.create();
                    out.writeInt(money);
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_AUTOSALON_PACKET, out);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Шаурмист")) {
                    if (money >= 250) {
                        balance.put(player.getUUID(), money - 250);
                        player.getInventory().add(new ItemStack(SHAWARMA, 2));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§6[Шаурма 24/7] §fДержи 2 сочных шаурмы! Оплата: 250 ₽."));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Шаурмист] §fБрат, шаурма стоит 250 ₽!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Заправщик")) {
                    if (money >= 500) {
                        balance.put(player.getUUID(), money - 500);
                        carFuel.put(player.getUUID(), 100.0f);
                        player.getInventory().add(new ItemStack(FUEL_CANISTER));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§a[АЗС] §fПолный бак (100%) + канистра за 500 ₽!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[АЗС] §fЗаправка стоит 500 ₽!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Галя")) {
                    if (player.isShiftKeyDown()) {
                        if (money >= 300) {
                            balance.put(player.getUUID(), money - 300);
                            player.getInventory().add(new ItemStack(Items.COOKED_BEEF, 4));
                            player.getInventory().add(new ItemStack(Items.APPLE, 3));
                            payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                            player.sendSystemMessage(Component.literal("§a[Пятёрочка] §fПакет нужен? С вас 300 ₽!"));
                        } else {
                            player.sendSystemMessage(Component.literal("§c[Галя] §fНе хватает 300 ₽!"));
                        }
                    } else {
                        ServerPlayNetworking.send((ServerPlayer) player, OPEN_MINIGAME_PACKET, PacketByteBufs.create());
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Печкин")) {
                    player.getInventory().add(new ItemStack(PARCEL));
                    player.sendSystemMessage(Component.literal("§6[Почта России] §fВам посылка! Нажмите ПКМ с ней в руке."));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Участковый")) {
                    int w = wantedLevel.getOrDefault(player.getUUID(), 0);
                    if (w > 0) {
                        wantedLevel.put(player.getUUID(), 0);
                        jailTicks.put(player.getUUID(), 400);
                        if (lastCityOrigin != null) ((ServerPlayer) player).teleportTo((ServerLevel) world, lastCityOrigin.getX() + 45, lastCityOrigin.getY(), lastCityOrigin.getZ() + 8, 0, 0);
                        player.sendSystemMessage(Component.literal("§4[ПОЛИЦИЯ] §cВы арестованы! Срок: 20 секунд."));
                    } else if (loan > 0) {
                        player.sendSystemMessage(Component.literal("§9[Участковый] §fПлатите ипотеку вовремя!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§9[Участковый] §fНарушений за вами нет."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Староста")) {
                    if (money >= 15000) {
                        balance.put(player.getUUID(), money - 15000);
                        giveAptKey((ServerPlayer) player);
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§6[Деревня] §fВы купили дом за §e15 000 ₽§f и получили именной ключ!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§e[Староста] §fДомик стоит §e15 000 ₽§f!"));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                BlockPos pos = hitResult.getBlockPos();
                BlockState state = world.getBlockState(pos);
                boolean isNfc = player.getMainHandItem().is(SMARTPHONE);

                if (state.is(ELEVATOR_PANEL) || state.is(Blocks.IRON_BLOCK)) {
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_ELEVATOR_PACKET, PacketByteBufs.create());
                    return InteractionResult.SUCCESS;
                } else if (state.is(ATM_BLOCK)) {
                    payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                    openPhoneFor((ServerPlayer) player, true);
                    return InteractionResult.SUCCESS;
                } else if (state.is(GAS_PUMP)) {
                    int money = balance.getOrDefault(player.getUUID(), 5000);
                    if (money >= 300) {
                        balance.put(player.getUUID(), money - 300);
                        carFuel.put(player.getUUID(), 100.0f);
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% через терминал (-300 ₽)!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[АЗС] §fНе хватает 300 ₽!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(Blocks.IRON_DOOR)) {
                    BlockPos bottomPos = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                    Integer aptNum = doorToApt.get(bottomPos);
                    if (aptNum == null || hasMatchingAptKey(player, aptNum)) {
                        BlockState bottomState = world.getBlockState(bottomPos);
                        boolean isOpen = bottomState.getValue(DoorBlock.OPEN);
                        world.setBlockAndUpdate(bottomPos, bottomState.setValue(DoorBlock.OPEN, !isOpen));
                        String label = (aptNum != null) ? " от кв. №" + aptNum : "";
                        player.sendSystemMessage(Component.literal(isOpen ? "§7[Замок] Дверь закрыта." : "§a[Замок] Дверь открыта ключом" + label + "!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Замок] §fЭта дверь ведёт в §eквартиру №" + aptNum + "§f! Нужен ключ именно от неё."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(Blocks.CHEST) && !hasAnyAptKey(player)) {
                    int w = Math.min(5, wantedLevel.getOrDefault(player.getUUID(), 0) + 1);
                    wantedLevel.put(player.getUUID(), w);
                    player.sendSystemMessage(Component.literal("§4[СИГНАЛИЗАЦИЯ] §cВзлом чужого сундука! Розыск: §e" + "★".repeat(w)));
                    spawnPoliceChase((ServerLevel) world, (ServerPlayer) player, w);
                }
            }
            return InteractionResult.PASS;
        });

        ServerPlayNetworking.registerGlobalReceiver(CAR_DRIVE_PACKET, (server, player, handler, buf, responseSender) -> {
            float fwd = buf.readFloat();
            float strafe = buf.readFloat();
            boolean honk = buf.readBoolean();
            server.execute(() -> {
                if (player.getVehicle() instanceof Boat car) {
                    if (honk) {
                        player.serverLevel().playSound(null, car.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0f, 0.7f);
                    }
                    float fuel = carFuel.getOrDefault(player.getUUID(), 100.0f);
                    if (fuel <= 0.1f) {
                        player.displayClientMessage(Component.literal("§c[БЕНЗОБАК ПУСТ] §fЗаправьтесь на АЗС или канистрой!"), true);
                        return;
                    }
                    boolean isGelik = car.getName().getString().contains("G63");
                    double maxSpeed = isGelik ? 0.95 : 0.70;
                    float yaw = car.getYRot() - strafe * 5.0f;
                    car.setYRot(yaw);
                    player.setYRot(yaw);

                    float rad = yaw * Mth.DEG_TO_RAD;
                    double vx = -Mth.sin(rad) * fwd * maxSpeed;
                    double vz = Mth.cos(rad) * fwd * maxSpeed;
                    double vy = car.onGround() ? 0.02 : car.getDeltaMovement().y - 0.04;
                    car.setDeltaMovement(vx, vy, vz);
                    car.hurtMarked = true;

                    if (fwd != 0) {
                        float newFuel = Math.max(0f, fuel - (isGelik ? 0.06f : 0.04f));
                        carFuel.put(player.getUUID(), newFuel);
                        int kmh = (int) Math.round(Math.abs(fwd) * (isGelik ? 160 : 110));
                        player.displayClientMessage(Component.literal("§bСкорость: §f" + kmh + " км/ч §7| §eТопливо: §f" + Math.round(newFuel) + "%"), true);
                    }
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(MINIGAME_REWARD_PACKET, (server, player, handler, buf, responseSender) -> {
            int deltaMoney = buf.readInt();
            server.execute(() -> {
                int money = Math.max(0, balance.getOrDefault(player.getUUID(), 5000) + deltaMoney);
                balance.put(player.getUUID(), money);
                if (deltaMoney >= 0) {
                    player.sendSystemMessage(Component.literal("§a[CityBank] §fЗачислено: §e+" + deltaMoney + " ₽§f. Баланс: §a" + money + " ₽"));
                } else {
                    player.sendSystemMessage(Component.literal("§c[Казино] §fСписано: §c" + deltaMoney + " ₽§f. Баланс: §e" + money + " ₽"));
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(PHONE_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);

                if (action == 31 || action == 32) {
                    int price = (action == 31) ? 35000 : 150000;
                    String carName = (action == 31) ? "Ладу Приору" : "Mercedes G63 AMG";
                    if (money >= price) {
                        balance.put(player.getUUID(), money - price);
                        player.getInventory().add(new ItemStack(action == 31 ? CAR_KEY_LADA : CAR_KEY_GELIK));
                        carFuel.put(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§a[Автосалон] §fВы купили §e" + carName + "§f! Нажмите ПКМ с ключами на дороге."));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Автосалон] §fНужно §e" + price + " ₽§f."));
                    }
                } else if (action >= 21 && action <= 24) {
                    if (loan > 0) {
                        player.sendSystemMessage(Component.literal("§c[Банк] §fСначала погасите текущую ипотеку!"));
                    } else {
                        int sum = action == 21 ? 40000 : (action == 22 ? 120000 : (action == 23 ? 250000 : 500000));
                        int pay = action == 21 ? 1500 : (action == 22 ? 3000 : (action == 23 ? 6000 : 10000));
                        balance.put(player.getUUID(), money + sum);
                        debt.put(player.getUUID(), sum);
                        dailyPayment.put(player.getUUID(), pay);
                        int apt = giveAptKey(player);
                        player.getInventory().add(new ItemStack(CONTRACT));
                        player.sendSystemMessage(Component.literal("§a[Банк] §fИпотека на §e" + sum + " ₽ §fодобрена! Выдан ключ от §eквартиры №" + apt + "§f."));
                    }
                } else if (action == 3 && loan > 0 && money >= 5000) {
                    int pay = Math.min(5000, loan);
                    balance.put(player.getUUID(), money - pay);
                    debt.put(player.getUUID(), loan - pay);
                    overdueDays.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§a[Банк] §fВнесено §e" + pay + " ₽§f. Остаток: §c" + (loan - pay) + " ₽"));
                } else if (action == 4 && money >= 5000) {
                    balance.put(player.getUUID(), money - 5000);
                    player.getInventory().add(new ItemStack(CASH_5000));
                    player.sendSystemMessage(Component.literal("§a[Банкомат] §fСнято наличными §e5 000 ₽§f!"));
                } else if (action == 5 && lastCityOrigin != null) {
                    player.teleportTo(player.serverLevel(), lastCityOrigin.getX() + 35, lastCityOrigin.getY(), lastCityOrigin.getZ() + 27, 0, 0);
                    player.sendSystemMessage(Component.literal("§e[Яндекс.Такси] §fВы на главном проспекте!"));
                } else if (action == 6) {
                    wantedLevel.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§9[Полиция] §fРозыск снят!"));
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int floor = buf.readInt();
            server.execute(() -> {
                int baseY = (lastCityOrigin != null) ? lastCityOrigin.getY() : player.getBlockY();
                int targetY = baseY + (floor - 1) * 4;
                elevatorTargetY.put(player.getUUID(), targetY);
                player.sendSystemMessage(Component.literal("§b[Лифт] §fЕдем на §e" + floor + " этаж§f!"));
            });
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("citykit").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayer();
                if (player != null) giveStarterKit(player);
                return 1;
            }));
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                if (elevatorTargetY.containsKey(player.getUUID())) {
                    int targetY = elevatorTargetY.get(player.getUUID());
                    double curY = player.getY();
                    double diff = targetY - curY;
                    if (Math.abs(diff) <= 0.35) {
                        player.teleportTo(world, player.getX(), targetY, player.getZ(), player.getYRot(), player.getXRot());
                        world.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.0f, 1.2f);
                        player.displayClientMessage(Component.literal("§a[Лифт] §fПрибытие!"), true);
                        elevatorTargetY.remove(player.getUUID());
                    } else {
                        double step = Math.signum(diff) * 0.25;
                        BlockPos oldFloor = BlockPos.containing(player.getX(), curY - 1, player.getZ());
                        if (world.getBlockState(oldFloor).is(Blocks.QUARTZ_BLOCK)) world.setBlockAndUpdate(oldFloor, Blocks.AIR.defaultBlockState());
                        double nextY = curY + step;
                        BlockPos newFloor = BlockPos.containing(player.getX(), nextY - 1, player.getZ());
                        if (world.getBlockState(newFloor).isAir()) world.setBlockAndUpdate(newFloor, Blocks.QUARTZ_BLOCK.defaultBlockState());
                        player.teleportTo(world, player.getX(), nextY, player.getZ(), player.getYRot(), player.getXRot());
                        if (world.getGameTime() % 5 == 0) world.playSound(null, player.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.4f, 1.5f);
                    }
                }

                int jt = jailTicks.getOrDefault(player.getUUID(), 0);
                if (jt > 0) {
                    jailTicks.put(player.getUUID(), jt - 1);
                    if (jt == 1 && lastCityOrigin != null) {
                        player.teleportTo(world, lastCityOrigin.getX() + 35, lastCityOrigin.getY(), lastCityOrigin.getZ() + 27, 0, 0);
                        player.sendSystemMessage(Component.literal("§a[Полиция] §fСрок окончен!"));
                    }
                }
            }

            if (world.getDayTime() % 24000 == 0) {
                for (ServerPlayer player : world.players()) {
                    int loan = debt.getOrDefault(player.getUUID(), 0);
                    if (loan > 0) {
                        int money = balance.getOrDefault(player.getUUID(), 5000);
                        int reqPay = Math.min(dailyPayment.getOrDefault(player.getUUID(), 2000), loan);
                        if (money >= reqPay) {
                            balance.put(player.getUUID(), money - reqPay);
                            debt.put(player.getUUID(), loan - reqPay);
                            overdueDays.put(player.getUUID(), 0);
                            player.sendSystemMessage(Component.literal("§e[Банк] §fАвтоплатёж -" + reqPay + " ₽. Остаток: §e" + (loan - reqPay) + " ₽"));
                        } else {
                            int days = overdueDays.getOrDefault(player.getUUID(), 0) + 1;
                            overdueDays.put(player.getUUID(), days);
                            debt.put(player.getUUID(), loan + 500);
                            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1));
                            player.sendSystemMessage(Component.literal("§4[ПРОСРОЧКА День " + days + "] §cШтраф +500 ₽."));
                            if (days >= 3 && lastCityOrigin != null) {
                                overdueDays.put(player.getUUID(), 0);
                                jailTicks.put(player.getUUID(), 600);
                                player.teleportTo(world, lastCityOrigin.getX() + 45, lastCityOrigin.getY(), lastCityOrigin.getZ() + 8, 0, 0);
                                player.sendSystemMessage(Component.literal("§4[ПОЛИЦИЯ] §cАрест на 30 секунд!"));
                            }
                        }
                    }
                }
            }
        });
    }

    private static void spawn3DCar(ServerLevel world, ServerPlayer player, boolean isGelik) {
        Boat car = EntityType.BOAT.create(world);
        if (car != null) {
            Vec3 look = player.getLookAngle();
            double cx = player.getX() + look.x * 2.5;
            double cy = player.getY() + 0.5;
            double cz = player.getZ() + look.z * 2.5;
            car.moveTo(cx, cy, cz, player.getYRot(), 0);
            car.setCustomName(Component.literal(isGelik ? "§0§lMercedes G63 AMG" : "§c§lЛада Приора"));
            car.setCustomNameVisible(true);
            car.setMaxUpStep(1.1f);
            world.addFreshEntity(car);

            // 3D-кузов машины поверх лодки
            Display.BlockDisplay body = EntityType.BLOCK_DISPLAY.create(world);
            if (body != null) {
                body.moveTo(cx, cy, cz, player.getYRot(), 0);
                body.setBlockState(isGelik ? Blocks.BLACK_CONCRETE.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState());
                body.setTransformation(new Transformation(new Vector3f(-0.75f, 0.1f, -1.2f), null, new Vector3f(1.5f, 0.6f, 2.4f), null));
                                boolean roadX = (z >= 24 && z <= 30) || (z >= 62 && z <= 68) || (z >= 96 && z <= 101);
                boolean roadZ = ((x >= 32 && x <= 38) || (x >= 76 && x <= 82)) && z < 102;

                world.addFreshEntity(body);
                body.startRiding(car, true);
            }
            Display.BlockDisplay cabin = EntityType.BLOCK_DISPLAY.create(world);
            if (cabin != null) {
                cabin.moveTo(cx, cy, cz, player.getYRot(), 0);
                cabin.setBlockState(Blocks.BLACK_STAINED_GLASS.defaultBlockState());
                cabin.setTransformation(new Transformation(new Vector3f(-0.65f, 0.7f, -0.5f), null, new Vector3f(1.3f, 0.55f, 1.3f), null));
                world.addFreshEntity(cabin);
                cabin.startRiding(car, true);
            }

            player.startRiding(car, true);
            carFuel.putIfAbsent(player.getUUID(), 100.0f);
            player.sendSystemMessage(Component.literal("§e[Авто 3D] §fДвигатель запущен! Управление: §aW/A/S/D§f, Сигнал: §bПробел§f. Топливо: §e" + Math.round(carFuel.get(player.getUUID())) + "%"));
        }
    }

    private static int giveAptKey(ServerPlayer player) {
        int apt = availableApts.isEmpty() ? (101 + rng.nextInt(800)) : availableApts.remove(0);
        ItemStack key = new ItemStack(HOUSE_KEYS);
        key.setHoverName(Component.literal("§eКлюч от квартиры №" + apt));
        key.getOrCreateTag().putInt("AptNum", apt);
        player.getInventory().add(key);
        return apt;
    }

    private static boolean hasMatchingAptKey(net.minecraft.world.entity.player.Player player, int aptNum) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(HOUSE_KEYS) && st.hasTag() && st.getTag().getInt("AptNum") == aptNum) return true;
        }
        return false;
    }

    private static boolean hasAnyAptKey(net.minecraft.world.entity.player.Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(HOUSE_KEYS)) return true;
        }
        return false;
    }

    private static void payNfcSound(ServerLevel world, ServerPlayer player, boolean isNfc) {
        if (isNfc) {
            world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0f, 1.8f);
            player.displayClientMessage(Component.literal("§b[NFC Mir Pay] §aОплата смартфоном прошла успешно!"), true);
        }
    }

    private static void spawnPoliceChase(ServerLevel world, ServerPlayer player, int stars) {
        for (int i = 0; i < stars; i++) {
            Vindicator cop = EntityType.VINDICATOR.create(world);
            if (cop != null) {
                double ox = player.getX() + (rng.nextBoolean() ? 6 : -6) + i;
                double oz = player.getZ() + (rng.nextBoolean() ? 6 : -6) - i;
                cop.moveTo(ox, player.getY(), oz, 0, 0);
                cop.setCustomName(Component.literal("§9Спецназ МВД §c[★" + stars + "]"));
                cop.setCustomNameVisible(true);
                ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
                ItemStack chest = new ItemStack(Items.LEATHER_CHESTPLATE);
                ((DyeableLeatherItem) helmet.getItem()).setColor(helmet, 0x1E3A8A);
                ((DyeableLeatherItem) chest.getItem()).setColor(chest, 0x1E3A8A);
                cop.setItemSlot(EquipmentSlot.HEAD, helmet);
                cop.setItemSlot(EquipmentSlot.CHEST, chest);
                cop.setTarget(player);
                world.addFreshEntity(cop);
            }
        }
    }

    private static void openPhoneFor(ServerPlayer player, boolean isAtm) {
        FriendlyByteBuf out = PacketByteBufs.create();
        out.writeInt(balance.getOrDefault(player.getUUID(), 5000));
        out.writeInt(debt.getOrDefault(player.getUUID(), 0));
        out.writeInt(wantedLevel.getOrDefault(player.getUUID(), 0));
        out.writeBoolean(isAtm);
        ServerPlayNetworking.send(player, OPEN_PHONE_PACKET, out);
    }

    private static void giveStarterKit(ServerPlayer player) {
        player.getInventory().add(new ItemStack(SMARTPHONE));
        player.getInventory().add(new ItemStack(BANK_CARD));
        player.getInventory().add(new ItemStack(CASH_5000, 2));
    }

    private static void buildMegapolisAndVillage(ServerLevel world, BlockPos o) {
        doorToApt.clear();
        availableApts.clear();

        for (int x = 0; x < 140; x++) {
            for (int z = 0; z < 140; z++) {
                boolean isVillageZone = (z >= 105);
                world.setBlockAndUpdate(o.offset(x, -1, z), isVillageZone ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
                      world.setBlockAndUpdate(o.offset(97, 0, 40), Blocks.LADDER.defaultBlockState());
        world.setBlockAndUpdate(o.offset(97, 1, 40), Blocks.LADDER.defaultBlockState());

                       world.setBlockAndUpdate(o.offset(97, 0, 40), Blocks.LADDER.defaultBlockState());
                      world.setBlockAndUpdate(o.offset(97, 1, 40), Blocks.LADDER.defaultBlockState());

                if (roadX || roadZ) {
                    world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.BLACK_CONCRETE.defaultBlockState());
                    if (((z == 27 || z == 65) && x % 4 == 0 && !roadZ) || ((x == 35 || x == 79) && z % 4 == 0 && !roadX)) {
                        world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.WHITE_CONCRETE.defaultBlockState());
                    }
                }
            }
        }

        // 1. БАНК + ОЧЕРЕДЬ + БАНКОМАТЫ
        buildBox(world, o.offset(4, 0, 6), 12, 8, 12, Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 7; x <= 12; x++) world.setBlockAndUpdate(o.offset(x, 6, 18), SIGN_BANK.defaultBlockState());
        world.setBlockAndUpdate(o.offset(5, 0, 18), ATM_BLOCK.defaultBlockState());
        world.setBlockAndUpdate(o.offset(6, 0, 18), ATM_BLOCK.defaultBlockState());
        spawnHumanNPC(world, o.offset(10, 0, 9), "§eБанкир §7(ПКМ)", 0x1E3A8A, false, true);
        spawnHumanNPC(world, o.offset(10, 0, 11), "§dБаба Зина §7(Очередь)", 0x9333EA, false, true);
        spawnHumanNPC(world, o.offset(10, 0, 13), "§7Дед Степан §7(Очередь)", 0x475569, false, true);

        // 2. ПЯТЁРОЧКА СО СТЕЛЛАЖАМИ
        buildBox(world, o.offset(18, 0, 6), 12, 7, 12, Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 20; x <= 27; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_PYATEROCHKA.defaultBlockState());
        world.setBlockAndUpdate(o.offset(19, 0, 18), ATM_BLOCK.defaultBlockState());
        for (int z = 8; z <= 13; z++) {
            world.setBlockAndUpdate(o.offset(20, 0, z), Blocks.BARREL.defaultBlockState());
            world.setBlockAndUpdate(o.offset(20, 1, z), z % 2 == 0 ? Blocks.MELON.defaultBlockState() : Blocks.PUMPKIN.defaultBlockState());
            world.setBlockAndUpdate(o.offset(27, 0, z), Blocks.BOOKSHELF.defaultBlockState());
        }
        fillChest(world, o.offset(22, 0, 8), new ItemStack(Items.APPLE, 16), new ItemStack(Items.BREAD, 16), new ItemStack(Items.COOKED_BEEF, 8));
        spawnHumanNPC(world, o.offset(24, 0, 10), "§aКассир Галя §7(ПКМ - Касса / Shift+ПКМ - Еда)", 0xDC2626, false, true);

        // 3. ПОЛИЦИЯ + ТЮРЬМА
        buildBox(world, o.offset(42, 0, 6), 14, 7, 12, Blocks.BLUE_TERRACOTTA.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 46; x <= 51; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_POLICE.defaultBlockState());
        for (int y = 0; y < 4; y++) {
            for (int x = 43; x <= 47; x++) world.setBlockAndUpdate(o.offset(x, y, 11), Blocks.IRON_BARS.defaultBlockState());
            for (int z = 7; z <= 11; z++) world.setBlockAndUpdate(o.offset(47, y, z), Blocks.IRON_BARS.defaultBlockState());
        }
        spawnHumanNPC(world, o.offset(50, 0, 10), "§9Участковый §7(ПКМ)", 0x1D4ED8, false, true);

        // 4. АВТОСАЛОН + АЗС
        buildBox(world, o.offset(59, 0, 6), 15, 7, 12, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 63; x <= 69; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_AUTO.defaultBlockState());
        spawnHumanNPC(world, o.offset(66, 0, 11), "§eАвтодилер §7(ПКМ - Купить авто)", 0xFACC15, false, true);

        for (int x = 85; x <= 98; x++) for (int z = 10; z <= 21; z++) world.setBlockAndUpdate(o.offset(x, 5, z), Blocks.RED_CONCRETE.defaultBlockState());
        for (int y = 0; y < 5; y++) {
            world.setBlockAndUpdate(o.offset(86, y, 11), Blocks.IRON_BLOCK.defaultBlockState());
            world.setBlockAndUpdate(o.offset(97, y, 11), Blocks.IRON_BLOCK.defaultBlockState());
        }
        world.setBlockAndUpdate(o.offset(89, 0, 15), GAS_PUMP.defaultBlockState());
        world.setBlockAndUpdate(o.offset(94, 0, 15), GAS_PUMP.defaultBlockState());
        spawnHumanNPC(world, o.offset(91, 0, 13), "§aЗаправщик АЗС §7(ПКМ - Бак 500₽)", 0x16A34A, false, true);
        // 5. ШАУРМИЧНАЯ + ПОЧТА + КАЗИНО 1xБЛОК 777 + БИБЛИОТЕКА
        buildBox(world, o.offset(4, 0, 34), 11, 6, 10, Blocks.ORANGE_CONCRETE.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        for (int x = 7; x <= 11; x++) world.setBlockAndUpdate(o.offset(x, 4, 33), SIGN_FOOD.defaultBlockState());
        spawnHumanNPC(world, o.offset(9, 0, 38), "§6Шаурмист §7(ПКМ - Шаурма 250₽)", 0xEA580C, false, true);

        buildBox(world, o.offset(18, 0, 34), 12, 6, 10, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        for (int x = 21; x <= 26; x++) world.setBlockAndUpdate(o.offset(x, 4, 33), SIGN_POST.defaultBlockState());
        spawnHumanNPC(world, o.offset(24, 0, 38), "§bПочтальон Печкин §7(ПКМ - Посылка)", 0x1D4ED8, false, true);

        buildBox(world, o.offset(42, 0, 34), 12, 6, 10, Blocks.PURPLE_CONCRETE.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.NORTH, null);
        spawnHumanNPC(world, o.offset(48, 0, 38), "§6Крупье 1xБлок §7(ПКМ - Казино 777)", 0x7E22CE, false, true);

        buildBox(world, o.offset(58, 0, 34), 14, 7, 12, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.DARK_OAK_STAIRS.defaultBlockState(), Direction.NORTH, null);
        for (int x = 60; x <= 69; x += 3) {
            for (int y = 0; y < 3; y++) {
                world.setBlockAndUpdate(o.offset(x, y, 42), Blocks.BOOKSHELF.defaultBlockState());
                world.setBlockAndUpdate(o.offset(x + 1, y, 42), Blocks.BOOKSHELF.defaultBlockState());
            }
        }
        world.setBlockAndUpdate(o.offset(65, 0, 38), Blocks.LECTERN.defaultBlockState());
        spawnHumanNPC(world, o.offset(65, 0, 37), "§bБиблиотекарь §7(ПКМ - Книга 1500₽)", 0x0284C7, false, true);

        // 6. НОВАЯ ДЕТСКАЯ ПЛОЩАДКА: ПЕСОЧНИЦА, ГОРКА С ЛЕСЕНКОЙ И КАЧЕЛИ НА ЦЕПЯХ
        for (int x = 86; x <= 104; x++) for (int z = 36; z <= 54; z++) world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.LIME_CONCRETE.defaultBlockState());
        for (int x = 88; x <= 94; x++) for (int z = 38; z <= 44; z++) world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.SAND.defaultBlockState());
        // Горка
        world.setBlockAndUpdate(o.offset(97, 0, 40), Blocks.OAK_LADDER.defaultBlockState());
        world.setBlockAndUpdate(o.offset(97, 1, 40), Blocks.OAK_LADDER.defaultBlockState());
        world.setBlockAndUpdate(o.offset(98, 0, 40), Blocks.YELLOW_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(o.offset(98, 1, 40), Blocks.YELLOW_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(o.offset(99, 1, 40), Blocks.ACACIA_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.WEST));
        world.setBlockAndUpdate(o.offset(100, 0, 40), Blocks.ACACIA_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.WEST));
        // Качели на цепях
        for (int y = 0; y < 4; y++) {
            world.setBlockAndUpdate(o.offset(96, y, 48), Blocks.RED_CONCRETE.defaultBlockState());
            world.setBlockAndUpdate(o.offset(101, y, 48), Blocks.RED_CONCRETE.defaultBlockState());
        }
        for (int x = 96; x <= 101; x++) world.setBlockAndUpdate(o.offset(x, 3, 48), Blocks.RED_CONCRETE.defaultBlockState());
        world.setBlockAndUpdate(o.offset(98, 2, 48), Blocks.CHAIN.defaultBlockState());
        world.setBlockAndUpdate(o.offset(99, 2, 48), Blocks.CHAIN.defaultBlockState());
        world.setBlockAndUpdate(o.offset(98, 1, 48), Blocks.OAK_SLAB.defaultBlockState());
        world.setBlockAndUpdate(o.offset(99, 1, 48), Blocks.OAK_SLAB.defaultBlockState());

        spawnHumanNPC(world, o.offset(91, 0, 41), "§bВовочка §7(ПКМ)", 0x38BDF8, true, false);
        spawnHumanNPC(world, o.offset(99, 0, 45), "§dМашенька §7(ПКМ)", 0xF472B6, true, false);

        // 7. БОЛЬШИЕ ЖИЛЫЕ ДОМА С ОТДЕЛЬНЫМИ КВАРТИРАМИ И ЛИФТАМИ
        buildBigApartmentHouse(world, o.offset(4, 0, 72), 2, 100, Blocks.COBBLESTONE.defaultBlockState(), false);
        buildBigApartmentHouse(world, o.offset(34, 0, 72), 8, 200, Blocks.BRICKS.defaultBlockState(), true);
        buildBigApartmentHouse(world, o.offset(64, 0, 72), 8, 300, Blocks.WHITE_CONCRETE.defaultBlockState(), true);

        // 8. ОСОБНЯК + ДЕРЕВНЯ + РАНДОМНЫЕ ЖИТЕЛИ
        buildBox(world, o.offset(96, 0, 72), 18, 8, 14, Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.DIAMOND_BLOCK.defaultBlockState(), Direction.NORTH, 999);
        placeBed(world, o.offset(109, 0, 81));
        fillChest(world, o.offset(100, 0, 82), new ItemStack(Items.DIAMOND, 16), new ItemStack(CASH_5000, 5));

        buildBox(world, o.offset(15, 0, 108), 11, 6, 10, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_STAIRS.defaultBlockState(), Direction.NORTH, 777);
        placeBed(world, o.offset(18, 0, 114));
        fillChest(world, o.offset(22, 0, 115), new ItemStack(Items.WHEAT, 32), new ItemStack(Items.EMERALD, 8));
        spawnHumanNPC(world, o.offset(20, 0, 105), "§6Староста Деревни §7(ПКМ - Купить дом за 15 000₽)", 0xD97706, false, true);

        String[] randomNames = {"Артём", "Максим", "Анна", "Вика", "Дмитрий", "Ольга", "Сергей", "Елена"};
        int[] shirtColors = {0x2563EB, 0xDC2626, 0x16A34A, 0xD97706, 0x9333EA, 0x0891B2};
        for (int i = 0; i < 8; i++) {
            String rName = randomNames[i % randomNames.length];
            int rCol = shirtColors[i % shirtColors.length];
            spawnHumanNPC(world, o.offset(8 + i * 12, 0, 22), "§fЖитель " + rName + " §7(ПКМ)", rCol, false, false);
        }
        spawnHumanNPC(world, o.offset(14, 0, 60), "§dБаба Люда §7(ПКМ)", 0xA855F7, false, false);
        spawnHumanNPC(world, o.offset(45, 0, 60), "§7Дед Петрович §7(ПКМ)", 0x64748B, false, false);
    }
    private static void buildBigApartmentHouse(ServerLevel world, BlockPos pos, int floors, int baseNum, BlockState wall, boolean hasLift) {
        int w = 23;
        int d = 14;
        int h = floors * 4 + 1;
        buildBox(world, pos, w, h, d, wall, Blocks.STONE_BRICK_SLAB.defaultBlockState(), Direction.NORTH, null);

        for (int f = 0; f < floors; f++) {
            int fy = f * 4;
            if (f > 0) {
                for (int x = 1; x < w - 1; x++) for (int z = 1; z < d - 1; z++) world.setBlockAndUpdate(pos.offset(x, fy - 1, z), Blocks.BIRCH_PLANKS.defaultBlockState());
            }
            // Стены подъезда (x=9 и x=13) разделяют этаж на Левую квартиру, Холл с лифтом и Правую квартиру
            for (int z = 1; z < d - 1; z++) {
                for (int y = 0; y < 3; y++) {
                    world.setBlockAndUpdate(pos.offset(9, fy + y, z), wall);
                    world.setBlockAndUpdate(pos.offset(13, fy + y, z), wall);
                }
            }
            int aptLeft = baseNum + f * 10 + 1;
            int aptRight = baseNum + f * 10 + 2;
            availableApts.add(aptLeft);
            availableApts.add(aptRight);

            // Двери в квартиры из подъезда + таблички с номерами
            placeLockedDoor(world, pos.offset(9, fy, 4), Direction.EAST, aptLeft);
            placeLockedDoor(world, pos.offset(13, fy, 4), Direction.WEST, aptRight);
            spawnLabel(world, pos.offset(9, fy + 2, 4), "§e§lКв. №" + aptLeft);
            spawnLabel(world, pos.offset(13, fy + 2, 4), "§e§lКв. №" + aptRight);

            // Мебель и интерьер в Левой квартире (x=2..7)
            world.setBlockAndUpdate(pos.offset(2, fy, 2), Blocks.BOOKSHELF.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(2, fy + 1, 2), Blocks.BOOKSHELF.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(4, fy, 4), Blocks.ACACIA_STAIRS.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(5, fy, 4), Blocks.ACACIA_STAIRS.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(5, fy + 2, 6), Blocks.LANTERN.defaultBlockState());
            placeBed(world, pos.offset(2, fy, 9));
            fillChest(world, pos.offset(7, fy, 11), new ItemStack(Items.IRON_INGOT, 3), new ItemStack(CASH_5000, 1));

            // Мебель и интерьер в Правой квартире (x=15..20)
            world.setBlockAndUpdate(pos.offset(20, fy, 2), Blocks.BOOKSHELF.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(20, fy + 1, 2), Blocks.BOOKSHELF.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(17, fy, 4), Blocks.ACACIA_STAIRS.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(18, fy, 4), Blocks.ACACIA_STAIRS.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(17, fy + 2, 6), Blocks.LANTERN.defaultBlockState());
            placeBed(world, pos.offset(19, fy, 9));
            fillChest(world, pos.offset(15, fy, 11), new ItemStack(Items.GOLD_INGOT, 3), new ItemStack(CASH_5000, 1));
        }

        if (hasLift) {
            for (int y = 0; y < h - 1; y++) {
                world.setBlockAndUpdate(pos.offset(10, y, 10), ELEVATOR_PANEL.defaultBlockState());
                world.setBlockAndUpdate(pos.offset(11, y, 10), Blocks.AIR.defaultBlockState());
            }
            world.setBlockAndUpdate(pos.offset(11, -1, 10), Blocks.QUARTZ_BLOCK.defaultBlockState());
        }
    }

    private static void placeLockedDoor(ServerLevel world, BlockPos doorPos, Direction facing, Integer aptNum) {
        world.setBlockAndUpdate(doorPos, Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        world.setBlockAndUpdate(doorPos.above(), Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        if (aptNum != null) doorToApt.put(doorPos.immutable(), aptNum);
    }

        private static void spawnLabel(ServerLevel world, BlockPos pos, String text) {
        net.minecraft.world.entity.decoration.ArmorStand tag = EntityType.ARMOR_STAND.create(world);
        if (tag != null) {
            tag.moveTo(pos.getX() + 0.5, pos.getY() - 0.8, pos.getZ() + 0.5, 0, 0);
            tag.setCustomName(Component.literal(text));
            tag.setCustomNameVisible(true);
            tag.setInvisible(true);
            tag.setNoGravity(true);
            tag.setInvulnerable(true);
            world.addFreshEntity(tag);
        }
    }


    private static void buildBox(ServerLevel world, BlockPos pos, int w, int h, int d, BlockState wall, BlockState roof, Direction doorSide, Integer aptNum) {
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                for (int z = 0; z < d; z++) {
                    boolean isWall = (x == 0 || x == w - 1 || z == 0 || z == d - 1);
                    if (y == h - 1) world.setBlockAndUpdate(pos.offset(x, y, z), roof);
                    else if (isWall) {
                        if ((y % 4 == 1 || y % 4 == 2) && (x > 1 && x < w - 2 || z > 1 && z < d - 2))
                            world.setBlockAndUpdate(pos.offset(x, y, z), Blocks.GLASS_PANE.defaultBlockState());
                        else world.setBlockAndUpdate(pos.offset(x, y, z), wall);
                    }
                }
            }
        }
        int dx = (doorSide == Direction.SOUTH || doorSide == Direction.NORTH) ? w / 2 : (doorSide == Direction.EAST ? w - 1 : 0);
        int dz = (doorSide == Direction.EAST || doorSide == Direction.WEST) ? d / 2 : (doorSide == Direction.SOUTH ? d - 1 : 0);
        BlockPos doorPos = pos.offset(dx, 0, dz);
        if (aptNum != null) {
            placeLockedDoor(world, doorPos, doorSide, aptNum);
        } else {
            world.setBlockAndUpdate(doorPos, Blocks.AIR.defaultBlockState());
            world.setBlockAndUpdate(doorPos.above(), Blocks.AIR.defaultBlockState());
        }
        world.setBlockAndUpdate(pos.offset(w / 2, h - 2, d / 2), Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void placeBed(ServerLevel world, BlockPos footPos) {
        world.setBlockAndUpdate(footPos, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
        world.setBlockAndUpdate(footPos.south(), Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
    }

    private static void fillChest(ServerLevel world, BlockPos pos, ItemStack... items) {
        world.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            for (int i = 0; i < items.length && i < chest.getContainerSize(); i++) {
                chest.setItem(i, items[i]);
            }
        }
    }

    private static void spawnHumanNPC(ServerLevel world, BlockPos pos, String name, int shirtColor, boolean isChild, boolean stationary) {
        Zombie npc = EntityType.ZOMBIE.create(world);
        if (npc != null) {
            npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            npc.setCustomName(Component.literal(name));
            npc.setCustomNameVisible(true);
            npc.setBaby(isChild);
            npc.setNoAi(stationary);
            npc.setInvulnerable(true);
            npc.setSilent(true);
            npc.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 999999, 1, false, false));
            npc.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 999999, 255, false, false));

            ItemStack head = new ItemStack(Items.PLAYER_HEAD);
            ItemStack chest = new ItemStack(Items.LEATHER_CHESTPLATE);
            ItemStack legs = new ItemStack(Items.LEATHER_LEGGINGS);
            ((DyeableLeatherItem) chest.getItem()).setColor(chest, shirtColor);
            ((DyeableLeatherItem) legs.getItem()).setColor(legs, 0x1E293B);
            npc.setItemSlot(EquipmentSlot.HEAD, head);
            npc.setItemSlot(EquipmentSlot.CHEST, chest);
            npc.setItemSlot(EquipmentSlot.LEGS, legs);
            world.addFreshEntity(npc);
        }
    }
}
