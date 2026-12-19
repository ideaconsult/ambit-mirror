package ambit2.rest.admin.fingerprints;

import net.idea.modbcum.i.IQueryRetrieval;
import ambit2.rest.reporters.QueryURIReporter;


import ambit2.db.update.fp.IFingerprint;
import ambit2.descriptors.processors.FPTable;
import ambit2.rest.admin.AdminResource;

public class FingerprintURIReporter<Q extends IQueryRetrieval<IFingerprint<FPTable,String>>> extends QueryURIReporter<IFingerprint<FPTable,String>, Q>{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6959244677366115189L;

	public FingerprintURIReporter(String baseRef) {
		super(baseRef);
	}


	@Override
	public String getURI(String ref, IFingerprint<FPTable, String> item) {
		return String.format("%s/%s%s/%s%s?search=%s",
				ref,AdminResource.resource,FingerprintResource.resource,item.getType().name(),
				StructuresByFingerprintResource.resource,
				item.getBits()
				);
	}

}
