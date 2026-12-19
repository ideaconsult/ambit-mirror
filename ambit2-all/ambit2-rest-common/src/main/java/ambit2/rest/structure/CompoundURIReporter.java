package ambit2.rest.structure;

import net.idea.modbcum.i.IQueryRetrieval;
import net.idea.modbcum.i.exceptions.DbAmbitException;
import net.idea.modbcum.p.batch.AbstractBatchProcessor;

import ambit2.base.interfaces.IStructureRecord;
import ambit2.base.interfaces.IStructureRecord.STRUC_TYPE;
import ambit2.db.DbReader;
import ambit2.db.DbReaderStructure;
import ambit2.rest.ResourcePaths;
import ambit2.rest.reporters.QueryURIReporter;

/**
 * text/uri-list
 * 
 * @author nina
 * 
 * @param <Q>
 */
public class CompoundURIReporter<Q extends IQueryRetrieval<IStructureRecord>> extends
	QueryURIReporter<IStructureRecord, Q> {
    /**
	 * 
	 */
    private static final long serialVersionUID = 3648376868814044783L;
    protected boolean readStructure = false;
    protected String prefix = "";

    public String getPrefix() {
	return prefix;
    }

    public void setPrefix(String prefix) {
	this.prefix = prefix;
    }

    public CompoundURIReporter(String prefix, String baseRef) {
	super(baseRef);
	setPrefix(prefix);
    }

    /**
     * @param baseRef
     *            the base reference; NOTE: this used to be the prefix in the
     *            constructor with a single String argument
     */
    public CompoundURIReporter(String baseRef) {
	super(baseRef);
	setPrefix("");
    }

    public CompoundURIReporter(String prefix, String baseRef, boolean readStructure) {
	super(baseRef);
	setPrefix(prefix);
	this.readStructure = readStructure;

    }

    public void open() throws DbAmbitException {

    }

    @Override
    public String getURI(String ref, IStructureRecord item) {
	if ((item.getIdstructure() == -1) || (item.getType().equals(STRUC_TYPE.NA)))
	    return String.format("%s%s%s/c%d", ref, prefix, ResourcePaths.compound, item.getIdchemical());
	else
	    return String.format("%s%s%s/c%d%s/%d", ref, prefix, ResourcePaths.compound, item.getIdchemical(),
	    		ResourcePaths.conformer, item.getIdstructure());

    }

    @Override
    protected AbstractBatchProcessor<IQueryRetrieval<IStructureRecord>, IStructureRecord> createBatch(Q query) {
	if (readStructure) {
	    DbReader<IStructureRecord> reader = new DbReaderStructure();
	    reader.setHandlePrescreen(true);
	    return reader;
	} else
	    return super.createBatch(query);
    }
}
