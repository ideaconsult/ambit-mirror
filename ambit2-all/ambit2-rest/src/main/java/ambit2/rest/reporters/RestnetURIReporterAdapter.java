package ambit2.rest.reporters;

import net.idea.modbcum.i.IQueryRetrieval;

import org.restlet.Request;

/**
 * Presents a Restlet-free {@link ambit2.rest.reporters.QueryURIReporter} as
 * restnet's {@link net.idea.restnet.db.QueryURIReporter}. Needed where a class
 * extends a restnet type, which demands restnet's reporter (e.g.
 * <code>net.idea.restnet.db.convertors.QueryRDFReporter.createURIReporter</code>
 * ).
 * 
 * @param <T>
 * @param <Q>
 */
public class RestnetURIReporterAdapter<T, Q extends IQueryRetrieval<T>> extends net.idea.restnet.db.QueryURIReporter<T, Q> {
    /**
	 * 
	 */
    private static final long serialVersionUID = 6310316842347183304L;
    protected final ambit2.rest.reporters.QueryURIReporter<T, ?> delegate;

    public RestnetURIReporterAdapter(Request request, ambit2.rest.reporters.QueryURIReporter<T, ?> delegate) {
	super(request);
	this.delegate = delegate;
    }

    @Override
    public String getURI(String ref, T item) {
	return delegate.getURI(ref, item);
    }
}
