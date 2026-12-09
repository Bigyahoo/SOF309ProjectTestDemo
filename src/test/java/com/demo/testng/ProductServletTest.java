package com.demo.testng;

import com.demo.model.Product;
import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.ProductServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ProductServletTest {

    private ProductServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new ProductServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_06: GET /products khi chua dang nhap redirect ve /login")
    public void doGet_unauthenticated_redirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_07: GET /products?keyword=Phu kien loc dung danh sach san pham")
    @SuppressWarnings("unchecked")
    public void doGet_authenticatedWithKeyword_filtersProducts() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "Admin@123", "admin@minishop.vn", "ADMIN", true));
        when(request.getParameter("keyword")).thenReturn("Phu kien");

        servlet.doGet(request, response);

        ArgumentCaptor<List<Product>> captor = ArgumentCaptor.forClass(List.class);
        verify(request).setAttribute(eq("products"), captor.capture());
        Assert.assertEquals(captor.getValue().size(), 2);
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_TN_08: POST /products them moi san pham hop le")
    public void doPost_validCreate_setsSuccessMessage() throws Exception {
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("SP010");
        when(request.getParameter("name")).thenReturn("Loa Bluetooth");
        when(request.getParameter("price")).thenReturn("850000");
        when(request.getParameter("quantity")).thenReturn("10");
        when(request.getParameter("category")).thenReturn("Am thanh");

        servlet.doPost(request, response);

        verify(request).setAttribute("success", "Them san pham thanh cong!");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_TN_09: POST /products voi price khong phai so bao loi")
    public void doPost_invalidNumberFormat_setsErrorMessage() throws Exception {
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("SP011");
        when(request.getParameter("name")).thenReturn("Loa Mini");
        when(request.getParameter("price")).thenReturn("abc");
        when(request.getParameter("quantity")).thenReturn("5");
        when(request.getParameter("category")).thenReturn("Am thanh");

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Gia hoac so luong phai la so hop le");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "BR-PROD-01: POST /products khi chua dang nhap phai redirect ve /login")
    public void doPost_unauthenticated_redirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect("/login");
        verify(dispatcher, never()).forward(request, response);
    }
}
