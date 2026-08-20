package formHandling;

import javax.servlet.http.HttpSession;

/**
 * Session keys shared by the servlets and the JSPs.
 *
 * The role is kept separate from the username on purpose. Before this existed,
 * an administrator was simply a session whose username happened to be "admin",
 * which any visitor could obtain by registering that name.
 */
public final class Auth {

	public static final String USERNAME = "username";
	public static final String USER_ID = "userId";
	public static final String EMAIL = "email";
	public static final String ROLE = "role";

	public static final String ROLE_USER = "user";
	public static final String ROLE_ADMIN = "admin";

	private Auth() {
	}

	public static boolean isLoggedIn(HttpSession session) {
		return session != null && session.getAttribute(USERNAME) != null;
	}

	public static boolean isAdmin(HttpSession session) {
		return session != null && ROLE_ADMIN.equals(session.getAttribute(ROLE));
	}

	/**
	 * The signed in user's id, or null when there is none. The admin session
	 * has no row in users, so this is also null for an administrator.
	 */
	public static Integer userId(HttpSession session) {
		return session == null ? null : (Integer) session.getAttribute(USER_ID);
	}

	/**
	 * The signed in user's email, or null when there is none - used to fill in
	 * the contact form without asking for it again.
	 */
	public static String email(HttpSession session) {
		return session == null ? null : (String) session.getAttribute(EMAIL);
	}
}
