package ambit2.rest.aa.opensso.policy;


import ambit2.rest.URLCodec;
import ambit2.rest.admin.AdminResource;
import ambit2.rest.reporters.CatalogURIReporter;

/**
 * Generates URI of type /opentoxuser/{id}/policy/{policyid}
 * 
 * @author nina
 * 
 */
public class PolicyURIReporter extends CatalogURIReporter<Policy> {

    /**
	 * 
	 */
    private static final long serialVersionUID = -3861530813327878373L;

    public PolicyURIReporter() {
    }

    public PolicyURIReporter(String baseRef) {
	super(baseRef);
    }

    public String getURI(String ref, Policy item) {
	return String.format("%s/%s/%s/%s", ref, AdminResource.resource, OpenSSOPoliciesResource.resource,
		item == null ? "" : URLCodec.encode(item.getId()));
    }
}
