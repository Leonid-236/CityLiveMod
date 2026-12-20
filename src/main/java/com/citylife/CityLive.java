package com.citylive;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

public class CityLive implements ModInitializer {
    public static final ResourceLocation OPEN_PHONE_PACKET = new ResourceLocation("citylive", "open_phone");
    public static final ResourceLocation OPEN_ELEVATOR_PACKET = new ResourceLocation("citylive", "open_elevator");
    public static final ResourceLocation PHONE_ACTION_PACKET = new ResourceLocation("citylive", "phone_action");
    public static final ResourceLocation ELEVATOR_ACTION_PACKET = new ResourceLocation("citylive", "elevator_action");

    private static final Map<UUID, Integer> balance = new HashMap<>();
    private static final Map<UUID, Integer> debt = new HashMap<>();
    private static final Set<String> builtWorlds = new HashSet<>();
    private static BlockPos lastCityOrigin = null;

    @Override
    public void onInitialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            ServerLevel world = player.serverLevel();
            String worldKey = world.dimension().location().toString();

            givePhoneIfMissing(player);

            if (!builtWorlds.contains(worldKey)) {
                builtWorlds.add(worldKey);
                lastCityOrigin = player.blockPosition().offset(6, 0, 6);
                buildCity(world, lastCityOrigin);
                player.sendSystemMessage(Component.literal("§6[Город] §fКвартал построен! Откройте Смартфон."));
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!world.isClientSide && stack.getItem() == Items.COMPASS && stack.getHoverName().getString().contains("Смартфон")) {
                ServerPlayNetworking.send((ServerPlayer) player, OPEN_PHONE_PACKET, PacketByteBufs.create());
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.pass(stack);
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide && hand == InteractionHand.MAIN_HAND && world.getBlockState(hitResult.getBlockPos()).is(Blocks.IRON_BLOCK)) {
                ServerPlayNetworking.send((ServerPlayer) player, OPEN_ELEVATOR_PACKET, PacketByteBufs.create());
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        ServerPlayNetworking.registerGlobalReceiver(PHONE_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> {
                int money = balance.getOrDefault(player.getUUID(), 5000);
                int loan = debt.getOrDefault(player.getUUID(), 0);

                if (action == 1) {
                    player.sendSystemMessage(Component.literal("§a[Банк] §fБаланс: §e" + money + " ₽ §f| Долг: §c" + loan + " ₽"));
                } else if (action == 2) {
                    if (loan > 0) {
                        player.sendSystemMessage(Component.literal("§c[Банк] У вас уже есть ипотека!"));
                    } else {
                        balance.put(player.getUUID(), money + 100000);
                        debt.put(player.getUUID(), 100000);
                        player.sendSystemMessage(Component.literal("§a[Банк] §fИпотека +100 000 ₽ одобрена!"));
                    }
                } else if (action == 3) {
                    if (loan <= 0) {
                        player.sendSystemMessage(Component.literal("§e[Банк] У вас нет долгов!"));
                    } else if (money >= 5000) {
                        int pay = Math.min(5000, loan);
                        balance.put(player.getUUID(), money - pay);
                        debt.put(player.getUUID(), loan - pay);
                        player.sendSystemMessage(Component.literal("§a[Банк] §fПогашено §e" + pay + " ₽§f. Остаток: §c" + (loan - pay)));
                    } else {
                        player.sendSystemMessage(Component.literal("§c[Банк] Нужно минимум 5 000 ₽!"));
                    }
                } else if (action == 4) {
                    balance.put(player.getUUID(), money + 1500);
                    player.sendSystemMessage(Component.literal("§a[Работа] §fСмена выполнена! §e+1 500 ₽"));
                } else if (action == 5 && lastCityOrigin != null) {
                    player.teleportTo(player.serverLevel(), lastCityOrigin.getX() + 12, lastCityOrigin.getY(), lastCityOrigin.getZ() + 12, 0, 0);
                    player.sendSystemMessage(Component.literal("§e[Такси] §fВы в центре города!"));
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ELEVATOR_ACTION_PACKET, (server, player, handler, buf, responseSender) -> {
            int floor = buf.readInt();
            server.execute(() -> {
                double baseY = (lastCityOrigin != null) ? lastCityOrigin.getY() : player.getY();
                double targetY = baseY + (floor == 1 ? 0 : (floor == 2 ? 5 : 9));
                player.teleportTo(player.serverLevel(), player.getX(), targetY, player.getZ(), player.getYRot(), player.getXRot());
                player.sendSystemMessage(Component.literal("§b[Лифт] §fЭтаж: §e" + floor));
            });
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("phone").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayer();
                if (player != null) givePhoneIfMissing(player);
                return 1;
            }));
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getDayTime() % 24000 == 0) {
                for (ServerPlayer player : world.players()) {
                    int loan = debt.getOrDefault(player.getUUID(), 0);
                    if (loan > 0) {
                        int money = balance.getOrDefault(player.getUUID(), 5000);
                        if (money >= 2000) {
                            balance.put(player.getUUID(), money - 2000);
                            debt.put(player.getUUID(), loan - 2000);
                            player.sendSystemMessage(Component.literal("§e[Банк] §fПлатеж -2000 ₽. Остаток: §e" + (loan - 2000)));
                        } else {
                            debt.put(player.getUUID(), loan + 500);
                            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1));
                            player.sendSystemMessage(Component.literal("§4[ПРОСРОЧКА] §cНет денег! Штраф +500 ₽."));
                        }
                    }
                }
            }
        });
    }

    private static void givePhoneIfMissing(ServerPlayer player) {
        ItemStack phone = new ItemStack(Items.COMPASS);
        phone.setHoverName(Component.literal("§bСмартфон §7(ПКМ)"));
        player.getInventory().add(phone);
    }

    private static void buildCity(ServerLevel world, BlockPos origin) {
        for (int x = 0; x < 26; x++) {
            for (int z = 0; z < 26; z++) {
                world.setBlockAndUpdate(origin.offset(x, -1, z), Blocks.STONE_BRICKS.defaultBlockState());
                for (int y = 0; y < 15; y++) world.setBlockAndUpdate(origin.offset(x, y, z), Blocks.AIR.defaultBlockState());
                if (z >= 11 && z <= 14) {
                    world.setBlockAndUpdate(origin.offset(x, -1, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    if (z == 12 && x % 3 == 0) world.setBlockAndUpdate(origin.offset(x, -1, z), Blocks.WHITE_CONCRETE.defaultBlockState());
                }
            }
        }
        buildHouse(world, origin.offset(1, 0, 1), 9, 6, 8, Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState());
        buildHouse(world, origin.offset(13, 0, 1), 10, 7, 8, Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
        buildHouse(world, origin.offset(3, 0, 16), 18, 9, 8, Blocks.BRICKS.defaultBlockState(), Blocks.OAK_SLAB.defaultBlockState());
        for (int x = 4; x < 20; x++) {
            for (int z = 17; z < 23; z++) {
                world.setBlockAndUpdate(origin.offset(x, 4, z), Blocks.OAK_PLANKS.defaultBlockState());
            }
        }
        for (int y = 0; y < 9; y++) {
            world.setBlockAndUpdate(origin.offset(5, y, 18), Blocks.IRON_BLOCK.defaultBlockState());
            world.setBlockAndUpdate(origin.offset(6, y, 18), Blocks.IRON_BLOCK.defaultBlockState());
            world.setBlockAndUpdate(origin.offset(5, y, 19), Blocks.AIR.defaultBlockState());
            world.setBlockAndUpdate(origin.offset(6, y, 19), Blocks.AIR.defaultBlockState());
        }
    }

    private static void buildHouse(ServerLevel world, BlockPos pos, int w, int h, int d, BlockState wall, BlockState roof) {
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                for (int z = 0; z < d; z++) {
                    boolean isWall = (x == 0 || x == w - 1 || z == 0 || z == d - 1);
                    if (y == h - 1) world.setBlockAndUpdate(pos.offset(x, y, z), roof);
                    else if (isWall) {
                        if ((y == 2 || y == 6) && (x > 1 && x < w - 2) && (z == 0 || z == d - 1))
                            world.setBlockAndUpdate(pos.offset(x, y, z), Blocks.GLASS_PANE.defaultBlockState());
                        else world.setBlockAndUpdate(pos.offset(x, y, z), wall);
                    }
                }
            }
        }
        world.setBlockAndUpdate(pos.offset(w / 2, 0, 0), Blocks.AIR.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(w / 2, 1, 0), Blocks.AIR.defaultBlockState());
        world.setBlockAndUpdate(pos.offset(w / 2, h - 2, d / 2), Blocks.GLOWSTONE.defaultBlockState());
    }
}
