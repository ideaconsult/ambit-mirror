package ambit2.rest.substance;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.data.SubstanceRecord;
import ambit2.rest.reporters.QueryURIReporter;

public class SubstanceURIReporter<Q extends IQueryRetrieval<SubstanceRecord>> extends QueryURIReporter<SubstanceRecord, Q> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3811264823419677254L;
	
	public SubstanceURIReporter(String baseReference) {
		super(baseReference);
	}
	@Override
	public String getURI(String ref, SubstanceRecord item) {
		return SubstanceRecord.getURI(ref, item);
	}

	
}
