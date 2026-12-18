package me.codeplayer.util;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

public class JavaTest {

	@Test
	public void test() {
		/*
		File src = new File("C:\\Users\\pc\\Desktop\\system-logo.png");
		File dest = new File("C:\\Users\\pc\\Desktop\\Eclipse-target-properties.png");
		FileUtil.moveFile(src, dest, true);
		*/
	}

	@Test
	public void mock() {
		try (MockedStatic<StringUtil> mocked = Mockito.mockStatic(StringUtil.class)) {
			mocked.when(() -> StringUtil.isEmpty("hello")).thenReturn(true);

			assertTrue(StringUtil.isEmpty("hello"));
			assertFalse(StringUtil.isEmpty("world"));
		}
	}

	@Test
	public void isASCIIBytes() {
		assertTrue(JavaUtil.isASCII("ABC".getBytes(StandardCharsets.UTF_8)));
		assertTrue(JavaUtil.isASCII("ABC".getBytes(StandardCharsets.UTF_8), 1, 3));
		assertFalse(JavaUtil.isASCII("中国".getBytes(StandardCharsets.UTF_8)));
		assertTrue(JavaUtil.isASCII0(new byte[] { 1, 2 }, 0, 2));
		assertFalse(JavaUtil.isASCII0(new byte[] { (byte) 0x80 }, 0, 1));
		assertTrue(JavaUtil.isASCII0(new byte[] { (byte) 0x80 }, 0, 0));
	}

	@Test
	public void jdk8StringHelpers() {
		byte[] ascii = "ABC".getBytes(StandardCharsets.ISO_8859_1);
		assertEquals("ABC", JavaUtil.asciiStringJDK8(ascii, 0, 3));

		byte[] latin1 = new byte[] { 'A', (byte) 0xE9 };
		assertEquals("Aé", JavaUtil.latin1StringJDK8(latin1, 0, 2));

		assertArrayEquals("Hello".toCharArray(), JavaUtil.getCharArray("Hello"));
		assertNotNull(JavaUtil.trustedLookup(String.class));
	}

}