package ambit2.rest.aa.opensso.users;


import ambit2.rest.aa.opensso.OpenSSOUser;
import ambit2.rest.reporters.CatalogURIReporter;

public class OpenSSOUsersURIReporter  extends CatalogURIReporter<OpenSSOUser> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8868430033131766579L;
	public OpenSSOUsersURIReporter(String baseRef) {
		super(baseRef);
	}

	@Override
	public String getURI(String ref, OpenSSOUser item) {
		return String.format("%s/%s/%s",ref,OpenSSOUserResource.resource,
				(item==null)||(item.getUsername()==null)?"":item.getUsername());
	}

}