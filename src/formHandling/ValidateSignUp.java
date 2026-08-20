package formHandling;


import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet implementation class ValidateSignUp
 */
@WebServlet("/ValidateSignUp")
public class ValidateSignUp extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private static final int MIN_USERNAME_LENGTH = 5;
	private static final int MIN_PASSWORD_LENGTH = 8;
	private static final int MAX_PASSWORD_LENGTH = 128;

    /**
     * @see HttpServlet#HttpServlet()
     */
    public ValidateSignUp() {
        super();
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// Creating an account is not a GET. Handling it here put the password in
		// the query string, the browser history and the access log, and let any
		// page create accounts with an <img> tag.
		response.sendRedirect("main.jsp");
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		if (!Csrf.isValid(request)) {
			request.setAttribute("errorMessage", "Your session expired. Please try again.");
			request.getRequestDispatcher("main.jsp").forward(request, response);
			return;
		}

		// Trimmed once here so the same value is what gets validated and what
		// gets stored - it used to be trimmed only for the length check, and
		// the untrimmed value was the one written to the database
		String username = Validation.trimToNull(request.getParameter("username"));
		String email = request.getParameter("email-signup");
		String password = request.getParameter("password-signup");
		String confirmPassword = request.getParameter("confirm-password-signup");

		String invalid = validateForm(username, email, password, confirmPassword);
		if (invalid != null) {
			// Say what was actually wrong, rather than one generic message for
			// every possible problem
			request.setAttribute("errorMessage", invalid);
			request.getRequestDispatcher("main.jsp").forward(request, response);
			return;
		}

		SignUpResult result = createUser(username, email, password);

		if (result.error == null) {
			// Abandon the pre-signup session so its id cannot be fixed in advance
			HttpSession old = request.getSession(false);
			if (old != null) {
				old.invalidate();
			}

			// Only a row that actually landed in the database counts as signed up,
			// so a failed insert can never hand out a logged-in session
			HttpSession sess = request.getSession(true);
			sess.setAttribute(Auth.USERNAME, username);
			sess.setAttribute(Auth.USER_ID, result.userId);
			sess.setAttribute(Auth.EMAIL, email);
			sess.setAttribute(Auth.ROLE, Auth.ROLE_USER);

			// Redirect rather than forward, so refreshing cannot re-submit the signup
			response.sendRedirect("connection.jsp");
		} else {
			request.setAttribute("errorMessage", result.error);
			request.getRequestDispatcher("main.jsp").forward(request, response);
		}
	}

	private SignUpResult createUser(String username, String email, String password) {
		String sql = "insert into users(email,password,username)values(?,?,?)";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, email);
			// Never store what the user typed
			ps.setString(2, Passwords.hash(password));
			ps.setString(3, username);

			if (ps.executeUpdate() == 0) {
				return SignUpResult.error("Could not create your account. Please try again.");
			}

			try (ResultSet keys = ps.getGeneratedKeys()) {
				keys.next();
				return SignUpResult.ok(keys.getInt(1));
			}
		}
		catch (SQLIntegrityConstraintViolationException e) {
			// Fires when either UNIQUE constraint in schema.sql is hit; the
			// constraint name in the driver's message tells us which one
			String message = e.getMessage();
			if (message != null && message.contains("uq_users_username")) {
				return SignUpResult.error("That username is already taken.");
			}
			return SignUpResult.error("That email address is already registered.");
		}
		catch (Exception e) {
			e.printStackTrace();
			return SignUpResult.error("Could not create your account. Please try again.");
		}
	}

	/**
	 * Either the id of the row that was just inserted, or the message to show
	 * for why there is no row.
	 */
	private static final class SignUpResult {
		final int userId;
		final String error;

		private SignUpResult(int userId, String error) {
			this.userId = userId;
			this.error = error;
		}

		static SignUpResult ok(int userId) {
			return new SignUpResult(userId, null);
		}

		static SignUpResult error(String message) {
			return new SignUpResult(-1, message);
		}
	}

	/**
	 * @return null when the form is acceptable, otherwise the reason it is not
	 */
	private String validateForm(String username, String email, String password, String confirmPassword)
	{
		if (username == null || email == null || password == null || confirmPassword == null) {
			return "Please fill in every field.";
		}

		if (username.length() < MIN_USERNAME_LENGTH) {
			return "Your username needs to be at least " + MIN_USERNAME_LENGTH + " characters.";
		}

		if (!Validation.isEmail(email)) {
			return "That does not look like a valid email address.";
		}

		if (!password.equals(confirmPassword)) {
			return "The two passwords do not match.";
		}

		return validatePassword(password);
	}

	/**
	 * @return null when the password is acceptable, otherwise the reason it is not
	 */
	private String validatePassword(String password) {
		if (password.length() < MIN_PASSWORD_LENGTH) {
			return "Your password needs to be at least " + MIN_PASSWORD_LENGTH + " characters.";
		}

		// Hashing is deliberately slow, so an unbounded password is a way to burn
		// server CPU on a single request
		if (password.length() > MAX_PASSWORD_LENGTH) {
			return "Your password cannot be longer than " + MAX_PASSWORD_LENGTH + " characters.";
		}

		if (!password.matches(".*[a-zA-Z].*")) {
			return "Your password needs at least one letter.";
		}

		if (!password.matches(".*[0-9].*")) {
			return "Your password needs at least one number.";
		}

		return null;
	}


}
