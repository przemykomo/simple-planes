package xyz.przemyk.simpleplanes.upgrades.banner;

import xyz.przemyk.simpleplanes.misc.Stacks;
import xyz.przemyk.simpleplanes.client.render.PlaneRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import xyz.przemyk.simpleplanes.misc.MathUtil;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.setup.SimplePlanesUpgrades;
import xyz.przemyk.simpleplanes.upgrades.Upgrade;

public class BannerUpgrade extends Upgrade {

    public ItemStack banner;
    public float rotation, prevRotation;

    public BannerUpgrade(PlaneEntity planeEntity) {
        super(SimplePlanesUpgrades.BANNER.get(), planeEntity);
        banner = Items.BANNER.white().getDefaultInstance();
        prevRotation = planeEntity.yRotO;
        rotation = planeEntity.yRotO;
    }

    @Override
    public void tick() {
        prevRotation = rotation;
        rotation = MathUtil.lerpAngle(0.05f, rotation, planeEntity.yRotO);
    }

    @Override
    public Tag serializeNBT() {
        CompoundTag compoundNBT = new CompoundTag();
        compoundNBT.put("banner", Stacks.save(planeEntity.registryAccess(), banner));
        return compoundNBT;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        final Tag tag = nbt.get("banner");
        if (tag instanceof CompoundTag compoundTag) {
            this.banner = Stacks.load(planeEntity.registryAccess(), compoundTag);
        }
    }

    @Override
    public void render(PlaneRenderState renderState, PoseStack matrixStack, SubmitNodeCollector collector) {
        BannerModel.renderBanner(this, renderState, matrixStack, collector, banner);
    }

    @Override
    public void onApply(ItemStack itemStack) {
        if (itemStack.getItem() instanceof BannerItem) {
            banner = itemStack.copy();
            banner.setCount(1);
            updateClient();
        }
    }

    @Override
    public void writePacket(RegistryFriendlyByteBuf buffer) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, banner);
    }

    @Override
    public void readPacket(RegistryFriendlyByteBuf buffer) {
        banner = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
    }

    @Override
    public ItemStack getItemStack() {
        return banner;
    }
}
