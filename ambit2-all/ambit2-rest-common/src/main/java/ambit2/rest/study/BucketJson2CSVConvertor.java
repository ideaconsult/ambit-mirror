package ambit2.rest.study;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

import org.apache.commons.io.IOUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import ambit2.base.data.study.Protocol;
import ambit2.base.json.JSONUtils;
import net.idea.modbcum.p.DefaultAmbitProcessor;

public class BucketJson2CSVConvertor extends DefaultAmbitProcessor<InputStream, OutputStream> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -4805381027500815039L;
	protected String delimiter = "\t";

	public String getDelimiter() {
		return delimiter;
	}

	public void setDelimiter(String delimiter) {
		this.delimiter = delimiter;
	}

	protected ObjectMapper dx = new ObjectMapper();
	protected OutputStream out;
	protected List<String> headers;
	protected List<String> paramHeaders;
	protected List<String> studyHeaders;
	protected List<String> conditionHeaders;
	protected List<String> moreHeaders;
	protected static ResourceBundle labels = ResourceBundle.getBundle("rest/study/bucketexport", Locale.ENGLISH,
			BucketJson2CSVConvertor.class.getClassLoader());
	private String[] _dontadd = new String[] { "effectid_hs", "id", "type_s", "topcategory_s", "endpointcategory_s",
			"guidance_s", "name_s", "name_hss", "publicname_s", "publicname_hs", "document_uuid_s", "E.method_s",
			"E.cell_type_s", "substanceType_s","owner_name_s","endpoint_s"};

	public BucketJson2CSVConvertor(String delimiter) {
		this(new String[] { "dbtag_hss", "name_hs", "publicname_hs", "owner_name_hs", "substanceType_hs" },
				new String[] { "document_uuid_s", "Dispersion protocol_s", "Vial_s", "E.sop_reference_s",
						"E.cell_type_s" },
				new String[] { "s_uuid_s", "assay_uuid_s", "investigation_uuid_s", "topcategory_s",
						"endpointcategory_s", "guidance_s", "guidance_synonym_ss", "E.method_s", "E.method_synonym_ss",
						"reference_owner_s", "reference_year_s", "reference_s", "effectendpoint_s",
						"effectendpoint_synonym_ss", "effectendpoint_type_s", "interpretation_result_s",
						"loQualifier_s", "loValue_d", "upQualifier_s", "upValue_d", "unit_s", "err_d", "errQualifier_s",
						"textValue_s", "studyResultType_s", "reliability_s", "updated_s" },
				new String[] { "material_s" }, delimiter);

	}

	public BucketJson2CSVConvertor(String[] header, String[] paramHeaders, String[] studyHeaders,
			String[] conditionHeaders) {
		this(header, paramHeaders, studyHeaders, conditionHeaders, "\t");
	}

	public BucketJson2CSVConvertor(String[] header, String[] paramHeaders, String[] studyHeaders,
			String[] conditionHeaders, String delimiter) {
		this.delimiter = delimiter;
		this.headers = Arrays.asList(header);
		this.paramHeaders = Arrays.asList(paramHeaders);
		this.studyHeaders = Arrays.asList(studyHeaders);
		this.conditionHeaders = Arrays.asList(conditionHeaders);
		this.moreHeaders = new ArrayList<String>();
		Arrays.sort(_dontadd);
	}

	public List<String> getHeaders() {
		return headers;
	}

	public void setHeaders(String[] headers) {
		this.headers = Arrays.asList(headers);
	}

	public OutputStream getOut() {
		return out;
	}

	public void setOut(OutputStream out) {
		this.out = out;
	}

	private static final Pattern[] pattern_suffix = { Pattern.compile("_ss$"), Pattern.compile("_hs$"),
			Pattern.compile("_s$"), Pattern.compile("_d$") };

	protected String cleanHeader(String header) {
		String h = header;
		try {
			h = labels.getString(header);
			h = String.format("%s [%s]", h, header);
		} catch (Exception x) {
			for (Pattern p : pattern_suffix)
				h = p.matcher(h).replaceAll("");
		}
		return h;
	}

	protected void printHeaders(OutputStream out, List<String> headers, String prefix) throws Exception {
		for (String header : headers) {
			String h = (prefix == null ? "" : prefix) + cleanHeader(header);
			out.write(h.getBytes(StandardCharsets.UTF_8));
			out.write(delimiter.getBytes());
		}
	}

	protected void printValues(OutputStream out, List<String> headers, JsonNode[] docs) throws IOException {
		printValues(out, headers, docs, false);
	}

	protected void printValues(OutputStream out, List<String> headers, JsonNode[] docs, boolean extend)
			throws IOException {

		if (extend)
			for (JsonNode doc : docs)
				if (doc != null) {

					Iterator<String> i = doc.fieldNames();
					while (i.hasNext()) {
						String key = i.next();
						if ((Arrays.binarySearch(_dontadd, key) < 0) && !headers.contains(key)
								&& !moreHeaders.contains(key)) {

							moreHeaders.add(key);
						}
					}
				}

		for (String header : headers) {
			Set<String> b = new HashSet<String>();
			// can get more than one node for the same header, e.g. for the
			// repeated fields (category, method)
			for (JsonNode doc : docs) {
				JsonNode dnode = doc == null ? null : doc.get(header);
				if (dnode == null) {
					b.add("");
				} else if (dnode instanceof ArrayNode) {
					ArrayNode aNode = (ArrayNode) dnode;
					for (int i = 0; i < aNode.size(); i++)
						b.add(_quote(aNode.get(i), getDelimiter()));
				} else {
					String value = _quote(dnode, getDelimiter());
					if ("endpointcategory_s".equals(header))
						try {
							b.add(Protocol._categories.valueOf(value).toString());
						} catch (Exception x) {
							logger.warning(x.getMessage());
						}
					else
						b.add(value);
				}

			}
			Iterator<String> i = b.iterator();
			String v = null;
			while (i.hasNext()) {
				if (v != null)
					out.write(v.getBytes());
				out.write(i.next().toString().replace("\n", " ").replace("\r", " ").getBytes(StandardCharsets.UTF_8));
				v = " ";
			}
			out.write(delimiter.getBytes());
		}

	}

	protected static String _quote(JsonNode node, String delimiter) {
		if (node.isNumber())
			return node.asText();
		else
			try {
				String value = node.asText();
				if (value.indexOf(delimiter) >= 0)
					return JSONUtils.jsonQuote(value);
				else
					return value;
			} catch (Exception x) {
				return "";
			}
	}

	@Override
	public OutputStream process(InputStream in) throws Exception {

		File tmpfile = File.createTempFile("export", ".csv");
		try {
			return process(in, tmpfile);
		} finally {
			tmpfile.delete();
		}
	}

	private OutputStream process(InputStream in, File tmpfile) throws Exception {
		try (FileOutputStream fout = new FileOutputStream(tmpfile)) {
			try (InputStreamReader rin = new InputStreamReader(in, StandardCharsets.UTF_8)) {
				JsonNode node = dx.readTree(rin);
				ArrayNode docs = (ArrayNode) node.get("response").get("docs");
				for (JsonNode doc : docs) {

					Map<String, JsonNode> params = lookup((ArrayNode) doc.get("_childDocuments_"), "params",
							"document_uuid_s");
					Map<String, JsonNode> study = lookup((ArrayNode) doc.get("_childDocuments_"), "study", "id");
					Map<String, JsonNode> conditions = lookup((ArrayNode) doc.get("_childDocuments_"), "conditions",
							"id");

					Iterator<Entry<String, JsonNode>> fields = study.entrySet().iterator();
					while (fields.hasNext()) {
						Entry<String, JsonNode> field = fields.next();
						String docuuid = field.getValue().get("document_uuid_s").asText();
						JsonNode pdoc = docuuid == null ? null : params == null ? null : params.get(docuuid);

						String id = field.getKey();
						JsonNode cdoc = id == null ? null : conditions == null ? null : conditions.get(id);
						printValues(fout, headers, new JsonNode[] { doc });
						printValues(fout, studyHeaders, new JsonNode[] { field.getValue() }, true);

						printValues(fout, paramHeaders, new JsonNode[] { pdoc }, true);

						printValues(fout, conditionHeaders, new JsonNode[] { cdoc }, true);

						printValues(fout, moreHeaders, new JsonNode[] { pdoc, cdoc });
						fout.write("\r\n".getBytes());
					}
				}
			}
		}
		try (FileInputStream fin = new FileInputStream(tmpfile)) {
			printHeaders(out, headers, null);
			printHeaders(out, studyHeaders, null);
			printHeaders(out, paramHeaders, null);
			printHeaders(out, conditionHeaders, null);
			printHeaders(out, moreHeaders, null);
			out.write("\r\n".getBytes());
			IOUtils.copy(fin, out);
		}
		return out;
	}

	protected Map<String, JsonNode> lookup(ArrayNode subdocs, String type_s, String key) {
		Map<String, JsonNode> map = new TreeMap<String, JsonNode>();
		if (subdocs != null)
			for (JsonNode doc : subdocs)
				if (type_s.equals(doc.get("type_s").asText())) {
					// docuuid is same for effect records ...
					String docuuid = doc.get(key).asText().replace("/cn", "");
					map.put(docuuid, doc);
				}
		return map;
	}
}
