package ambit2.rest.model;

import net.idea.modbcum.i.IQueryRetrieval;
import net.idea.modbcum.i.exceptions.DbAmbitException;

import ambit2.core.data.model.ModelQueryResults;
import ambit2.rest.URLCodec;
import ambit2.rest.algorithm.MLResources;
import ambit2.rest.reporters.QueryURIReporter;

public class ModelURIReporter<Q extends IQueryRetrieval<ModelQueryResults>> extends QueryURIReporter<ModelQueryResults, Q> {
	/**
	 * 
	 */
	private static final long serialVersionUID = 3648376868814044783L;

	public ModelURIReporter(String baseRef) {
		super(baseRef);
	}
	public ModelURIReporter() {
		super();
	}	
	@Override
	public String getURI(String ref, ModelQueryResults model) {
		return
		String.format("%s%s/%s", 
				ref,
				MLResources.model_resource,model==null?"":URLCodec.encode(model.getQueryID().toString()));
	}

	
	public void open() throws DbAmbitException {
		// TODO Auto-generated method stub
		
	}
}
