package ambit2.rest.bookmark;

import ambit2.rest.RequestBase;
import org.restlet.Context;
import org.restlet.Request;
import org.restlet.Response;
import org.restlet.data.Form;
import org.restlet.data.MediaType;
import org.restlet.data.Status;
import org.restlet.representation.Representation;
import org.restlet.representation.Variant;
import org.restlet.resource.ResourceException;

import ambit2.base.data.Bookmark;
import ambit2.db.update.bookmark.ReadAnnotation;
import ambit2.rest.RDFJenaConvertor;
import ambit2.rest.query.QueryResource;
import net.idea.modbcum.i.IQueryRetrieval;
import net.idea.modbcum.i.exceptions.AmbitException;
import net.idea.modbcum.i.processors.IProcessor;
import net.idea.restnet.c.StringConvertor;

public class OntoBucketResource extends QueryResource<ReadAnnotation, Bookmark> {
	@Override
	public String getTemplateName() {
		return "ontobucket.ftl";
	}

	public OntoBucketResource() {
		super();
		setHtmlbyTemplate(true);
	}

	@Override
	public IProcessor<ReadAnnotation, Representation> createConvertor(Variant variant) throws AmbitException,
			ResourceException {
		String filenamePrefix = getRequest().getResourceRef().getPath();
		if (variant.getMediaType().equals(MediaType.TEXT_CSV)) {
			return new StringConvertor(new BookmarkCSVReporter<IQueryRetrieval<Bookmark>>(RequestBase.of(getRequest())),
					MediaType.TEXT_CSV, filenamePrefix);
		} else if (variant.getMediaType().equals(MediaType.TEXT_URI_LIST)) {
			return new StringConvertor(new BookmarkURIReporter<IQueryRetrieval<Bookmark>>(RequestBase.of(getRequest())),
					MediaType.TEXT_URI_LIST, filenamePrefix);
		} else if (variant.getMediaType().equals(MediaType.APPLICATION_JSON)) {
			return new StringConvertor(new BookmarkJSONReporter<IQueryRetrieval<Bookmark>>(RequestBase.of(getRequest())),
					MediaType.APPLICATION_JSON, filenamePrefix);

		} else if (variant.getMediaType().equals(MediaType.APPLICATION_RDF_XML)
				|| variant.getMediaType().equals(MediaType.APPLICATION_RDF_TURTLE)
				|| variant.getMediaType().equals(MediaType.TEXT_RDF_N3)
				|| variant.getMediaType().equals(MediaType.TEXT_RDF_NTRIPLES)) {

			return new RDFJenaConvertor(new BookmarkRDFReporter<IQueryRetrieval<Bookmark>>(getRequest(),
					variant.getMediaType()), variant.getMediaType(), filenamePrefix);

		} else
			return new StringConvertor(new BookmarkJSONReporter<IQueryRetrieval<Bookmark>>(RequestBase.of(getRequest())),
					MediaType.APPLICATION_JSON, null);
	}

	private enum _type {
		all {
			@Override
			protected String getParam() {
				return null;
			}
		},
		label, subclass, endpoint, hash, protocol,substancetype,reference,target;
		protected String getParam() {
			return name();
		}
	}

	@Override
	protected ReadAnnotation createQuery(Context context, Request request, Response response) throws ResourceException {

		Form form = getResourceRef(request).getQueryAsForm();
		boolean with_queryexpansion = true;
		Object qe = form.getFirstValue("qe");
		if (qe!=null)
		try {
			with_queryexpansion = Boolean.parseBoolean(qe.toString());
		} catch (Exception x) {}
		Object key = form.getFirstValue(QueryResource.search_param);

		_type type = _type.all;
		if (type != null)
			try {
				type = _type.valueOf(form.getFirstValue("type").toString());
			} catch (Exception x) {
			}
		
		if (key == null)
			key = "toxicity";

		ReadAnnotation q = new ReadAnnotation(key.toString());
		q.setQueryExpansion(with_queryexpansion);
		q.setPageSize(100);
		q.setValue(type.getParam());
		setPaging(form, queryObject);
		return q;

	}

	@Override
	protected Representation post(Representation entity, Variant variant) throws ResourceException {
		throw new ResourceException(Status.CLIENT_ERROR_METHOD_NOT_ALLOWED);
	}

	@Override
	protected Representation put(Representation entity, Variant variant) throws ResourceException {
		throw new ResourceException(Status.CLIENT_ERROR_METHOD_NOT_ALLOWED);
	}

	@Override
	protected Representation delete() throws ResourceException {
		throw new ResourceException(Status.CLIENT_ERROR_METHOD_NOT_ALLOWED);
	}
}
