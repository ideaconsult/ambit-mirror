package ambit2.rest;

/**
 * Resource paths needed by the reporters. Restlet-free copies of the values in
 * ambit2.rest.OpenTox.URI, ambit2.rest.DataResources and the resource classes
 * (ambit2-rest / ambit2-www); a test in ambit2-rest checks that they agree.
 */
public class ResourcePaths {

    private ResourcePaths() {
    }

    public static final String dataset_name = "dataset";
    public static final String bundle_name = "bundle";

    public static final String dataset = "/" + dataset_name;
    public static final String bundle = "/" + bundle_name;
    public static final String bookmark = "/bookmark";
    public static final String substance = "/substance";
    public static final String substanceowner = "/substanceowner";
    public static final String structure = "/structure";
    public static final String compound = "/compound";
    public static final String conformer = "/conformer";
    public static final String feature = "/feature";
    public static final String reference = "/reference";
    public static final String annotation = "/annotation";
    public static final String feature_value = "/feature_value";

    /** the name of the request parameter holding a compound URI */
    public static final String compound_uri = "compound_uri";
}
