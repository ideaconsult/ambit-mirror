package ambit2.rest;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * Restlet-free replacement of org.restlet.data.Reference.encode(String): null
 * stays null, otherwise application/x-www-form-urlencoded in UTF-8.
 */
public class URLCodec {

    private URLCodec() {
    }

    public static String encode(String toEncode) {
	if (toEncode == null)
	    return null;
	try {
	    return URLEncoder.encode(toEncode, "UTF-8");
	} catch (UnsupportedEncodingException x) {
	    // UTF-8 is always supported
	    throw new IllegalStateException(x);
	}
    }
}
