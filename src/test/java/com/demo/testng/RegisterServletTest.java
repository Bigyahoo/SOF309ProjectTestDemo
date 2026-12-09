package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class RegisterServletTest {

    private RegisterServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new RegisterServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"regression"}, description = "GET /register forward toi register.jsp")
    public void doGet_forwardsToRegisterJsp() throws Exception {
        servlet.doGet(request, response);

        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_04: POST /register hop le redirect ve /login?registered=true")
    public void doPost_validRegistration_redirectsToLogin() throws Exception {
        when(request.getParameter("username")).thenReturn("sv_moi");
        when(request.getParameter("email")).thenReturn("svmoi@fpt.edu.vn");
        when(request.getParameter("password")).thenReturn("Sv@12345");
        when(request.getParameter("confirmPassword")).thenReturn("Sv@12345");

        servlet.doPost(request, response);

        verify(response).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_TN_05: POST /register mat khau xac nhan khong khop bao loi")
    public void doPost_mismatchedConfirmPassword_setsErrorAndForwards() throws Exception {
        when(request.getParameter("username")).thenReturn("sv_moi2");
        when(request.getParameter("email")).thenReturn("sv2@fpt.edu.vn");
        when(request.getParameter("password")).thenReturn("Sv@12345");
        when(request.getParameter("confirmPassword")).thenReturn("Sv@99999");

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Xac nhan mat khau khong khop");
        verify(request).setAttribute("username", "sv_moi2");
        verify(request).setAttribute("email", "sv2@fpt.edu.vn");
        verify(dispatcher).forward(request, response);
    }
}
