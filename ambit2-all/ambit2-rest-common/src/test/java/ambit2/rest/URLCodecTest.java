package ambit2.rest;

import org.junit.Assert;
import org.junit.Test;

/**
 * {@link URLCodec#encode(String)} has to give what org.restlet.data.Reference.encode(String) did (Restlet 2.0-M6)
 */
public class URLCodecTest {

    @Test
    public void testNull() {
	Assert.assertNull(URLCodec.encode(null));
    }

    @Test
    public void testPlain() {
	Assert.assertEquals("", URLCodec.encode(""));
	Assert.assertEquals("abc", URLCodec.encode("abc"));
    }

    @Test
    public void testSpecial() {
	Assert.assertEquals("a+b", URLCodec.encode("a b"));
	Assert.assertEquals("a%2Bb", URLCodec.encode("a+b"));
	Assert.assertEquals("a%2Fb", URLCodec.encode("a/b"));
	Assert.assertEquals("a%25b", URLCodec.encode("a%b"));
	Assert.assertEquals("a%26b%3Dc", URLCodec.encode("a&b=c"));
	Assert.assertEquals("%7E-_.*", URLCodec.encode("~-_.*"));
	Assert.assertEquals("%21%27%28%29", URLCodec.encode("!'()"));
	Assert.assertEquals("http%3A%2F%2Fx%2Fy%3Fz%3D1", URLCodec.encode("http://x/y?z=1"));
	Assert.assertEquals("Dissolved+oxygen+%28DO%29", URLCodec.encode("Dissolved oxygen (DO)"));
	Assert.assertEquals("100%25", URLCodec.encode("100%"));
	Assert.assertEquals("a%0Ab", URLCodec.encode("a\nb"));
    }

    @Test
    public void testUTF8() {
	Assert.assertEquals("caf%C3%A9+%C3%BC", URLCodec.encode("caf\u00e9 \u00fc"));
	Assert.assertEquals("%E4%B8%AD%E6%96%87", URLCodec.encode("\u4e2d\u6587"));
    }
}
