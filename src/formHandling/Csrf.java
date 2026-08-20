package formHandling;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Cross site request forgery protection, using the synchronizer token pattern.
 *
 * A random token is put in the session the first time a form is rendered, and
 * repeated back as a hidden field. Another site can make your browser POST to
 * this application, but it cannot read the token out of your session, so the
 * forged request arrives without it and is rejected.
 *
 * This only works because every state changing action is POST only. If any of
 * them accepted GET, an &lt;img&gt; tag would bypass all of this.
 */
public final class Csrf {

	/** Name of the hidden form field carrying the token. */
	public static final String FIELD = "_csrf";

	private static final String SESSION_KEY = "csrfToken";
	private static final int TOKEN_BYTES = 32;
	private static final SecureRandom RANDOM = new SecureRandom();

	private Csrf() {
	}

	/**
	 * The token for this session, created on first use. Safe to call from a JSP.
	 */
	public static String token(HttpSession session) {
		String token = (String) session.getAttribute(SESSION_KEY);

		if (token == null) {
			byte[] bytes = new byte[TOKEN_BYTES];
			RANDOM.nextBytes(bytes);
			token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
			session.setAttribute(SESSION_KEY, token);
		}

		return token;
	}

	/**
	 * The hidden input to drop inside a form.
	 */
	public static String field(HttpSession session) {
		return "<input type=\"hidden\" name=\"" + FIELD + "\" value=\""
				+ Html.escape(token(session)) + "\">";
	}

	/**
	 * True when the request carries the token belonging to its own session.
	 */
	public static boolean isValid(HttpServletRequest request) {
		// getSession(false): never create one here, or a forged request would be
		// handed a brand new session and a token to go with it
		HttpSession session = request.getSession(false);
		if (session == null) {
			return false;
		}

		String expected = (String) session.getAttribute(SESSION_KEY);
		String submitted = request.getParameter(FIELD);

		if (expected == null || submitted == null) {
			return false;
		}

		return MessageDigest.isEqual(
				expected.getBytes(StandardCharsets.UTF_8),
				submitted.getBytes(StandardCharsets.UTF_8));
	}
}
