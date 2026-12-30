package me.roundaround.itemsigns.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

import java.util.List;
import java.util.function.Consumer;

public class SignItemsAttachment {
  public static final String NBT_KEY = new Identifier("itemsigns", "items").toString();
  public static final Codec<SignItemsAttachment> CODEC =
      RecordCodecBuilder.create((instance) -> instance.group(Codec.list(
          ItemStack.CODEC).fieldOf("items").forGetter((inst) -> inst.items))
      .apply(instance, SignItemsAttachment::new));
  public static final SignItemsAttachment DEFAULT = new SignItemsAttachment();

  private final DefaultedList<ItemStack> items;

  private SignItemsAttachment() {
    this(createEmptyList());
  }

  private SignItemsAttachment(List<ItemStack> items) {
    this.items = copyFromList(items);
  }

  public ItemStack get(int index) {
    return this.items.get(index);
  }

  public boolean hasItem(int index) {
    return !this.get(index).isEmpty();
  }

  public SignItemsAttachment set(int index, ItemStack stack) {
    return this.editAsList((list) -> list.set(index, stack.isEmpty() ? ItemStack.EMPTY : stack.copy()));
  }

  public SignItemsAttachment clear() {
    return DEFAULT;
  }

  public boolean isEmpty() {
    return this.items.isEmpty() || this.items.stream().allMatch(ItemStack::isEmpty);
  }

  public DefaultedList<ItemStack> getAll() {
    return copyFromList(this.items);
  }

  public SignItemsAttachment editAsList(Consumer<DefaultedList<ItemStack>> editor) {
    DefaultedList<ItemStack> list = this.getAll();
    editor.accept(list);
    return new SignItemsAttachment(list);
  }

  public static DefaultedList<ItemStack> createEmptyList() {
    return DefaultedList.ofSize(2, ItemStack.EMPTY);
  }

  private static DefaultedList<ItemStack> copyFromList(List<ItemStack> source) {
    DefaultedList<ItemStack> dest = createEmptyList();
    for (int i = 0; i < Math.min(source.size(), 2); i++) {
      dest.set(i, source.get(i).copy());
    }
    return dest;
  }
}
