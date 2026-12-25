package com.venice.waifucraft.entity;

import com.venice.waifucraft.WaifuState;
import com.venice.waifucraft.WaifuVariant;
import com.venice.waifucraft.network.ModNetwork;
import com.venice.waifucraft.network.S2COpenDialogue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class WaifuEntity extends PathfinderMob implements GeoEntity {

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(WaifuEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_TALKING =
            SynchedEntityData.defineId(WaifuEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final WaifuVariant variant;
    private UUID talkingTo;

    public WaifuEntity(EntityType<? extends WaifuEntity> type, Level level, WaifuVariant variant) {
        super(type, level);
        this.variant = variant;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public WaifuVariant getVariant() { return variant; }

    public WaifuState getState() { return WaifuState.values()[this.entityData.get(DATA_STATE)]; }

    public void setState(WaifuState state) { this.entityData.set(DATA_STATE, state.ordinal()); }

    public boolean isTalking() { return this.entityData.get(DATA_TALKING); }

    public void setTalking(boolean value) { this.entityData.set(DATA_TALKING, value); }

    public void setTalkingTo(Player player) { this.talkingTo = player == null ? null : player.getUUID(); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, WaifuState.DRESSED.ordinal());
        this.entityData.define(DATA_TALKING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("WaifuState", this.getState().ordinal());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setState(WaifuState.values()[tag.getInt("WaifuState")]);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !this.isTalking();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            this.setTalking(true);
            this.setTalkingTo(player);
            this.getNavigation().stop();
            ModNetwork.sendTo(serverPlayer, new S2COpenDialogue(this.getId()));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void aiStep() {
        if (this.isTalking()) {
            this.xxa = 0.0F;
            this.yya = 0.0F;
            this.zza = 0.0F;
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.getNavigation().stop();
            if (this.talkingTo != null && this.level().getPlayerByUUID(this.talkingTo) instanceof Player p) {
                this.getLookControl().setLookAt(p, 30.0F, 30.0F);
                double dx = p.getX() - this.getX();
                double dz = p.getZ() - this.getZ();
                float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
                this.setYRot(yaw);
                this.yHeadRot = yaw;
                this.yBodyRot = yaw;
            }
        }
        super.aiStep();
    }

    @Override
    public void registerControllers(AnimationController<WaifuEntity>... ignored) { }

    @Override
    public void registerControllers(software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4, state -> {
            if (this.isTalking()) return state.setAndContinue(IDLE);
            return state.isMoving() ? state.setAndContinue(WALK) : state.setAndContinue(IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
