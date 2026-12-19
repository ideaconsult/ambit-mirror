package ambit2.rest.property;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.data.Dictionary;
import ambit2.base.data.Property;
import ambit2.rest.URLCodec;
import ambit2.rest.reporters.QueryURIReporter;

/**
 * Generates uri of the property (feature) resource
 * 
 * @author nina
 * 
 */
public class PropertyURIReporter extends
		QueryURIReporter<Property, IQueryRetrieval<Property>> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 711954935147788056L;
	public static String resource = "/template";

	public PropertyURIReporter(String baseRef) {
		super(baseRef);
	}

	@Override
	public String getURI(String ref, Property record) {

		if (record == null)
			return null;
		boolean isDictionary = record.getClazz().equals(Dictionary.class);

		if (isDictionary) {
			return String.format(
					"%s%s/%s/%s%s",
					ref,
					resource,
					record.getReference() == null ? "All" : URLCodec
							.encode(record.getTitle()), URLCodec.encode(record
							.getName()));
		} else
			return String.format("%s%s", ref, record.getRelativeURI());

	}

}
