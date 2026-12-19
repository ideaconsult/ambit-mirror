package ambit2.rest.reference;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.data.ILiteratureEntry;
import ambit2.rest.ResourcePaths;
import ambit2.rest.reporters.QueryURIReporter;

/**
 * Generates URI for {@link ReferenceResource}
 * 
 * @author nina
 */
public class ReferenceURIReporter<Q extends IQueryRetrieval<ILiteratureEntry>>
		extends QueryURIReporter<ILiteratureEntry, Q> {

	public final static String reference = ResourcePaths.reference;
	public final static String idreference = "idreference";
	/**
	 * 
	 */
	private static final long serialVersionUID = 8868430033131766579L;

	public ReferenceURIReporter(String baseRef) {
		super(baseRef);
	}

	public ReferenceURIReporter() {
		this((String) null);
	}

	@Override
	public String getURI(String ref, ILiteratureEntry item) {
		return String.format("%s%s/%d", ref, reference,
				item.getId());
	}

}
