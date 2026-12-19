package ambit2.rest.propertyvalue;

import net.idea.modbcum.i.IQueryRetrieval;

import ambit2.base.data.Property;
import ambit2.base.interfaces.IStructureRecord;
import ambit2.db.readers.PropertyValue;
import ambit2.rest.ResourcePaths;
import ambit2.rest.reporters.QueryURIReporter;

public class PropertyValueURIReporter<T,Q extends IQueryRetrieval<T>> extends QueryURIReporter<T, Q> {
	/**
	 * 
	 */
	private static final long serialVersionUID = 3648376868814044783L;
	protected IStructureRecord record;
	
	public IStructureRecord getRecord() {
		return record;
	}
	public void setRecord(IStructureRecord record) {
		this.record = record;
	}
	public PropertyValueURIReporter(String baseRef) {
		super(baseRef);
	}
	public PropertyValueURIReporter() {
	}	

	@Override
	public String getURI(String ref, T item) {
		return generateURI(ref, item);
	}
	
	@Override
	public String getURI(T item) {
		String ref = baseReference==null?"":baseReference;
		if (ref.endsWith("/")) ref = ref.substring(0,ref.length()-1);	
		return getURI(ref,item);
	}
	public String generateURI(String ref, Object item) {
		if (item instanceof Property)
			return String.format("%s%s/%d%s/%s\n",
						ref,
						ResourcePaths.compound,
						getRecord().getIdchemical(),
						ResourcePaths.feature_value,
						((PropertyValue)item).getProperty().getName()
						);
		else if (item instanceof PropertyValue)
			return String.format("%s%s%s/%d%s/%d",
					ref,
					ResourcePaths.feature_value,
					ResourcePaths.compound,
					getRecord()==null?null:getRecord().getIdchemical(),
					ResourcePaths.feature,
					((PropertyValue)item).getProperty().getId());
		return item.toString();
	}	

}	