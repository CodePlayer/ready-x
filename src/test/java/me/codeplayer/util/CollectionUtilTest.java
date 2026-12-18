package me.codeplayer.util;

import java.util.*;
import java.util.function.Function;

import org.assertj.core.api.WithAssertions;
import org.assertj.core.data.Index;
import org.junit.jupiter.api.Test;

public class CollectionUtilTest implements WithAssertions {

	@Test
	public void ofArrayList() {
		ArrayList<Integer> list = CollectionUtil.asArrayList(1, 2, 3, 4);
		assertThat(list)
				.isInstanceOf(ArrayList.class)
				.hasSize(4)
				.contains(3, Index.atIndex(2));
	}

	@Test
	public void checkPairs() {
		assertThatThrownBy(() -> CollectionUtil.checkPairs("A", "B", "C")).isInstanceOf(IllegalArgumentException.class);

		assertThatCode(() -> CollectionUtil.checkPairs("A", "B", "C", "D")).doesNotThrowAnyException();
	}

	@Test
	public void ofHashMap() {
		HashMap<Object, Object> map = CollectionUtil.asHashMap("name", "Tom", "age", 18);
		assertThat(map)
				.isInstanceOf(HashMap.class)
				.hasSize(2)
				.containsEntry("name", "Tom")
				.containsEntry("age", 18);
	}

	@Test
	public void mapValues() {
		HashMap<Object, Object> map = CollectionUtil.asHashMap("name", "Tom", "age", 18, "color", "Yellow");
		Object[] array = CollectionUtil.mapValues(map, Object.class, "name", "age", "haha");
		assertThat(array)
				.hasSize(3)
				.contains("Tom", Index.atIndex(0))
				.contains(null, Index.atIndex(2));
	}

	@Test
	public void findFirst() {
		ArrayList<Integer> ids = CollectionUtil.asArrayList(2, 1, 3, 4);
		Integer first = CollectionUtil.findFirst(ids, i -> i > 3);
		assertThat(first).isEqualTo(4);

		assertThat(CollectionUtil.getAny(ids)).isEqualTo(2);

		assertThat(CollectionUtil.findFirst(ids, null)).isEqualTo(2);
		assertThat(CollectionUtil.findFirst(CollectionUtil.asHashSet(1), null)).isEqualTo(1);
		assertThat(CollectionUtil.findFirst(Collections.<Integer>emptyList(), null)).isNull();
	}

	@Test
	public void ofHashSet() {
		HashSet<Integer> set = CollectionUtil.asHashSet(1, 2, 3, 4, 3, 5);
		assertThat(set).hasSize(5)
				.contains(1, 2, 3, 4, 5);
	}

	@Test
	public void toMap_Varargs_InitialCapacityBasedOnPairCount() {
		int[] capacity = new int[1];
		Map<String, Integer> map = CollectionUtil.toMap(cap -> {
			capacity[0] = cap;
			return new HashMap<>(cap);
		}, "key1", 1, "key2", 2);
		assertThat(map).containsEntry("key1", 1).containsEntry("key2", 2);
		assertThat(capacity[0]).isEqualTo(CollectionUtil.mapInitialCapacity(2));
	}

	@Test
	public void toCollection_AllowNullTrue_InitialCapacityBasedOnInputSize() {
		List<String> items = Arrays.asList("a", null, "b");
		int[] capacity = new int[1];
		ArrayList<String> result = CollectionUtil.toCollection(items, Function.identity(), true, size -> {
			capacity[0] = size;
			return new ArrayList<>(size);
		});
		assertThat(result).containsExactly("a", null, "b");
		assertThat(capacity[0]).isEqualTo(items.size());
	}

	@Test
	public void toCollection_AllowNullFalse_InitialCapacityUsesDefault() {
		List<String> items = Arrays.asList("a", null, "b");
		int[] capacity = new int[1];
		ArrayList<String> result = CollectionUtil.toCollection(items, Function.identity(), false, size -> {
			capacity[0] = size;
			return new ArrayList<>(size);
		});
		assertThat(result).containsExactly("a", "b");
		assertThat(capacity[0]).isEqualTo(10);
	}

}