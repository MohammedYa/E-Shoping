package user.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.annotation.Resource;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

import user.service.UserService;
import user.service.UserServiceImpl;
import user.model.User;
import user.security.PasswordUtil;

@WebServlet(urlPatterns = {"/register", "/login"})
public class userController extends HttpServlet {
	private static final long serialVersionUID = 1L;
   

	 @Resource(name = "jdbc/test" ) 
		private DataSource dataSourse ;
	   private UserService userService;

	   @Override
	   public void init() throws ServletException {
		   userService = new UserServiceImpl(dataSourse);
	   }
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
	}

	
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
	        throws ServletException, IOException {

	    String path = request.getServletPath();

	    if ("/login".equals(path)) {
	    	
	        loginUser(request, response);

	    } else if ("/register".equals(path)) {
	        registerUser(request, response);
	    }
	}
	
	
private void registerUser(HttpServletRequest request, HttpServletResponse response) throws IOException{

// 1. Retrieve attributes from the request
String name = request.getParameter("name");
String userName = request.getParameter("userName");
String email = request.getParameter("email");
String password = request.getParameter("password");



// 4. Create User object
User user = new User(null, name, userName, email,password);

boolean registed =this.userService.addUser(user);


if(registed) {
	response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
}
else {
	
}
}
	
private void loginUser(HttpServletRequest request, HttpServletResponse response) {
	String userName = request.getParameter("userName");
    String password = request.getParameter("password");

    User existUser =this.userService.searchUserByUserName(userName);
    if(existUser==null ) {
    	request.setAttribute("userNameError", "Username is incorrect");
    	try {
			request.getRequestDispatcher("/auth/login.jsp")
			.forward(request, response);
		} catch (ServletException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
          return;
    }
      PasswordUtil passwordUtil=new PasswordUtil();
      boolean correctPass=passwordUtil.verifyPassword(password, existUser.getPassword());
    if(!correctPass) {
    	request.setAttribute("passwordError", "Password is incorrect");
    	try {
			request.getRequestDispatcher("/auth/login.jsp")
			.forward(request, response);
		} catch (ServletException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
          return;
    }
    
    HttpSession session = request.getSession();
    session.setAttribute("userId", existUser.getId());
    System.out.println("Logged User ID: " + session.getAttribute("userId"));
    try {
    	response.sendRedirect(request.getContextPath() + "/showItems");
	} catch (IOException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
    
}	

}
