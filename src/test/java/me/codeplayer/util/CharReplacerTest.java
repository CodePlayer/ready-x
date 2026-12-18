package me.codeplayer.util;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CharReplacerTest {

	@Test
	// @EnabledOnJre({ JRE.JAVA_11, JRE.JAVA_17, JRE.JAVA_21 })
	public void latin1() {
		CharReplacer replacer = new Latin1CharReplacer("Hello".getBytes(StandardCharsets.US_ASCII));
		replacer.setCharAt(1, 'a');
		assertEquals("Hallo", replacer.toString());
	}

	@Test
	public void utf16() {
		CharReplacer replacer = CharReplacer.of("你好中文".toCharArray());
		replacer.setCharAt(0, 'H');
		replacer.setCharAt(1, 'i');
		assertEquals("Hi中文", replacer.toString());
	}

	@Test
	public void stringBuilder() {
		CharReplacer replacer = CharReplacer.of(new StringBuilder(18).append("你好中文，今天是0000-00-00"));
		replacer.setCharAt(0, 'H');
		replacer.setCharAt(1, 'i');
		int offset = 8;
		EasyDate.formatNormalDate(replacer, 2025, offset, 3, offset + 5, 26, offset + 8);
		assertEquals("Hi中文，今天是2025-03-26", replacer.toString());
	}

	@Test
	public void ofChars() {
		CharReplacer replacer = CharReplacer.ofChars(4, true);
		replacer.setCharAt(0, 'J');
		replacer.setCharAt(1, 'a');
		replacer.setCharAt(2, 'v');
		replacer.setCharAt(3, 'a');
		assertEquals("Java", replacer.toString());

		replacer = CharReplacer.ofChars(2, false);
		replacer.setCharAt(0, '你');
		replacer.setCharAt(1, '好');
		assertEquals("你好", replacer.toString());
	}

	@Test
	public void implementationsAndFactories() {
		CharReplacer latin = new Latin1CharReplacer("0000");
		latin.pickChars(12, 0, 4);
		assertEquals("0012", latin.toString());

		CharReplacer latinValid = new Latin1CharReplacer("0000");
		latinValid.pickValidChars(23, 0, 4);
		assertEquals("0023", latinValid.toString());

		CharReplacer latinZeroValid = new Latin1CharReplacer("0000");
		latinZeroValid.pickValidChars(0, 0, 4);
		assertEquals("0000", latinZeroValid.toString());

		CharReplacer invalidLatin = new Latin1CharReplacer(new byte[2]);
		assertThrows(IllegalArgumentException.class, () -> invalidLatin.setCharAt(0, '中'));

		UTF16CharReplacer utf16 = new UTF16CharReplacer("0000");
		utf16.pickChars(56, 0, 4);
		assertEquals("0056", utf16.toString());

		utf16 = new UTF16CharReplacer("0000");
		utf16.pickValidChars(7, 0, 4);
		assertEquals("0007", utf16.toString());

		CharReplacer builder = CharReplacer.ofBuilder("0000");
		builder.setCharAt(0, 'A');
		builder.pickChars(123, 1, 4);
		assertEquals("A123", builder.toString());

		builder = CharReplacer.ofBuilder("0000");
		builder.pickValidChars(45, 2, 4);
		assertEquals("0045", builder.toString());

		CharReplacer byChar = CharReplacer.of("0000", '0');
		byChar.pickChars(9, 0, 4);
		assertEquals("0009", byChar.toString());

		CharReplacer sbReplacer = CharReplacer.of("0000", true, false);
		sbReplacer.pickChars(8, 0, 4);
		assertEquals("0008", sbReplacer.toString());

		CharReplacer fromSb = CharReplacer.of(new StringBuilder("0000"));
		fromSb.pickChars(66, 0, 4);
		assertEquals("0066", fromSb.toString());
	}

}