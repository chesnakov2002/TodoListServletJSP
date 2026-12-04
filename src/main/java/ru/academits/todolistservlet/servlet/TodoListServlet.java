package ru.academits.todolistservlet.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.text.StringEscapeUtils;
import ru.academits.todolistservlet.data.TodoItem;
import ru.academits.todolistservlet.data.TodoItemInMemoryRepository;
import ru.academits.todolistservlet.data.TodoItemRepository;

import java.io.IOException;
import java.io.Serial;
import java.util.List;

@WebServlet("")
public class TodoListServlet extends HttpServlet {
    @Serial
    private static final long serialVersionUID = 324L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html");

        HttpSession session = req.getSession();
        String createError = (String) session.getAttribute("createError");

        session.removeAttribute("createError");

        req.setAttribute("createError", createError);

        String changeError = (String) session.getAttribute("changeError");
        Integer changeErrorItemId = (Integer) session.getAttribute("changeErrorItemId");

        session.removeAttribute("changeError");
        session.removeAttribute("changeErrorItemId");

        req.setAttribute("changeError", changeError);
        req.setAttribute("changeErrorItemId", changeErrorItemId);

        TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
        List<TodoItem> todoItems = todoItemRepository.getAll();

        req.setAttribute("items", todoItems);

        req.getRequestDispatcher("/todo.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        switch (action) {
            case "create" -> {
                String todoItemText = req.getParameter("todoItemText");

                if (todoItemText == null || todoItemText.isBlank()) {
                    HttpSession session = req.getSession();
                    session.setAttribute("createError", "text must be not empty");
                } else {

                    TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
                    todoItemRepository.create(todoItemText.trim());
                }
            }
            case "save" -> {
                int todoItemId = Integer.parseInt(req.getParameter("todoItemId"));
                String todoItemText = req.getParameter("todoItemText");

                if (todoItemText == null || todoItemText.isBlank()) {
                    HttpSession session = req.getSession();
                    session.setAttribute("changeError", "text must be not empty");
                    session.setAttribute("changeErrorItemId", todoItemId);
                } else {
                    TodoItem todoItem = new TodoItem(todoItemId, todoItemText.trim());

                    TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
                    todoItemRepository.update(todoItem);
                }
            }
            case "delete" -> {
                int todoItemId = Integer.parseInt(req.getParameter("todoItemId"));

                TodoItemRepository todoItemRepository = new TodoItemInMemoryRepository();
                todoItemRepository.delete(todoItemId);
            }
            default -> {
            }
        }

        resp.sendRedirect(req.getContextPath() + "/");
    }
}
