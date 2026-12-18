package me.codeplayer.util;

/**
 * 字符替换器，用于在固定长度的字符模板上原地修改字符并生成字符串。
 * <p><b>重要约束：</b>为了节省字节/字符数组的复制开销，{@link #toString()} 可能会直接复用本实例内部的 {@code byte[]} 或传入的 {@code char[]} 来构造 {@link String}（例如 JDK 9+ 的 Latin1 {@code byte[]}、JDK 8 的 {@code char[]}）。因此：
 * <ul>
 *   <li>传入的 {@code byte[]} 或 {@code char[]} 数组必须是明确的一次性新数组，传入后调用方不得再修改或复用该数组；</li>
 *   <li>调用 {@link #toString()} 后，不得再对本实例调用 {@link #setCharAt(int, char)}、{@link #pickChars(long, int, int)}、{@link #pickValidChars(long, int, int)} 等修改方法，否则可能篡改已生成的不可变字符串内容。</li>
 * </ul>
 * 如无法满足上述约束，请自行复制数组或使用不会共享底层数组的方式构造字符串。
 */
public interface CharReplacer {

	/**
	 * 将指定的字符数组中的指定索引处的字符替换为指定的字符
	 */
	void setCharAt(int index, char ch);

	/**
	 * 将指定的数字设置到指定的字符数组中的指定索引处，并填充指定的长度，如果数字的长度不够，则在前面填充0
	 *
	 * @param number 指定的数字
	 * @param start 指定的起始索引
	 * @param end 结束索引（不包含）
	 */
	void pickChars(long number, int start, int end);

	/**
	 * 将指定的数字设置到指定的字符数组中的指定索引处，从右向左依次填充，并最多填充指定的长度
	 *
	 * @param number 指定的数值，如果 {@code number == 0}，则不填充
	 * @param start 指定的起始索引
	 * @param end 结束索引（不包含）
	 */
	void pickValidChars(long number, int start, int end);

	/**
	 * 返回当前替换结果对应的字符串。
	 * <p><b>注意：</b>为了节省数组复制开销，返回的 {@link String} 可能直接共享本实例内部或传入的 {@code byte[]}/{@code char[]} 数组；
	 * 调用本方法后不得再修改本实例，传入的原始数组也不得再被外部修改，详见 {@link CharReplacer} 的类型说明。
	 */
	String toString();

	/**
	 * 构造一个可以装配固定数量字符的字符串替换器
	 *
	 * @param length 预期的固定字符数量
	 * @param latin1Only 是否只包含 Latin1 字符
	 */
	static CharReplacer ofChars(int length, boolean latin1Only) {
		if (JavaUtil.supportLatin1) {
			if (latin1Only) {
				return new Latin1CharReplacer(new byte[length]);
			}
		}
		return of(new char[length]);
	}

	/**
	 * 基于指定模板字符数组构造一个相同长度的字符串替换器
	 * <p><b>注意：</b>为避免数组复制开销，内部会直接持有传入数组的引用；{@code template} 必须是明确的一次性新数组，传入后调用方不得再修改或复用该数组
	 *
	 * @param template 模板字符数组（必须是一次性新数组，传入后不得再修改或复用）
	 */
	static CharReplacer of(char[] template) {
		return new UTF16CharReplacer(template);
	}

	/**
	 * 基于指定模板字符数组构造一个相同长度的字符串替换器
	 *
	 * @param template 模板字符串
	 * @param targetLatin1 输出结果是否仅包含 Latin1 字符
	 */
	static CharReplacer of(String template, boolean targetLatin1) {
		return of(template, JavaUtil.STRING_CODER.applyAsInt(template) == JavaUtil.LATIN1, targetLatin1);
	}

	/**
	 * 基于指定模板字符数组构造一个相同长度的字符串替换器
	 *
	 * @param template 模板字符串
	 * @param sourceLatin1 输入字符串是否仅包含 Latin1 字符
	 * @param targetLatin1 输出结果是否仅包含 Latin1 字符
	 */
	static CharReplacer of(String template, boolean sourceLatin1, boolean targetLatin1) {
		if (JavaUtil.isJava9OrHigher) {
			return sourceLatin1 && targetLatin1 ? new Latin1CharReplacer(template) : new StringBuilderCharReplacer(template);
		}
		return new UTF16CharReplacer(template);
	}

	/**
	 * 基于指定模板字符数组构造一个相同长度的字符串替换器
	 *
	 * @param template 模板字符串
	 * @param targetChar 参考该字符，判断输出字符串是否仅包含 Latin1 字符
	 */
	static CharReplacer of(String template, char targetChar) {
		return of(template, targetChar >>> 8 == 0);
	}

	/**
	 * 基于指定模板字符数组构造一个相同长度的字符串替换器
	 *
	 * @param template 模板字符串
	 */
	static CharReplacer of(StringBuilder template) {
		return new StringBuilderCharReplacer(template);
	}

	/**
	 * 基于指定模板字符数组构造一个相同长度的字符串替换器
	 *
	 * @param template 模板字符串
	 */
	static CharReplacer ofBuilder(String template) {
		return new StringBuilderCharReplacer(template);
	}

}