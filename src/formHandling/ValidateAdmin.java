package formHandling;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet implementation class ValidateAdmin
 */
@WebServlet("/ValidateAdmin")
public class ValidateAdmin extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * Name of the context-param in WEB-INF/web.xml holding the PBKDF2 hash of
	 * the administrator password. Keeping it there rather than in the source
	 * means it can be rotated by editing one file and restarting, with no
	 * rebuild, and the plain text is never stored at all.
	 */
	private static final String PASSWORD_HASH_PARAM = "adminPasswordHash";

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public ValidateAdmin() {
		super();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// There is nothing to validate on a GET, so send the browser to the form
		response.sendRedirect("login-admin.jsp");
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		if (!Csrf.isValid(request)) {
			request.setAttribute("errorMessage", "Your session expired. Please try again.");
			request.getRequestDispatcher("login-admin.jsp").forward(request, response);
			return;
		}

		String password = request.getParameter("password-admin");
		String storedHash = getServletContext().getInitParameter(PASSWORD_HASH_PARAM);

		if (storedHash == null || storedHash.trim().isEmpty()) {
			// Refuse rather than fall back to a default, so a missing parameter
			// cannot silently leave the admin area open
			request.setAttribute("errorMessage", "Administrator login is not configured.");
			request.getRequestDispatcher("login-admin.jsp").forward(request, response);
			return;
		}

		// Passwords.matches is null safe, so a request with no password-admin
		// field is rejected rather than throwing a 500 as it once did
		if (Passwords.matches(password, storedHash)) {
			// Abandon the pre-login session so its id cannot be fixed in advance
			HttpSession old = request.getSession(false);
			if (old != null) {
				old.invalidate();
			}

			HttpSession sess = request.getSession(true);
			sess.setAttribute(Auth.USERNAME, "admin");
			sess.setAttribute(Auth.ROLE, Auth.ROLE_ADMIN);

			// ShowComments loads the data and forwards to admin.jsp
			response.sendRedirect("ShowComments");
		} else {
			request.setAttribute("errorMessage", "Invalid password");
			request.getRequestDispatcher("login-admin.jsp").forward(request, response);
		}
	}
}
