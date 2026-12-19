package ambit2.rest.reporters;

import java.io.StringWriter;
import java.sql.Connection;

import net.idea.modbcum.i.IDBProcessor;
import net.idea.modbcum.i.reporter.Reporter;

import org.junit.Assert;
import org.junit.Test;

import ambit2.base.data.LiteratureEntry;
import ambit2.base.data.Property;
import ambit2.base.data.SubstanceRecord;
import ambit2.base.data.Template;
import ambit2.db.processors.test.DbUnitTest;
import ambit2.db.search.structure.QueryStructureByID;
import ambit2.db.substance.ReadSubstance;
import ambit2.db.substance.relation.ReadSubstanceComposition;
import ambit2.db.substance.study.ReadSubstanceStudy;
import ambit2.db.substance.study.facet.SubstanceStudyFacetQuery;
import ambit2.rest.structure.CompoundJSONReporter;
import ambit2.rest.substance.SubstanceCSVReporter;
import ambit2.rest.substance.SubstanceJSONReporter;
import ambit2.rest.substance.SubstanceURIReporter;
import ambit2.rest.substance.composition.SubstanceCompositionJSONReporter;
import ambit2.rest.substance.study.StudySummaryJSONReporter;
import ambit2.rest.substance.study.SubstanceStudyJSONReporter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * The Restlet-free reporters against the test database (substance.xml): the
 * output is parsed and the fields read by jtoxkit-react are checked, the URIs
 * have to start with the given base reference.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
public class ReportersDbTest extends DbUnitTest {
    static final String ROOT = "http://localhost:8080/ambit2";
    static final String UUID = "IUC4-efdb21bb-e79f-3286-a988-b6f6944d3734";
    static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void setUp() throws Exception {
	super.setUp();
	setUpDatabaseFromResource("ambit2/db/processors/test/substance.xml");
    }

    /** runs the reporter with the query and returns what it writes */
    protected String run(Reporter reporter, Object query) throws Exception {
	StringWriter w = new StringWriter();
	Connection c = getConnection().getConnection();
	try {
	    reporter.setOutput(w);
	    if (reporter instanceof IDBProcessor) {
		((IDBProcessor) reporter).setConnection(c);
		((net.idea.modbcum.p.AbstractDBProcessor) reporter).setCloseConnection(false);
	    }
	    reporter.process(query);
	} finally {
	    try {
		reporter.close();
	    } catch (Exception x) {
	    }
	    c.close();
	}
	return w.toString();
    }

    protected JsonNode json(String text) throws Exception {
	return mapper.readTree(text);
    }

    protected static void assertText(JsonNode node, String field) {
	Assert.assertTrue(field + " expected in " + node, node.hasNonNull(field));
	Assert.assertTrue(field + " is not text in " + node, node.get(field).isTextual());
    }

    protected static void assertStartsWith(String prefix, String text) {
	Assert.assertNotNull(text);
	Assert.assertTrue(text + " does not start with " + prefix, text.startsWith(prefix));
    }

    protected static SubstanceRecord substanceRecord() {
	SubstanceRecord sr = new SubstanceRecord();
	sr.setSubstanceUUID(UUID);
	return sr;
    }

    @Test
    public void testSubstanceJSON() throws Exception {
	for (String base : new String[] { ROOT, ROOT + "/" }) {
	    JsonNode root = json(run(new SubstanceJSONReporter<ReadSubstance>(base, null, null, null, false),
		    new ReadSubstance()));
	    JsonNode substances = root.get("substance");
	    Assert.assertNotNull(substances);
	    Assert.assertTrue(substances.size() > 0);
	    Assert.assertEquals(substances.size(), root.get("records").asInt());
	    JsonNode s = substances.get(0);
	    // the JSON reporter uses the base reference as given (a trailing slash is not stripped, as before)
	    Assert.assertEquals(base + "/substance/" + UUID, s.get("URI").asText());
	    Assert.assertEquals(UUID, s.get("i5uuid").asText());
	    for (String field : new String[] { "ownerUUID", "name", "publicname", "substanceType" })
		assertText(s, field);
	    Assert.assertEquals("testname", s.get("name").asText());
	    Assert.assertEquals("Monoconstituent", s.get("substanceType").asText());
	    Assert.assertTrue(s.has("ownerName"));
	    JsonNode ids = s.get("externalIdentifiers");
	    Assert.assertTrue(ids.isArray() && ids.size() > 0);
	    assertText(ids.get(0), "type");
	    assertText(ids.get(0), "id");
	    Assert.assertTrue(s.get("referenceSubstance").has("uri"));
	}
    }

