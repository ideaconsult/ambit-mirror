package ambit2.rest;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

/**
 * ambit2-rest-common must stay free of Restlet and restnet: no compiled class
 * of this module may refer to org.restlet or net.idea.restnet (the constant
 * pool of a class holds every referenced type name), and neither may the
 * classpath of the tests offer them.
 */
public class NoRestletTest {

    static final String[] FORBIDDEN = { "org/restlet", "net/idea/restnet", "org.restlet", "net.idea.restnet" };

    protected File classesDir() throws URISyntaxException {
	File f = new File(URLCodec.class.getProtectionDomain().getCodeSource().getLocation().toURI());
	Assert.assertTrue(f + " is expected to be the target/classes directory", f.isDirectory());
	return f;
    }

    @Test
    public void testNoClassRefersToRestlet() throws Exception {
	final List<String> found = new ArrayList<String>();
	final int[] count = { 0 };
	final byte[][] needles = new byte[FORBIDDEN.length][];
	for (int i = 0; i < FORBIDDEN.length; i++)
	    needles[i] = FORBIDDEN[i].getBytes("UTF-8");
	Files.walkFileTree(classesDir().toPath(), new SimpleFileVisitor<Path>() {
	    @Override
	    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
		if (file.toString().endsWith(".class")) {
		    count[0]++;
		    byte[] content = Files.readAllBytes(file);
		    for (int i = 0; i < needles.length; i++)
			if (indexOf(content, needles[i]) >= 0)
			    found.add(file + " refers to " + FORBIDDEN[i]);
		}
		return FileVisitResult.CONTINUE;
	    }
	});
	Assert.assertTrue("No classes found", count[0] > 0);
	Assert.assertTrue(found.toString(), found.isEmpty());
    }

    @Test
    public void testRestletNotOnClasspath() {
	for (String name : new String[] { "org.restlet.Request", "org.restlet.data.Reference",
		"net.idea.restnet.db.QueryURIReporter" })
	    try {
		Class.forName(name);
		Assert.fail(name + " is on the classpath of ambit2-rest-common");
	    } catch (ClassNotFoundException x) {
	    }
    }

    static int indexOf(byte[] data, byte[] needle) {
	outer: for (int i = 0; i <= data.length - needle.length; i++) {
	    for (int j = 0; j < needle.length; j++)
		if (data[i + j] != needle[j])
		    continue outer;
	    return i;
	}
	return -1;
    }
}
