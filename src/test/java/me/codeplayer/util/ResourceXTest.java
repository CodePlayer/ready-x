package me.codeplayer.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ResourceXTest {

	@Test
	public void parseUriLocator() {
		assertEquals(-1, ResourceX.parseUriLocator(""));
		assertEquals(-1, ResourceX.parseUriLocator("abc"));
		assertEquals(-1, ResourceX.parseUriLocator("#anchor"));
		assertEquals(-1, ResourceX.parseUriLocator("?query"));
		assertEquals(-1, ResourceX.parseUriLocator("path/to/file"));
		assertEquals(-1, ResourceX.parseUriLocator("http:/example.com"));
		assertEquals(-1, ResourceX.parseUriLocator("http:x"));
		assertEquals(-1, ResourceX.parseUriLocator("http?x"));
		assertEquals(-1, ResourceX.parseUriLocator("http#x"));
		assertEquals(-1, ResourceX.parseUriLocator("mailto:user@example.com"));
		assertEquals(-1, ResourceX.parseUriLocator("abcdefghij://example.com"));

		assertEquals(0, ResourceX.parseUriLocator("/"));
		assertEquals(0, ResourceX.parseUriLocator("/path/to/file"));

		assertEquals(1, ResourceX.parseUriLocator("//example.com/path"));
		assertEquals(1, ResourceX.parseUriLocator("http://example.com"));
		assertEquals(1, ResourceX.parseUriLocator("https://example.com/a"));
		assertEquals(1, ResourceX.parseUriLocator("file:///tmp/a"));
		assertEquals(1, ResourceX.parseUriLocator("ftp://host/file"));
	}

}
