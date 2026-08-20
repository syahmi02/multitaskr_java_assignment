package formHandling;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Backs the weekly planner on planner.jsp. Plans are rows in the database,
 * scoped to the signed in user's id, for the same reason Tasks.java exists:
 * the planner used to keep everything in the browser's localStorage, so it
 * was not really tied to an account and did not follow a user anywhere.
 *
 * Each &lt;li&gt; the GET response renders carries a data-day attribute with
 * the day's name, which planner.js uses to drop it into the matching column.
 */
@WebServlet("/Plans")
public class Plans extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private static final int MAX_TEXT_LENGTH = 500;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		Integer userId = Auth.userId(request.getSession(false));
		if (userId == null) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}

		response.setContentType("text/html; charset=UTF-8");
		try (PrintWriter out = response.getWriter()) {
			for (Plan plan : loadPlans(userId)) {
				out.print(render(plan));
			}
		} catch (SQLException e) {
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		Integer userId = Auth.userId(request.getSession(false));
		if (userId == null) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}

		if (!Csrf.isValid(request)) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		String action = request.getParameter("action");

		try {
			if ("add".equals(action)) {
				int day = PlannerDays.toNumber(request.getParameter("day"));
				String text = Validation.trimToNull(request.getParameter("text"));
				if (day < 0 || text == null || text.length() > MAX_TEXT_LENGTH) {
					response.sendError(HttpServletResponse.SC_BAD_REQUEST);
					return;
				}
				addPlan(userId, day, text);
			} else if ("toggle".equals(action)) {
				Integer planId = parseId(request);
				if (planId == null) {
					response.sendError(HttpServletResponse.SC_BAD_REQUEST);
					return;
				}
				togglePlan(userId, planId);
			} else if ("delete".equals(action)) {
				Integer planId = parseId(request);
				if (planId == null) {
					response.sendError(HttpServletResponse.SC_BAD_REQUEST);
					return;
				}
				deletePlan(userId, planId);
			} else {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return;
		}

		response.setStatus(HttpServletResponse.SC_NO_CONTENT);
	}

	private Integer parseId(HttpServletRequest request) {
		try {
			return Integer.valueOf(request.getParameter("id"));
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private List<Plan> loadPlans(int userId) throws SQLException {
		List<Plan> plans = new ArrayList<>();
		String sql = "SELECT id, day_of_week, plan_text, done FROM plans WHERE user_id = ? ORDER BY id";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					plans.add(new Plan(rs.getInt("id"), PlannerDays.toName(rs.getInt("day_of_week")),
							rs.getString("plan_text"), rs.getBoolean("done")));
				}
			}
		}
		return plans;
	}

	private void addPlan(int userId, int day, String text) throws SQLException {
		String sql = "INSERT INTO plans (user_id, day_of_week, plan_text) VALUES (?, ?, ?)";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ps.setInt(2, day);
			ps.setString(3, text);
			ps.executeUpdate();
		}
	}

	private void togglePlan(int userId, int planId) throws SQLException {
		// user_id in the WHERE clause, not just id, so one account can never
		// toggle or delete a row that belongs to another
		String sql = "UPDATE plans SET done = NOT done WHERE id = ? AND user_id = ?";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, planId);
			ps.setInt(2, userId);
			ps.executeUpdate();
		}
	}

	private void deletePlan(int userId, int planId) throws SQLException {
		String sql = "DELETE FROM plans WHERE id = ? AND user_id = ?";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, planId);
			ps.setInt(2, userId);
			ps.executeUpdate();
		}
	}

	private String render(Plan plan) {
		return "<li data-id=\"" + plan.getId() + "\" data-day=\"" + Html.escape(plan.getDay()) + "\""
				+ (plan.isDone() ? " class=\"checked\"" : "") + ">"
				+ Html.escape(plan.getText())
				+ "<span>&times;</span></li>";
	}
}
