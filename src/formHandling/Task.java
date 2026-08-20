package formHandling;

/**
 * One row of tasks, scoped to the user who owns it.
 */
public class Task {

	private final int id;
	private final String text;
	private final boolean done;

	public Task(int id, String text, boolean done) {
		this.id = id;
		this.text = text;
		this.done = done;
	}

	public int getId() {
		return id;
	}

	public String getText() {
		return text;
	}

	public boolean isDone() {
		return done;
	}
}