    @Test
    public void testSubstanceJSONP() throws Exception {
	String text = run(new SubstanceJSONReporter<ReadSubstance>(ROOT, "mycallback", null, null, false),
		new ReadSubstance());
	Assert.assertTrue(text.startsWith("mycallback("));
	Assert.assertTrue(text.trim().endsWith(");"));
	String body = text.substring("mycallback(".length(), text.lastIndexOf(")"));
	Assert.assertTrue(json(body).get("substance").size() > 0);
    }

    @Test
    public void testSubstanceJSONWithStudySummary() throws Exception {
	JsonNode root = json(run(new SubstanceJSONReporter<ReadSubstance>(ROOT, null, null, null, true),
		new ReadSubstance()));
	JsonNode s = root.get("substance").get(0);
	JsonNode summary = s.get("studysummary");
	Assert.assertNotNull(summary);
	Assert.assertTrue(summary.isArray() && summary.size() > 0);
	assertStartsWith(ROOT + "/substance/" + UUID + "/study", summary.get(0).get("topcategory").get("uri").asText());
    }

    @Test
    public void testSubstanceCSV() throws Exception {
	String text = run(new SubstanceCSVReporter<ReadSubstance>(ROOT, null), new ReadSubstance());
	String[] lines = text.split("\n");
	Assert.assertEquals(2, lines.length);
	Assert.assertTrue(lines[0].startsWith("Substance Name,Substance UUID"));
	Assert.assertTrue(lines[1].contains(UUID));
    }

    @Test
    public void testSubstanceURI() throws Exception {
	String text = run(new SubstanceURIReporter<ReadSubstance>(ROOT), new ReadSubstance());
	Assert.assertEquals(ROOT + "/substance/" + UUID + "\n", text);
    }

    @Test
    public void testStudyJSON() throws Exception {
	ReadSubstanceStudy q = new ReadSubstanceStudy();
	q.setFieldname(UUID);
	JsonNode root = json(run(new SubstanceStudyJSONReporter(ROOT, null), q));
	JsonNode studies = root.get("study");
	Assert.assertNotNull(studies);
	Assert.assertTrue(studies.size() > 0);
	for (JsonNode study : studies) {
	    assertText(study, "uuid");
	    Assert.assertEquals(UUID, study.get("owner").get("substance").get("uuid").asText());
	    JsonNode protocol = study.get("protocol");
	    assertText(protocol, "topcategory");
	    assertText(protocol, "endpoint");
	    Assert.assertTrue(protocol.get("guideline").isArray());
	    assertText(protocol.get("category"), "code");
	    assertText(protocol.get("category"), "title");
	    JsonNode citation = study.get("citation");
	    assertText(citation, "owner");
	    assertText(citation, "title");
	    assertText(citation, "year");
	    Assert.assertTrue(study.has("parameters"));
	    Assert.assertTrue(study.get("reliability").has("r_value"));
	    JsonNode effects = study.get("effects");
	    Assert.assertTrue(effects.isArray() && effects.size() > 0);
	    for (JsonNode e : effects) {
		assertText(e, "endpoint");
		Assert.assertTrue(e.has("endpointtype"));
		Assert.assertTrue(e.has("conditions"));
		Assert.assertTrue(e.get("result").has("loValue") || e.get("result").has("textValue"));
	    }
	}
    }

