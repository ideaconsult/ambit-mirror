package ambit2.rest.dataset;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.data.ISourceDataset;

public class MetadatasetURIReporter<Q extends IQueryRetrieval<M>,M extends ISourceDataset> extends DatasetURIReporter<Q,M> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6706277580631778672L;

	public MetadatasetURIReporter(String baseRef) {
		super(baseRef);
	}	
	public MetadatasetURIReporter() {
		super();
	}	
	@Override
	public String getURI(String ref, M dataset) {
		return String.format("%s/metadata",super.getURI(ref, dataset));
	}
}
