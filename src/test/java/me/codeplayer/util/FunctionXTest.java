package me.codeplayer.util;

import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FunctionXTest {

	@Test
	public void functions() {
		assertNotNull(new FunctionX());

		Predicate<String> nonNull = FunctionX.nonNull();
		assertFalse(nonNull.test(null));
		assertTrue(nonNull.test("abc"));
		assertSame(FunctionX.nonNull(), FunctionX.nonNull());

		assertEquals("abc", FunctionX.identity().apply("abc"));
		assertSame(FunctionX.identity(), FunctionX.identity());

		List<Integer> list = FunctionX.<String, Integer, List<Integer>>arrayListBuilder(8).apply("key");
		assertNotNull(list);
		assertTrue(list.isEmpty());
		list.add(1);
		assertEquals(1, list.size());

		List<String> defaultList = FunctionX.<String, String, List<String>>arrayListBuilder().apply("key");
		assertNotNull(defaultList);
		assertTrue(defaultList.isEmpty());
		defaultList.add("a");
		assertEquals(1, defaultList.size());
	}

}
