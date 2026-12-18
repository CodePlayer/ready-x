package me.codeplayer.util;

/**
 * 为不同 Java 版本进行 multi-release 适配的 Java 辅助工具类
 */
public class JavaHelper {

	/** 该方法没有实际用途，仅用于判断多版本 jar 是否生效 */
	public static boolean newFeature() {
		return true;
	}

	public static int parseInt(String str, int start, int end) {
		return Integer.parseInt(str, start, end, 10);
	}

	public static long parseLong(String str, int start, int end) {
		return Long.parseLong(str, start, end, 10);
	}

	/**
	 * 将指定字节数组转为十六进制形式的字符串<br>
	 * 数组不能为 null，否则引发空指针异常
	 *
	 * @param bytes 指定的字节数组
	 * @param start 开始转换的索引
	 * @param end 结束转换的索引
	 * @param charTable 将数值作为下标的进制转换字符映射表，形如 "0123456789ABCDEF" 的 {@code char[] } 形式【仅支持 Latin1 字符】
	 * @throws NullPointerException 如果 bytes 或 charTable 为 null
	 * @throws ArrayIndexOutOfBoundsException 如果索引超出范围
	 */
	public static String toHexString(final byte[] bytes, final int start, final int end, final char[] charTable) {
		final int length = end - start;
		if (start < 0 || end > bytes.length || length < 0) {
			// 如果结尾索引或截取长度大于数组长度
			throw new ArrayIndexOutOfBoundsException(end);
		}
		final byte[] chars = new byte[length << 1];
		int c = 0;
		for (int i = start; i < end; i++) {
			chars[c++] = (byte) charTable[bytes[i] >> 4 & 0xf];
			chars[c++] = (byte) charTable[bytes[i] & 0xf];
		}
		return JavaUtil.STRING_CREATOR_JDK11.apply(chars, JavaUtil.LATIN1);
	}

	/**
	 * 将指定字节数组转为十六进制形式的字符串<br>
	 * 数组不能为 null，否则引发空指针异常
	 *
	 * @param bytes 指定的字节数组
	 * @param start 开始转换的索引
	 * @param end 结束转换的索引
	 * @param charTable 将数值作为下标的进制转换字符映射表，形如 "0123456789ABCDEF" 的 {@code byte[] } 形式【仅支持 Latin1 字符】
	 * @throws NullPointerException 如果 bytes 或 charTable 为 null
	 * @throws ArrayIndexOutOfBoundsException 如果索引超出范围
	 */
	public static String toHexString(final byte[] bytes, final int start, final int end, final byte[] charTable) {
		final int length = end - start;
		if (start < 0 || end > bytes.length || length < 0) {
			// 如果结尾索引或截取长度大于数组长度
			throw new ArrayIndexOutOfBoundsException(end);
		}
		final byte[] chars = new byte[length << 1];
		int c = 0;
		for (int i = start; i < end; i++) {
			chars[c++] = charTable[bytes[i] >> 4 & 0xf];
			chars[c++] = charTable[bytes[i] & 0xf];
		}
		return JavaUtil.STRING_CREATOR_JDK11.apply(chars, JavaUtil.LATIN1);
	}

	/**
	 * 将指定字节数组转为十六进制形式的字符串<br>
	 * 数组不能为 null，否则引发空指针异常
	 *
	 * @param bytes 指定的字节数组
	 * @param start 开始转换的索引
	 * @param end 结束转换的索引
	 * @param charTable 将数值作为下标的进制转换字符映射表，形如 "0123456789ABCDEF" 的形式，仅支持 Latin1 字符集中的字符
	 * @throws NullPointerException 如果 bytes 或 charTable 为 null
	 * @throws ArrayIndexOutOfBoundsException 如果索引超出范围
	 */
	public static String toHexString(final byte[] bytes, final int start, final int end, final String charTable) {
		return toHexString(bytes, start, end, JavaUtil.STRING_VALUE.apply(charTable));
	}

	/**
	 * 获取指定字符串的Unicode编码，例如："中国" 将返回 <code>"\ u4E2D\ u56FD"</code> <br>
	 *
	 * @param source 指定字符串不能为 null，否则将引发空指针异常
	 * @param full 是否对全部字符都使用 Unicode 形式表示。以 "A" 为例， <code>true</code>将返回 <code>"\ u0041"</code>，否则返回 "A"
	 * @param digitTable 将数值作为下标的进制转换字符映射表，形如 "0123456789ABCDEF" 的字符串
	 * @throws NullPointerException 如果 source 或 digitTable 为 null
	 */
	public static String unicode(String source, final boolean full, String digitTable) {
		if (!source.isEmpty()) {
			final boolean latin1 = JavaUtil.STRING_CODER.applyAsInt(source) == JavaUtil.LATIN1;
			final byte[] bytes = JavaUtil.STRING_VALUE.apply(source);
			if (full) {
				final int length = source.length();
				final byte[] charTable = JavaUtil.STRING_VALUE.apply(digitTable);
				final byte[] chars = new byte[length * 6];
				int pos = 0;
				for (int i = 0; i < length; i++) {
					final int ch = latin1 ? bytes[i] & 0xFF : source.charAt(i);
					chars[pos++] = '\\';
					chars[pos++] = 'u';
					chars[pos++] = charTable[(ch >> 12) & 0xF];
					chars[pos++] = charTable[(ch >> 8) & 0xF];
					chars[pos++] = charTable[(ch >> 4) & 0xF];
					chars[pos++] = charTable[ch & 0xF];
				}
				return JavaUtil.STRING_CREATOR_JDK11.apply(chars, JavaUtil.LATIN1);
			}
			if (latin1 && JavaUtil.isASCII(bytes)) {
				return source;
			}
			final int length = source.length();
			final byte[] charTable = JavaUtil.STRING_VALUE.apply(digitTable);
			// 先统计非 ASCII 字符数量，便于按精确容量一次性分配 byte[]，避免固定 6 倍缓冲和 copyOfRange 拷贝
			int nonAsciiCount = 0;
			if (latin1) {
				for (int i = 0; i < length; i++) {
					if (bytes[i] < 0) {
						nonAsciiCount++;
					}
				}
			} else {
				for (int i = 0; i < length; i++) {
					if (source.charAt(i) >= 0x80) {
						nonAsciiCount++;
					}
				}
			}
			if (nonAsciiCount == 0) {
				return source;
			}
			final byte[] chars = new byte[length + nonAsciiCount * 5];
			int pos = 0;
			for (int i = 0; i < length; i++) {
				final int ch = latin1 ? bytes[i] & 0xFF : source.charAt(i);
				if (ch >= 0x80) { // 非 ASCII 字符必须转为 \\uXXXX
					chars[pos++] = '\\';
					chars[pos++] = 'u';
					chars[pos++] = charTable[(ch >> 12) & 0xF];
					chars[pos++] = charTable[(ch >> 8) & 0xF];
					chars[pos++] = charTable[(ch >> 4) & 0xF];
					chars[pos++] = charTable[ch & 0xF];
				} else {
					chars[pos++] = (byte) ch;
				}
			}
			return JavaUtil.STRING_CREATOR_JDK11.apply(chars, JavaUtil.LATIN1);
		}
		return "";
	}

}