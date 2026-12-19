package ambit2.rest.algorithm;

import ambit2.core.data.model.Algorithm;
import ambit2.rest.URLCodec;
import ambit2.rest.reporters.CatalogURIReporter;

/**
 * Generates URI from algorithm ID
 * @author nina
 *
 */
public class AlgorithmURIReporter extends CatalogURIReporter<Algorithm> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4802490674242368703L;
	public AlgorithmURIReporter() {
	}
	public AlgorithmURIReporter(String baseRef) {
		super(baseRef);
	}
	public String getURI(String ref, Algorithm item) {
		return String.format("%s%s/%s",
				ref,
				MLResources.algorithm,
				item==null?"":URLCodec.encode(item.getId()));
	}
}
