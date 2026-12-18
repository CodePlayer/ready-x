package me.codeplayer.util;

import me.codeplayer.util.ChineseNumber.FormatStyle;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;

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

}