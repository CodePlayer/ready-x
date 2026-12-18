package me.codeplayer.validator;

import java.math.BigDecimal;
import java.util.function.Predicate;
import java.util.function.Supplier;

import me.codeplayer.util.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ValidatorTest {

	static PropertyAccessor<Entity, Long> id = PropertyAccessor.of(Entity::getId, Entity::setId);

	@Test
	public void misc() {
		assertNotNull(id.getGetter());
		assertNotNull(id.getSetter());
	}

	@Test
	public void validateTrue_ReturnBoolean() {
		Book book = new Book(123L, "The Old Man and the Sea", "12345", "978-3-16-148410-0  ", 100, BigDecimal.valueOf(28.8));
		boolean result = Validator.of(book, id)
				.asserts(Validators.assertPositive)

				.begin(Book::getName)
				.asserts(Validators.assertLength(1, 50))

				.begin(Book::getCode)
				.asserts(Validators.assertNotBlank)
				.asserts(Validators.assertIsNumber)

				.begin(Book::getISBN, Book::setISBN)
				.apply(Validators.trim)
				.asserts(Validators.assertLength(17, 17), "请输入正确的ISBN号")
				.apply(Validators.lower)

				.begin(Book::getStock)
				.asserts(Validators.assertRange(0, 100000), () -> "请输入有效的库存数量")

				.begin(Book::getPrice)
				.asserts(Validators.assertRange(BigDecimal.ZERO, null))
				.isOK();
		assertTrue(result);
		assertEquals("978-3-16-148410-0", book.getISBN());
	}

	@Test
	public void validate_ThrowException() {
		assertThrows(IllegalArgumentException.class, () -> {
			Book book = new Book(123L, "The Old Man and the Sea", "12345", "978-3-16-148410-0  ", 88, BigDecimal.ZERO);
			Validator<Book, ?> validator = Validator.of(book, Book::getName, Book::setName)
					.asserts(Validators.assertNotEmpty)
					.apply(Validators.upper)

					.begin(Book::getId)
					.asserts(Validators.assertPositive)

					.begin(Book::getCode)
					.asserts(Validators.assertNotBlank)
					.asserts(Validators.assertIsNonNegative)

					.begin(Book::getStock)
					.asserts(Validators.assertNotNull)
					.asserts(Validators.assertNonNegative, "请输入有效的库存数量")
					.asserts(val -> val % 10 == 0, () -> "库存数量必须是 10 的整倍数");

			assertEquals("THE OLD MAN AND THE SEA", book.getName());
			assertEquals("库存数量必须是 10 的整倍数", validator.getResult());

			validator.tryThrow();
		});
	}

	@Test
	public void validate_ErrorMsg() {
		Book book = new Book(null, "The Old Man and the Sea", "12345", "978-3-16-148410-0  ", 100, BigDecimal.valueOf(28.8));
		final String errorMsg = "书籍名称必须是1~20个字符";
		Validator<Book, ?> validator = Validator.of(book)
				.silent()
				.begin(Book::getId)
				.asserts(Validators.assertIsNull)

				.begin(Book::getName)
				.asserts(Validators.assertLength(1, 20), errorMsg);

		assertFalse(validator.isOK());
		assertEquals(errorMsg, validator.getResult());
		assertEquals(errorMsg, validator.getResult(String.class));
	}

	@Test
	public void validateValue_ErrorMsg() {
		final String name = "The Old Man and the Sea";
		Book book = new Book(123L, name, "12345", "978-3-16-148410-0  ", 100, BigDecimal.valueOf(100));
		final String errorMsg = "书籍名称必须是1~20个字符";
		Validator<Book, String> validator = Validator.valueOf(name).
				asserts(Validators.assertLength(1, 50), errorMsg)

				.silent()
				.begin(book).begin(Book::getId)
				.asserts(Validators.assertPositive)

				.begin(Book::getName)
				.asserts(Validators.assertLength(1, 20), errorMsg);

		assertFalse(validator.isOK());
		assertEquals(errorMsg, validator.getResult());
		assertEquals(errorMsg, validator.getResult(String.class));
	}

	@Test
	void assertLength() {
		{
			Predicate<CharSequence> matcher = Validators.assertLength(1, 2);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(""));
			assertTrue(matcher.test("a"));
			assertTrue(matcher.test("ab"));
			assertFalse(matcher.test("abc"));
		}
		{
			Predicate<CharSequence> matcher = Validators.assertLength(1, -1);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(""));
			assertTrue(matcher.test("a"));
			assertTrue(matcher.test("ab"));
			assertTrue(matcher.test("HelloWorld"));
		}

	}

	@Test
	void assertRange() {
		{
			Predicate<Integer> matcher = Validators.assertRange(1, 2);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(0));
			assertTrue(matcher.test(1));
			assertTrue(matcher.test(2));
			assertFalse(matcher.test(3));
		}
		{
			Predicate<Integer> matcher = Validators.assertRange(1, -1);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(-1));
			assertFalse(matcher.test(0));
			assertFalse(matcher.test(1));
			assertFalse(matcher.test(2));
			assertFalse(matcher.test(3));
		}
		{
			Predicate<Long> matcher = Validators.assertRange(1L, 2L);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(0L));
			assertTrue(matcher.test(1L));
			assertTrue(matcher.test(2L));
			assertFalse(matcher.test(3L));
		}
		{
			Predicate<Long> matcher = Validators.assertRange(1L, -1L);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(-1L));
			assertFalse(matcher.test(0L));
			assertFalse(matcher.test(1L));
			assertFalse(matcher.test(2L));
			assertFalse(matcher.test(3L));
		}
		{
			Predicate<Double> matcher = Validators.assertRange(1D, 2D);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(0D));
			assertTrue(matcher.test(1D));
			assertTrue(matcher.test(2D));
			assertFalse(matcher.test(3D));
		}
		{
			Predicate<Double> matcher = Validators.assertRange(1D, -1D);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(-1D));
			assertFalse(matcher.test(0D));
			assertFalse(matcher.test(1D));
			assertFalse(matcher.test(2D));
			assertFalse(matcher.test(3D));
		}
		{
			Predicate<BigDecimal> matcher = Validators.assertRange(Arith.ONE, Arith.TEN);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(Arith.toBigDecimal(0)));
			assertTrue(matcher.test(Arith.toBigDecimal(1)));
			assertTrue(matcher.test(Arith.toBigDecimal(2)));
			assertTrue(matcher.test(Arith.toBigDecimal(3)));
			assertTrue(matcher.test(Arith.toBigDecimal(10)));
			assertFalse(matcher.test(Arith.toBigDecimal(11)));
		}
		{
			Predicate<BigDecimal> matcher = Validators.assertRange(null, null);
			assertFalse(matcher.test(null));
			assertTrue(matcher.test(Arith.toBigDecimal(0)));
			assertTrue(matcher.test(Arith.toBigDecimal(1)));
			assertTrue(matcher.test(Arith.toBigDecimal(2)));
			assertTrue(matcher.test(Arith.toBigDecimal(3)));
			assertTrue(matcher.test(Arith.toBigDecimal(10)));
			assertTrue(matcher.test(Arith.toBigDecimal(11)));
		}
		{
			Predicate<BigDecimal> matcher = Validators.assertRange(Arith.ONE, null);
			assertFalse(matcher.test(null));
			assertFalse(matcher.test(Arith.toBigDecimal(0)));
			assertTrue(matcher.test(Arith.toBigDecimal(1)));
			assertTrue(matcher.test(Arith.toBigDecimal(2)));
			assertTrue(matcher.test(Arith.toBigDecimal(3)));
			assertTrue(matcher.test(Arith.toBigDecimal(10)));
			assertTrue(matcher.test(Arith.toBigDecimal(11)));
		}
		{
			Predicate<BigDecimal> matcher = Validators.assertRange(null, Arith.TEN);
			assertFalse(matcher.test(null));
			assertTrue(matcher.test(Arith.toBigDecimal(0)));
			assertTrue(matcher.test(Arith.toBigDecimal(1)));
			assertTrue(matcher.test(Arith.toBigDecimal(2)));
			assertTrue(matcher.test(Arith.toBigDecimal(3)));
			assertTrue(matcher.test(Arith.toBigDecimal(10)));
			assertFalse(matcher.test(Arith.toBigDecimal(11)));
		}
	}

	@Test
	void applyWithoutSetterUpdatesValue() {
		Validator<String, String> validator = Validator.valueOf("abc")
				.apply(String::toUpperCase)
				.asserts(val -> "ABC".equals(val), "值未更新");
		assertTrue(validator.isOK());

		Validator<String, String> silentValidator = Validator.valueOf("abc")
				.silent()
				.apply(String::toUpperCase)
				.asserts(val -> "ABC".equals(val), "值未更新");
		assertTrue(silentValidator.isOK());
	}

	@Test
	public void validatePropertyAccessor_ErrorMsg() {
		assertThrows(IllegalArgumentException.class, () -> {
			Book book = new Book(null, "The Old Man and the Sea", "12345", "978-3-16-148410-0  ", 100, BigDecimal.valueOf(28.8));
			Validator.of(book, id)
					.asserts(Validators.assertNotNull);
		});
	}

	@Test
	public void pipelineOperations() {
		Book book = new Book(1L, "abc", "c1", "isbn", 10, BigDecimal.TEN);

		Validator<Book, String> validator = Validator.of(book, Book::getName, Book::setName);
		assertNotNull(validator.getGetter());
		assertNotNull(validator.getSetter());
		validator.applyIf(name -> name.startsWith("a"), String::toUpperCase)
				.applyIf(name -> false, name -> name + "!")
				.applyIfBean(b -> b.getStock() > 0, name -> name + "1")
				.applyIfBean(b -> false, name -> name + "2")
				.asserts(name -> "ABC1".equals(name), "unexpected");
		assertEquals("ABC1", book.getName());

		Validator<Book, Integer> stockValidator = Validator.of(book, Book::getStock);
		stockValidator.accept(b -> b.setStock(20))
				.acceptIf(stock -> stock == 20, b -> b.setStock(21))
				.acceptIf(stock -> false, b -> b.setStock(99))
				.acceptIfBean(b -> b.getStock() == 21, b -> b.setStock(22))
				.acceptIfBean(b -> false, b -> b.setStock(99));
		assertEquals(22, book.getStock());

		Book another = new Book(2L, "other", "c2", "isbn2", 5, BigDecimal.ONE);
		Validator<Book, String> anotherValidator = Validator.of(book, Book::getName).begin(another, Book::getName);
		anotherValidator.asserts(name -> "other".equals(name), "unexpected");
	}

	@Test
	public void assertionsAndTryThrow() {
		Book book = new Book(1L, "abc", "c1", "isbn", 10, BigDecimal.TEN);
		Validator<Book, String> validator = Validator.of(book, Book::getName)
				.assertsNot(name -> name.isEmpty(), "empty")
				.assertsNot(name -> name == null, () -> "null")
				.assertsNot(name -> false)
				.assertBean(b -> b != null, "bean")
				.assertBean(b -> b.getStock() > 0, () -> "stock")
				.assertBean(b -> true)
				.assertBeanNot(b -> false, "bean not")
				.assertBeanNot(b -> false, () -> "bean not supplier")
				.assertBeanNot(b -> false);
		assertTrue(validator.isOK());
		validator.tryThrow();
		validator.tryThrow("ignored");
		validator.tryThrow(() -> "ignored");

		Validator<Book, String> failing = Validator.of(book, Book::getName);
		assertThrows(IllegalArgumentException.class, () -> failing.asserts(name -> false, "bad name"));

		Validator<String, String> failedSilent = Validator.valueOf("abc").silent()
				.asserts(value -> {
					throw new IllegalStateException("predicate failed");
				});
		assertFalse(failedSilent.isOK());
		assertInstanceOf(IllegalStateException.class, failedSilent.getResult());

		Validator<String, String> silentApply = Validator.valueOf("abc").silent().apply(value -> {
			throw new IllegalStateException("apply failed");
		});
		assertFalse(silentApply.isOK());
		assertInstanceOf(IllegalStateException.class, silentApply.getResult());

		Validator<String, String> silentAccept = Validator.valueOf("abc").silent().accept(bean -> {
			throw new IllegalStateException("accept failed");
		});
		assertFalse(silentAccept.isOK());
		assertInstanceOf(IllegalStateException.class, silentAccept.getResult());

		Validator<String, String> failedValue = Validator.valueOf("abc").silent()
				.asserts(value -> false, () -> "supplier error");
		assertFalse(failedValue.isOK());
		assertEquals("supplier error", failedValue.getResult());
		Supplier<?> supplier = failedValue.getResult(Supplier.class);
		assertNotNull(supplier);
		assertEquals("supplier error", supplier.get());
		assertEquals("supplier error", failedValue.getResult(String.class));
		assertEquals("supplier error", failedValue.getResult(Object.class));
		assertEquals("supplier error", failedValue.getResult(CharSequence.class));

		Validator<String, String> failedMessage = Validator.<String>valueOf("abc").silent()
				.asserts(value -> false, "msg");
		Supplier<?> wrapped = failedMessage.getResult(Supplier.class);
		assertEquals("msg", wrapped.get());

		boolean[] called = { false };
		Validator<String, String> skipped = Validator.valueOf("abc").silent()
				.asserts(value -> false, "err")
				.apply(value -> {
					called[0] = true;
					return value;
				})
				.accept(bean -> called[0] = true);
		assertFalse(called[0]);
		assertEquals("err", skipped.getResult());

		Validator<Book, String> nullBean = Validator.of((Book) null).silent().begin(Book::getName);
		nullBean.asserts(name -> true);
		assertFalse(nullBean.isOK());
		assertNull(nullBean.getResult());
		assertEquals("null", nullBean.getResult(String.class));

		assertThrows(IllegalArgumentException.class, () -> Validator.tryThrow(null, null));
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Validator.tryThrow("msg", null));
		assertEquals("msg", ex.getMessage());
		ex = assertThrows(IllegalArgumentException.class, () -> Validator.tryThrow(null, "resultMsg"));
		assertEquals("resultMsg", ex.getMessage());
		IllegalStateException cause = new IllegalStateException("cause");
		ex = assertThrows(IllegalArgumentException.class, () -> Validator.tryThrow("msg", cause));
		assertEquals("msg", ex.getMessage());
		assertSame(cause, ex.getCause());
		assertThrows(IllegalStateException.class, () -> Validator.tryThrow(cause, null));
	}

}