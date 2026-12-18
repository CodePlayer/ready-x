package me.codeplayer.util;

import java.nio.charset.StandardCharsets;

class Latin1CharReplacer implements CharReplacer {

	final byte[] chars;

	public Latin1CharReplacer(byte[] chars) {
		this.chars = chars;
	}

	public Latin1CharReplacer(String chars) {
		this.chars = chars.getBytes(StandardCharsets.ISO_8859_1);
	}

	@Override
	public void setCharAt(int index, char ch) {
		if (ch >>> 8 != 0) { // see java.lang.StringLatin1#canEncode
			throw new IllegalArgumentException("Invalid char: " + ch);
		}
		chars[index] = (byte) ch;
	}

	@Override
	public void pickChars(long number, int start, int end) {
		while (end-- > start) {
			chars[end] = (byte) ('0' + (number % 10));
			number /= 10;
		}
	}

	@Override
	public void pickValidChars(long number, int start, int end) {
		while (number > 0 && end-- > start) {
			chars[end] = (byte) ('0' + (number % 10));
			number /= 10;
		}
	}

	@Override
	public String toString() {
		return JavaUtil.STRING_CREATOR_JDK11.apply(chars.clone(), JavaUtil.LATIN1);
	}

}