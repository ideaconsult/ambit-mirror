package ambit2.rest.structure;

import net.idea.modbcum.i.IQueryRetrieval;

import org.restlet.Request;

import ambit2.base.data.Profile;
import ambit2.base.data.Template;
import ambit2.base.data.substance.SubstanceEndpointsBundle;
import ambit2.base.interfaces.IStructureRecord;
import ambit2.rest.RequestBase;

/**
 * {@link CompoundJSONReporter} is Restlet-free and does not read the request.
 * This subclass is used by the resources, where a Restlet request exists: it
 * takes the base reference from the request root and, as before the reporter
 * was moved, the predictions to be highlighted from the <b>model_uri</b> query
 * parameter of the request.
 */
public class CompoundJSONRequestReporter<Q extends IQueryRetrieval<IStructureRecord>> extends CompoundJSONReporter<Q> {
	/**
	 * 
	 */
	private static final long serialVersionUID = 6203571436216553470L;

	public CompoundJSONRequestReporter(Template template, Request request, String urlPrefix, Boolean includeMol,
			String jsonpCallback) {
		this(template, null, null, null, request, urlPrefix, includeMol, jsonpCallback);
	}

	public CompoundJSONRequestReporter(Template template, Profile groupedProperties, String[] folders,
			SubstanceEndpointsBundle[] bundles, Request request, String urlPrefix, Boolean includeMol,
			String jsonpCallback) {
		super(template, groupedProperties, folders, bundles, RequestBase.of(request), urlPrefix, includeMol,
				jsonpCallback);
		setHilightPredictions(request.getResourceRef().getQueryAsForm().getFirstValue("model_uri"));
	}
}
