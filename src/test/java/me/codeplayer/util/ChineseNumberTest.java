package me.codeplayer.util;

import me.codeplayer.util.ChineseNumber.FormatStyle;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ChineseNumberTest implements WithAssertions {

	@Test
	public void formatNumber() {
		assertThat(ChineseNumber.formatNumber(1234567890, FormatStyle.UPPER_CASE))
				.isEqualTo("壹拾贰亿叁仟肆佰伍拾陆万柒仟捌佰玖拾");

		assertThat(ChineseNumber.formatNumber(1234567890, FormatStyle.LOWER_CASE))
				.isEqualTo("一十二亿三千四百五十六万七千八百九十");

		assertThat(ChineseNumber.formatNumber(1231200, FormatStyle.UPPER_CASE))
				.isEqualTo("壹佰贰拾叁万壹仟贰佰");

		assertThat(ChineseNumber.formatNumber(1231200, FormatStyle.LOWER_CASE))
				.isEqualTo("一百二十三万一千二百");

		assertThat(ChineseNumber.formatNumber(1231200, FormatStyle.MONEY))
				.isEqualTo("壹佰贰拾叁万壹仟贰佰圆整");

		assertThat(ChineseNumber.formatNumber(100200.23, false, FormatStyle.MONEY))
				.isEqualTo("壹拾万零贰佰圆贰角叁分");

		assertThat(ChineseNumber.formatNumber(100200.4567, false, FormatStyle.MONEY))
				.isEqualTo("壹拾万零贰佰圆肆角伍分");

		assertThat(ChineseNumber.formatNumber(100200.4567, true, FormatStyle.MONEY))
				.isEqualTo("壹拾万零贰佰圆整");

		assertThat(ChineseNumber.formatNumber(100200.01, false, FormatStyle.MONEY))
				.isEqualTo("壹拾万零贰佰圆零壹分");

		assertThat(ChineseNumber.formatNumber(-123, FormatStyle.LOWER_CASE))
				.isEqualTo("负一百二十三");
		assertThat(ChineseNumber.formatNumber(-1231200.23, false, FormatStyle.MONEY))
				.isEqualTo("负壹佰贰拾叁万壹仟贰佰圆贰角叁分");

		assertThat(ChineseNumber.formatNumber(0, FormatStyle.LOWER_CASE)).isEqualTo("零");
		assertThat(ChineseNumber.formatNumber(10, FormatStyle.LOWER_CASE)).isEqualTo("一十");
		assertThat(ChineseNumber.formatNumber(1001, FormatStyle.LOWER_CASE)).isEqualTo("一千零一");
		assertThat(ChineseNumber.formatNumber(100000000, FormatStyle.LOWER_CASE)).isEqualTo("一亿");
		assertThat(ChineseNumber.formatNumber(100000001, FormatStyle.LOWER_CASE)).isEqualTo("一亿零一");
		assertThat(ChineseNumber.formatNumber(100010000, FormatStyle.LOWER_CASE)).isEqualTo("一亿零一万");
		assertThat(ChineseNumber.formatNumber(-0.5, false, FormatStyle.LOWER_CASE)).isEqualTo("负零点五");
	}

	@Test
	public void cell() throws IllegalAccessException {
		ChineseNumber.Cell empty = new ChineseNumber.Cell("", FormatStyle.LOWER_CASE);
		assertEquals("", FieldUtils.readDeclaredField(empty, "chinese", true));
		assertFalse((Boolean) FieldUtils.readDeclaredField(empty, "startWithZero", true));
		assertFalse((Boolean) FieldUtils.readDeclaredField(empty, "endWithZero", true));
		empty.init();

		ChineseNumber.Cell nullSource = new ChineseNumber.Cell(null, FormatStyle.LOWER_CASE);
		assertEquals("", FieldUtils.readDeclaredField(nullSource, "chinese", true));
		assertFalse((Boolean) FieldUtils.readDeclaredField(nullSource, "startWithZero", true));
		assertFalse((Boolean) FieldUtils.readDeclaredField(nullSource, "endWithZero", true));

		ChineseNumber.Cell zero = new ChineseNumber.Cell("0", FormatStyle.LOWER_CASE);
		assertEquals("", FieldUtils.readDeclaredField(zero, "chinese", true));
		assertTrue((Boolean) FieldUtils.readDeclaredField(zero, "startWithZero", true));
		assertTrue((Boolean) FieldUtils.readDeclaredField(zero, "endWithZero", true));

		ChineseNumber.Cell leadingZero = new ChineseNumber.Cell("0010", FormatStyle.LOWER_CASE);
		assertEquals("一十", FieldUtils.readDeclaredField(leadingZero, "chinese", true));
		assertTrue((Boolean) FieldUtils.readDeclaredField(leadingZero, "startWithZero", true));
		assertTrue((Boolean) FieldUtils.readDeclaredField(leadingZero, "endWithZero", true));

		ChineseNumber.Cell middleZero = new ChineseNumber.Cell("1010", FormatStyle.LOWER_CASE);
		assertEquals("一千零一十", FieldUtils.readDeclaredField(middleZero, "chinese", true));
		assertFalse((Boolean) FieldUtils.readDeclaredField(middleZero, "startWithZero", true));
		assertTrue((Boolean) FieldUtils.readDeclaredField(middleZero, "endWithZero", true));

		ChineseNumber.Cell normal = new ChineseNumber.Cell("1203", FormatStyle.LOWER_CASE);
		assertEquals("一千二百零三", FieldUtils.readDeclaredField(normal, "chinese", true));
		assertFalse((Boolean) FieldUtils.readDeclaredField(normal, "startWithZero", true));
		assertFalse((Boolean) FieldUtils.readDeclaredField(normal, "endWithZero", true));
	}

}