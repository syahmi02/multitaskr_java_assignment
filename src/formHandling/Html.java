package formHandling;

/**
 * Minimal HTML escaping. Anything that came from a user has to go through this
 * before it is written into a page, otherwise a username or a comment can carry
 * markup into the browser.
 */
public final class Html {

	private Html() {
	}

	public static String escape(Object value) {
		if (value == null) {
			return "";
		}

		String text = value.toString();
		StringBuilder out = new StringBuilder(text.length());

		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			switch (c) {
			case '&':
				out.append("&amp;");
				break;
			case '<':
				out.append("&lt;");
				break;
			case '>':
				out.append("&gt;");
				break;
			case '"':
				out.append("&quot;");
				break;
			case '\'':
				out.append("&#39;");
				break;
			default:
				out.append(c);
			}
		}

		return out.toString();
	}
}
