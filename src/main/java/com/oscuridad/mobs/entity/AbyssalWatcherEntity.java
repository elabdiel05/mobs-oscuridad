package com.oscuridad.mobs.entity;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

public class AbyssalWatcherEntity extends HostileEntity {
    public AbyssalWatcherEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.moveControl = new FlightMoveControl(this, 20, true);
        this.experiencePoints = 12;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 26.0)
            .add(EntityAttributes.FLYING_SPEED, 0.42)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.3)
            .add(EntityAttributes.ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.FOLLOW_RANGE, 28.0);
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        BirdNavigation nav = new BirdNavigation(this, world);
        nav.setCanOpenDoors(false);
        nav.setCanSwim(true);
        return nav;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new WatcherShootGoal(this));
        this.goalSelector.add(2, new FlyGoal(this, 1.0));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 20.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {}

    static class WatcherShootGoal extends Goal {
        private final AbyssalWatcherEntity watcher;
        private int cooldown = 45;

        WatcherShootGoal(AbyssalWatcherEntity watcher) {
            this.watcher = watcher;
            this.setControls(EnumSet.of(Control.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity t = watcher.getTarget();
            return t != null && t.isAlive() && watcher.canSee(t);
        }

        @Override
        public void tick() {
            LivingEntity target = watcher.getTarget();
            if (target == null) return;
            watcher.getLookControl().lookAt(target, 30.0f, 30.0f);

            double distSq = watcher.squaredDistanceTo(target);
            if (distSq < 36.0) {
                Vec3d away = watcher.getPos().subtract(target.getPos()).normalize().multiply(0.35);
                watcher.addVelocity(away.x, 0.08, away.z);
            }

            if (--cooldown <= 0 && distSq < 400.0) {
                cooldown = 65;
                World world = watcher.getWorld();
                WatcherBeamEntity beam = new WatcherBeamEntity(world, watcher);
                beam.setPosition(watcher.getX(), watcher.getEyeY() - 0.1, watcher.getZ());
                double dx = target.getX() - watcher.getX();
                double dy = target.getBodyY(0.5) - beam.getY();
                double dz = target.getZ() - watcher.getZ();
                beam.setVelocity(dx, dy, dz, 1.15f, 1.0f);
                world.spawnEntity(beam);
                watcher.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.1f, 0.6f);
            }
        }
    }
}
