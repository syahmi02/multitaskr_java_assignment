package formHandling;

/**
 * Shared input checks. The email pattern lived privately inside ValidateSignUp;
 * it moved here so the contact form uses the same rule rather than a second,
 * slightly different copy.
 */
public final class Validation {

	private static final String EMAIL_REGEX =
			"^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

	private Validation() {
	}

	public static boolean isEmail(String email) {
		return email != null && email.matches(EMAIL_REGEX);
	}

	/**
	 * Trimmed value, or null when there was nothing but whitespace.
	 */
	public static String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
