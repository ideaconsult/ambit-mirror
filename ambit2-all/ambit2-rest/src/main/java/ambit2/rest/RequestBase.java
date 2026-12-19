package ambit2.rest;

import org.restlet.Request;
import org.restlet.data.Reference;

/**
 * Converts the Restlet request (or reference) into the plain base reference
 * string, expected by the Restlet-free reporters in ambit2-rest-common.
 */
public class RequestBase {

    private RequestBase() {
    }

    /**
     * @return the root reference of the request as a string, null if there is
     *         no request or no root reference
     */
    public static String of(Request request) {
	if (request == null)
	    return null;
	return of(request.getRootRef());
    }

    /**
     * @return the reference as a string, or null
     */
    public static String of(Reference reference) {
	return reference == null ? null : reference.toString();
    }
}
