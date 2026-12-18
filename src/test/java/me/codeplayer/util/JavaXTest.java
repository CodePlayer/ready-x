package me.codeplayer.util;

import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.*;

import static org.junit.jupiter.api.Assertions.*;

public class JavaXTest {

	@Test
	void parseJavaVersion() {
		assertEquals(8, JavaX.parseJavaVersion("1.8.0_472"));
		assertEquals(9, JavaX.parseJavaVersion("9"));
		assertEquals(21, JavaX.parseJavaVersion("21"));
		assertEquals(8, JavaX.parseJavaVersion("1.8"));
		assertEquals(11, JavaX.parseJavaVersion("11"));
		assertEquals(21, JavaX.parseJavaVersion("21"));

		assertEquals(JavaX.javaVersion, JavaX.parseJavaVersion(System.getProperty("java.version")));
	}

	@Test
	@EnabledOnJre(JRE.JAVA_8)
	public void javaVersion8() throws IllegalAccessException {
		assertEquals(8, JavaX.javaVersion);
		assertFalse(JavaX.isJava9OrHigher);
		assertFalse(JavaX.supportLatin1());

		final String str = "Hello";
		final char[] chars = JavaX.getCharArray(str);
		assertSame(chars, FieldUtils.getDeclaredField(String.class, "value", true).get(str));
		assertNull(JavaX.initErrorLast);

		assertEquals(str, JavaX.asciiStringJDK8(str.getBytes(StandardCharsets.ISO_8859_1), 0, chars.length));
		assertEquals(str, JavaX.latin1StringJDK8(str.getBytes(StandardCharsets.ISO_8859_1), 0, chars.length));
		assertFalse(JavaHelper.newFeature());
	}

