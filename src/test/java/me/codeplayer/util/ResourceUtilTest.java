package me.codeplayer.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ResourceUtilTest {

	@Test
	public void parseUriLocator() {
		assertEquals(-1, ResourceUtil.parseUriLocator(""));
		assertEquals(-1, ResourceUtil.parseUriLocator("abc"));
		assertEquals(-1, ResourceUtil.parseUriLocator("#anchor"));
		assertEquals(-1, ResourceUtil.parseUriLocator("?query"));
		assertEquals(-1, ResourceUtil.parseUriLocator("path/to/file"));
		assertEquals(-1, ResourceUtil.parseUriLocator("http:/example.com"));
		assertEquals(-1, ResourceUtil.parseUriLocator("http:x"));
		assertEquals(-1, ResourceUtil.parseUriLocator("http?x"));
		assertEquals(-1, ResourceUtil.parseUriLocator("http#x"));
		assertEquals(-1, ResourceUtil.parseUriLocator("mailto:user@example.com"));
		assertEquals(-1, ResourceUtil.parseUriLocator("abcdefghij://example.com"));

		assertEquals(0, ResourceUtil.parseUriLocator("/"));
		assertEquals(0, ResourceUtil.parseUriLocator("/path/to/file"));

		assertEquals(1, ResourceUtil.parseUriLocator("//example.com/path"));
		assertEquals(1, ResourceUtil.parseUriLocator("http://example.com"));
		assertEquals(1, ResourceUtil.parseUriLocator("https://example.com/a"));
		assertEquals(1, ResourceUtil.parseUriLocator("file:///tmp/a"));
		assertEquals(1, ResourceUtil.parseUriLocator("ftp://host/file"));
	}

}
