package formHandling;

import java.util.Arrays;
import java.util.List;

/**
 * The single source of truth for how days of the week map to the
 * day_of_week column (1 = Monday .. 7 = Sunday) and back. planner.js has its
 * own copy of these names for building the page; this is what keeps the
 * ones the database stores in sync with them.
 */
public final class PlannerDays {

	private static final List<String> NAMES = Arrays.asList(
			"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

	private PlannerDays() {
	}

	/**
	 * @return 1-7 for a recognised day name, or -1 when it is not one of them
	 */
	public static int toNumber(String name) {
		int index = NAMES.indexOf(name);
		return index < 0 ? -1 : index + 1;
	}

	/**
	 * @param number expected to be 1-7, as stored in day_of_week
	 */
	public static String toName(int number) {
		if (number < 1 || number > NAMES.size()) {
			throw new IllegalArgumentException("Not a day number: " + number);
		}
		return NAMES.get(number - 1);
	}
}
