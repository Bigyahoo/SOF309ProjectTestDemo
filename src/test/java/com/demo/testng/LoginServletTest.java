package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTest {

    private LoginServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new LoginServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_01: GET /login?registered=true hien thi thong bao thanh cong")
    public void doGet_registeredTrue_setsSuccessAndForwards() throws Exception {
        when(request.getParameter("registered")).thenReturn("true");

        servlet.doGet(request, response);

        verify(request).setAttribute("success", "Dang ky thanh cong! Vui long dang nhap.");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_02: POST /login hop le luu session va redirect /products")
    public void doPost_validCredentials_setsSessionAndRedirects() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin@123");
        when(request.getSession(true)).thenReturn(session);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("currentUser"), any(User.class));
        verify(response).sendRedirect("/products");
    }

    @Test(groups = {"regression"}, description = "TC_TN_03: POST /login tai khoan bi khoa forward lai trang login voi thong bao loi")
    public void doPost_lockedUser_setsErrorAndForwardsToLogin() throws Exception {
        when(request.getParameter("username")).thenReturn("lockeduser");
        when(request.getParameter("password")).thenReturn("Lock@123");

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tai khoan da bi khoa");
        verify(request).setAttribute("username", "lockeduser");
        verify(dispatcher).forward(request, response);
    }
}
