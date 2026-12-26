package com.fragmentedchaos.charmofundyingreborn.platform.curios;

import com.fragmentedchaos.charmofundyingreborn.Constants;
import com.fragmentedchaos.charmofundyingreborn.ModTags;
import com.fragmentedchaos.charmofundyingreborn.common.TotemHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

/**
 * 给所有带 {@code c:totems} 标签的物品注册动态 {@link ICurioItem}，让图腾能右键直接装进槽位。
 * Trinkets 不需要这一步，它的槽位与标签都是数据文件。
 */
public final class CuriosTotemRegistration {

    private static final ICurioItem TOTEM_CURIO_ITEM = new TotemCurioItem();
    private static final Set<Item> REGISTERED_CURIO_ITEMS = ConcurrentHashMap.newKeySet();

    private CuriosTotemRegistration() {
    }

    /**
     * 幂等且线程安全。单人游戏里客户端与集成服务端都会触发 TagsUpdatedEvent，两端都需要注册
     * （客户端靠它右键装备）。Curios 端是 synchronized Map 的 put，同一物品写同一实例，重复调用无副作用。
     * 这里只查物品 holder 的标签，不能创建 ItemStack——TagsUpdatedEvent 触发时 DataComponents 还没绑定。
     */
    public static void registerTotemCurios() {
        for (Item item : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.wrapAsHolder(item).is(ModTags.TOTEMS)
                    && REGISTERED_CURIO_ITEMS.add(item)) {
                CuriosApi.registerCurio(item, TOTEM_CURIO_ITEM);
                Constants.LOG.debug("Registered dynamic ICurioItem for totem item {}",
                        BuiltInRegistries.ITEM.getKey(item));
            }
        }
    }

    /**
     * Curios 18 的右键安装逻辑在目标槽已占用时会打开 Transaction 却不关闭，
     * 下一次右键就会抛 IllegalStateException。这里只在目标槽为空时允许右键安装，
     * 绕开那条分支；槽位已占用时走正常的手动换装。
     */
    private static class TotemCurioItem implements ICurioItem {

        @Override
        public boolean hasCurioCapability(ItemStack stack) {
            return TotemHelper.isTotem(stack);
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return TotemHelper.isTotem(stack);
        }

        @Override
        public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
            if (!TotemHelper.isTotem(stack)) {
                return false;
            }
            return CuriosApi.getCuriosInventory(slotContext.entity())
                    .flatMap(inv -> inv.getStacksHandler(slotContext.identifier()))
                    .map(handler -> {
                        var stacks = slotContext.cosmetic()
                                ? handler.getCosmeticStacks()
                                : handler.getStacks();
                        return slotContext.index() < 0 || slotContext.index() >= stacks.getSlots()
                                || stacks.getStackInSlot(slotContext.index()).isEmpty();
                    })
                    .orElse(false);
        }
    }
}
