package ambit2.rest.reporters;

import java.io.IOException;
import java.io.Writer;
import java.util.logging.Logger;

import net.idea.modbcum.i.IQueryRetrieval;
import net.idea.modbcum.i.exceptions.DbAmbitException;
import net.idea.modbcum.r.QueryReporter;

/**
 * Reports query results in text/uri-list. Restlet-free port of
 * net.idea.restnet.db.QueryURIReporter : the base reference is a plain string
 * (e.g. the root reference of a request).
 * 
 * @author nina
 * 
 * @param <T>
 * @param <Q>
 */
public abstract class QueryURIReporter<T, Q extends IQueryRetrieval<T>> extends QueryReporter<T, Q, Writer> {
    /**
	 * 
	 */
    private static final long serialVersionUID = -4566136103208284105L;
    private static final Logger uriLogger = Logger.getLogger(QueryURIReporter.class.getName());

    private String delimiter = "\n";

    protected String baseReference;

    public String getBaseReference() {
	return baseReference;
    }

    public QueryURIReporter() {
    }

    public QueryURIReporter(String baseReference) {
	this(baseReference, "\n");
    }

    public QueryURIReporter(String baseReference, String delimiter) {
	this.baseReference = baseReference;
	this.delimiter = delimiter;
    }

    @Override
    public Object processItem(T item) throws Exception {
	try {
	    String o = getURI(item);
	    if (o != null) {
		output.write(o);
		output.write(delimiter);
	    }
	    output.flush();
	} catch (IOException x) {
	    uriLogger.severe(x.getMessage());
	}
	return null;
    }

    public abstract String getURI(String ref, T item);

    public String getURI(T item) {
	String ref = baseReference == null ? "" : baseReference;
	if (ref.endsWith("/"))
	    ref = ref.substring(0, ref.length() - 1);
	return getURI(ref, item);
    }

    public void footer(Writer output, Q query) {
    };

    public void header(Writer output, Q query) {
    };

    public void open() throws DbAmbitException {
    }

}
