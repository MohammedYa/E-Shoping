package items.controller;

import java.io.IOException;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import items.service.serviceImpl.ItemServiceImpl;
import javax.annotation.Resource;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

import items.model.Item;
import items.service.ItemService;
@WebServlet({
    "/addItem",
    "/updateItem",
    "/showItem",
    "/showItems",
    "/deleteItem",
    "/ItemController/*"
})
public class ItemController extends HttpServlet {
	private static final long serialVersionUID = 1L;
    
	
	//http://localhost:8080/E-commerce/ItemController/showItems
	//http://localhost:8080/E-commerce/ItemController/addItem
	//http://localhost:8080/E-commerce/ItemController/deleteItem
	//http://localhost:8080/E-commerce/ItemController/showItem
	//http://localhost:8080/E-commerce/ItemController/updateItem
	
	
	   @Resource(name = "jdbc/test" ) 
		private DataSource dataSourse ;
	   private ItemService itemService;

	   @Override
	   public void init() throws ServletException {
	       itemService = new ItemServiceImpl(dataSourse);
	       
	   }
	/**
 * Handles GET requests for displaying items and pages.
 *
 * @param request the HTTP request
 * @param response the HTTP response
 * @throws ServletException if a servlet error occurs
 * @throws IOException if an I/O error occurs
 */
@Override
protected void doGet(HttpServletRequest request,
                     HttpServletResponse response)
        throws ServletException, IOException {

	HttpSession session = request.getSession(false);

	if (session != null) {
	    System.out.println("User ID: " + session.getAttribute("userId"));
	} else {
	    System.out.println("No active session");
	}
    String path = request.getPathInfo();

    try {
        if (path == null || path.equals("/")
                || path.equals("/showItems")) {

            showItems(request, response);
            return;
        }

        switch (path) {
           case "/addItem":
                request.getRequestDispatcher("/WEB-INF/item/addItem.html")
                       .forward(request, response);
               break;

            case "/showItem":
                showItem(request, response);
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }

    } catch (SQLException e) {
        throw new ServletException("Database error", e);
    }
}
/**
 * Handles POST requests for modifying items.
 *
 * @param request the HTTP request
 * @param response the HTTP response
 * @throws ServletException if a servlet error occurs
 * @throws IOException if an I/O error occurs
 */
@Override
protected void doPost(HttpServletRequest request,
                      HttpServletResponse response)
        throws ServletException, IOException {

    String path = request.getPathInfo();

    switch (path) {

        case "/addItem":
            addItem(request, response);
            break;

        case "/updateItem":
            updateItem(request, response);
            break;

        case "/deleteItem":
            deleteItem(request, response);
            break;

        default:
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            break;
    }
}
	
	
	
	
	
	private void showItems(HttpServletRequest request, HttpServletResponse response) throws SQLException {
			
			List<Item> items = itemService.getItems();
			try {
				request.setAttribute("items", items);
				request.getRequestDispatcher("/WEB-INF/item/showItems.jsp")
				       .forward(request, response);				
			} catch (ServletException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			} 
		}

	/**
 * Adds a new item using the submitted form data.
 *
 * @param request the HTTP request
 * @param response the HTTP response
 * @throws ServletException if a servlet error occurs
 * @throws IOException if an I/O error occurs
 */
	/**
	 * Reads and prints submitted item attributes before creating the Item object.
	 *
	 * @param request the HTTP request
	 * @param response the HTTP response
	 * @throws ServletException if a servlet error occurs
	 * @throws IOException if an I/O error occurs
	 */
	private void addItem(HttpServletRequest request,
	                     HttpServletResponse response)
	        throws ServletException, IOException {

	    // 1. Retrieve attributes from the request
	    String name = request.getParameter("name");
	    String price = request.getParameter("price");
	    String totalNumber = request.getParameter("totalNumber");

	    
	    // 3. Convert attributes
	    Double itemPrice = Double.parseDouble(price);
	    int itemTotalNumber = Integer.parseInt(totalNumber);

	    // 4. Create Item object
	    Item item = new Item(null, name, itemPrice, itemTotalNumber);

	    boolean isAdded= itemService.addtem(item);
	    try {
			showItems(request, response);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    
	}
	private void deleteItem(HttpServletRequest request, HttpServletResponse response) {
		Long itemId = Long.parseLong(request.getParameter("itemId"));
		boolean isDeleteditem = itemService.deleteItem(itemId);
		try {
			response.sendRedirect(request.getContextPath() + "/ItemController");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private void showItem(HttpServletRequest request, HttpServletResponse response)
	        throws ServletException, IOException {

	    Long itemId = Long.parseLong(request.getParameter("itemId"));
	    Item item = itemService.getItem(itemId);
	    request.setAttribute("item", item);

	    request.getRequestDispatcher("/WEB-INF/item/updateItem.jsp")
	           .forward(request, response);
	}

	private void updateItem(HttpServletRequest request, HttpServletResponse response) {
		    Long itemId = Long.parseLong(request.getParameter("itemId"));
		    String name = request.getParameter("name");
		    Double price = Double.parseDouble(request.getParameter("price"));
		    int totalNumber = Integer.parseInt(request.getParameter("totalNumber"));

		    Item item = new Item(itemId, name, price, totalNumber);
		   boolean isUpdateditem = itemService.updatetem(item);
			try {
				response.sendRedirect(request.getContextPath() + "/ItemController");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

	}
	

}
