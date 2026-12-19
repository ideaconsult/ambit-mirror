package ambit2.rest.dataEntry;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.interfaces.IStructureRecord;
import ambit2.base.interfaces.IStructureRecord.STRUC_TYPE;
import ambit2.rest.ResourcePaths;
import ambit2.rest.structure.CompoundURIReporter;

public class DataEntryURIReporter<Q extends IQueryRetrieval<IStructureRecord>> extends CompoundURIReporter<Q> {
    private final static String resourceTag = "/dataEntry";
    /**
	 * 
	 */
    private static final long serialVersionUID = 4993828013796643444L;

    public DataEntryURIReporter(String baseReference) {
	this(baseReference, false);
    }

    public DataEntryURIReporter(String baseReference, boolean readStructure) {
	super(baseReference);
	this.readStructure = readStructure;

    }

    @Override
    public String getURI(String ref, IStructureRecord item) {
	if ((item.getIdstructure() == -1) || (item.getType().equals(STRUC_TYPE.NA)))
	    return String.format("%s%s/%d%s/%s", ref, ResourcePaths.compound, item.getIdchemical(), resourceTag,
		    item.getDataEntryID() > 0 ? Integer.toString(item.getDataEntryID()) : "");
	else
	    return String.format("%s%s/%d%s/%d%s/%s", ref, ResourcePaths.compound, item.getIdchemical(),
	    		ResourcePaths.conformer, item.getIdstructure(), resourceTag,
		    item.getDataEntryID() > 0 ? Integer.toString(item.getDataEntryID()) : "");

    }
}
