package me.codeplayer.benckmark;

import java.io.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import me.codeplayer.util.FileUtil;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

/**
 * 对比 FileUtil.readContent() 基础实现与 JDK 11+ Files.readString() 实现的读取性能（需在 JDK 11+ 运行）。
 * <p>如果输出的结果是 JSON 文件，可以使用以下站点进行可视化：
 * <li>https://deepoove.com/jmh-visual-chart/</li>
 * <li>https://jmh.morethan.io/</li>
 */
@SuppressWarnings("UnusedReturnValue")
@BenchmarkMode(Mode.Throughput)
@Threads(4)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(1)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class FileReadBenchmarkTest {

	@State(Scope.Benchmark)
	public static class BenchmarkState {

		@Param({ "ascii", "utf8", "crlf" })
		public String contentType;

		File file;
		MethodHandle readString;

		@Setup(Level.Trial)
		public void setup() throws Throwable {
			// 通过 MethodHandle 反射绑定 Files.readString，避免 JDK 8 编译测试源码时找不到该 API
			readString = MethodHandles.lookup().findStatic(Files.class, "readString",
					MethodType.methodType(String.class, Path.class, Charset.class));
			file = File.createTempFile("ready-x-read-", ".txt");
			file.deleteOnExit();
			final StringBuilder sb = new StringBuilder(256 * 1024);
			if ("utf8".equals(contentType)) {
				while (sb.length() < 256 * 1024) {
					sb.append("你好, Ready-X 高性能 Java 工具库\n");
				}
			} else if ("crlf".equals(contentType)) {
				while (sb.length() < 256 * 1024) {
					sb.append("Hello Ready-X benchmark line\r\n");
				}
			} else {
				while (sb.length() < 256 * 1024) {
					sb.append("Hello Ready-X benchmark line\n");
				}
			}
			sb.setLength(sb.length() - ("crlf".equals(contentType) ? 2 : 1));
			Files.write(file.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
		}

		@TearDown(Level.Trial)
		public void tearDown() {
			if (file != null) {
				file.delete();
			}
		}

	}

	@Benchmark
	public String fileUtilReadContent(BenchmarkState state) throws IOException {
		return FileUtil.readContent(state.file);
	}

	@Benchmark
	public String jdk11ReadString(BenchmarkState state) throws IOException {
		FileUtil.checkReadable(state.file);
		try {
			return (String) state.readString.invokeExact(state.file.toPath(), (Charset) StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw e;
		} catch (Throwable e) {
			throw new RuntimeException(e);
		}
	}

	public static void main(String[] args) throws RunnerException {
		Options opt = new OptionsBuilder()
				.include(FileReadBenchmarkTest.class.getSimpleName())
				.resultFormat(ResultFormatType.JSON)
				.result("benchmark-result.json")
				.build();
		new Runner(opt).run();
	}

}
