package ambit2.rest.reporters;

import java.io.IOException;
import java.io.Writer;
import java.util.Iterator;
import java.util.logging.Logger;

import ambit2.base.processors.batch.ListReporter;

public class CatalogURIReporter<T> extends ListReporter<T, Writer> {
    /**
	 * 
	 */
    private static final long serialVersionUID = 2871865183499748866L;
    private static final Logger catalogLogger = Logger.getLogger(CatalogURIReporter.class.getName());

    protected String baseReference;

    public String getBaseReference() {
	return baseReference;
    }

    public CatalogURIReporter(String baseRef) {
	this.baseReference = baseRef;
    }

    protected CatalogURIReporter() {
    }

    @Override
    public void processItem(T item, Writer output) {
	try {
	    String uri = getURI(item);
	    if (uri != null) {
		output.write(uri);
		output.flush();
	    }
	} catch (IOException x) {
	    catalogLogger.warning(x.getMessage());
	}
    }

    public String getURI(String ref, T item) {
	return String.format("%s%s%s", ref, "".equals(ref) ? "" : "/", item.toString());
    }

    public String getURI(T item) {
	String ref = baseReference == null ? "" : baseReference;
	if (ref.endsWith("/"))
	    ref = ref.substring(0, ref.length() - 1);
	return getURI(ref, item);
    }

    public void close() throws Exception {
    }

    @Override
    public void footer(Writer output, Iterator<T> query) {

    }

    @Override
    public void header(Writer output, Iterator<T> query) {

    }

}
