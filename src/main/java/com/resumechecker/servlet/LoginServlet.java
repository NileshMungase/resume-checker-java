package com.resumechecker.servlet;

import com.google.gson.Gson;
import com.resumechecker.exception.AuthenticationException;
import com.resumechecker.exception.DatabaseException;
import com.resumechecker.exception.ValidationException;
import com.resumechecker.model.User;
import com.resumechecker.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet for user login
 */
@WebServlet("/login")
@MultipartConfig
public class LoginServlet extends HttpServlet {

    private UserService userService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> jsonResponse = new HashMap<>();

        try {
            // Get parameters
            String username = request.getParameter("username");
            String password = request.getParameter("password");

            // Authenticate user
            User user = userService.login(username, password);

            // Create session
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());

            jsonResponse.put("success", true);
            jsonResponse.put("message", "Login successful");
            jsonResponse.put("userId", user.getUserId());
            jsonResponse.put("username", user.getUsername());

        } catch (ValidationException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            jsonResponse.put("success", false);
            jsonResponse.put("error", e.getMessage());

        } catch (AuthenticationException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            jsonResponse.put("success", false);
            jsonResponse.put("error", e.getMessage());

        } catch (DatabaseException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            jsonResponse.put("success", false);
            jsonResponse.put("error", "Database error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
