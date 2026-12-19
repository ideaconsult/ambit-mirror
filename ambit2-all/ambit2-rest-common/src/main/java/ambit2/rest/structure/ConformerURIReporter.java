package ambit2.rest.structure;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.interfaces.IStructureRecord;
import ambit2.rest.ResourcePaths;

/**
 * Generates conformer URI as /compound/{id}/conformer/{id}
 * @author nina
 *
 * @param <Q>
 */
public class ConformerURIReporter<Q extends IQueryRetrieval<IStructureRecord>> extends CompoundURIReporter<Q> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3240656616658257198L;
	public ConformerURIReporter(String prefix,String baseRef) {
		super(prefix,baseRef,false);
	}	
	/**
	 * @param baseRef the base reference; NOTE: this used to be the prefix in the constructor with a single String argument
	 */
	public ConformerURIReporter(String baseRef) {
		super("",baseRef,false);
	}	
	public ConformerURIReporter(String prefix,String baseRef,boolean readStructure) {
		super(prefix,baseRef,readStructure);
	}
	public ConformerURIReporter(String baseRef,boolean readStructure) {
		this("",baseRef,readStructure);
	}	

	public String getURI(String ref, IStructureRecord item) {
		if (item.getIdstructure()>0)
		return String.format("%s%s%s/%d%s/%d",
				ref,
				prefix,
				ResourcePaths.compound,item.getIdchemical(),ResourcePaths.conformer,item.getIdstructure());
		else return super.getURI(ref, item);
	}	
}
