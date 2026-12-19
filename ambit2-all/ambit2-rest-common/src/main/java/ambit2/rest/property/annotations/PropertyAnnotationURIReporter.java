package ambit2.rest.property.annotations;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.data.PropertyAnnotation;
import ambit2.rest.ResourcePaths;
import ambit2.rest.reporters.QueryURIReporter;

/**
 * Generates uri of the property annotation resource
 * @author nina
 *
 */
public class PropertyAnnotationURIReporter extends QueryURIReporter<PropertyAnnotation, IQueryRetrieval<PropertyAnnotation>> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 711954935147788056L;
	protected boolean propertyOnly = false;
	public boolean isPropertyOnly() {
		return propertyOnly;
	}
	public void setPropertyOnly(boolean propertyOnly) {
		this.propertyOnly = propertyOnly;
	}
	public PropertyAnnotationURIReporter(String baseRef) {
		super(baseRef);
	}
	public PropertyAnnotationURIReporter() {
		this((String)null);
	}
	@Override
	public String getURI(String ref, PropertyAnnotation record) {

		if (record.getIdproperty()>0)
			return String.format("%s%s/%d%s",ref,ResourcePaths.feature,record.getIdproperty(),
					isPropertyOnly()?"":ResourcePaths.annotation
					);
		else
			return null;

	}

}
