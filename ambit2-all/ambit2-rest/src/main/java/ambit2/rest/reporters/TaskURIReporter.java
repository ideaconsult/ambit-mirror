package ambit2.rest.reporters;

import java.util.UUID;

import net.idea.restnet.i.task.ITask;
import net.idea.restnet.i.task.ITaskResult;
import net.idea.restnet.i.task.ITaskStorage;

/**
 * URI of the task
 * 
 * @author nina
 * 
 * @param <USERID>
 */
public class TaskURIReporter<USERID> extends CatalogURIReporter<UUID> {
    /**
	 * 
	 */
    private static final long serialVersionUID = 9136099541989811170L;
    protected ITaskStorage<USERID> storage;

    public TaskURIReporter(ITaskStorage<USERID> storage) {
	this.storage = storage;
    }

    public TaskURIReporter(ITaskStorage<USERID> storage, String baseRef) {
	super(baseRef);
	this.storage = storage;
    }

    public String getURI(String ref, UUID name) {
	ITask<ITaskResult, USERID> task = storage.findTask(name);
	return task.getUri() == null ? null : task.getUri().toString();

    }
}
