package ambit2.rest.test;

import org.junit.Assert;
import org.junit.Test;

import ambit2.rest.DataResources;
import ambit2.rest.OpenTox;
import ambit2.rest.ResourcePaths;
import ambit2.rest.bookmark.BookmarkResource;
import ambit2.rest.property.PropertyResource;
import ambit2.rest.property.annotations.PropertyAnnotationResource;
import ambit2.rest.propertyvalue.PropertyValueResource;
import ambit2.rest.substance.SubstanceResource;
import ambit2.rest.substance.composition.SubstanceStructuresResource;
import ambit2.rest.substance.owner.OwnerSubstanceFacetResource;

/**
 * The Restlet-free {@link ResourcePaths} (ambit2-rest-common) repeats values
 * defined by the classes of ambit2-rest and ambit2-www. They have to agree.
 */
public class ResourcePathsTest {

    @Test
    public void testOpenTox() {
	Assert.assertEquals(OpenTox.URI.dataset.name(), ResourcePaths.dataset_name);
	Assert.assertEquals(OpenTox.URI.bundle.name(), ResourcePaths.bundle_name);
	Assert.assertEquals(OpenTox.URI.dataset.getURI(), ResourcePaths.dataset);
	Assert.assertEquals(OpenTox.URI.bundle.getURI(), ResourcePaths.bundle);
	Assert.assertEquals(OpenTox.URI.bookmark.getURI(), ResourcePaths.bookmark);
	Assert.assertEquals(OpenTox.URI.substance.getURI(), ResourcePaths.substance);
	Assert.assertEquals(OpenTox.URI.substanceowner.getURI(), ResourcePaths.substanceowner);
	Assert.assertEquals(OpenTox.URI.compound.getURI(), ResourcePaths.compound);
	Assert.assertEquals(OpenTox.URI.conformer.getURI(), ResourcePaths.conformer);
	Assert.assertEquals(OpenTox.URI.feature.getURI(), ResourcePaths.feature);
	Assert.assertEquals(OpenTox.URI.reference.getURI(), ResourcePaths.reference);
	Assert.assertEquals(OpenTox.params.compound_uri.toString(), ResourcePaths.compound_uri);
    }

    @Test
    public void testDataResources() {
	Assert.assertEquals(DataResources.compound_resource, ResourcePaths.compound);
	Assert.assertEquals(DataResources.conformerKey_resource, ResourcePaths.conformer);
    }

    @Test
    public void testResourceClasses() {
	Assert.assertEquals(BookmarkResource.resource, ResourcePaths.bookmark);
	Assert.assertEquals(SubstanceResource.substance, ResourcePaths.substance);
	Assert.assertEquals(OwnerSubstanceFacetResource.owner, ResourcePaths.substanceowner);
	Assert.assertEquals(SubstanceStructuresResource.structure, ResourcePaths.structure);
	Assert.assertEquals(PropertyResource.featuredef, ResourcePaths.feature);
	Assert.assertEquals(PropertyAnnotationResource.annotation, ResourcePaths.annotation);
	Assert.assertEquals(PropertyValueResource.featureKey, ResourcePaths.feature_value);
    }
}
