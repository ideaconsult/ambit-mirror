package ambit2.rest.dataset;

import java.io.Writer;

import net.idea.modbcum.i.IQueryRetrieval;
import net.idea.modbcum.i.exceptions.DbAmbitException;

import ambit2.base.data.ISourceDataset;
import ambit2.base.data.SourceDataset;
import ambit2.base.data.substance.SubstanceEndpointsBundle;
import ambit2.rest.ResourcePaths;
import ambit2.rest.reporters.QueryURIReporter;


public class DatasetURIReporter<Q extends IQueryRetrieval<M>,M extends ISourceDataset> extends QueryURIReporter<M, Q> {
	/**
	 * 
	 */
	private static final long serialVersionUID = 3648376868814044783L;

	public DatasetURIReporter(String baseRef) {
		super(baseRef);
	}
	public DatasetURIReporter() {
	}	
	@Override
	public String getURI(String ref, M dataset) {
		if (dataset == null) return null;
		String id;
		if (dataset instanceof SourceDataset) {
			if (dataset.getID()<0)
				return String.format("%s/%s/%s", 
						ref,
						ResourcePaths.dataset_name,dataset==null?"":dataset.getName());
			else
				return String.format("%s/%s/%d", 
						ref,
						ResourcePaths.dataset_name,dataset==null?"":dataset.getID());
		} else if (dataset instanceof SubstanceEndpointsBundle) {
			return String.format("%s/%s/%d", 
					ref,
					ResourcePaths.bundle_name,dataset==null?"":dataset.getID());
			
		} else 
			return String.format("%s/%s/R%d", 
					ref,
					ResourcePaths.dataset_name,dataset==null?"":dataset.getID());

	}
	public void footer(Writer output, Q query) {};
	public void header(Writer output, Q query) {};
	
	@Override
	public void open() throws DbAmbitException {

		super.open();
	}
	
}	
