package com.darkmedieval;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DarkMedieval implements ModInitializer {
    public static final String MOD_ID = "darkmedieval";

    public static final Item GREATSWORD = register("greatsword", new Item(new Item.Settings().maxCount(1)));
    public static final Item WAR_AXE = register("war_axe", new Item(new Item.Settings().maxCount(1)));
    public static final Item WARHAMMER = register("warhammer", new Item(new Item.Settings().maxCount(1)));
    public static final Item SPEAR = register("spear", new Item(new Item.Settings().maxCount(1)));
    public static final Item DAGGER = register("dagger", new Item(new Item.Settings().maxCount(1)));
    public static final Item KNIGHT_SWORD = register("knight_sword", new Item(new Item.Settings().maxCount(1)));

    public static final Item MUTANT_SUMMONER = register("mutant_summoner", new SummonItem(EntityType.ZOMBIE, "Mutant Brute", 2.0));
    public static final Item DARK_KNIGHT_SUMMONER = register("dark_knight_summoner", new SummonItem(EntityType.ZOMBIE, "Dark Knight", 1.0));
    public static final Item BONE_WARRIOR_SUMMONER = register("bone_warrior_summoner", new SummonItem(EntityType.SKELETON, "Bone Warrior", 1.0));

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), item);
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(GREATSWORD); entries.add(WAR_AXE); entries.add(WARHAMMER);
            entries.add(SPEAR); entries.add(DAGGER); entries.add(KNIGHT_SWORD);
            entries.add(MUTANT_SUMMONER); entries.add(DARK_KNIGHT_SUMMONER); entries.add(BONE_WARRIOR_SUMMONER);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, target, hitResult) -> {
            if (!world.isClient && hand == net.minecraft.util.Hand.MAIN_HAND) {
                Item held = player.getStackInHand(hand).getItem();
                float bonus = bonusDamage(held);
                if (bonus > 0) target.damage(world.getDamageSources().playerAttack(player), bonus);
            }
            return ActionResult.PASS;
        });
    }

    private float bonusDamage(Item item) {
        if (item == GREATSWORD) return 8.0f;
        if (item == WAR_AXE) return 7.0f;
        if (item == WARHAMMER) return 9.0f;
        if (item == SPEAR) return 5.0f;
        if (item == DAGGER) return 3.0f;
        if (item == KNIGHT_SWORD) return 6.0f;
        return 0;
    }

    private static class SummonItem extends Item {
        private final EntityType<? extends MobEntity> type;
        private final String displayName;
        private final double scale;

        SummonItem(EntityType<? extends MobEntity> type, String displayName, double scale) {
            super(new Item.Settings().maxCount(16));
            this.type = type;
            this.displayName = displayName;
            this.scale = scale;
        }

        @Override
        public ActionResult useOnBlock(net.minecraft.item.ItemUsageContext context) {
            World world = context.getWorld();
            if (world.isClient) return ActionResult.SUCCESS;
            BlockPos pos = context.getBlockPos().offset(context.getSide());
            MobEntity mob = type.create(world);
            if (mob == null) return ActionResult.FAIL;
            mob.refreshPositionAndAngles(pos, world.getRandom().nextFloat() * 360.0f, 0);
            mob.setCustomName(Text.literal(displayName));
            mob.setCustomNameVisible(true);
            if (mob instanceof ZombieEntity zombie) {
                zombie.setCanBreakDoors(true);
                if (scale > 1.0) zombie.setBaby(false);
            }
            world.spawnEntity(mob);
            if (!context.getPlayer().getAbilities().creativeMode) context.getStack().decrement(1);
            return ActionResult.CONSUME;
        }
    }
}
