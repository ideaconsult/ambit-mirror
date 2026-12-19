package ambit2.rest.bookmark;

import net.idea.modbcum.i.IQueryRetrieval;
import ambit2.rest.reporters.QueryURIReporter;


import ambit2.base.data.Bookmark;

public class BookmarkURIReporter <Q extends IQueryRetrieval<Bookmark>> extends QueryURIReporter<Bookmark, Q> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8868430033131766579L;
	public BookmarkURIReporter(String baseRef) {
		super(baseRef);
	}

	@Override
	public String getURI(String ref, Bookmark item) {
		return String.format("%s%s/%s/entries/%d",ref,BookmarkResource.resource,item.getCreator(),item.getId());
	}

}