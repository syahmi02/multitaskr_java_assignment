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
 * Backs the to-do list on todo.jsp. Tasks are rows in the database, scoped to
 * the signed in user's id.
 *
 * They used to live only in the browser's localStorage, which meant the list
 * was not really tied to an account at all: it never followed a user between
 * devices, and two accounts signed in on the same browser saw and overwrote
 * the same list. todo.jsp now calls this servlet with jQuery instead, so the
 * page still updates without a full reload.
 */
@WebServlet("/Tasks")
public class Tasks extends HttpServlet {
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
			for (Task task : loadTasks(userId)) {
				out.print(render(task));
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
				String text = Validation.trimToNull(request.getParameter("text"));
				if (text == null || text.length() > MAX_TEXT_LENGTH) {
					response.sendError(HttpServletResponse.SC_BAD_REQUEST);
					return;
				}
				addTask(userId, text);
			} else if ("toggle".equals(action)) {
				Integer taskId = parseId(request);
				if (taskId == null) {
					response.sendError(HttpServletResponse.SC_BAD_REQUEST);
					return;
				}
				toggleTask(userId, taskId);
			} else if ("delete".equals(action)) {
				Integer taskId = parseId(request);
				if (taskId == null) {
					response.sendError(HttpServletResponse.SC_BAD_REQUEST);
					return;
				}
				deleteTask(userId, taskId);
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

	private List<Task> loadTasks(int userId) throws SQLException {
		List<Task> tasks = new ArrayList<>();
		String sql = "SELECT id, task_text, done FROM tasks WHERE user_id = ? ORDER BY id";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					tasks.add(new Task(rs.getInt("id"), rs.getString("task_text"), rs.getBoolean("done")));
				}
			}
		}
		return tasks;
	}

	private void addTask(int userId, String text) throws SQLException {
		String sql = "INSERT INTO tasks (user_id, task_text) VALUES (?, ?)";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ps.setString(2, text);
			ps.executeUpdate();
		}
	}

	private void toggleTask(int userId, int taskId) throws SQLException {
		// user_id in the WHERE clause, not just id, so one account can never
		// toggle or delete a row that belongs to another
		String sql = "UPDATE tasks SET done = NOT done WHERE id = ? AND user_id = ?";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, taskId);
			ps.setInt(2, userId);
			ps.executeUpdate();
		}
	}

	private void deleteTask(int userId, int taskId) throws SQLException {
		String sql = "DELETE FROM tasks WHERE id = ? AND user_id = ?";

		try (Connection conn = Database.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, taskId);
			ps.setInt(2, userId);
			ps.executeUpdate();
		}
	}

	private String render(Task task) {
		return "<li data-id=\"" + task.getId() + "\"" + (task.isDone() ? " class=\"checked\"" : "") + ">"
				+ Html.escape(task.getText())
				+ "<span>&times;</span></li>";
	}
}
