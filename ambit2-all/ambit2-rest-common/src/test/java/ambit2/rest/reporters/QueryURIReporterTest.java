package ambit2.rest.reporters;

import java.io.StringWriter;

import net.idea.modbcum.i.IQueryRetrieval;

import org.junit.Assert;
import org.junit.Test;

/**
 * The base reference handling of the Restlet-free {@link QueryURIReporter},
 * which has to be the same as in net.idea.restnet.db.QueryURIReporter
 */
public class QueryURIReporterTest {

    static class Reporter extends QueryURIReporter<String, IQueryRetrieval<String>> {
	private static final long serialVersionUID = 1L;

	Reporter() {
	    super();
	}

	Reporter(String base) {
	    super(base);
	}

	Reporter(String base, String delimiter) {
	    super(base, delimiter);
	}

	@Override
	public String getURI(String ref, String item) {
	    return ref + "/x/" + item;
	}
    }

    @Test
    public void testNullBase() throws Exception {
	Assert.assertNull(new Reporter().getBaseReference());
	Assert.assertEquals("/x/a", new Reporter().getURI("a"));
	Assert.assertNull(new Reporter((String) null).getBaseReference());
	Assert.assertEquals("/x/a", new Reporter((String) null).getURI("a"));
    }

    @Test
    public void testEmptyBase() throws Exception {
	Assert.assertEquals("", new Reporter("").getBaseReference());
	Assert.assertEquals("/x/a", new Reporter("").getURI("a"));
    }

    @Test
    public void testBase() throws Exception {
	Assert.assertEquals("http://localhost:8080/ambit2", new Reporter("http://localhost:8080/ambit2").getBaseReference());
	Assert.assertEquals("http://localhost:8080/ambit2/x/a", new Reporter("http://localhost:8080/ambit2").getURI("a"));
    }

    @Test
    public void testTrailingSlashIsStrippedOnceInGetURI() throws Exception {
	Reporter r = new Reporter("http://localhost:8080/ambit2/");
	// the base reference itself is kept as given
	Assert.assertEquals("http://localhost:8080/ambit2/", r.getBaseReference());
	Assert.assertEquals("http://localhost:8080/ambit2/x/a", r.getURI("a"));
	// only one slash is stripped
	Assert.assertEquals("http://localhost:8080/ambit2//x/a", new Reporter("http://localhost:8080/ambit2//").getURI("a"));
	Assert.assertEquals("/x/a", new Reporter("/").getURI("a"));
    }

    @Test
    public void testGetURIWithGivenRef() throws Exception {
	Assert.assertEquals("r/x/a", new Reporter("http://ignored").getURI("r", "a"));
    }

    @Test
    public void testDefaultDelimiter() throws Exception {
	Reporter r = new Reporter("http://h");
	StringWriter w = new StringWriter();
	r.setOutput(w);
	r.processItem("a");
	r.processItem("b");
	Assert.assertEquals("http://h/x/a\nhttp://h/x/b\n", w.toString());
    }

    @Test
    public void testDelimiter() throws Exception {
	Reporter r = new Reporter("http://h", ",");
	StringWriter w = new StringWriter();
	r.setOutput(w);
	r.processItem("a");
	r.processItem("b");
	Assert.assertEquals("http://h/x/a,http://h/x/b,", w.toString());
    }

    @Test
    public void testNullURIIsNotWritten() throws Exception {
	Reporter r = new Reporter("http://h") {
	    private static final long serialVersionUID = 1L;

	    @Override
	    public String getURI(String ref, String item) {
		return null;
	    }
	};
	StringWriter w = new StringWriter();
	r.setOutput(w);
	r.processItem("a");
	Assert.assertEquals("", w.toString());
    }
}
