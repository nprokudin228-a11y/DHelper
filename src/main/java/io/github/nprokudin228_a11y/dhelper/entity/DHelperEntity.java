package io.github.nprokudin228_a11y.dhelper.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.UUID;

public class DHelperEntity extends PathfinderMob {
    private UUID ownerUUID;

    public DHelperEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("DHelper"));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    public void setOwner(Player player) {
        this.ownerUUID = player.getUUID();
    }

    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    private Player getOwner() {
        return ownerUUID == null ? null : this.level().getPlayerByUUID(ownerUUID);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerUUID != null) {
            tag.putUUID("DHelperOwner", ownerUUID);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("DHelperOwner")) {
            ownerUUID = tag.getUUID("DHelperOwner");
        }
    }

    private static class FollowOwnerGoal extends Goal {
        private final DHelperEntity helper;
        private Player owner;

        private FollowOwnerGoal(DHelperEntity helper) {
            this.helper = helper;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            owner = helper.getOwner();
            return owner != null && owner.isAlive() && helper.distanceToSqr(owner) > 9.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return owner != null && owner.isAlive()
                    && helper.distanceToSqr(owner) > 6.25D
                    && helper.distanceToSqr(owner) < 1024.0D;
        }

        @Override
        public void tick() {
            if (owner != null && helper.tickCount % 10 == 0) {
                helper.getNavigation().moveTo(owner, 1.1D);
            }
        }

        @Override
        public void stop() {
            owner = null;
            helper.getNavigation().stop();
        }
    }
}
