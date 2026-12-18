package me.codeplayer.benckmark;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import me.codeplayer.util.JavaHelper;
import me.codeplayer.util.JavaUtil;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

/**
 * 对比 JavaHelper.unicode(source, false, digitTable) 优化前后的性能：
 * <ul>
 * <li>JDK 8 实现：StringBuilder(3 * length) vs 先统计非 ASCII 字符后精确分配 char[]</li>
 * <li>JDK 9+ 实现：byte[6 * length] + copyOfRange vs 先统计非 ASCII 字符后精确分配 byte[]</li>
 * </ul>
 */
@SuppressWarnings("UnusedReturnValue")
@BenchmarkMode(Mode.Throughput)
@Threads(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 4, time = 1)
@Fork(1)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class UnicodeBenchmarkTest {

	static final String DIGIT_TABLE = "0123456789ABCDEF";

	@State(Scope.Thread)
	public static class BenchmarkState {

		@Param({ "ascii", "mixed", "cjk" })
		public String contentType;

		@Param({ "64", "1024" })
		public int length;

		String source;

		@Setup(Level.Trial)
		public void setup() {
			final String unit;
			if ("ascii".equals(contentType)) {
				unit = "Hello Ready-X 1234567890 ABCDEFGHIJKLMNOPQRSTUVWXYZ ";
			} else if ("mixed".equals(contentType)) {
				unit = "Hello 世界 Ready-X 测试 1234567890 ";
			} else {
				unit = "你好世界性能测试基准比较优化方案结果";
			}
			final StringBuilder sb = new StringBuilder(length + unit.length());
			while (sb.length() < length) {
				sb.append(unit);
			}
			sb.setLength(length);
			source = sb.toString();

			final String expected = JavaHelper.unicode(source, false, DIGIT_TABLE);
			if (!expected.equals(oldCharUnicode(source))
					|| !expected.equals(oldByteUnicode(source))
					|| !expected.equals(newByteUnicode(source))) {
				throw new IllegalStateException("Unicode 转换结果不一致: " + contentType + "@" + length);
			}
		}

	}

	@Benchmark
	public String oldJdk8StringBuilder(BenchmarkState state) {
		return oldCharUnicode(state.source);
	}

	@Benchmark
	public String newJdk8CharArray(BenchmarkState state) {
		return JavaHelper.unicode(state.source, false, DIGIT_TABLE);
	}

	@Benchmark
	public String oldJdk9FixedBuffer(BenchmarkState state) {
		return oldByteUnicode(state.source);
	}

	@Benchmark
	public String newJdk9ExactBuffer(BenchmarkState state) {
		return newByteUnicode(state.source);
	}

	static String oldCharUnicode(String source) {
		if (!source.isEmpty()) {
			final char[] sourceChars = JavaUtil.getCharArray(source);
			final char[] charTable = JavaUtil.getCharArray(DIGIT_TABLE);
			final StringBuilder sb = new StringBuilder(sourceChars.length * 3);
			for (char ch : sourceChars) {
				if (ch >= 0x80) {
					sb.append("\\u");
					sb.append(charTable[(ch >> 12) & 0xF]);
					sb.append(charTable[(ch >> 8) & 0xF]);
					sb.append(charTable[(ch >> 4) & 0xF]);
					sb.append(charTable[ch & 0xF]);
				} else {
					sb.append(ch);
				}
			}
			return sb.toString();
		}
		return "";
	}

	static String oldByteUnicode(String source) {
		if (!source.isEmpty()) {
			final boolean latin1 = JavaUtil.STRING_CODER.applyAsInt(source) == JavaUtil.LATIN1;
			final byte[] bytes = JavaUtil.STRING_VALUE.apply(source);
			if (latin1 && JavaUtil.isASCII(bytes)) {
				return source;
			}
			final byte[] charTable = JavaUtil.STRING_VALUE.apply(DIGIT_TABLE);
			final int length = source.length();
			int pos = 0;
			byte[] chars = new byte[length * 6];
			for (int i = 0; i < length; i++) {
				final int ch = latin1 ? bytes[i] & 0xFF : source.charAt(i);
				if (ch >= 0x80) {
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
			if (pos < chars.length) {
				chars = Arrays.copyOfRange(chars, 0, pos);
			}
			return JavaUtil.STRING_CREATOR_JDK11.apply(chars, JavaUtil.LATIN1);
		}
		return "";
	}

	static String newByteUnicode(String source) {
		if (!source.isEmpty()) {
			final boolean latin1 = JavaUtil.STRING_CODER.applyAsInt(source) == JavaUtil.LATIN1;
			final byte[] bytes = JavaUtil.STRING_VALUE.apply(source);
			if (latin1 && JavaUtil.isASCII(bytes)) {
				return source;
			}
			final int length = source.length();
			final byte[] charTable = JavaUtil.STRING_VALUE.apply(DIGIT_TABLE);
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
				if (ch >= 0x80) {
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

	public static void main(String[] args) throws RunnerException {
		Options opt = new OptionsBuilder()
				.include(System.getProperty("jmh.include", UnicodeBenchmarkTest.class.getSimpleName()))
				.resultFormat(ResultFormatType.JSON)
				.result(System.getProperty("jmh.result", "target/benchmark-unicode-result.json"))
				.jvmArgs("-Xms1g", "-Xmx1g")
				.build();
		new Runner(opt).run();
	}

}
