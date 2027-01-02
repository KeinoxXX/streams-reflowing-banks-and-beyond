package dev.keinox.srfixes;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;

final class FishingTests {
    private FishingTests() {}

    private static BlockPos movingSource(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        BlockPos source = test.absolutePos(new BlockPos(6, 2, 5));
        level.setBlockAndUpdate(source.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(source, Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(source.east(), Fluids.WATER.getFlowing(5, false).createLegacyBlock());
        test.assertTrue(level.getFluidState(source).getFlow(level, source).horizontalDistanceSqr() > 0,
                "The test source needs a horizontal current");
        return source;
    }

    static void retrieve(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        BlockPos source = movingSource(test);
        Vec3 bobber = Vec3.atCenterOf(source);
        FakePlayer angler = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "test-angler"));
        angler.setPos(bobber.add(-4, 0.5, 0));
        ItemStack rod = new ItemStack(Items.FISHING_ROD);
        angler.setItemInHand(InteractionHand.MAIN_HAND, rod);
        FishingHook hook = new FishingHook(angler, level, 0, 0);
        hook.setPos(bobber);
        // Skip the random wait for a bite. Loot rolls, ItemFishedEvent, velocity,
        // item creation and XP still go through Minecraft's actual retrieve method.
        try {
            Field nibble = FishingHook.class.getDeclaredField("nibble");
            nibble.setAccessible(true);
            nibble.setInt(hook, 10);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Could not simulate a fishing bite", ex);
        }
        // Building the test area in normal terrain can leave drops from displaced blocks.
        // Count only entities created during this synchronous retrieve, including any duplicates.
        var existingItems = test.getEntities(EntityType.ITEM);
        var existingXp = test.getEntities(EntityType.EXPERIENCE_ORB);
        test.assertTrue(hook.retrieve(rod) == 1, "Expected a successful catch");
        var items = test.getEntities(EntityType.ITEM).stream().filter(e -> !existingItems.contains(e)).toList();
        var xp = test.getEntities(EntityType.EXPERIENCE_ORB).stream().filter(e -> !existingXp.contains(e)).count();
        test.assertTrue(items.size() == 1, "Expected one fishing drop, found " + items.size());
        test.assertTrue(xp == 1, "Expected one fishing XP orb, found " + xp);
        System.out.println("SRFIXES fishing existing=" + existingItems.size() + " caught=" + items.size() + " xp=" + xp);
        ItemEntity caught = items.getFirst();
        test.assertTrue(caught.getY() == source.getY() + 1.0, "Catch spawned in the current");
        test.assertTrue(Math.abs(caught.getDeltaMovement().x + 0.4) < 1.0e-6,
                "The fishing launch speed changed");
        caught.tick();
        test.assertTrue(caught.getX() < bobber.x && caught.getY() > source.getY() + 1.0,
                "Catch did not fly upstream out of the water");
        test.succeed();
    }

    static void controls(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        BlockPos source = movingSource(test);
        Vec3 start = Vec3.atCenterOf(source);
        Vec3 velocity = new Vec3(-0.4, 0.25, 0);
        ItemEntity item = new ItemEntity(level, start.x, start.y, start.z, new ItemStack(Items.COD));
        item.setDeltaMovement(velocity);
        test.assertTrue(level.addFreshEntity(item), "Could not spawn an ordinary drop");
        test.assertTrue(item.position().equals(start), "Ordinary item drops should not be lifted");

        level.setBlockAndUpdate(source.above(), Blocks.STONE.defaultBlockState());
        FishingCatch.prepareLaunch(item);
        test.assertTrue(item.position().equals(start), "Catch moved into a solid roof");
        level.setBlockAndUpdate(source.above(), Blocks.WATER.defaultBlockState());
        FishingCatch.prepareLaunch(item);
        test.assertTrue(item.position().equals(start), "Deeply submerged item moved");
        level.setBlockAndUpdate(source.above(), Blocks.AIR.defaultBlockState());
        item.setDeltaMovement(velocity.scale(-1));
        FishingCatch.prepareLaunch(item);
        test.assertTrue(item.position().equals(start), "A sinking item was lifted");

        item.setDeltaMovement(velocity);
        FishingCatch.prepareLaunch(item);
        test.assertTrue(item.position().equals(start.add(0, 0.5, 0)), "Expected a surface launch");
        test.assertTrue(item.getDeltaMovement().equals(velocity), "Launch changed the item's velocity");

        level.setBlockAndUpdate(source.east(), Blocks.STONE.defaultBlockState());
        item.setPos(start);
        test.assertTrue(level.getFluidState(source).getFlow(level, source).horizontalDistanceSqr() == 0,
                "Expected still water after removing the outlet");
        FishingCatch.prepareLaunch(item);
        test.assertTrue(item.position().equals(start), "Catch in still water was lifted");
        level.setBlockAndUpdate(source.east(), Blocks.STONE.defaultBlockState());
        for (BlockPos edge : new BlockPos[]{source.west(), source.north(), source.south()}) {
            level.setBlockAndUpdate(edge, Blocks.STONE.defaultBlockState());
        }
        item.setPos(start);
        FishingCatch.prepareLaunch(item);
        test.assertTrue(item.position().equals(start), "Still water should preserve the original launch");
        test.succeed();
    }
}
