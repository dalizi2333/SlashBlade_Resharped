package mods.flammpfeil.slashblade.util;

import net.minecraft.core.UUIDUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public class NBTHelper {
    
    public static Vec3 getVector3d(CompoundTag tag, String key) {
        ListTag listnbt = tag.getListOrEmpty(key);
        return new Vec3(listnbt.getDoubleOr(0, 0.0), listnbt.getDoubleOr(1, 0.0), listnbt.getDoubleOr(2, 0.0));
    }
    
    public static void putVector3d(CompoundTag tag, String key, Vec3 value) {
        tag.put(key, newDoubleNBTList(value.x, value.y, value.z));
    }
    
    public static ListTag newDoubleNBTList(Vec3 value) {
        return newDoubleNBTList(value.x, value.y, value.z);
    }
    
    public static ListTag newDoubleNBTList(double... numbers) {
        ListTag listnbt = new ListTag();
        
        for (double dValue : numbers) {
            listnbt.add(DoubleTag.valueOf(dValue));
        }
        
        return listnbt;
    }
    
    public static class NBTCoupler {
        CompoundTag instance;
        @Nullable
        NBTCoupler parent = null;
        
        protected NBTCoupler(CompoundTag tag) {
            this.instance = tag;
        }
        
        @SafeVarargs
        public final <T> NBTCoupler put(String key, T... value) {
            writeNBT(instance, key, value);
            return this;
        }
        
        @SafeVarargs
        public final <T> NBTCoupler get(String key, Consumer<T> dest, T... values) {
            return this.get(key, dest, false, values);
        }
        
        @SafeVarargs
        public final <T> NBTCoupler get(String key, Consumer<T> dest, boolean isNullable, T... values) {
            readNBT(this.instance, key, dest, isNullable, values);
            return this;
        }
        
        public NBTCoupler remove(String key) {
            this.instance.remove(key);
            return this;
        }
        
        public NBTCoupler getChild(String key) {
            CompoundTag tag;
            
            if (this.instance.getCompound(key).isPresent()) {
                tag = this.instance.getCompoundOrEmpty(key);
            } else {
                tag = new CompoundTag();
                this.instance.put(key, tag);
            }
            
            return NBTHelper.getNBTCoupler(tag);
        }
        
        public NBTCoupler getParent() {
            return Objects.requireNonNullElse(parent, this);
        }
        
        public CompoundTag getRawCompound() {
            return this.instance;
        }
        
        public CompoundTag getRawCompound(String key) {
            if (this.instance.getCompound(key).isPresent()) {
                return this.instance.getCompoundOrEmpty(key);
            } else {
                CompoundTag nbt = new CompoundTag();
                this.instance.put(key, nbt);
                return nbt;
            }
        }
        
        public NBTCoupler doRawCompound(String key, Consumer<CompoundTag> action) {
            if (this.instance.getCompound(key).isPresent()) {
                action.accept(this.instance.getCompoundOrEmpty(key));
            }
            
            return this;
        }
    }
    
    public static NBTCoupler getNBTCoupler(CompoundTag tag) {
        return new NBTCoupler(tag);
    }
    
    @SafeVarargs
    public static <T> void writeNBT(CompoundTag dest, String key, T... value) {
        if (value.length != 1 || value[0] == null) {
            return;
        }
        
        @SuppressWarnings("unchecked")
        Class<T> type = (Class<T>) value.getClass().getComponentType();
        
        if (type.equals(Integer.class)) {
            dest.putInt(key, (Integer) value[0]);
        } else if (type.equals(Float.class)) {
            dest.putFloat(key, (Float) value[0]);
        } else if (type.equals(Short.class)) {
            dest.putShort(key, (Short) value[0]);
        } else if (type.equals(Byte.class)) {
            dest.putByte(key, (Byte) value[0]);
        } else if (type.equals(Long.class)) {
            dest.putLong(key, (Long) value[0]);
        } else if (type.equals(Double.class)) {
            dest.putDouble(key, (Double) value[0]);
        } else if (type.equals(Boolean.class)) {
            dest.putBoolean(key, (Boolean) value[0]);
        } else {
            if (type.equals(UUID.class)) {
                dest.store(key, UUIDUtil.CODEC, (UUID) value[0]);
            } else if (type.equals(byte[].class)) {
                dest.putByteArray(key, (byte[]) value[0]);
            } else if (type.equals(int[].class)) {
                dest.putIntArray(key, (int[]) value[0]);
            } else if (type.equals(long[].class)) {
                dest.putLongArray(key, (long[]) value[0]);
            } else if (type.equals(CompoundTag.class)) {
                dest.put(key, (CompoundTag) value[0]);
            } else if (type.equals(String.class)) {
                dest.putString(key, (String) value[0]);
            } else if (type.equals(Vec3.class)) {
                putVector3d(dest, key, (Vec3) value[0]);
            }
        }
    }
    
    @SafeVarargs
    public static <T> void readNBT(CompoundTag src, String key, Consumer<T> dest, T... values) {
        readNBT(src, key, dest, false, values);
    }
    
    @SafeVarargs
    public static <T> void readNBT(CompoundTag src, String key, Consumer<T> dest, boolean isNullable,
                                   T... defaultValue) {
        if (isNullable) {
            dest.accept(castValue(key, src, defaultValue).orElse(null));
        } else {
            castValue(key, src, defaultValue).ifPresent(dest);
        }
    }
    
    @SuppressWarnings("unchecked")
    @SafeVarargs
    public static <T> Optional<T> castValue(String key, CompoundTag src, T... defaultValue) {
        Class<T> type = (Class<T>) defaultValue.getClass().getComponentType();
        
        Optional<?> result;
        if (type == Integer.class) result = src.getInt(key);
        else if (type == Float.class) result = src.getFloat(key);
        else if (type == Short.class) result = src.getShort(key);
        else if (type == Byte.class) result = src.getByte(key);
        else if (type == Long.class) result = src.getLong(key);
        else if (type == Double.class) result = src.getDouble(key);
        else if (type == Boolean.class) result = src.getBoolean(key);
        else if (type == byte[].class) result = src.getByteArray(key);
        else if (type == int[].class) result = src.getIntArray(key);
        else if (type == long[].class) result = src.getLongArray(key);
        else if (type == CompoundTag.class) result = src.getCompound(key);
        else if (type == String.class) result = src.getString(key);
        else if (type == UUID.class) result = src.read(key, UUIDUtil.CODEC);
        else if (type == Vec3.class) result = src.getList(key).filter(list -> list.size() == 3).map(list -> getVector3d(src, key));
        else result = Optional.empty();
        if (result.isEmpty() && defaultValue.length != 0) return Optional.ofNullable(defaultValue[0]);
        return (Optional<T>) result;
    }
}
