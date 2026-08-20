package formHandling;

/**
 * One row of plans, scoped to the user who owns it. day is the name from
 * PlannerDays, not the stored day_of_week number, so it lines up with the
 * data-day attribute planner.js already uses to place items in the right
 * column.
 */
public class Plan {

	private final int id;
	private final String day;
	private final String text;
	private final boolean done;

	public Plan(int id, String day, String text, boolean done) {
		this.id = id;
		this.day = day;
		this.text = text;
		this.done = done;
	}

	public int getId() {
		return id;
	}

	public String getDay() {
		return day;
	}

	public String getText() {
		return text;
	}

	public boolean isDone() {
		return done;
	}
}
