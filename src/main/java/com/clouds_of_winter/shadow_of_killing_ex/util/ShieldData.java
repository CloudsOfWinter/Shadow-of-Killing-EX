package com.clouds_of_winter.shadow_of_killing_ex.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public class ShieldData {
    private static final String KEY_BLOCKING = "ShadowBlocking";
    private static final String KEY_START_TIME = "ShadowStartTime";
    private static final String KEY_PERFECT = "ShadowPerfect";
    private static final String KEY_PARRYING = "ShadowParrying";
    private static final String KEY_BLOCKING_NBT = "ShadowBlockingNbt";
    private static final String KEY_PERFECT_BLOCKED = "ShadowPerfectBlocked";
    private static final String KEY_ITEM_UUID = "ShadowItemUUID";

    private static CompoundTag getOrCreateTag(ItemStack stack) {
        if (stack.isEmpty()) return new CompoundTag();
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            tag = new CompoundTag();
            stack.setTag(tag);
        }
        return tag;
    }

    private static void saveTag(ItemStack stack, CompoundTag tag) {
        if (stack.isEmpty()) return;
        stack.setTag(tag);
    }

    public static String getItemUUID(ItemStack stack) {
        if (stack.isEmpty()) return "";
        CompoundTag tag = getOrCreateTag(stack);
        if (!tag.contains(KEY_ITEM_UUID)) {
            tag.putString(KEY_ITEM_UUID, UUID.randomUUID().toString());
            saveTag(stack, tag);
        }
        return tag.getString(KEY_ITEM_UUID);
    }

    public static boolean isBlocking(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        if (tag == null) return false;
        return tag.getBoolean(KEY_BLOCKING);
    }

    public static void setBlocking(ItemStack stack, boolean blocking) {
        if (stack.isEmpty()) return;
        CompoundTag tag = getOrCreateTag(stack);
        tag.putBoolean(KEY_BLOCKING, blocking);
        saveTag(stack, tag);
    }

    public static long getStartTime(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        CompoundTag tag = stack.getTag();
        if (tag == null) return 0;
        return tag.getLong(KEY_START_TIME);
    }

    public static void setStartTime(ItemStack stack, long time) {
        if (stack.isEmpty()) return;
        CompoundTag tag = getOrCreateTag(stack);
        tag.putLong(KEY_START_TIME, time);
        saveTag(stack, tag);
    }

    public static boolean isPerfect(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        if (tag == null) return false;
        return tag.getBoolean(KEY_PERFECT);
    }

    public static void setPerfect(ItemStack stack, boolean perfect) {
        if (stack.isEmpty()) return;
        CompoundTag tag = getOrCreateTag(stack);
        tag.putBoolean(KEY_PERFECT, perfect);
        saveTag(stack, tag);
    }

    public static void setParrying(ItemStack stack, float value) {
        if (stack.isEmpty()) return;
        CompoundTag tag = getOrCreateTag(stack);
        tag.putFloat(KEY_PARRYING, value);
        tag.putFloat(KEY_BLOCKING_NBT, value);
        saveTag(stack, tag);
    }

    public static float getParrying(ItemStack stack) {
        if (stack.isEmpty()) return 0f;
        CompoundTag tag = stack.getTag();
        if (tag == null) return 0f;
        return tag.getFloat(KEY_PARRYING);
    }

    public static void setPerfectBlocked(ItemStack stack, boolean value) {
        if (stack.isEmpty()) return;
        CompoundTag tag = getOrCreateTag(stack);
        tag.putBoolean(KEY_PERFECT_BLOCKED, value);
        saveTag(stack, tag);
    }

    public static boolean isPerfectBlocked(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        if (tag == null) return false;
        return tag.getBoolean(KEY_PERFECT_BLOCKED);
    }

    public static void clearAllBlockingData(ItemStack stack) {
        if (stack.isEmpty()) return;
        CompoundTag tag = stack.getTag();
        if (tag == null) return;

        tag.remove(KEY_BLOCKING);
        tag.remove(KEY_START_TIME);
        tag.remove(KEY_PERFECT);
        tag.remove(KEY_PARRYING);
        tag.remove(KEY_BLOCKING_NBT);
        tag.remove(KEY_PERFECT_BLOCKED);

        if (tag.isEmpty()) {
            stack.setTag(null);
        } else {
            stack.setTag(tag);
        }
    }

    public static void forceRefresh(ItemStack stack) {
        if (stack.isEmpty()) return;
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            stack.setTag(tag);
        } else {
            stack.setTag(new CompoundTag());
        }
    }
}