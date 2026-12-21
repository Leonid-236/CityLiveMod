package com.citylive;

import com.mojang.math.Transformation;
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
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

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
    public static final Item GUN_LICENSE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item PISTOL = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CIGARETTE = new Item(new FabricItemSettings().stacksTo(20));
    public static final Item VAPE = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item MUSIC_PLAYER = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item DISC_NAUTILUS = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item DISC_CITY = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item PAINT_ALBUM = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item ESCOOTER = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CAR_KEY_LADA = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item CAR_KEY_GELIK = new Item(new FabricItemSettings().stacksTo(1));
    public static final Item FUEL_CANISTER = new Item(new FabricItemSettings().stacksTo(16));
    public static final Item OZON_BOX = new Item(new FabricItemSettings().stacksTo(16));

    public static final Item COFFEE = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(4).saturationMod(0.5f).alwaysEat()
                    .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), 1.0f).build()));
    public static final Item CAVIAR_RED = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(10).saturationMod(1.2f).build()));
    public static final Item CAVIAR_BLACK = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(14).saturationMod(1.5f).build()));
    public static final Item KINDER = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(6).saturationMod(0.8f).alwaysEat().build()));
    public static final Item SHAWARMA = new Item(new FabricItemSettings().food(
            new FoodProperties.Builder().nutrition(12).saturationMod(1.2f)
                    .effect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0f).build()));

    public static final Block ATM_BLOCK = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(7));
    public static final Block ELEVATOR_PANEL = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(5));
    public static final Block TRAFFIC_LIGHT = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(10));
    public static final Block JKH_SWITCH = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(6));
    public static final Block EXTINGUISHER = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK));
    public static final Block VENDING_MACHINE = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(8));
    public static final Block COFFEE_MACHINE = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK));
    public static final Block INTERCOM = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK));
    public static final Block GAS_PUMP = new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).luminance(8));

    public static final Block SIGN_PYATEROCHKA = new Block(FabricBlockSettings.copyOf(Blocks.RED_CONCRETE).luminance(12));
    public static final Block SIGN_BANK = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_POLICE = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));
    public static final Block SIGN_AUTO = new Block(FabricBlockSettings.copyOf(Blocks.BLACK_CONCRETE).luminance(12));
    public static final Block SIGN_FOOD = new Block(FabricBlockSettings.copyOf(Blocks.ORANGE_CONCRETE).luminance(12));
    public static final Block SIGN_SCHOOL = new Block(FabricBlockSettings.copyOf(Blocks.GREEN_CONCRETE).luminance(12));
    public static final Block SIGN_HOSPITAL = new Block(FabricBlockSettings.copyOf(Blocks.WHITE_CONCRETE).luminance(12));
    public static final Block SIGN_GUNSHOP = new Block(FabricBlockSettings.copyOf(Blocks.BLACK_CONCRETE).luminance(12));
    public static final Block SIGN_OZON = new Block(FabricBlockSettings.copyOf(Blocks.BLUE_CONCRETE).luminance(12));

    public static final CreativeModeTab CITY_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(SMARTPHONE))
            .title(Component.literal("Город и Жизнь 5.0"))
            .displayItems((context, entries) -> {
                entries.accept(SMARTPHONE); entries.accept(BANK_CARD); entries.accept(CASH_5000);
                entries.accept(HOUSE_KEYS); entries.accept(GUN_LICENSE); entries.accept(PISTOL);
                entries.accept(CIGARETTE); entries.accept(VAPE); entries.accept(COFFEE);
                entries.accept(CAVIAR_RED); entries.accept(CAVIAR_BLACK); entries.accept(KINDER);
                entries.accept(MUSIC_PLAYER); entries.accept(DISC_NAUTILUS); entries.accept(DISC_CITY);
                entries.accept(PAINT_ALBUM); entries.accept(ESCOOTER); entries.accept(SHAWARMA);
                entries.accept(CAR_KEY_LADA); entries.accept(CAR_KEY_GELIK); entries.accept(FUEL_CANISTER);
                entries.accept(OZON_BOX); entries.accept(ATM_BLOCK); entries.accept(ELEVATOR_PANEL);
                entries.accept(TRAFFIC_LIGHT); entries.accept(JKH_SWITCH); entries.accept(EXTINGUISHER);
                entries.accept(VENDING_MACHINE); entries.accept(COFFEE_MACHINE); entries.accept(INTERCOM);
                entries.accept(GAS_PUMP); entries.accept(SIGN_PYATEROCHKA); entries.accept(SIGN_BANK);
                entries.accept(SIGN_POLICE); entries.accept(SIGN_AUTO); entries.accept(SIGN_FOOD);
                entries.accept(SIGN_SCHOOL); entries.accept(SIGN_HOSPITAL); entries.accept(SIGN_GUNSHOP);
                entries.accept(SIGN_OZON);
            }).build();

    private static final Map<UUID, Integer> balance = new HashMap<>();
    private static final Map<UUID, Integer> debt = new HashMap<>();
    private static final Map<UUID, Integer> dailyPayment = new HashMap<>();
    private static final Map<UUID, Integer> overdueDays = new HashMap<>();
    private static final Map<UUID, Integer> jailTicks = new HashMap<>();
    private static final Map<UUID, Integer> wantedLevel = new HashMap<>();
    private static final Map<UUID, Integer> fatigue = new HashMap<>();
    private static final Map<UUID, Integer> addiction = new HashMap<>();
    private static final Map<UUID, Float> carFuel = new HashMap<>();
    private static final Map<UUID, Integer> elevatorTargetY = new HashMap<>();
    private static final Map<UUID, List<ItemStack>> ozonOrders = new HashMap<>();
    private static final Map<BlockPos, Integer> doorToApt = new HashMap<>();
    private static final List<Integer> availableApts = new ArrayList<>();
    private static final Set<String> builtWorlds = new HashSet<>();
    private static boolean cityPowerOn = true;
    private static String presidentName = "Иван Петров";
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
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "gun_license"), GUN_LICENSE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "pistol"), PISTOL);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "cigarette"), CIGARETTE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "vape"), VAPE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "coffee"), COFFEE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "caviar_red"), CAVIAR_RED);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "caviar_black"), CAVIAR_BLACK);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "kinder"), KINDER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "music_player"), MUSIC_PLAYER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "disc_nautilus"), DISC_NAUTILUS);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "disc_city"), DISC_CITY);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "paint_album"), PAINT_ALBUM);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "escooter"), ESCOOTER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "shawarma"), SHAWARMA);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_lada"), CAR_KEY_LADA);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "car_key_gelik"), CAR_KEY_GELIK);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "fuel_canister"), FUEL_CANISTER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("citylive", "ozon_box"), OZON_BOX);

        registerBlockWithItem("atm", ATM_BLOCK);
        registerBlockWithItem("elevator_panel", ELEVATOR_PANEL);
        registerBlockWithItem("traffic_light", TRAFFIC_LIGHT);
        registerBlockWithItem("jkh_switch", JKH_SWITCH);
        registerBlockWithItem("extinguisher", EXTINGUISHER);
        registerBlockWithItem("vending_machine", VENDING_MACHINE);
        registerBlockWithItem("coffee_machine", COFFEE_MACHINE);
        registerBlockWithItem("intercom", INTERCOM);
        registerBlockWithItem("gas_pump", GAS_PUMP);
        registerBlockWithItem("sign_pyaterochka", SIGN_PYATEROCHKA);
        registerBlockWithItem("sign_bank", SIGN_BANK);
        registerBlockWithItem("sign_police", SIGN_POLICE);
        registerBlockWithItem("sign_auto", SIGN_AUTO);
        registerBlockWithItem("sign_food", SIGN_FOOD);
        registerBlockWithItem("sign_school", SIGN_SCHOOL);
        registerBlockWithItem("sign_hospital", SIGN_HOSPITAL);
        registerBlockWithItem("sign_gunshop", SIGN_GUNSHOP);
        registerBlockWithItem("sign_ozon", SIGN_OZON);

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
                player.sendSystemMessage(Component.literal("§6[Мегаполис 5.0] §fПостроен огромный город с рекой, мостом, школой, детсадом, ратушей, МФЦ, больницей, заводом, свалкой, гопниками, снежным курортом и домами с квартирами!"));
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
                if (stack.is(SMARTPHONE)) {
                    openScreenFor((ServerPlayer) player, 0);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(BANK_CARD)) {
                    openScreenFor((ServerPlayer) player, 1);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(PAINT_ALBUM)) {
                    openScreenFor((ServerPlayer) player, 3);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CASH_5000)) {
                    stack.shrink(1);
                    int money = balance.getOrDefault(player.getUUID(), 5000) + 5000;
                    balance.put(player.getUUID(), money);
                    player.sendSystemMessage(Component.literal("§a[Банк] §fЗачислено 5 000 ₽. Баланс: §e" + money + " ₽"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(PISTOL)) {
                    Snowball bullet = new Snowball(world, player);
                    bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, 0.5F);
                    world.addFreshEntity(bullet);
                    world.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.0f, 1.8f);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CIGARETTE) || stack.is(VAPE)) {
                    if (stack.is(CIGARETTE)) stack.shrink(1);
                    int add = addiction.getOrDefault(player.getUUID(), 0) + 15;
                    addiction.put(player.getUUID(), add);
                    player.addEffect(new MobEffectInstance(MobEffects.WITHER, 400, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
                    ((ServerLevel) world).sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.5, player.getZ(), 12, 0.2, 0.2, 0.2, 0.01);
                    player.sendSystemMessage(Component.literal("§c[Здоровье] §fКурение вредит здоровью! Урон 20 сек. Зависимость: §e" + add + "% §7(Лечится в Больнице)"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(COFFEE)) {
                    fatigue.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§6[Кофе] §fВы выпили горячий кофе! Усталость снята до 0%."));
                    return InteractionResultHolder.pass(stack);
                } else if (stack.is(KINDER)) {
                    stack.shrink(1);
                    Item[] toys = {Items.TOTEM_OF_UNDYING, Items.DIAMOND, Items.EMERALD, Items.GOLDEN_APPLE};
                    Item toy = toys[rng.nextInt(toys.length)];
                    player.getInventory().add(new ItemStack(toy));
                    player.sendSystemMessage(Component.literal("§6[Киндер-сюрприз] §fВнутри попалась игрушка: §e" + toy.getDescription().getString() + "!"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(MUSIC_PLAYER)) {
                    boolean hasNaut = player.getInventory().contains(new ItemStack(DISC_NAUTILUS));
                    boolean hasCity = player.getInventory().contains(new ItemStack(DISC_CITY));
                    if (hasNaut) {
                        world.playSound(null, player.blockPosition(), SoundEvents.MUSIC_DISC_CAT, SoundSource.RECORDS, 1.0f, 1.0f);
                        player.sendSystemMessage(Component.literal("§b[Плеер] §fИграет пластинка Наутилус Помпилиус — «Небо и трава / Зверь»!"));
                    } else if (hasCity) {
                        world.playSound(null, player.blockPosition(), SoundEvents.MUSIC_DISC_PIGSTEP, SoundSource.RECORDS, 1.0f, 1.0f);
                        player.sendSystemMessage(Component.literal("§e[Плеер] §fИграет гимн нашего Мегаполиса!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§7[Плеер] §fВставьте пластинку (купите в Музыкальном магазине или на OZON)!"));
                    }
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(CAR_KEY_LADA) || stack.is(CAR_KEY_GELIK) || stack.is(ESCOOTER)) {
                    int type = stack.is(CAR_KEY_GELIK) ? 2 : (stack.is(CAR_KEY_LADA) ? 1 : 0);
                    spawn3DVehicle((ServerLevel) world, (ServerPlayer) player, type);
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(FUEL_CANISTER)) {
                    stack.shrink(1);
                    carFuel.put(player.getUUID(), 100.0f);
                    player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% из канистры!"));
                    return InteractionResultHolder.success(stack);
                } else if (stack.is(OZON_BOX)) {
                    stack.shrink(1);
                    player.getInventory().add(new ItemStack(CASH_5000, 1));
                    player.sendSystemMessage(Component.literal("§9[OZON] §fВы распаковали посылку!"));
                    return InteractionResultHolder.success(stack);
                }
            }
            return InteractionResultHolder.pass(stack);
        });


        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND && entity instanceof Zombie) {
                String name = entity.getName().getString();
                int money = balance.getOrDefault(player.getUUID(), 5000);
                boolean isNfc = player.getMainHandItem().is(SMARTPHONE);

                if (name.contains("Курьер")) {
                    player.getInventory().add(new ItemStack(SHAWARMA, 2));
                    player.getInventory().add(new ItemStack(COFFEE, 2));
                    player.sendSystemMessage(Component.literal("§a[Доставка] §fВаш заказ привезён прямо к двери! Приятного аппетита!"));
                    entity.discard();
                    return InteractionResult.SUCCESS;
                } else if (name.contains("OZON")) {
                    List<ItemStack> orders = ozonOrders.get(player.getUUID());
                    if (orders != null && !orders.isEmpty()) {
                        for (ItemStack item : orders) player.getInventory().add(item);
                        orders.clear();
                        player.sendSystemMessage(Component.literal("§9[ПВЗ OZON] §fВы забрали все свои заказы! Спасибо за покупку!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§9[ПВЗ OZON] §fУ вас пока нет заказов. Оформите их в приложении OZON на смартфоне!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("МФЦ")) {
                    if (money >= 10000) {
                        balance.put(player.getUUID(), money - 10000);
                        player.getInventory().add(new ItemStack(GUN_LICENSE));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§9[МФЦ Госуслуги] §fВыдана официальная §eЛицензия на оружие §fза 10 000 ₽!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[МФЦ] §fГоспошлина за лицензию — 10 000 ₽."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Оружейник")) {
                    openScreenFor((ServerPlayer) player, 2);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Ларёк")) {
                    int cashCount = player.getInventory().countItem(CASH_5000);
                    if (cashCount >= 1) {
                        player.getInventory().clearOrCountMatchingItems(st -> st.is(CASH_5000), 1, player.inventoryMenu.getCraftSlots());
                        player.getInventory().add(new ItemStack(CIGARETTE, 10));
                        player.getInventory().add(new ItemStack(VAPE, 1));
                        player.sendSystemMessage(Component.literal("§6[Ларёк 24/7] §fПродано за наличные (5 000 ₽): пачка сигарет и вейп!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Ларёк] §fОплата только наличными (нужна купюра 5 000 ₽)!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Врач")) {
                    int add = addiction.getOrDefault(player.getUUID(), 0);
                    if (money >= 2000) {
                        balance.put(player.getUUID(), money - 2000);
                        addiction.put(player.getUUID(), 0);
                        player.removeAllEffects();
                        player.setHealth(player.getMaxHealth());
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§a[Больница] §fВы полностью вылечены! Зависимость (" + add + "%) снята за 2 000 ₽."));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Врач] §fЛечение стоит 2 000 ₽."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Президент") || name.contains("Ратуша")) {
                    player.sendSystemMessage(Component.literal("§e[Ратуша] §fДействующий Президент: §6" + presidentName + "§f. Выборы проходят каждые 5 дней, перепись — каждые 6 дней!"));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Завод")) {
                    balance.put(player.getUUID(), money + 3500);
                    fatigue.put(player.getUUID(), Math.min(100, fatigue.getOrDefault(player.getUUID(), 0) + 25));
                    player.sendSystemMessage(Component.literal("§6[Завод] §fСмена отработана! Зарплата: §a+3 500 ₽§f. Усталость +25%."));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Меломан")) {
                    if (money >= 4000) {
                        balance.put(player.getUUID(), money - 4000);
                        player.getInventory().add(new ItemStack(MUSIC_PLAYER));
                        player.getInventory().add(new ItemStack(DISC_NAUTILUS));
                        player.getInventory().add(new ItemStack(DISC_CITY));
                        player.sendSystemMessage(Component.literal("§d[МузМаг] §fКуплены Плеер и пластинки «Наутилус» и «Мегаполис» за 4 000 ₽!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Меломан] §fКомплект стоит 4 000 ₽."));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Бомж")) {
                    player.sendSystemMessage(Component.literal("§8[Бомж Михалыч со Свалки] §fЭх, браток, подкинь мелочи на шаурму, а я тебе секрет скажу..."));
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Банкир")) {
                    openScreenFor((ServerPlayer) player, 0);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Автодилер")) {
                    FriendlyByteBuf out = PacketByteBufs.create();
                    out.writeInt(money);
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_AUTOSALON_PACKET, out);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Крупье")) {
                    FriendlyByteBuf out = PacketByteBufs.create();
                    out.writeInt(money);
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_CASINO_PACKET, out);
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Шаурмист")) {
                    if (money >= 250) {
                        balance.put(player.getUUID(), money - 250);
                        player.getInventory().add(new ItemStack(SHAWARMA, 2));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§6[Шаурма] §fДержи 2 шаурмы за 250 ₽!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Галя")) {
                    ServerPlayNetworking.send((ServerPlayer) player, OPEN_MINIGAME_PACKET, PacketByteBufs.create());
                    return InteractionResult.SUCCESS;
                } else if (name.contains("Баба") || name.contains("Дед") || name.contains("Житель") || name.contains("Вовочка")) {
                    String[] phrases = {
                        "§fА ты слышал, в ЖКХ опять свет вырубили?!",
                        "§fГоворят, за рекой есть снежный курорт с санками!",
                        "§fОсторожнее возле свалки, там дерзкие гопники ходят!",
                        "§fВзял квартиру по ипотеке — дали именной ключ с номером!"
                    };
                    player.sendSystemMessage(Component.literal("§e[" + name.replace(" §7(ПКМ)", "") + "] " + phrases[rng.nextInt(phrases.length)]));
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
                int money = balance.getOrDefault(player.getUUID(), 5000);

                if (state.is(JKH_SWITCH)) {
                    cityPowerOn = !cityPowerOn;
                    world.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1.0f, 1.0f);
                    player.sendSystemMessage(Component.literal(cityPowerOn ? "§a[ЖКХ] §fЭлектричество в городе ВКЛЮЧЕНО!" : "§c[ЖКХ] §fЭлектричество в городе ОТКЛЮЧЕНО!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(VENDING_MACHINE)) {
                    if (money >= 800) {
                        balance.put(player.getUUID(), money - 800);
                        player.getInventory().add(new ItemStack(KINDER));
                        player.getInventory().add(new ItemStack(CAVIAR_RED));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§b[Вендинг] §fКуплены Киндер-сюрприз и баночка Красной икры за 800 ₽!"));
                    } else player.sendSystemMessage(Component.literal("§c[Вендинг] §fНужно 800 ₽!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(COFFEE_MACHINE)) {
                    if (money >= 200) {
                        balance.put(player.getUUID(), money - 200);
                        player.getInventory().add(new ItemStack(COFFEE));
                        payNfcSound((ServerLevel) world, (ServerPlayer) player, isNfc);
                        player.sendSystemMessage(Component.literal("§6[Кофемашина] §fСвежий эспрессо готов! (-200 ₽)"));
                    } else player.sendSystemMessage(Component.literal("§c[Кофемашина] §fНужно 200 ₽!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(INTERCOM)) {
                    world.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1.0f, 1.5f);
                    player.sendSystemMessage(Component.literal("§e[Домофон] §fДзынь-дзынь! Вызов отправлен в квартиры подъезда."));
                    return InteractionResult.SUCCESS;
                } else if (state.is(EXTINGUISHER)) {
                    player.clearFire();
                    ((ServerLevel) world).sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 25, 0.5, 0.5, 0.5, 0.05);
                    player.sendSystemMessage(Component.literal("§c[Огнетушитель] §fПшик! Возгорание потушено!"));
                    return InteractionResult.SUCCESS;
                } else if (state.is(ELEVATOR_PANEL)) {
                    if (!cityPowerOn) {
                        player.sendSystemMessage(Component.literal("§c[Лифт] §fВ городе отключено электричество! Сходите в ЖКХ и включите рубильник."));
                    } else {
                        ServerPlayNetworking.send((ServerPlayer) player, OPEN_ELEVATOR_PACKET, PacketByteBufs.create());
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(ATM_BLOCK)) {
                    if (!cityPowerOn) player.sendSystemMessage(Component.literal("§c[Банкомат] §fНет электричества! Обратитесь в ЖКХ."));
                    else openScreenFor((ServerPlayer) player, 1);
                    return InteractionResult.SUCCESS;
                } else if (state.is(GAS_PUMP)) {
                    if (money >= 300) {
                        balance.put(player.getUUID(), money - 300);
                        carFuel.put(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§a[АЗС] §fБак заправлен на 100% (-300 ₽)!"));
                    }
                    return InteractionResult.SUCCESS;
                } else if (state.is(Blocks.IRON_DOOR)) {
                    BlockPos bottomPos = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                    Integer aptNum = doorToApt.get(bottomPos);
                    if (aptNum == null || hasMatchingAptKey(player, aptNum)) {
                        BlockState bottomState = world.getBlockState(bottomPos);
                        boolean isOpen = bottomState.getValue(DoorBlock.OPEN);
                        world.setBlockAndUpdate(bottomPos, bottomState.setValue(DoorBlock.OPEN, !isOpen));
                        player.sendSystemMessage(Component.literal(isOpen ? "§7[Замок] Дверь закрыта." : "§a[Замок] Дверь открыта ключом" + (aptNum != null ? " от кв. №" + aptNum : "") + "!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Замок] §fЭта дверь в §eквартиру №" + aptNum + "§f! Нужен ключ именно от неё."));
                    }
                    return InteractionResult.SUCCESS;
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
                    if (honk) player.serverLevel().playSound(null, car.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0f, 0.7f);
                    String vName = car.getName().getString();
                    boolean isScooter = vName.contains("Самокат");
                    boolean isGelik = vName.contains("G63");
                    float fuel = carFuel.getOrDefault(player.getUUID(), 100.0f);
                    if (!isScooter && fuel <= 0.1f) {
                        player.displayClientMessage(Component.literal("§c[БЕНЗОБАК ПУСТ] §fЗаправьтесь на АЗС!"), true);
                        return;
                    }
                    double maxSpeed = isGelik ? 0.95 : (isScooter ? 0.55 : 0.72);
                    float yaw = car.getYRot() - strafe * 5.5f;
                    car.setYRot(yaw);
                    player.setYRot(yaw);
                    float rad = yaw * Mth.DEG_TO_RAD;
                    car.setDeltaMovement(-Mth.sin(rad) * fwd * maxSpeed, car.onGround() ? 0.02 : car.getDeltaMovement().y - 0.04, Mth.cos(rad) * fwd * maxSpeed);
                    car.hurtMarked = true;
                    if (!isScooter && fwd != 0) {
                        float nf = Math.max(0f, fuel - 0.05f);
                        carFuel.put(player.getUUID(), nf);
                        player.displayClientMessage(Component.literal("§bСкорость: §f" + Math.round(Math.abs(fwd) * (isGelik ? 160 : 110)) + " км/ч §7| §eБак: §f" + Math.round(nf) + "%"), true);
                    }
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(MINIGAME_REWARD_PACKET, (server, player, handler, buf, responseSender) -> {
            int delta = buf.readInt();
            server.execute(() -> {
                int money = Math.max(0, balance.getOrDefault(player.getUUID(), 5000) + delta);
                balance.put(player.getUUID(), money);
                player.sendSystemMessage(Component.literal(delta >= 0 ? "§a[CityBank] §fЗачислено: §e+" + delta + " ₽" : "§c[Казино] §fСписано: §c" + delta + " ₽"));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(PHONE_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);

                if (action == 41) {
                    if (money >= 600) {
                        balance.put(player.getUUID(), money - 600);
                        BlockPos door = player.blockPosition().offset(2, 0, 2);
                        spawnHumanNPC(player.serverLevel(), door, "§aКурьер Доставки §7(ПКМ - Забрать еду)", 0x16A34A, false, true);
                        player.sendSystemMessage(Component.literal("§a[Доставка] §fКурьер уже ждёт у вашей двери! Нажмите по нему ПКМ (-600 ₽)."));
                    } else player.sendSystemMessage(Component.literal("§c[Доставка] §fНужно 600 ₽!"));
                } else if (action == 42) {
                    player.setHealth(player.getMaxHealth());
                    fatigue.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§c[112 Скорая] §fБригада врачей оказала вам помощь на месте!"));
                } else if (action >= 51 && action <= 54) {
                    int price = action == 51 ? 15000 : (action == 52 ? 3000 : (action == 53 ? 1000 : 5000));
                    if (money >= price) {
                        balance.put(player.getUUID(), money - price);
                        List<ItemStack> list = ozonOrders.computeIfAbsent(player.getUUID(), k -> new ArrayList<>());
                        if (action == 51) list.add(new ItemStack(ESCOOTER));
                        else if (action == 52) { list.add(new ItemStack(CAVIAR_RED)); list.add(new ItemStack(CAVIAR_BLACK)); }
                        else if (action == 53) { list.add(new ItemStack(KINDER)); list.add(new ItemStack(COFFEE)); }
                        else { list.add(new ItemStack(MUSIC_PLAYER)); list.add(new ItemStack(DISC_NAUTILUS)); }
                        player.sendSystemMessage(Component.literal("§9[OZON] §fЗаказ оформлен (-" + price + " ₽)! Заберите его в пункте выдачи OZON."));
                    } else player.sendSystemMessage(Component.literal("§c[OZON] §fНе хватает денег! Нужно " + price + " ₽."));
                } else if (action == 71) {
                    if (!player.getInventory().contains(new ItemStack(GUN_LICENSE))) {
                        player.sendSystemMessage(Component.literal("§c[Оружейник] §fБез Лицензии из МФЦ оружие не продаём!"));
                    } else if (money >= 25000) {
                        balance.put(player.getUUID(), money - 25000);
                        player.getInventory().add(new ItemStack(PISTOL));
                        player.sendSystemMessage(Component.literal("§a[Арсенал] §fВы купили Травмат ПМ за 25 000 ₽!"));
                    } else player.sendSystemMessage(Component.literal("§c[Арсенал] §fНужно 25 000 ₽."));
                } else if (action == 61 && player.isCreative()) {
                    cityPowerOn = !cityPowerOn;
                    player.sendSystemMessage(Component.literal("§4[ЧИТ-ПУЛЬТ] §fСвет в городе: " + (cityPowerOn ? "ВКЛ" : "ВЫКЛ")));
                } else if (action == 62 && player.isCreative()) {
                    String[] cands = {"Алексей Волков", "Мария Соколова", "Дмитрий Орлов"};
                    presidentName = cands[rng.nextInt(cands.length)];
                    player.sendSystemMessage(Component.literal("§6[ВЫБОРЫ] §fНовым Президентом выбран: §e" + presidentName + "!"));
                } else if (action == 63 && player.isCreative()) {
                    balance.put(player.getUUID(), money + 100000);
                    player.sendSystemMessage(Component.literal("§a[ЧИТ-ПУЛЬТ] §f+100 000 ₽ зачислено!"));
                } else if (action == 64 && player.isCreative()) {
                    wantedLevel.put(player.getUUID(), 0);
                    fatigue.put(player.getUUID(), 0);
                    player.sendSystemMessage(Component.literal("§b[ЧИТ-ПУЛЬТ] §fРозыск и усталость сброшены!"));
                }
                else if (action == 31 || action == 32) {
                    int price = (action == 31) ? 35000 : 150000;
                    if (money >= price) {
                        balance.put(player.getUUID(), money - price);
                        player.getInventory().add(new ItemStack(action == 31 ? CAR_KEY_LADA : CAR_KEY_GELIK));
                        carFuel.put(player.getUUID(), 100.0f);
                        player.sendSystemMessage(Component.literal("§a[Автосалон] §fМашина куплена! Нажмите ПКМ ключами на дороге."));
                    }
                } else if (action >= 21 && action <= 24) {
                    if (loan > 0) player.sendSystemMessage(Component.literal("§c[Банк] §fСначала погасите текущую ипотеку!"));
                    else {
                        int sum = action == 21 ? 40000 : (action == 22 ? 120000 : (action == 23 ? 250000 : 500000));
                        int pay = action == 21 ? 1500 : (action == 22 ? 3000 : (action == 23 ? 6000 : 10000));
                        balance.put(player.getUUID(), money + sum);
                        debt.put(player.getUUID(), sum);
                        dailyPayment.put(player.getUUID(), pay);
                        int apt = giveAptKey(player);
                        player.sendSystemMessage(Component.literal("§a[Банк] §fИпотека на §e" + sum + " ₽ §fодобрена! Выдан ключ от §eквартиры №" + apt + "§f."));
                    }
                } else if (action == 3 && loan > 0 && money >= 5000) {
                    int pay = Math.min(5000, loan);
                    balance.put(player.getUUID(), money - pay);
                    debt.put(player.getUUID(), loan - pay);
                    player.sendSystemMessage(Component.literal("§a[Банк] §fВнесено §e" + pay + " ₽§f."));
                } else if (action == 4 && money >= 5000) {
                    balance.put(player.getUUID(), money - 5000);
                    player.getInventory().add(new ItemStack(CASH_5000));
                } else if (action == 5 && lastCityOrigin != null) {
                    player.teleportTo(player.serverLevel(), lastCityOrigin.getX() + 35, lastCityOrigin.getY(), lastCityOrigin.getZ() + 27, 0, 0);
                    player.sendSystemMessage(Component.literal("§e[Такси] §fВы прибыли в центр города!"));
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int floor = buf.readInt();
            server.execute(() -> {
                int baseY = (lastCityOrigin != null) ? lastCityOrigin.getY() : player.getBlockY();
                elevatorTargetY.put(player.getUUID(), baseY + (floor - 1) * 4);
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
            long time = world.getDayTime();
            if (time % 6000 == 0) {
                for (ServerPlayer p : world.players()) {
                    int f = Math.min(100, fatigue.getOrDefault(p.getUUID(), 0) + 10);
                    fatigue.put(p.getUUID(), f);
                    if (f >= 80) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 0));
                        p.sendSystemMessage(Component.literal("§6[Усталость " + f + "%] §fВы сильно устали! Выпейте кофе или поспите."));
                    }
                }
            }
            if (time % 24000 == 0) {
                long day = time / 24000;
                if (day > 0 && day % 5 == 0) {
                    String[] cands = {"Алексей Волков", "Мария Соколова", "Дмитрий Орлов"};
                    presidentName = cands[rng.nextInt(cands.length)];
                    for (ServerPlayer p : world.players()) p.sendSystemMessage(Component.literal("§6[РАТУША — ВЫБОРЫ] §fНа 5-й день выбран новый Президент: §e" + presidentName + "!"));
                }
                if (day > 0 && day % 6 == 0) {
                    for (ServerPlayer p : world.players()) p.sendSystemMessage(Component.literal("§b[РАТУША — ПЕРЕПИСЬ] §fПроведена перепись населения города! Выплата гражданам: §a+2 000 ₽§f."));
                    for (ServerPlayer p : world.players()) balance.put(p.getUUID(), balance.getOrDefault(p.getUUID(), 5000) + 2000);
                }
                if (rng.nextInt(3) == 0 && cityPowerOn) {
                    cityPowerOn = false;
                    for (ServerPlayer p : world.players()) p.sendSystemMessage(Component.literal("§4[ОБЪЯВЛЕНИЕ ЖКХ] §cВ городе отключено электричество! Включите рубильник в здании ЖКХ."));
                }
            }

            for (ServerPlayer player : world.players()) {
                if (elevatorTargetY.containsKey(player.getUUID())) {
                    int targetY = elevatorTargetY.get(player.getUUID());
                    double curY = player.getY();
                    double diff = targetY - curY;
                    if (Math.abs(diff) <= 0.35) {
                        player.teleportTo(world, player.getX(), targetY, player.getZ(), player.getYRot(), player.getXRot());
                        elevatorTargetY.remove(player.getUUID());
                    } else {
                        player.teleportTo(world, player.getX(), curY + Math.signum(diff) * 0.25, player.getZ(), player.getYRot(), player.getXRot());
                    }
                }
            }
        });
    }
       private static void spawn3DVehicle(ServerLevel world, ServerPlayer player, int type) {
        Boat car = EntityType.BOAT.create(world);
        if (car != null) {
            Vec3 look = player.getLookAngle();
            double cx = player.getX() + look.x * 2.5;
            double cy = player.getY() + 0.5;
            double cz = player.getZ() + look.z * 2.5;
            car.moveTo(cx, cy, cz, player.getYRot(), 0);
            String title = type == 2 ? "§0§lMercedes G63 AMG" : (type == 1 ? "§c§lЛада Приора" : "§b§lЭлектросамокат 3D");
            car.setCustomName(Component.literal(title));
            car.setCustomNameVisible(true);
            car.setMaxUpStep(1.1f);
            world.addFreshEntity(car);

            BlockState bodyState = type == 2 ? Blocks.BLACK_CONCRETE.defaultBlockState() : (type == 1 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.LIME_CONCRETE.defaultBlockState());
            net.minecraft.world.entity.item.FallingBlockEntity body = net.minecraft.world.entity.item.FallingBlockEntity.fall(world, BlockPos.containing(cx, cy + 2, cz), bodyState);
            body.time = -999999;
            body.setNoGravity(true);
            body.dropItem = false;
            body.startRiding(car, true);

            player.startRiding(car, true);
            carFuel.putIfAbsent(player.getUUID(), 100.0f);
            player.sendSystemMessage(Component.literal("§e[Транспорт] §f" + title + " готов! Езда: §aW/A/S/D§f, Сигнал: §bПробел§f."));
        }
    }

            Display.BlockDisplay body = EntityType.BLOCK_DISPLAY.create(world);
            if (body != null) {
                body.moveTo(cx, cy, cz, player.getYRot(), 0);
                body.setBlockState(type == 2 ? Blocks.BLACK_CONCRETE.defaultBlockState() : (type == 1 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.LIME_CONCRETE.defaultBlockState()));
                Vector3f scale = type == 0 ? new Vector3f(0.4f, 0.2f, 1.2f) : new Vector3f(1.5f, 0.6f, 2.4f);
                body.setTransformation(new Transformation(new Vector3f(-scale.x / 2, 0.1f, -scale.z / 2), null, scale, null));
                world.addFreshEntity(body);
                body.startRiding(car, true);
            }
            player.startRiding(car, true);
            carFuel.putIfAbsent(player.getUUID(), 100.0f);
            player.sendSystemMessage(Component.literal("§e[Транспорт] §f" + title + " готов! Езда: §aW/A/S/D§f, Сигнал: §bПробел§f."));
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

    private static void payNfcSound(ServerLevel world, ServerPlayer player, boolean isNfc) {
        if (isNfc) {
            world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0f, 1.8f);
            player.displayClientMessage(Component.literal("§b[NFC] §aОплата смартфоном!"), true);
        }
    }

    private static void openScreenFor(ServerPlayer player, int screenType) {
        FriendlyByteBuf out = PacketByteBufs.create();
        out.writeInt(balance.getOrDefault(player.getUUID(), 5000));
        out.writeInt(debt.getOrDefault(player.getUUID(), 0));
        out.writeInt(wantedLevel.getOrDefault(player.getUUID(), 0));
        out.writeInt(fatigue.getOrDefault(player.getUUID(), 0));
        out.writeBoolean(player.isCreative());
        out.writeInt(screenType);
        ServerPlayNetworking.send(player, OPEN_PHONE_PACKET, out);
    }

    private static void giveStarterKit(ServerPlayer player) {
        player.getInventory().add(new ItemStack(SMARTPHONE));
        player.getInventory().add(new ItemStack(BANK_CARD));
        player.getInventory().add(new ItemStack(CASH_5000, 2));
        player.getInventory().add(new ItemStack(PAINT_ALBUM));
    }

    private static void buildMegapolisAndVillage(ServerLevel world, BlockPos o) {
        doorToApt.clear();
        availableApts.clear();

        for (int x = 0; x < 160; x++) {
            for (int z = 0; z < 160; z++) {
                boolean isRiver = (x >= 110 && x <= 118);
                boolean isBridge = isRiver && (z >= 24 && z <= 30);
                boolean isSnowResort = (x >= 122);
                BlockState ground = isSnowResort ? Blocks.SNOW_BLOCK.defaultBlockState() : (isRiver && !isBridge ? Blocks.WATER.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
                world.setBlockAndUpdate(o.offset(x, -1, z), ground);
                for (int y = 0; y < 38; y++) world.setBlockAndUpdate(o.offset(x, y, z), Blocks.AIR.defaultBlockState());

                boolean roadX = (z >= 24 && z <= 30) || (z >= 62 && z <= 68) || (z >= 96 && z <= 101);
                boolean roadZ = ((x >= 32 && x <= 38) || (x >= 76 && x <= 82)) && z < 102;
                if ((roadX || roadZ) && (!isRiver || isBridge)) {
                    world.setBlockAndUpdate(o.offset(x, -1, z), isBridge ? Blocks.OAK_PLANKS.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState());
                }
            }
        }
        world.setBlockAndUpdate(o.offset(31, 0, 23), TRAFFIC_LIGHT.defaultBlockState());
        world.setBlockAndUpdate(o.offset(39, 0, 31), TRAFFIC_LIGHT.defaultBlockState());
        for (int y = 0; y < 4; y++) world.setBlockAndUpdate(o.offset(55, y, 27), Blocks.GOLD_BLOCK.defaultBlockState());

        buildBox(world, o.offset(4, 0, 6), 12, 8, 12, Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 7; x <= 12; x++) world.setBlockAndUpdate(o.offset(x, 6, 18), SIGN_BANK.defaultBlockState());
        world.setBlockAndUpdate(o.offset(5, 0, 18), ATM_BLOCK.defaultBlockState());
        spawnHumanNPC(world, o.offset(10, 0, 9), "§eБанкир §7(ПКМ)", 0x1E3A8A, false, true);

        buildBox(world, o.offset(18, 0, 6), 12, 7, 12, Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 20; x <= 27; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_PYATEROCHKA.defaultBlockState());
        spawnHumanNPC(world, o.offset(24, 0, 10), "§aКассир Галя §7(ПКМ)", 0xDC2626, false, true);

        buildBox(world, o.offset(42, 0, 6), 14, 7, 12, Blocks.BLUE_TERRACOTTA.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 46; x <= 51; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_POLICE.defaultBlockState());
        spawnHumanNPC(world, o.offset(50, 0, 10), "§9Участковый §7(ПКМ)", 0x1D4ED8, false, true);

        buildBox(world, o.offset(59, 0, 6), 15, 7, 12, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 63; x <= 69; x++) world.setBlockAndUpdate(o.offset(x, 5, 18), SIGN_AUTO.defaultBlockState());
        spawnHumanNPC(world, o.offset(66, 0, 11), "§eАвтодилер §7(ПКМ)", 0xFACC15, false, true);

        world.setBlockAndUpdate(o.offset(89, 0, 15), GAS_PUMP.defaultBlockState());
        spawnHumanNPC(world, o.offset(91, 0, 13), "§aЗаправщик АЗС §7(ПКМ)", 0x16A34A, false, true);
        // Школа, Больница, Ратуша, МФЦ, ЖКХ
        buildBox(world, o.offset(4, 0, 34), 12, 7, 10, Blocks.LIME_TERRACOTTA.defaultBlockState(), Blocks.GREEN_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        for (int x = 7; x <= 12; x++) world.setBlockAndUpdate(o.offset(x, 5, 33), SIGN_SCHOOL.defaultBlockState());
        spawnHumanNPC(world, o.offset(9, 0, 38), "§aУчительница §7(ПКМ)", 0x15803D, false, true);

        buildBox(world, o.offset(18, 0, 34), 12, 7, 10, Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        for (int x = 21; x <= 26; x++) world.setBlockAndUpdate(o.offset(x, 5, 33), SIGN_HOSPITAL.defaultBlockState());
        spawnHumanNPC(world, o.offset(24, 0, 38), "§cГлавврач Больницы §7(ПКМ - Лечение)", 0xDC2626, false, true);

        buildBox(world, o.offset(42, 0, 34), 14, 8, 12, Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.NORTH, null);
        spawnHumanNPC(world, o.offset(48, 0, 39), "§6Ратуша / Президент §7(ПКМ)", 0x1E3A8A, false, true);

        buildBox(world, o.offset(58, 0, 34), 14, 7, 12, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        spawnHumanNPC(world, o.offset(64, 0, 38), "§bСотрудник МФЦ §7(ПКМ - Лицензия 10 000₽)", 0x0284C7, false, true);

        // ЖКХ с рубильником, Оружейный магазин, ПВЗ OZON, МузМаг, Ларёк, Казино
        buildBox(world, o.offset(85, 0, 34), 10, 6, 10, Blocks.GRAY_CONCRETE.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Direction.NORTH, null);
        world.setBlockAndUpdate(o.offset(89, 1, 38), JKH_SWITCH.defaultBlockState());
        spawnHumanNPC(world, o.offset(88, 0, 37), "§eЭлектрик ЖКХ §7(Рубильник на стене)", 0xCA8A04, false, true);

        buildBox(world, o.offset(4, 0, 48), 11, 6, 10, Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 7; x <= 11; x++) world.setBlockAndUpdate(o.offset(x, 4, 58), SIGN_GUNSHOP.defaultBlockState());
        spawnHumanNPC(world, o.offset(9, 0, 52), "§cОружейник §7(ПКМ - Арсенал)", 0x18181B, false, true);

        buildBox(world, o.offset(18, 0, 48), 11, 6, 10, Blocks.BLUE_CONCRETE.defaultBlockState(), Blocks.MAGENTA_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        for (int x = 21; x <= 25; x++) world.setBlockAndUpdate(o.offset(x, 4, 58), SIGN_OZON.defaultBlockState());
        spawnHumanNPC(world, o.offset(23, 0, 52), "§9ПВЗ OZON §7(ПКМ - Забрать заказ)", 0x1D4ED8, false, true);

        buildBox(world, o.offset(42, 0, 48), 11, 6, 10, Blocks.PURPLE_CONCRETE.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Direction.SOUTH, null);
        spawnHumanNPC(world, o.offset(47, 0, 52), "§6Крупье 1xБлок §7(ПКМ - Казино)", 0x7E22CE, false, true);

        buildBox(world, o.offset(56, 0, 48), 10, 6, 10, Blocks.CYAN_CONCRETE.defaultBlockState(), Blocks.PINK_CONCRETE.defaultBlockState(), Direction.SOUTH, null);
        spawnHumanNPC(world, o.offset(60, 0, 52), "§dМеломан §7(ПКМ - Плеер и Наутилус)", 0xDB2777, false, true);

        // Ларёк с сигаретами/вейпами + Вендинг + Кофемашина
        world.setBlockAndUpdate(o.offset(70, 0, 55), VENDING_MACHINE.defaultBlockState());
        world.setBlockAndUpdate(o.offset(72, 0, 55), COFFEE_MACHINE.defaultBlockState());
        spawnHumanNPC(world, o.offset(74, 0, 55), "§6Ларёк 24/7 §7(ПКМ - Сигареты/Вейп за нал)", 0xD97706, false, true);

        // Завод, Свалка с бомжами, Гопники и Снежный курорт за рекой
        buildBox(world, o.offset(86, 0, 106), 18, 8, 14, Blocks.BRICKS.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), Direction.NORTH, null);
        spawnHumanNPC(world, o.offset(94, 0, 112), "§6Мастер Завода §7(ПКМ - Работать +3500₽)", 0xEA580C, false, true);

        for (int x = 4; x <= 20; x++) for (int z = 110; z <= 125; z++) world.setBlockAndUpdate(o.offset(x, -1, z), Blocks.COARSE_DIRT.defaultBlockState());
        spawnHumanNPC(world, o.offset(10, 0, 115), "§8Бомж Михалыч со Свалки §7(ПКМ)", 0x3F3F46, false, false);

        for (int i = 0; i < 3; i++) {
            Vindicator gopnik = EntityType.VINDICATOR.create(world);
            if (gopnik != null) {
                gopnik.moveTo(o.getX() + 14 + i * 3, o.getY(), o.getZ() + 118, 0, 0);
                gopnik.setCustomName(Component.literal("§4§lДерзкий Гопник §c[ОПАСНО]"));
                gopnik.setCustomNameVisible(true);
                world.addFreshEntity(gopnik);
            }
        }

        // Снежный курорт за мостом (x=125..155)
        for (int y = 0; y < 5; y++) for (int z = 10; z <= 20; z++) world.setBlockAndUpdate(o.offset(135 + y, y, z), Blocks.SNOW_BLOCK.defaultBlockState());
        spawnHumanNPC(world, o.offset(132, 0, 15), "§bИнструктор Курорта §7(Снежная горка)", 0x0284C7, false, true);
        // Большие жилые дома с квартирами №101..№382, домофонами и огнетушителями
        buildBigApartmentHouse(world, o.offset(4, 0, 72), 2, 100, Blocks.COBBLESTONE.defaultBlockState(), false);
        buildBigApartmentHouse(world, o.offset(34, 0, 72), 8, 200, Blocks.BRICKS.defaultBlockState(), true);
        buildBigApartmentHouse(world, o.offset(64, 0, 72), 8, 300, Blocks.WHITE_CONCRETE.defaultBlockState(), true);

        // Рандомные жители, Бабки, Деды и Дети на улицах
        String[] randomNames = {"Артём", "Максим", "Анна", "Вика", "Дмитрий", "Ольга"};
        int[] shirtColors = {0x2563EB, 0xDC2626, 0x16A34A, 0xD97706, 0x9333EA, 0x0891B2};
        for (int i = 0; i < 6; i++) {
            spawnHumanNPC(world, o.offset(10 + i * 14, 0, 22), "§fЖитель " + randomNames[i] + " §7(ПКМ)", shirtColors[i], false, false);
        }
        spawnHumanNPC(world, o.offset(16, 0, 60), "§dБаба Люда §7(ПКМ)", 0xA855F7, false, false);
        spawnHumanNPC(world, o.offset(45, 0, 60), "§7Дед Петрович §7(ПКМ)", 0x64748B, false, false);
        spawnHumanNPC(world, o.offset(70, 0, 60), "§bВовочка §7(ПКМ)", 0x38BDF8, true, false);
    }

    private static void buildBigApartmentHouse(ServerLevel world, BlockPos pos, int floors, int baseNum, BlockState wall, boolean hasLift) {
        int w = 23, d = 14, h = floors * 4 + 1;
        buildBox(world, pos, w, h, d, wall, Blocks.STONE_BRICK_SLAB.defaultBlockState(), Direction.NORTH, null);
        world.setBlockAndUpdate(pos.offset(w / 2 - 1, 1, -1), INTERCOM.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(w / 2 + 1, 0, 1), EXTINGUISHER.defaultBlockState());

        for (int f = 0; f < floors; f++) {
            int fy = f * 4;
            if (f > 0) {
                for (int x = 1; x < w - 1; x++) for (int z = 1; z < d - 1; z++) world.setBlockAndUpdate(pos.offset(x, fy - 1, z), Blocks.BIRCH_PLANKS.defaultBlockState());
            }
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

            placeLockedDoor(world, pos.offset(9, fy, 4), Direction.EAST, aptLeft);
            placeLockedDoor(world, pos.offset(13, fy, 4), Direction.WEST, aptRight);
            spawnLabel(world, pos.offset(9, fy + 2, 4), "§e§lКв. №" + aptLeft);
            spawnLabel(world, pos.offset(13, fy + 2, 4), "§e§lКв. №" + aptRight);

            // Мебель и интерьер в обеих квартирах
            world.setBlockAndUpdate(pos.offset(2, fy, 2), Blocks.BOOKSHELF.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(4, fy, 4), Blocks.ACACIA_STAIRS.defaultBlockState());
            world.setBlockAndUpdate(pos.offset(5, fy + 2, 6), Blocks.LANTERN.defaultBlockState());
            placeBed(world, pos.offset(2, fy, 9));
            fillChest(world, pos.offset(7, fy, 11), new ItemStack(Items.IRON_INGOT, 3), new ItemStack(CASH_5000, 1));

            world.setBlockAndUpdate(pos.offset(20, fy, 2), Blocks.BOOKSHELF.defaultBlockState());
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
        ArmorStand tag = EntityType.ARMOR_STAND.create(world);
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
        if (aptNum != null) placeLockedDoor(world, doorPos, doorSide, aptNum);
        else {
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
            for (int i = 0; i < items.length && i < chest.getContainerSize(); i++) chest.setItem(i, items[i]);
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