	static void java9OrHigher(int majorVersion) {
		assertEquals(majorVersion, JavaX.javaVersion);
		assertTrue(JavaX.isJava9OrHigher);
		assertTrue(JavaX.supportLatin1());

		final String str = "Hello";
		Assert.isTrue(JavaX.STRING_CODER.applyAsInt(str) == JavaX.LATIN1);
		final byte[] chars = JavaX.STRING_VALUE.apply(str);
		try {
			assertSame(chars, FieldUtils.getDeclaredField(String.class, "value", true).get(str));
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
		assertNull(JavaX.initErrorLast);
		Assert.isTrue(JavaX.STRING_CODER.applyAsInt("中文") == JavaX.UTF16);
		// assertTrue(JavaHelper.newFeature());
	}

	@Test
	@EnabledOnJre(JRE.JAVA_11)
	public void javaVersion11() {
		java9OrHigher(11);
	}

	@Test
	@EnabledOnJre(JRE.JAVA_17)
	public void javaVersion17() {
		java9OrHigher(17);
	}

	@Test
	@EnabledOnJre(JRE.JAVA_21)
	public void javaVersion21() {
		java9OrHigher(21);
	}

	@Test
	@EnabledOnJre(JRE.JAVA_24)
	public void javaVersion24() {
		java9OrHigher(24);
	}

	@Test
	public void isASCII() {
		assertTrue(JavaX.isASCII("ABC_12 3-@"));
		assertFalse(JavaX.isASCII("ABCDÃé"));
		assertFalse(JavaX.isASCII("中国ABCDÃé"));
		assertFalse(JavaX.isASCII("今日はピザを食べたい！한국 치킨도 맛있어요. Mas eu realmente adoro sushi!"));
	}

	@Test
	public void isASCIIBytes() {
		assertTrue(JavaX.isASCII("ABC".getBytes(StandardCharsets.UTF_8)));
		assertTrue(JavaX.isASCII("ABC".getBytes(StandardCharsets.UTF_8), 1, 3));
		assertFalse(JavaX.isASCII("中国".getBytes(StandardCharsets.UTF_8)));
		assertTrue(JavaX.isASCII0(new byte[] { 1, 2 }, 0, 2));
		assertFalse(JavaX.isASCII0(new byte[] { (byte) 0x80 }, 0, 1));
		assertTrue(JavaX.isASCII0(new byte[] { (byte) 0x80 }, 0, 0));
	}

	@Test
	public void jdk8StringHelpers() {
		byte[] ascii = "ABC".getBytes(StandardCharsets.ISO_8859_1);
		assertEquals("ABC", JavaX.asciiStringJDK8(ascii, 0, 3));

		byte[] latin1 = new byte[] { 'A', (byte) 0xE9 };
		assertEquals("Aé", JavaX.latin1StringJDK8(latin1, 0, 2));

		assertArrayEquals("Hello".toCharArray(), JavaX.getCharArray("Hello"));
		assertNotNull(JavaX.trustedLookup(String.class));
	}

	@Test
	@EnabledOnJre(JRE.JAVA_8)
	public void getUtf8Bytes() {
		String str = "ABC_12 3-@";
		byte[] bytes = JavaX.getUtf8Bytes(str);
		assertEquals(str, new String(bytes, StandardCharsets.UTF_8));
	}

	@Test
	@EnabledForJreRange(min = JRE.JAVA_9)
	public void getUtf8Bytes0() {
		String str = "ABC_12 3-@";
		assertSame(JavaX.STRING_VALUE.apply(str), JavaX.getUtf8Bytes(str));

		str = "中国";
		assertNotSame(JavaX.STRING_VALUE.apply(str), JavaX.getUtf8Bytes(str));
		str = "ABCÃé";
		assertNotSame(JavaX.STRING_VALUE.apply(str), JavaX.getUtf8Bytes(str));
	}

	@Test
	@EnabledOnJre(JRE.JAVA_8)
	public void getBytes() {
		String str = "ABC_12 3-@";
		byte[] bytes = JavaX.getBytes(str, StandardCharsets.UTF_8);
		assertEquals(str, new String(bytes, StandardCharsets.UTF_8));

		str = "中国";
		assertArrayEquals(str.getBytes(StandardCharsets.UTF_8), JavaX.getBytes(str, StandardCharsets.UTF_8));
		str = "ABCÃé";
		assertArrayEquals(str.getBytes(StandardCharsets.UTF_8), JavaX.getBytes(str, StandardCharsets.UTF_8));
	}

	@Test
	void getBytesUtf16() {
		for (String str : new String[] { "AB", "中国", "ABCÃé" }) {
			assertArrayEquals(str.getBytes(StandardCharsets.UTF_16), JavaX.getBytes(str, StandardCharsets.UTF_16));
		}
	}

	@Test
	@EnabledForJreRange(min = JRE.JAVA_9)
	public void getBytes0() {
		String str = "ABC_12 3-@";
		byte[] bytes1 = JavaX.STRING_VALUE.apply(str);
		byte[] bytes2 = JavaX.getBytes(str, StandardCharsets.UTF_8);
		assertSame(bytes1, bytes2);

		str = "中国";
		bytes1 = JavaX.STRING_VALUE.apply(str);
		bytes2 = JavaX.getBytes(str, StandardCharsets.UTF_8);
		assertNotSame(bytes1, bytes2);
		assertArrayEquals(str.getBytes(StandardCharsets.UTF_8), bytes2);

		str = "ABCÃé";
		bytes1 = JavaX.STRING_VALUE.apply(str);
		bytes2 = JavaX.getBytes(str, StandardCharsets.UTF_8);
		assertNotSame(bytes1, bytes2);
		assertArrayEquals(str.getBytes(StandardCharsets.UTF_8), bytes2);
		assertSame(bytes1, JavaX.getBytes(str, StandardCharsets.ISO_8859_1));
	}

	@Test
	@EnabledOnJre(JRE.JAVA_8)
	public void newString() {
		String str = "ABC_12 3-@";
		assertEquals(str, JavaX.newString(str.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8));
	}

	@Test
	@EnabledForJreRange(min = JRE.JAVA_9)
	public void newString0() {
		{
			String str = "ABC_12 3-@";
			byte[] bytes = JavaX.STRING_VALUE.apply(str);
			String newString = JavaX.newString(bytes, StandardCharsets.ISO_8859_1);
			assertEquals(str, newString);
			assertSame(bytes, JavaX.STRING_VALUE.apply(newString));
		}

		{
			String str = "ABCÃé";
			byte[] bytes = JavaX.STRING_VALUE.apply(str);
			String newString = JavaX.newString(bytes, StandardCharsets.ISO_8859_1);
			assertEquals(str, newString);
			assertSame(bytes, JavaX.STRING_VALUE.apply(newString));
		}

		{
			String str = "中国";
			byte[] bytes = JavaX.getUtf8Bytes(str);
			String newString = JavaX.newString(bytes, StandardCharsets.UTF_8);
			assertEquals(str, newString);
			assertNotSame(JavaX.STRING_VALUE.apply(str), JavaX.STRING_VALUE.apply(newString));
		}

		{
			String str = "ABC123";
			byte[] bytes = JavaX.getUtf8Bytes(str); // str.getBytes(StandardCharsets.US_ASCII);
			String newString = JavaX.newString(bytes, StandardCharsets.US_ASCII);
			assertEquals(str, newString);
			assertSame(bytes, JavaX.STRING_VALUE.apply(newString));
		}

	}

}