    @Test
    public void testStudySummaryJSON() throws Exception {
	for (boolean groupByInterpretationResult : new boolean[] { false, true }) {
	    SubstanceStudyFacetQuery q = new SubstanceStudyFacetQuery(ROOT + "/substance/" + UUID + "/study");
	    q.setGroupByInterpretationResult(groupByInterpretationResult);
	    q.setFieldname(substanceRecord());
	    JsonNode root = json(run(new StudySummaryJSONReporter(ROOT, null), q));
	    JsonNode facets = root.get("facet");
	    Assert.assertNotNull(facets);
	    Assert.assertTrue(facets.size() > 0);
	    for (JsonNode f : facets) {
		Assert.assertTrue(f.get("topcategory").has("title"));
		assertStartsWith(ROOT + "/substance/" + UUID + "/study?top=", f.get("topcategory").get("uri").asText());
		Assert.assertTrue(f.has("category"));
		assertStartsWith(ROOT + "/substance/" + UUID + "/study?top=", f.get("category").get("uri").asText());
		Assert.assertTrue(f.get("count").asInt() > 0);
	    }
	}
    }

    @Test
    public void testCompositionJSON() throws Exception {
	ReadSubstanceComposition q = new ReadSubstanceComposition();
	q.setExcludeHidden(false);
	q.setFieldname(substanceRecord());
	JsonNode root = json(run(new SubstanceCompositionJSONReporter<ReadSubstanceComposition>(ROOT, null), q));
	JsonNode composition = root.get("composition");
	Assert.assertNotNull(composition);
	Assert.assertTrue(composition.size() > 0);
	for (JsonNode c : composition) {
	    assertText(c, "compositionUUID");
	    assertText(c, "compositionName");
	    assertText(c, "relation");
	    JsonNode compound = c.get("component").get("compound");
	    assertStartsWith(ROOT + "/compound/", compound.get("URI").asText());
	    Assert.assertTrue(compound.has("name"));
	    JsonNode proportion = c.get("proportion");
	    Assert.assertTrue(proportion.get("typical").has("value"));
	    Assert.assertTrue(proportion.get("typical").has("unit"));
	    Assert.assertTrue(proportion.get("real").has("lowerValue"));
	    Assert.assertTrue(proportion.get("real").has("upperValue"));
	}
	JsonNode features = root.get("feature");
	Assert.assertTrue(features.size() > 0);
	java.util.Iterator<String> names = features.fieldNames();
	while (names.hasNext())
	    assertStartsWith(ROOT + "/feature/", names.next());
    }

    protected static Template template() {
	Template t = new Template();
	Property p4 = new Property("CAS", "", new LiteratureEntry("Dummy reference", "NA"));
	p4.setId(4);
	p4.setLabel("http://www.opentox.org/api/1.1#CASRN");
	p4.setEnabled(true);
	t.add(p4);
	return t;
    }

    @Test
    public void testCompoundJSON() throws Exception {
	CompoundJSONReporter<QueryStructureByID> reporter = new CompoundJSONReporter<QueryStructureByID>(template(),
		null, null, null, ROOT, ROOT, false, null);
	JsonNode root = json(run(reporter, new QueryStructureByID(100211, 129345)));
	JsonNode entries = root.get("dataEntry");
	Assert.assertNotNull(entries);
	Assert.assertTrue(entries.size() > 0);
	for (JsonNode e : entries) {
	    assertStartsWith(ROOT + "/compound/", e.get("compound").get("URI").asText());
	    Assert.assertTrue(e.get("compound").has("structype"));
	    Assert.assertTrue(e.has("values"));
	}
	Assert.assertTrue(root.has("feature"));
	// no request: no model predictions to highlight
	Assert.assertTrue(root.get("model_uri").isNull());
    }

    @Test
    public void testCompoundJSONHilightPredictions() throws Exception {
	String model = ROOT + "/model/1";
	CompoundJSONReporter<QueryStructureByID> reporter = new CompoundJSONReporter<QueryStructureByID>(template(),
		null, null, null, ROOT, ROOT, false, null);
	reporter.setHilightPredictions(model);
	JsonNode root = json(run(reporter, new QueryStructureByID(100211, 129345)));
	Assert.assertEquals(model, root.get("model_uri").asText());
    }
}
