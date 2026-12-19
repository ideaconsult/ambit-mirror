package ambit2.db.processors.test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.ITable;
import org.junit.Assert;
import org.junit.Test;

import ambit2.base.interfaces.IStructureRecord;
import ambit2.core.io.IRawReader;
import ambit2.core.processors.structure.key.ReferenceSubstanceUUID;

/**
 * An import runs on one connection from start to end, so a statement that is not closed
 * stays until the import is over. The number of open statements must not grow with the
 * size of the imported file.
 */
public class SubstanceWriterLeakTest extends DbUnitTest {

	/** a few are kept open for reuse while importing */
	private static final int MAX_OPEN = 10;

	@Test
	public void testImport() throws Exception {
		Statements statements = importSubstance(0);
		Assert.assertEquals("statements left open by the import", 0, statements.open.size());
		Assert.assertTrue("statements open at the same time: " + statements.peak, statements.peak <= MAX_OPEN);
	}

	@Test
	public void testImportWithFailingStatements() throws Exception {
		Statements statements = importSubstance(5);
		Assert.assertTrue(statements.failed > 0);
		Assert.assertEquals("statements left open by the import", 0, statements.open.size());
		Assert.assertTrue("statements open at the same time: " + statements.peak, statements.peak <= MAX_OPEN);
	}

	/**
	 * @param failEvery
	 *            every n-th statement fails; 0 for none
	 */
	protected Statements importSubstance(int failEvery) throws Exception {
		setUpDatabaseFromResource("ambit2/db/processors/test/empty-datasets.xml");
		IDatabaseConnection c = getConnection();
		try {
			Statements statements = new Statements(failEvery);
			SubstanceWriterTest importer = new SubstanceWriterTest();
			IRawReader<IStructureRecord> parser = importer.getJSONReader("substance.json");
			try {
				importer.write(null, parser, statements.track(c.getConnection()), new ReferenceSubstanceUUID(), false,
						true, true);
			} finally {
				parser.close();
			}
			System.out.println(String.format("%s: %d statements, %d failed, at most %d open, %d left open",
					getClass().getSimpleName(), statements.prepared, statements.failed, statements.peak,
					statements.open.size()));
			if (failEvery == 0) {
				Assert.assertTrue(statements.prepared > 100);
				ITable studies = c.createQueryTable("EXPECTED", "SELECT * FROM substance_protocolapplication");
				Assert.assertEquals(104, studies.getRowCount());
			}
			return statements;
		} finally {
			c.close();
		}
	}

	protected static class Statements {
		final Set<Object> open = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
		final int failEvery;
		int prepared;
		int executed;
		int failed;
		int peak;

		Statements(int failEvery) {
			this.failEvery = failEvery;
		}

		/** The connection itself is left open by close(), the test still needs it. */
		Connection track(final Connection connection) {
			return (Connection) proxy(Connection.class, new InvocationHandler() {
				@Override
				public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
					if ("close".equals(method.getName()))
						return null;
					Object result = call(connection, method, args);
					return result instanceof Statement ? track(result, method.getReturnType()) : result;
				}
			});
		}

		private Object track(final Object statement, Class<?> type) {
			prepared++;
			open.add(statement);
			peak = Math.max(peak, open.size());
			return proxy(type, new InvocationHandler() {
				@Override
				public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
					if ("close".equals(method.getName()))
						open.remove(statement);
					else if (method.getName().startsWith("execute") && failEvery > 0 && ++executed % failEvery == 0) {
						failed++;
						throw new SQLException("failure injected by the test");
					}
					return call(statement, method, args);
				}
			});
		}

		private static Object call(Object target, Method method, Object[] args) throws Throwable {
			try {
				return method.invoke(target, args);
			} catch (InvocationTargetException x) {
				throw x.getCause();
			}
		}

		private static Object proxy(Class<?> type, InvocationHandler handler) {
			return Proxy.newProxyInstance(SubstanceWriterLeakTest.class.getClassLoader(), new Class<?>[] { type },
					handler);
		}
	}
}
