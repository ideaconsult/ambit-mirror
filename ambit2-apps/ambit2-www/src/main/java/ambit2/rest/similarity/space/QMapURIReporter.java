package ambit2.rest.similarity.space;

import net.idea.modbcum.i.IQueryRetrieval;
import ambit2.rest.reporters.QueryURIReporter;


import ambit2.db.simiparity.space.QMap;

public class QMapURIReporter extends QueryURIReporter<QMap, IQueryRetrieval<QMap>> {

    /**
	 * 
	 */
    private static final long serialVersionUID = -5366595019468858610L;

    public QMapURIReporter(String baseRef) {
	super(baseRef);
    }

    public QMapURIReporter() {
	this((String) null);
    }

    @Override
    public String getURI(String ref, QMap record) {
	if (record.getId() > 0)
	    return String.format("%s%s/%d", ref, QMapResource.qmap, record.getId());
	else
	    return String.format("%s%s", ref, QMapResource.qmap);

    }

}