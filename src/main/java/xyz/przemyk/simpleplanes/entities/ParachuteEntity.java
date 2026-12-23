package xyz.przemyk.simpleplanes.entities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.damagesource.DamageSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import xyz.przemyk.simpleplanes.container.InventoryHandler;
import xyz.przemyk.simpleplanes.setup.SimplePlanesEntities;
import xyz.przemyk.simpleplanes.setup.SimplePlanesItems;

public class ParachuteEntity extends Entity {

    public static final EntityDataAccessor<Boolean> HAS_STORAGE_CRATE = SynchedEntityData.defineId(ParachuteEntity.class, EntityDataSerializers.BOOLEAN);
    public static final double MOTION_DECAY = 0.9;

    private InventoryHandler itemStackHandler;

    public ParachuteEntity(Level level) {
        super(SimplePlanesEntities.PARACHUTE.get(), level);
    }

    public ParachuteEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public ParachuteEntity(Level level, InventoryHandler itemStackHandler) {
        super(SimplePlanesEntities.PARACHUTE.get(), level);
        entityData.set(HAS_STORAGE_CRATE, true);
        this.itemStackHandler = itemStackHandler;
    }

    public boolean hasStorageCrate() {
        return entityData.get(HAS_STORAGE_CRATE);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        if (getFirstPassenger() instanceof LivingEntity entity) {
            return entity;
        }

        return null;
    }

    @Override
    public void tick() {
        Entity passenger = getControllingPassenger();
        // Can't use onGround since it detects plane collisions too.
        if ((passenger == null && !hasStorageCrate()) || !level().getBlockState(new BlockPos((int) getX(), (int) getY() - 1, (int) getZ())).canBeReplaced()) {
            kill((ServerLevel) level());
            spawnAtLocation((ServerLevel) level(), SimplePlanesItems.PARACHUTE_ITEM.get());
            if (hasStorageCrate() && !level().isClientSide()) {
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(getBlockX(), getBlockY(), getBlockZ());
                for (int i = 0; i < 50; i++) {
                    BlockState blockState = level().getBlockState(mutableBlockPos);
                    if (blockState.canBeReplaced()) {
                        level().setBlock(mutableBlockPos, Blocks.BARREL.defaultBlockState(), 3);
                        if (level().getBlockEntity(mutableBlockPos) instanceof BarrelBlockEntity barrelBlockEntity) {
                            for (int s = 0; s < 27; s++) {
                                ItemStack itemStack;
                                try {
                                 itemStack = itemStackHandler.getStackInSlot(s);
                                } catch (Exception e) {
                                    itemStack = ItemStack.EMPTY;
                                }
                                if (!itemStack.isEmpty()) {
                                    barrelBlockEntity.setItem(s, itemStack);
                                }
                            }
                        }
                        return;
                    }
                    mutableBlockPos.move(Direction.UP);
                }

                for (int i = 0; i < itemStackHandler.getSlots(); i++) {
                    ItemStack itemStack = itemStackHandler.getStackInSlot(i);
                    if (!itemStack.isEmpty()) {
                        spawnAtLocation((ServerLevel) level(), itemStack);
                    }
                }
            }
        } else {
            super.tick();
            fallDistance = 0;

            float moveStrafing = 0;
            float moveForward = 0;
            if (passenger instanceof LivingEntity livingEntity) {
                float angle = (float) (livingEntity.getYRot() * Math.PI / 180.0f);
                float sin = Mth.sin(angle);
                float cos = Mth.cos(angle);
                moveStrafing = (cos * livingEntity.xxa - sin * livingEntity.zza) / 50;
                moveForward = (sin * livingEntity.xxa + cos * livingEntity.zza) / 50;
            }

            Vec3 motion = getDeltaMovement();
            setDeltaMovement(motion.x * MOTION_DECAY + moveStrafing, Math.max(-0.1, motion.y - 0.005), motion.z * MOTION_DECAY + moveForward);

            move(MoverType.SELF, getDeltaMovement());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder pBuilder) {
        pBuilder.define(HAS_STORAGE_CRATE, false);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        CompoundTag compoundTag = input.read(MapCodec.assumeMapUnsafe(CompoundTag.CODEC)).orElseGet(CompoundTag::new);
        entityData.set(HAS_STORAGE_CRATE, compoundTag.getBooleanOr("has_storage_crate", false));
        if (hasStorageCrate()) {
            itemStackHandler = new InventoryHandler();
            itemStackHandler.deserializeNBT(level().registryAccess(), compoundTag.getCompoundOrEmpty("items"));
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putBoolean("has_storage_crate", hasStorageCrate());
        if (hasStorageCrate()) {
            compoundTag.put("items", itemStackHandler.serializeNBT(level().registryAccess()));
        }
        output.store(MapCodec.assumeMapUnsafe(CompoundTag.CODEC), compoundTag);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
}
